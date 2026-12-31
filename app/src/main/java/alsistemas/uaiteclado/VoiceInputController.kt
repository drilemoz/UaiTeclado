package alsistemas.uaiteclado

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.*

/** Continuous user session made of bounded recognizer requests. Main thread only. */
internal class VoiceInputController(private val context: Context, private val changed: () -> Unit,
    private val completed: suspend (String, Boolean) -> Boolean) {
    private val scopeDelegate = lazy { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }
    private val scope by scopeDelegate
    private var processing: Job? = null
    private var recognizer: SpeechRecognizer? = null
    private var generation = 0L
    private val handler = Handler(Looper.getMainLooper())
    private var diagnosticGeneration = 0L
    private fun diagnostic(event: VoiceDiagnosticEvent) {
        KeyboardDiagnostics.counters.voiceEvent(diagnosticGeneration, event)
    }
    private val timeout = Runnable {
        if (open) {
            diagnostic(VoiceDiagnosticEvent.REQUEST_TIMEOUT)
            if (!recoverPartial()) fail("Tempo de reconhecimento esgotado.")
        }
    }
    // Some engines never deliver a terminal callback after stopListening().
    private val stopTimeout = Runnable { if (open && ending) { diagnostic(VoiceDiagnosticEvent.STOP_TIMEOUT); finishStopped() } }
    private val sessionTimeout = Runnable { expireSession() }
    private val restart = Runnable { if (open && !ending) listen() }
    private var destroyed = false
    private var ending = false
    private var forceDefault = false
    private var idleRetries = 0
    private var transientRetries = 0
    var open = false; private set
    var text = ""; private set
    var status = ""; private set
    var failed = false; private set
    var local = false; private set
    var stopping = false; private set
    var level = 0f; private set
    private fun release() {
        generation++
        handler.removeCallbacks(timeout); handler.removeCallbacks(restart); handler.removeCallbacks(stopTimeout)
        val old = recognizer; recognizer = null
        try { old?.cancel() } catch (_: RuntimeException) { }
        try { old?.destroy() } catch (_: RuntimeException) { }
    }
    fun cancel() { open = false; release(); val job = processing; processing = null; job?.cancel(); handler.removeCallbacks(sessionTimeout); text = ""; status = ""; stopping = false; failed = false; level = 0f }
    private fun fail(message: String) { diagnostic(VoiceDiagnosticEvent.FAILURE); release(); val job = processing; processing = null; job?.cancel(); handler.removeCallbacks(sessionTimeout); text = ""; stopping = true; failed = true; status = message; level = 0f; changed() }
    fun destroy() { destroyed = true; cancel(); if (scopeDelegate.isInitialized()) scope.cancel() }
    fun start() {
        if (destroyed) return
        cancel(); open = true; ending = false; forceDefault = false; idleRetries = 0; transientRetries = 0
        diagnosticGeneration = KeyboardDiagnostics.counters.generation()
        diagnostic(VoiceDiagnosticEvent.SESSION)
        handler.postDelayed(sessionTimeout, VoiceRetryPolicy.SESSION_TIMEOUT_MS)
        listen()
    }
    private fun next(delay: Long = VoiceRetryPolicy.RESTART_DELAY_MS, message: String = "Continuando…") {
        release(); text = ""; level = 0f
        if (ending) { cancel(); changed(); return }
        stopping = false; status = message; changed()
        handler.postDelayed(restart, delay)
    }
    // Partial hypotheses are useful text, but must never execute commands or invoke IA.
    private fun recoverPartial(): Boolean {
        val result = VoiceRetryPolicy.usablePartial(text) ?: return false
        idleRetries = 0
        complete(result, confirmed = false)
        return true
    }
    // Stop capture at the session limit; never start another recognizer request.
    // A confirmed phrase already being committed may finish under its existing revision timeout.
    private fun expireSession() {
        if (!open || failed) return
        diagnostic(VoiceDiagnosticEvent.SESSION_TIMEOUT)
        ending = true
        handler.removeCallbacks(restart)
        if (processing?.isActive == true) return
        finishStopped()
    }
    private fun finishStopped() {
        if (!recoverPartial()) { cancel(); changed() }
    }
    private fun complete(result: String, confirmed: Boolean) {
        if (confirmed) { idleRetries = 0; transientRetries = 0 }
        release()
        val ticket = generation
        stopping = true; status = "Finalizando texto…"; level = 0f; text = result
        val job = scope.launch(start = CoroutineStart.LAZY) {
            val accepted = try { completed(result, confirmed) } catch (e: CancellationException) { throw e } catch (_: Exception) { false }
            if (!open || generation != ticket) return@launch
            processing = null
            if (accepted) {
                if (!confirmed) diagnostic(VoiceDiagnosticEvent.PARTIAL_RECOVERED)
                next()
            } else fail("O campo mudou ou não aceitou o texto.")
        }
        processing = job
        job.start()
        if (open && generation == ticket) changed()
    }
    private fun listen() {
        if (!open || ending) return
        status = "Preparando…"; stopping = false; level = 0f; text = ""
        val token = generation
        try {
            local = !forceDefault && !Prefs(context).bool("voice_prefer_online", false) && Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
            if (!local && !SpeechRecognizer.isRecognitionAvailable(context)) { fail("Serviço de voz indisponível."); return }
            val engine = if (Build.VERSION.SDK_INT >= 31 && local) SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                else SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = engine
            engine.setRecognitionListener(object : RecognitionListener {
                private fun current() = open && generation == token && recognizer === engine
                override fun onReadyForSpeech(params: Bundle?) { if (current() && !ending) { status = "Ouvindo…"; changed() } }
                override fun onBeginningOfSpeech() { if (current() && !ending && !stopping && status != "Ouvindo…") { status = "Ouvindo…"; changed() } }
                override fun onRmsChanged(rmsdB: Float) { if (current() && !stopping && rmsdB.isFinite()) {
                    val value = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    if (kotlin.math.abs(value - level) >= 0.03f || (value == 0f && level != 0f)) { level = value; changed() }
                } }
                override fun onBufferReceived(buffer: ByteArray?) { }
                override fun onEndOfSpeech() { if (current()) { stopping = true; status = "Convertendo…"; level = 0f; changed() } }
                override fun onError(error: Int) {
                    if (!current()) return
                    diagnostic(VoiceDiagnosticEvent.RECOGNIZER_ERROR)
                    if (ending) { finishStopped(); return }
                    if (local && !forceDefault && error in setOf(SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE)) {
                        diagnostic(VoiceDiagnosticEvent.FALLBACK); forceDefault = true; next(); return
                    }
                    val network = error == SpeechRecognizer.ERROR_NETWORK || error == SpeechRecognizer.ERROR_NETWORK_TIMEOUT
                    if (network || error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY || error == SpeechRecognizer.ERROR_SERVER_DISCONNECTED) {
                        val delay = VoiceRetryPolicy.transientDelay(transientRetries, network)
                        if (delay != null) {
                            transientRetries++
                            diagnostic(VoiceDiagnosticEvent.RETRY)
                            next(delay, if (network) "Restabelecendo conexão…" else "Reconectando voz…")
                            return
                        }
                    }
                    if (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                        if (recoverPartial()) return
                        if (idleRetries++ < 2) { next(); return }
                    }
                    fail(when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Sem fala. Toque para tentar novamente."
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Reconhecedor ocupado. Toque para tentar novamente."
                        SpeechRecognizer.ERROR_SERVER_DISCONNECTED -> "Serviço de voz desconectado. Tente novamente."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microfone não autorizado."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Falha de conexão do serviço de voz."
                        SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "Português indisponível."
                        else -> "Erro de voz $error. Tente novamente."
                    })
                }
                override fun onResults(results: Bundle?) {
                    if (!current()) return
                    val result = best(results)
                    if (result.isBlank()) {
                        if (ending) finishStopped()
                        else if (recoverPartial()) return
                        else if (idleRetries++ < 2) next() else fail("Nenhum texto reconhecido.")
                        return
                    }
                    complete(result, confirmed = true)
                }
                override fun onPartialResults(partialResults: Bundle?) { if (current()) {
                    val candidate = best(partialResults)
                    if (candidate.isNotBlank() && candidate != text) { text = candidate; changed() }
                } }
                override fun onEvent(eventType: Int, params: Bundle?) { }
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                // Hints only: each recognition service decides whether to honor them.
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, VoiceRetryPolicy.SILENCE_MS)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, VoiceRetryPolicy.SILENCE_MS)
                // Personal words bias recognition only on the device: they are never sent to an online service.
                if (Build.VERSION.SDK_INT >= 33 && local && Prefs(context).bool("personal_dictionary")) {
                    val words = PersonalDictionaryStore.get(context).entries()
                        .filter { entry -> entry.text.none { it in "@/." } }
                        .sortedByDescending { it.uses }.take(50).map { it.text }
                    if (words.isNotEmpty()) putStringArrayListExtra(RecognizerIntent.EXTRA_BIASING_STRINGS, ArrayList(words))
                }
                if (Build.VERSION.SDK_INT >= 33 && Prefs(context).bool("voice_punctuation"))
                    putExtra(RecognizerIntent.EXTRA_ENABLE_FORMATTING, RecognizerIntent.FORMATTING_OPTIMIZE_QUALITY)
            }
            handler.postDelayed(timeout, 60_000L)
            engine.startListening(intent); changed()
        } catch (_: RuntimeException) { fail("Não foi possível iniciar o reconhecimento.") }
    }
    private fun best(bundle: Bundle?) = bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim().orEmpty()
    fun stop() {
        if (!open) return
        if (failed) { cancel(); changed(); return }
        if (ending) return
        if (processing?.isActive == true) { ending = true; status = "Finalizando texto…"; changed(); return }
        if (recognizer == null) { cancel(); changed(); return }
        ending = true
        handler.removeCallbacks(timeout)
        handler.postDelayed(stopTimeout, VoiceRetryPolicy.STOP_TIMEOUT_MS)
        val alreadyStopping = stopping
        stopping = true; status = "Concluindo…"; changed()
        // onEndOfSpeech already requests a final result; do not stop twice.
        if (alreadyStopping || !open) return
        try { recognizer?.stopListening() } catch (_: RuntimeException) { if (!recoverPartial()) fail("Não foi possível concluir o ditado.") }
    }
}
