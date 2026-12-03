package alsistemas.uaiteclado

import android.content.Context
import kotlinx.coroutines.*

/** One ephemeral editor session. The panel never owns credentials or accesses InputConnection. */
internal class WritingSession(context: Context, private val editor: WritingEditor,
    private val allowed: () -> Boolean, private val changed: () -> Unit, private val edited: () -> Unit) {
    private val appContext = context.applicationContext
    private val store = GeminiStore(context)
    private val preferences = context.getSharedPreferences("writing_preferences", Context.MODE_PRIVATE)
    private val usage = GeminiUsageStore(appContext)
    private val client = GeminiClient(usage)
    private val reuse = WritingReuseCache(android.os.SystemClock::elapsedRealtime)
    fun clearReuse() = reuse.clear()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null
    private var generation = 0L
    var open = false; private set
    var quickActive = false; private set
    val panelVisible get() = open && !quickActive
    private val keyboardPrefs = Prefs(appContext)
    private val quickEnabled get() = keyboardPrefs.bool(QuickWritingRules.PREF, QuickWritingRules.DEFAULT_ENABLED)
    private fun toast(text: String) = android.widget.Toast.makeText(appContext, text, android.widget.Toast.LENGTH_SHORT).show()
    fun cancelQuick(): Boolean {
        if (!quickActive) return false
        close(); return true
    }
    var snapshot: WritingSnapshot? = null; private set
    var span: WritingSpan? = null; private set
    var sourceScope = WritingScope.SENTENCE; private set
    var command = WritingCommand.GRAMMAR; private set
    var language = "Inglês"; private set
    var custom = ""; private set
    var choosingLanguage = false; private set
    fun toggleLanguages() {
        if (authorized() && translating && !busy && !applied) { choosingLanguage = !choosingLanguage; changed() }
    }
    var expanded = false; private set
    private var entry = WritingEntry.FULL
    var choosingTool = false; private set
    fun toggleTools() {
        if (!open || busy || applied || !authorized() || translating) return
        choosingTool = !choosingTool; expanded = false; changed()
    }
    var showOriginal = false; private set
    private var defaultCommand = WritingCommand.GRAMMAR
    var consent = false; private set
    var busy = false; private set
    var result: String? = null; private set
    var alternatives: List<WritingAlternative> = emptyList(); private set
    var selectedStyle: WritingStyle? = null; private set
    val canReplaceResult get() = WritingAlternatives.canReplace(snapshot, span, result)
    private fun clearResult() { result = null; alternatives = emptyList(); selectedStyle = null }
    fun selectAlternative(style: WritingStyle) {
        if (busy || applied || !authorized()) return
        val option = WritingAlternatives.select(alternatives, style) ?: return
        selectedStyle = style; result = option.text
        message = resultMessage(option.text)
        changed()
    }
    private fun resultMessage(output: String) = when {
        output == original -> "Nenhuma alteração sugerida."
        !canReplaceResult -> "Resultado incompatível com o trecho. Copie se necessário; nada foi substituído."
        else -> "Revise o resultado antes de substituir."
    }
    var message = ""; private set
    var configured = false; private set
    private var undo: WritingSnapshot? = null
    private var editing = false
    val applied get() = undo != null
    val canChooseScope get() = snapshot?.selection?.let { it.start == it.end } == true
    val original get() = snapshot?.let { s -> span?.let { s.text.substring(it.start,it.end) } }.orEmpty()
    val instruction get() = WritingRules.command(command, if (command == WritingCommand.CUSTOM) custom else language)
    val translating get() = command == WritingCommand.TRANSLATE
    private fun beginAuthorized() {
        refreshSource()
        if (quickActive && span == null) { quickActive = false; changed(); return }
        if (entry.autoSubmit()) submit()
        else if (span != null) {
            message = "Escolha como melhorar o trecho."
            changed()
        }
    }
    fun start(customInstruction: String, launchEntry: WritingEntry, quick: Boolean = false) {
        close(); open = true; custom = customInstruction.take(500)
        configured = allowed() && store.enabled()
        defaultCommand = WritingRules.savedCommand(preferences.getString("default_command", null))
        entry = launchEntry; command = entry.command(defaultCommand); choosingTool = entry == WritingEntry.IMPROVE_MENU
        language = WritingRules.savedLanguage(preferences.getString("language", null))
        consent = configured && store.writingConsent()
        quickActive = QuickWritingRules.start(quick && entry == WritingEntry.CORRECT && quickEnabled, configured, consent, translating)
        if (consent) beginAuthorized()
        else { message = if (configured) "Antes de começar" else "Ative e configure Gemini nos Ajustes."; changed() }
    }
    fun authorize() {
        if (!open || !configured || !allowed() || !store.enabled()) return
        if (!store.acceptWritingConsent()) { message = "Não foi possível salvar a autorização. Tente novamente."; changed(); return }
        consent = true; beginAuthorized()
    }
    fun refreshSource() {
        if (!open || !consent || busy || !allowed() || !store.enabled()) return
        snapshot = editor.capture(); undo = null; clearResult()
        sourceScope = WritingRules.defaultScope(snapshot, if (translating) WritingRules.savedTranslationScope(keyboardPrefs.store.getString(WritingRules.TRANSLATION_SCOPE_PREF, null)) else WritingScope.SENTENCE)
        chooseScope(sourceScope)
    }
    fun chooseScope(value: WritingScope) {
        if (busy || applied || !consent) return
        sourceScope = value; span = snapshot?.let { WritingRules.span(it,value) }; clearResult()
        message = if (span == null) "Trecho indisponível. Selecione até 4.000 caracteres em um editor compatível." else if (translating) "Pronto para traduzir." else "Toque em uma ação para revisar o trecho."
        if (!quickActive) changed()
    }
    fun chooseDefault(value: WritingCommand) {
        if (!open || busy || applied || !consent || value in listOf(WritingCommand.CUSTOM, WritingCommand.TRANSLATE)) return
        defaultCommand = value; preferences.edit().putString("default_command",value.name).apply(); changed()
    }
    val preferredCommand get() = defaultCommand
    fun runCommand(value: WritingCommand, forceFresh: Boolean = false) {
        if (!open || busy || applied || !consent) return
        val enteringTranslator = command != value && value == WritingCommand.TRANSLATE
        if (command != value) clearResult()
        command = value; expanded = false; choosingLanguage = false; choosingTool = false
        if (snapshot == null || enteringTranslator) refreshSource()
        if (span == null) { changed(); return }
        if (instruction == null) { message = "Defina a instrução personalizada nos Ajustes."; changed(); return }
        submit(forceFresh)
    }
    fun retry() = runCommand(command, forceFresh = true)
    fun chooseLanguage(value: String) {
        if (!open || busy || applied || !consent || value !in WritingRules.languages) return
        choosingLanguage = false
        if (language == value) { changed(); return }
        language = value; preferences.edit().putString("language",value).apply()
        if (translating) {
            clearResult()
            // Reuse the original snapshot when valid. If it was invalidated, capture the current editor.
            runCommand(WritingCommand.TRANSLATE)
        } else changed()
    }
    fun toggleMore() { if (open && !busy && consent) { expanded = !expanded; choosingTool = false; changed() } }
    fun toggleOriginal() { showOriginal = !showOriginal; changed() }
    fun dismissUndo(): Boolean {
        if (!applied) return false
        close(); return true
    }
    fun selectionChanged(start: Int, end: Int) {
        val current = snapshot ?: return
        if ((!open && !applied) || editing || !consent) return
        val expected = undo ?: current
        if (start < 0 || end < 0 || expected.selection != WritingSpan(minOf(start,end),maxOf(start,end))) {
            // Android may deliver a delayed callback from our own edit.
            if (editor.capture() != expected) {
                if (applied && !open) { close(); changed() }
                else invalidate(keepCompletedResult = true)
            }
        }
    }
    fun canCopyResult(output: String): Boolean = result == output && authorized()
    private fun authorized() = open && consent && allowed() && store.enabled() && store.writingConsent()
    private fun invalidate(keepCompletedResult: Boolean = false) {
        if (quickActive) {
            close(); toast("O texto mudou. Correção rápida cancelada."); changed(); return
        }
        val previous = WritingRules.copyOnlyResult(result, keepCompletedResult, authorized())
        cancelInternal(); snapshot = null; span = null; clearResult(); result = previous; undo = null
        message = if (previous != null) "O trecho mudou. Copie o resultado anterior ou revise o trecho atual."
            else "O texto ou a seleção mudou. Toque em uma ação para revisar o novo trecho."
        changed()
    }
    fun submit(forceFresh: Boolean = false) {
        val captured = snapshot ?: return; val selected = span ?: return; val operation = instruction ?: return
        if (!open || !consent || !configured || busy || applied || !allowed() || !store.enabled() || !store.writingConsent()) return
        if (editor.capture() != captured) { invalidate(); return }
        val text = captured.text.substring(selected.start,selected.end)
        val requestedCommand = command
        val requestedQuick = quickActive
        val requestInstruction = if (requestedQuick) QuickWritingRules.instruction(operation, keyboardPrefs.bool(QuickWritingRules.FLUENCY_PREF, false)) else operation
        val reuseRequested = keyboardPrefs.bool(GeminiEconomy.REUSE_PREF, true)
        if (!reuseRequested) reuse.clear()
        val reuseTicket = reuse.ticket()
        val token = ++generation; busy = true; clearResult(); message = if (translating) "Traduzindo com Gemini…" else "Revisando com Gemini…"; changed()
        job = scope.launch {
            try {
                val config = withContext(Dispatchers.IO) { if (store.enabled()) store.read() else null }
                    ?: throw GeminiFailure(null,"Configure e ative Gemini nos Ajustes.")
                if (token != generation || !allowed() || !store.enabled() || !store.writingConsent() || editor.capture() != captured) { if (token == generation) invalidate(); return@launch }
                val multiple = requestedCommand == WritingCommand.IMPROVE
                val reuseEnabled = reuseRequested && reuseTicket == reuse.ticket() && keyboardPrefs.bool(GeminiEconomy.REUSE_PREF, true)
                val cacheKey = if (reuseEnabled) GeminiEconomy.key(config.key, config.model, config.testedAt,
                    if (multiple) WritingAlternatives.INSTRUCTION else requestInstruction, text, multiple) else null
                if (forceFresh && cacheKey != null) reuse.remove(cacheKey)
                val cached = if (!forceFresh && cacheKey != null) reuse.getIfCurrent(reuseTicket, cacheKey) else null
                if (cached != null) runCatching { usage.reuse() }
                val response = cached ?: withTimeout(60_000) {
                    if (multiple) {
                        val choices = client.alternatives(config, text)
                        CachedWriting(choices.first().text, choices)
                    } else CachedWriting(client.revise(config, requestInstruction, text), emptyList())
                }
                val output = response.output; val options = response.alternatives
                if (token != generation) return@launch
                if (!authorized() || editor.capture() != captured) {
                    // A completed response is copy-only if the same authorized session still exists.
                    result = output; invalidate(keepCompletedResult = true); return@launch
                }
                if (options.isEmpty() && WritingRules.expected(captured, selected, output) == null) {
                    quickActive = false
                    result = output; invalidate(keepCompletedResult = true)
                    message = "Resultado incompatível com o trecho. Copie se necessário; nada foi substituído."
                    changed(); return@launch
                }
                if (cached == null && cacheKey != null && keyboardPrefs.bool(GeminiEconomy.REUSE_PREF, true) && WritingRules.expected(captured, selected, output) != null &&
                    options.all { WritingRules.expected(captured, selected, it.text) != null }) reuse.putIfCurrent(reuseTicket, cacheKey, response)
                alternatives = options; selectedStyle = options.firstOrNull()?.style
                result = output; message = resultMessage(output) + if (cached != null) " Reutilizado sem nova chamada." else ""
            } catch (_: TimeoutCancellationException) { if (token == generation) message = "Tempo limite atingido. Tente novamente." }
            catch (e: CancellationException) { throw e }
            catch (e: GeminiFailure) { if (token == generation) message = e.message.orEmpty() }
            catch (_: Exception) { if (token == generation) message = "Não foi possível concluir a revisão. Confira a configuração." }
            finally {
                if (token == generation) {
                    busy = false; job = null
                    if (requestedQuick && quickActive) finishQuick() else changed()
                }
            }
        }
    }
    private fun finishQuick() {
        // A changed editor or revoked permission never receives an automatic replacement.
        if (!authorized() || editor.capture() != snapshot) { invalidate(); return }
        quickActive = false
        when (QuickWritingRules.completion(quickEnabled, authorized(), command, snapshot, span, result)) {
            QuickWritingRules.Completion.APPLY -> apply()
            QuickWritingRules.Completion.UNCHANGED -> { close(); toast("Nenhuma correção necessária."); changed() }
            QuickWritingRules.Completion.REVIEW -> changed() // Show the normal panel with error/result, never retry automatically.
        }
    }
    fun cancel() { cancelInternal(); message = "Revisão cancelada. Nenhum texto foi substituído. A solicitação já recebida pelo Google pode consumir cota."; changed() }
    private fun cancelInternal() { generation++; job?.cancel(); job = null; busy = false }
    fun apply() {
        val current = snapshot ?: return; val target = span ?: return; val output = result ?: return
        if (busy || applied || !authorized() || !canReplaceResult) return
        if (editor.capture() != current) {
            invalidate(keepCompletedResult = true)
            message = "O texto mudou. Copie o resultado anterior ou revise o trecho atual."; changed(); return
        }
        editing = true
        val after = try { editor.replace(current,target,output) } finally { editing = false }
        edited()
        when (after) {
            is WritingEditResult.Confirmed -> { undo = after.snapshot; open = false; message = "Texto substituído." }
            WritingEditResult.Refused -> {
                // No commit was attempted. Reuse the result only if the original snapshot is still proven.
                if (authorized() && editor.capture() == current) {
                    message = "O aplicativo não aceitou a seleção. Tente Substituir novamente ou copie o resultado."
                } else {
                    invalidate(keepCompletedResult = true)
                    message = "Não foi possível confirmar o trecho. Você pode copiar o resultado ou revisar o texto atual."
                }
            }
            WritingEditResult.Unconfirmed -> {
                invalidate(keepCompletedResult = true)
                message = "Confira se o texto foi alterado. A substituição não foi confirmada; não será repetida automaticamente."
            }
        }
        changed()
    }
    fun undo() {
        val expected = undo ?: return; val target = span ?: return; val output = result ?: return
        if (!allowed() || editor.capture() != expected) { close(); changed(); return }
        editing = true
        val restored = try { editor.replace(expected, WritingSpan(target.start,target.start + output.length), original, snapshot?.selection) } finally { editing = false }
        edited(); close()
        android.widget.Toast.makeText(appContext, if (restored is WritingEditResult.Confirmed) "Texto original restaurado." else "O editor não confirmou a restauração. Confira o texto.", android.widget.Toast.LENGTH_SHORT).show()
        changed()
    }
    fun close() {
        cancelInternal(); open = false; quickActive = false; snapshot = null; span = null; clearResult(); undo = null; consent = false
        command = WritingCommand.GRAMMAR; entry = WritingEntry.FULL; choosingTool = false; language = "Inglês"; expanded = false; choosingLanguage = false; showOriginal = false; custom = ""; message = ""; configured = false
    }
    fun destroy() { close(); clearReuse(); scope.cancel() }
}
