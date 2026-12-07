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

/** Main-thread, one-shot recognition. No audio or transcript is stored by Uai. */
internal class VoiceInputController(private val context: Context, private val changed: () -> Unit, private val completed: (String) -> Unit) {
    private var recognizer: SpeechRecognizer? = null
    private var generation = 0L
    private val handler = Handler(Looper.getMainLooper())
    private val timeout = Runnable { if (open && !ready) fail("Tempo de reconhecimento esgotado.") }
    var open = false; private set
    var ready = false; private set
    var text = ""; private set
    var status = ""; private set
    var failed = false; private set
    var local = false; private set
    var stopping = false; private set
    private fun release() {
        generation++
        handler.removeCallbacks(timeout)
        val old = recognizer; recognizer = null
        try { old?.cancel() } catch (_: RuntimeException) { }
        try { old?.destroy() } catch (_: RuntimeException) { }
    }
    fun cancel() { release(); open = false; ready = false; text = ""; status = ""; stopping = false; failed = false }
    private fun fail(message: String) { release(); text = ""; ready = false; stopping = true; failed = true; status = message; changed() }
    fun start() {
        cancel(); open = true; status = "Preparando microfone…"
        val token = generation
        try {
            local = Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
            if (!local && !SpeechRecognizer.isRecognitionAvailable(context)) { fail("Serviço de voz indisponível neste aparelho."); return }
            val engine = if (Build.VERSION.SDK_INT >= 31 && local) SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                else SpeechRecognizer.createSpeechRecognizer(context)
            recognizer = engine
            engine.setRecognitionListener(object : RecognitionListener {
                private fun current() = open && generation == token && recognizer === engine
                override fun onReadyForSpeech(params: Bundle?) { if (current()) { status = "Ouvindo…"; changed() } }
                override fun onBeginningOfSpeech() { }
                override fun onRmsChanged(rmsdB: Float) { }
                override fun onBufferReceived(buffer: ByteArray?) { }
                override fun onEndOfSpeech() { if (current()) { stopping = true; status = "Convertendo…"; changed() } }
                override fun onError(error: Int) { if (current()) fail(when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Nenhuma fala reconhecida. Feche e tente novamente."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microfone não autorizado."
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Falha de conexão do serviço de voz."
                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "Português indisponível no serviço de voz. Verifique os idiomas instalados."
                    else -> "Reconhecimento indisponível (erro $error). Tente novamente."
                }) }
                override fun onResults(results: Bundle?) {
                    if (!current()) return
                    val result = best(results)
                    if (result.isBlank()) { fail("Nenhum texto reconhecido."); return }
                    release(); text = result; ready = true; stopping = true; completed(result)
                }
                override fun onPartialResults(partialResults: Bundle?) { if (current()) { text = best(partialResults); changed() } }
                override fun onEvent(eventType: Int, params: Bundle?) { }
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            handler.postDelayed(timeout, 60_000L)
            engine.startListening(intent); changed()
        } catch (_: RuntimeException) { fail("Não foi possível iniciar o reconhecimento de voz.") }
    }
    private fun best(bundle: Bundle?) = bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.trim().orEmpty()
    fun stop() {
        if (!open || stopping || recognizer == null) return
        stopping = true; status = "Convertendo…"; changed()
        try { recognizer?.stopListening() } catch (_: RuntimeException) { fail("Não foi possível concluir o ditado.") }
    }
    fun canStop() = open && !stopping && recognizer != null
}
