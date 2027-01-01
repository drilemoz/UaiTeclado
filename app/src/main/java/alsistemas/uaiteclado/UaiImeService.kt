package alsistemas.uaiteclado

import android.app.ActivityManager
import android.content.Intent
import android.content.SharedPreferences
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import androidx.core.graphics.Insets as AndroidXInsets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnAttach
import androidx.core.view.doOnPreDraw
import androidx.core.view.OneShotPreDrawListener
import kotlinx.coroutines.*

class UaiImeService : InputMethodService() {
    private val prefs by lazy { Prefs(this) }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val callbackGate = ImeCallbackGate { mainHandler.post(it) }
    private var root: LinearLayout? = null
    private val renderGate = ImeViewRenderGate()
    private val renderTask = Runnable { render() }
    private var boardReadyForVisibleWindow = false
    private fun suspendBoard() {
        mainHandler.removeCallbacks(renderTask)
        renderGate.cancelPending()
        // Revoke callbacks, not the visibility of the Android-managed input view.
        // The platform must be able to measure and show it on the next opening.
        boardReadyForVisibleWindow = false
        suggestions.detach()
        pages.cancelInteractions()
    }
    private fun retireBoard(view: LinearLayout) {
        view.visibility = View.INVISIBLE
        ViewCompat.setOnApplyWindowInsetsListener(view, null)
        view.removeAllViews()
        ImeWindowDiagnostics.record(ImeWindowEvent.ROOT_RETIRED)
    }
    // InputMethodService has its own nested Insets class; use the AndroidX alias explicitly.
    private var safeInsets: AndroidXInsets = AndroidXInsets.of(0, 0, 0, 0)
    private val imeLifecycle = ImeLifecycle()
    private val activeInput get() = imeLifecycle.activeInput
    private val windowVisible get() = imeLifecycle.windowVisible
    private val destroyed get() = imeLifecycle.destroyed
    private val privateField get() = imeLifecycle.privateField
    private val clipboardEditorReady get() = imeLifecycle.clipboardEditorReady
    private val clipboardPrivateEditor get() = imeLifecycle.clipboardPrivateEditor
    private val suggestionExecutor = java.util.concurrent.Executors.newSingleThreadExecutor { task ->
        Thread(task, "uai-suggestions").apply { priority = Thread.NORM_PRIORITY - 1 }
    }
    private val suggestions = ImeSuggestionController(
        executor = suggestionExecutor, post = { task ->
            if (!callbackGate.post(task)) throw java.util.concurrent.RejectedExecutionException("IME closed")
        },
        schedule = { task, delay -> mainHandler.postDelayed(task, delay) },
        unschedule = { mainHandler.removeCallbacks(it) },
        canSchedule = { activeInput && windowVisible && !destroyed },
        canRead = { activeInput && windowVisible && !destroyed && isInputViewShown },
        canSuggest = ::canSuggest, lexiconReady = { BundledLexicons.ready },
        readContext = { readEditorSnapshot()?.context }, buildRequest = ::suggestionRequest,
        cacheEpoch = KeyboardLogic::suggestionCacheEpoch, clearCache = KeyboardLogic::clearSuggestionCache,
        onContext = ::updateEmojiQuick,
        compute = { request -> KeyboardDiagnostics.counters.measureSuggestion { SuggestionPipeline.compute(request) } },
        touchRevision = { adaptiveTouch.revision }, diagnostics = KeyboardDiagnostics.counters
    )
    private val capitalizationRefresh = CapitalizationReconcile(
        now = SystemClock::uptimeMillis,
        schedule = { task, delay -> mainHandler.postDelayed(task, delay) },
        unschedule = { mainHandler.removeCallbacks(it) },
        reconcile = {
            if (activeInput && windowVisible && !destroyed && !clipboardOpen && !writing.panelVisible) updateCapitalization()
        })
    private fun cancelCapitalizationRefresh() { capitalizationRefresh.cancel() }
    private fun deferCapitalizationRefresh() {
        if (activeInput && windowVisible && !destroyed && page == KeyboardLayoutRules.LETTERS && !caps && !clipboardOpen && !writing.panelVisible && capitalizationFlags() != 0)
            capitalizationRefresh.defer()
        else cancelCapitalizationRefresh()
    }
    private var shift = false
    private var caps = false
    private var lastShift = 0L
    private var page = KeyboardLayoutRules.LETTERS
    private val typing = TypingController()
    private val adaptiveTouch by lazy { AdaptiveTouch().apply {
        if (prefs.bool(AdaptiveTouch.PERSIST)) restore(prefs.store.getString(AdaptiveTouch.PROFILE, "").orEmpty())
    } }
    private fun resetTouchSession() {
        if (prefs.bool(AdaptiveTouch.PERSIST)) adaptiveTouch.clearWord() else adaptiveTouch.reset()
    }
    private fun reloadTouchProfile() {
        adaptiveTouch.restore(if (prefs.bool(AdaptiveTouch.PERSIST)) prefs.store.getString(AdaptiveTouch.PROFILE, "").orEmpty() else "")
    }
    private val editHistory = EditHistory()
    private val pasteUndo = PasteUndo()
    private fun clipboardText(): String? = runCatching {
        getSystemService(android.content.ClipboardManager::class.java).primaryClip
            ?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()
    }.getOrNull()
    private fun selectedText(): String? = runCatching { currentInputConnection?.getSelectedText(0)?.toString() }.getOrNull()
    private fun undoPaste(connection: android.view.inputmethod.InputConnection): Boolean {
        if (!runCatching { connection.getSelectedText(0) }.getOrNull().isNullOrEmpty()) return false
        val before = runCatching { connection.getTextBeforeCursor(PasteUndo.MAX_TEXT, 0)?.toString() }.getOrNull()
        val plan = pasteUndo.plan(before, clipboardText()) ?: return false
        connection.beginBatchEdit()
        val done = try {
            connection.deleteSurroundingText(plan.deleteLength, 0) &&
                (plan.restore.isEmpty() || connection.commitText(plan.restore, 1))
        } finally { connection.endBatchEdit() }
        if (done) { pasteUndo.clear(); clearEditHistory(); typing.reset() }
        return done
    }
    private var historyConnection: android.view.inputmethod.InputConnection? = null
    private fun clearEditHistory() { editHistory.clear(); historyConnection = null }
    private fun localHistoryAllowed() = prefs.bool(EditHistory.PREF, false) && historyAllowed() && isInputViewShown &&
        currentInputEditorInfo?.packageName != packageName && allowsLanguageTools(currentInputEditorInfo) &&
        !voice.open && !writing.panelVisible
    private fun historyEditor(connection: android.view.inputmethod.InputConnection) = WritingEditor(
        { currentInputConnection }, { localHistoryAllowed() && currentInputConnection === connection }, EditHistory.MAX_TEXT)
    private fun <T> recordEdit(preserveTouch: Boolean = false, action: () -> T): T {
        if (!preserveTouch) adaptiveTouch.clearWord()
        if (!localHistoryAllowed()) { clearEditHistory(); return action() }
        val connection = currentInputConnection ?: return action()
        if (historyConnection !== connection) { clearEditHistory(); historyConnection = connection }
        val editor = historyEditor(connection)
        val before = KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.HISTORY_CAPTURE) { editor.capture() }
        if (before == null || '\uFFFC' in before.text) { clearEditHistory(); return action() }
        var completed = false
        try {
            val result = action()
            completed = true
            return result
        } finally {
            if (completed && localHistoryAllowed() && historyConnection === connection && currentInputConnection === connection)
                editHistory.record(before, KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.HISTORY_CAPTURE) { editor.capture() })
            else clearEditHistory()
        }
    }
    private fun canUseWriting() = activeInput && windowVisible && !destroyed && !privateField &&
        currentInputEditorInfo?.packageName != packageName && KeyboardEditorLayout.writingTools(currentInputEditorInfo) && prefs.bool("toolbar_ai")
    private val writing by lazy { WritingSession(this, WritingEditor({ currentInputConnection }, ::canUseWriting),
        ::canUseWriting, ::render, { typing.reset(); updateCapitalization() }) }
    private fun openGeminiSettings() {
        writing.close(); render()
        launchSettings("open_gemini")
    }
    private fun closeWriting() { writing.close(); render() }
    private fun toggleWriting() = openWriting(WritingEntry.CORRECT, prefs.bool(QuickWritingRules.PREF, QuickWritingRules.DEFAULT_ENABLED))
    private fun openFullWriting() = openWriting(WritingEntry.FULL)
    private fun openWriting(entry: WritingEntry, quick: Boolean = false) {
        if (!canUseWriting()) return
        if (writing.quickActive) { closeWriting(); return }
        if (writing.open) { closeWriting(); return }
        clearEditHistory()
        clipboardOpen = false; typing.clearCorrectionState(); typing.resetLearning()
        writing.start(prefs.store.getString(WritingRules.CUSTOM_PREF, "").orEmpty(), entry, quick)
    }
    private val voicePanelDelegate = lazy { VoiceInputPanel(this, views) }
    private val voicePanel by voicePanelDelegate
    private fun detachVoicePanel() {
        if (voicePanelDelegate.isInitialized()) voicePanel.detach()
        voicePanelAttached = false
    }
    private val voice by lazy { VoiceInputController(this, ::voiceChanged, ::commitVoice) }
    private val voiceGeminiStore by lazy { GeminiStore(this) }
    private val voiceGeminiClient by lazy { GeminiClient(GeminiUsageStore(this)) }
    private var voiceMode = VoiceRevisionMode.NATURAL
    private fun voiceAiAllowed() = voiceAllowed() && canUseWriting() && isInputViewShown &&
        voiceGeminiStore.enabled() && voiceGeminiStore.writingConsent() &&
        VoiceRevisionMode.from(prefs.store.getString(VoiceRevisionMode.PREF, null)) == voiceMode
    private suspend fun reviseVoice(result: String): String {
        if (!VoiceRevisionRules.eligible(voiceMode, result, prefs.bool("voice_commands", false)) || !voiceAiAllowed()) return result
        val revised = try {
            withTimeoutOrNull(12_000L) {
                val config = withContext(Dispatchers.IO) { voiceGeminiStore.read() } ?: return@withTimeoutOrNull null
                if (!voiceAiAllowed()) return@withTimeoutOrNull null
                voiceGeminiClient.revise(config, voiceMode.instruction, result)
            }
        } catch (e: CancellationException) { throw e } catch (_: Exception) { null }
        val output = VoiceRevisionRules.output(result, revised)
        if (revised == null) android.widget.Toast.makeText(this, "IA indisponível; mantendo ditado original.", android.widget.Toast.LENGTH_SHORT).show()
        return output
    }
    private var voicePanelAttached = false
    private var voiceComposing = false
    private var voiceAnchor = -1
    private var voicePartial = ""
    private var voiceHasSegment = false
    private var voiceLive = true
    private var voiceConnection: android.view.inputmethod.InputConnection? = null
    private fun finishVoiceComposition() {
        if (voiceComposing) runCatching { voiceConnection?.finishComposingText() }
        voiceComposing = false; voicePartial = ""; voiceAnchor = -1
    }
    private var lastVoiceInsert = ""
    private fun endVoice() {
        lastVoiceInsert = ""
        voice.cancel(); finishVoiceComposition(); voiceConnection = null; voiceHasSegment = false
    }
    private fun voiceChanged() {
        if (!voice.open) { endVoice(); render(); return }
        if (!voiceAllowed() || !windowVisible || !isInputViewShown || voiceConnection !== currentInputConnection) { endVoice(); render(); return }
        if (voice.failed || voice.text.isBlank()) {
            // Preserve already visible text if the engine aborts or restarts.
            if (voiceComposing) { finishVoiceComposition(); voiceHasSegment = true }
        } else if (!voice.failed) updateVoicePartial(voice.text)
        if (voicePanelAttached) voicePanel.update(voice, prefs.bool("voice_punctuation"), voiceMode.label) else render()
    }
    private fun voiceChunk(result: String, commands: Boolean = prefs.bool("voice_commands", false)): String {
        val text = VoiceTextRules.convert(result, prefs.bool("voice_punctuation"), commands)
        if (text.isEmpty()) return ""
        val before = if (voiceComposing) null else runCatching { voiceConnection?.getTextBeforeCursor(1, 0)?.toString() }.getOrNull()
        return VoiceTextRules.chunk(text, voiceHasSegment, before, if (voiceComposing) voicePartial else null)
    }
    private fun updateVoicePartial(result: String) {
        if (!voiceLive || voiceMode != VoiceRevisionMode.NATURAL || prefs.bool("voice_commands", false)) return
        val text = voiceChunk(result)
        if (text.isBlank() || text == voicePartial) return
        val connection = voiceConnection ?: return
        if (!voiceComposing) {
            if (typing.cursorStart < 0 || typing.cursorEnd < 0) { voiceLive = false; return }
            voiceAnchor = minOf(typing.cursorStart, typing.cursorEnd)
        }
        val accepted = runCatching { connection.setComposingText(text, 1) }.getOrDefault(false)
        if (!accepted) {
            // An editor may have consumed a rejected operation. Never retry it as a commit.
            voice.cancel(); runCatching { connection.finishComposingText() }; finishVoiceComposition(); voiceConnection = null
            android.widget.Toast.makeText(this, "Campo incompatível com ditado em tempo real.", android.widget.Toast.LENGTH_SHORT).show()
            render(); return
        }
        voiceComposing = true; voicePartial = text
        typing.reset(voiceAnchor + text.length, voiceAnchor + text.length)
    }
    private fun voiceAllowed() = activeInput && !destroyed && !privateField &&
        KeyboardEditorLayout.writingTools(currentInputEditorInfo) &&
        prefs.bool("toolbar_voice") && currentInputConnection != null
    private fun startVoice() {
        if (!voiceAllowed() || !windowVisible || !isInputViewShown) return
        if (checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            try { startActivity(Intent(this, VoicePermissionActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            catch (_: RuntimeException) { android.widget.Toast.makeText(this, "Autorize o microfone nos ajustes do Android.", android.widget.Toast.LENGTH_LONG).show() }
            return
        }
        endVoice()
        clearEditHistory()
        writing.close(); clipboardOpen = false; typing.clearCorrectionState(); typing.resetLearning()
        page = KeyboardLayoutRules.LETTERS
        voiceConnection = currentInputConnection; voiceLive = true; voiceHasSegment = false
        voiceMode = VoiceRevisionMode.from(prefs.store.getString(VoiceRevisionMode.PREF, null))
        voice.start()
    }
    private fun cancelVoice() { endVoice(); render() }
    private suspend fun commitVoice(raw: String, confirmed: Boolean): Boolean {
        if (!voiceAllowed() || !windowVisible || !isInputViewShown) { cancelVoice(); return false }
        val connection = voiceConnection ?: return false
        if (connection !== currentInputConnection) return false
        if (confirmed && VoiceTextRules.deleteCommand(raw, prefs.bool("voice_commands", false))) {
            if (voiceComposing || typing.cursorStart < 0 || typing.cursorStart != typing.cursorEnd) return false
            val before = runCatching { connection.getTextBeforeCursor(512, 0)?.toString() }.getOrNull() ?: return false
            val count = VoiceTextRules.deleteLength(before)
            if (count == 0) return true
            // Do not delete a potentially truncated word at the retrieval boundary.
            if (count == before.length && before.length == 512) return false
            val cursor = typing.cursorStart
            val ok = runCatching { connection.deleteSurroundingText(count, 0) }.getOrDefault(false)
            if (ok) { typing.reset(cursor - count, cursor - count); updateCapitalization() }
            return ok
        }
        val command = if (confirmed) VoiceTextRules.action(raw, prefs.bool("voice_commands", false)) else null
        if (command != null) return runVoiceCommand(command, connection)
        val editor = WritingEditor({ currentInputConnection }, ::voiceAllowed)
        val eligible = confirmed && VoiceRevisionRules.eligible(voiceMode, raw, prefs.bool("voice_commands", false)) && voiceAiAllowed()
        val snapshot = if (eligible) editor.capture() else null
        val result = if (snapshot != null) reviseVoice(raw) else raw
        if (!voiceAllowed() || !windowVisible || !isInputViewShown || voiceConnection !== connection || currentInputConnection !== connection || !voice.open) return false
        if (snapshot != null && editor.capture() != snapshot) return false
        val chosen = if (eligible && !voiceAiAllowed()) raw else result
        val text = voiceChunk(chosen, confirmed && chosen == raw && prefs.bool("voice_commands", false))
        if (text.isEmpty()) { finishVoiceComposition(); return true }
        val accepted = if (voiceComposing) {
            val anchor = voiceAnchor
            val ok = runCatching { connection.commitText(text, 1) }.getOrDefault(false)
            finishVoiceComposition()
            if (ok) typing.reset(anchor + text.length, anchor + text.length)
            ok
        } else typing.paste(AndroidEditorPort(connection), text)
        if (accepted) { voiceHasSegment = true; lastVoiceInsert = text; updateCapitalization() }
        return accepted
    }
    private fun runVoiceCommand(command: VoiceTextRules.Action, connection: android.view.inputmethod.InputConnection): Boolean {
        fun notice(message: String) = android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
        if (command == VoiceTextRules.Action.SEND) {
            // Only an explicit Send action; never turn it into search, go or a new line.
            if (KeyboardEditorLayout.enter(currentInputEditorInfo).action != android.view.inputmethod.EditorInfo.IME_ACTION_SEND) {
                notice("Este campo não oferece a ação Enviar.")
                return true
            }
            return connection.performEditorAction(android.view.inputmethod.EditorInfo.IME_ACTION_SEND)
        }
        if (voiceComposing || typing.cursorStart < 0 || typing.cursorStart != typing.cursorEnd) return false
        val before = runCatching { connection.getTextBeforeCursor(1200, 0)?.toString() }.getOrNull() ?: return false
        val count = if (command == VoiceTextRules.Action.UNDO) {
            if (lastVoiceInsert.isEmpty() || !before.endsWith(lastVoiceInsert)) { notice("Nada do ditado para desfazer aqui."); return true }
            lastVoiceInsert.length
        } else VoiceTextRules.sentenceLength(before)
        if (count == 0) return true
        // A sentence reaching the retrieval boundary may be longer than what was read.
        if (command == VoiceTextRules.Action.DELETE_SENTENCE && count == 1200) return false
        val cursor = typing.cursorStart
        val ok = runCatching { connection.deleteSurroundingText(count, 0) }.getOrDefault(false)
        if (ok) { lastVoiceInsert = ""; typing.reset(cursor - count, cursor - count); updateCapitalization() }
        return ok
    }
    private fun editorPort() = currentInputConnection?.let { connection ->
        AndroidEditorPort(connection, if (privateField || isPrivateEditor(currentInputEditorInfo)) null else KeyboardDiagnostics.counters)
    }
    private fun languageMode(info: EditorInfo? = currentInputEditorInfo) =
        KeyboardEditorLayout.languageMode(info)
    private fun allowsLanguageTools(info: EditorInfo?) = languageMode(info) == EditorLanguagePolicy.Mode.LANGUAGE
    private val personalDictionary by lazy { PersonalDictionaryStore.get(this) }
    private fun phoneField() = languageMode() == EditorLanguagePolicy.Mode.PHONE
    private fun addressField() = EditorLanguagePolicy.addressField(languageMode())
    private fun searchField() = EditorLanguagePolicy.searchField(languageMode())
    private fun personalEnabled() = prefs.bool("personal_dictionary")
    private fun personalSuggestionsAllowed() = !privateField && personalEnabled() && EditorLanguagePolicy.allowsPersonalSuggestions(languageMode())
    private fun manualWordAllowed() = BundledLexicons.ready && activeInput && windowVisible && !destroyed && !privateField &&
        !isPrivateEditor(currentInputEditorInfo) && personalEnabled() && currentInputEditorInfo?.packageName != packageName &&
        allowsLanguageTools(currentInputEditorInfo)
    private fun learningAllowed() = BundledLexicons.ready && activeInput && windowVisible && !privateField && personalEnabled() &&
        prefs.bool("personal_learning") && currentInputEditorInfo?.packageName != packageName &&
        (allowsLanguageTools(currentInputEditorInfo) || languageMode() == EditorLanguagePolicy.Mode.SEARCH || (addressField() && prefs.bool("personal_addresses", false)))
    private val frequency by lazy { PersonalFrequencyStore.get(this) }
    private val appLearning by lazy { AppLearningStore.get(this) }
    private fun learningApp() = currentInputEditorInfo?.packageName?.takeUnless { it == packageName || isPrivateEditor(currentInputEditorInfo) }
    private fun observeContext(previous: String, next: String) {
        if (frequencyAllowed() && frequency.contextEnabled()) {
            frequency.observeContext(previous, next)
            appLearning.pair(learningApp(), previous, next)
        }
    }
    private fun observePhrase(sequence: List<String>) {
        if (phraseAllowed()) {
            phrases.observe(sequence)
            appLearning.phrase(learningApp(), sequence)
        }
    }
    private fun frequencyAllowed() = BundledLexicons.ready && activeInput && windowVisible && !privateField && prefs.bool(PersonalFrequencyStore.ENABLED) &&
        currentInputEditorInfo?.packageName != packageName && (allowsLanguageTools(currentInputEditorInfo) || languageMode() == EditorLanguagePolicy.Mode.SEARCH)
    private val phrases by lazy { PhraseMemoryStore.get(this) }
    private fun phraseAllowed() = BundledLexicons.ready && activeInput && windowVisible && !privateField && prefs.bool(PhraseMemoryStore.ENABLED, true) &&
        currentInputEditorInfo?.packageName != packageName && (allowsLanguageTools(currentInputEditorInfo) || languageMode() == EditorLanguagePolicy.Mode.SEARCH)
    private fun observeTypedWord(word: String) {
        if (learningAllowed()) personalDictionary.observe(word)
        if (frequencyAllowed()) { frequency.observe(word); appLearning.word(learningApp(), word) }
    }
    private fun canLearnWord() = learningAllowed() || frequencyAllowed()
    private fun canAutoCorrect() = BundledLexicons.ready && activeInput && !privateField && prefs.bool("autocorrect") && allowsLanguageTools(currentInputEditorInfo)
    private fun canSuggest(): Boolean {
        val mode = languageMode()
        return activeInput && prefs.bool("suggestions") && (!privateField || EditorLanguagePolicy.localOnly(mode)) &&
            EditorLanguagePolicy.allowsSuggestions(mode, personalEnabled())
    }
    private fun correctionOptions() = AutoCorrection.Options(prefs.bool("autocorrect"),
        prefs.bool("autocorrect_accents"), prefs.bool("autocorrect_spelling"),
        prefs.store.getString("autocorrect_level", "balanced") ?: "balanced",
        protectedWord = { personalDictionary.protects(it) },
        learnedWord = { if (frequencyAllowed()) frequency.replacement(it) else null },
        touchWord = ::touchCorrection,
        automaticProse = smartPunctuationAllowed() && prefs.bool("automatic_prose"))
    private fun activeCorrectionOptions() = if (canAutoCorrect()) correctionOptions() else null
    private val clipboardTools by lazy { ImeClipboardController(this, prefs, mainHandler,
        { destroyed }, { clipboardPrivateEditor }, ::canUseClipboard) }
    private var clipboardOpen: Boolean
        get() = clipboardTools.open
        set(value) { clipboardTools.open = value }
    private val toolPrefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        // Automatic persistence is not an external edit: do not reset a word being typed.
        if (LearningPersistence.isAutomaticNotification(key)) return@OnSharedPreferenceChangeListener
        if (key == AppLearning.ENABLED || key == AppLearning.DATA) {
            typing.resetLearning(); suggestions.invalidateVisible(); suggestions.refresh()
        }
        if (ImePreferencePolicy.learningChange(key) in setOf(ImePreferencePolicy.LearningChange.FREQUENCY_DATA, ImePreferencePolicy.LearningChange.FREQUENCY_OPTION) || key == "suggestions") resetTouchSession()
        if (key in setOf(AdaptiveTouch.PERSIST, AdaptiveTouch.PROFILE, AdaptiveTouch.CLEARED)) {
            reloadTouchProfile(); suggestions.invalidateVisible(); suggestions.refresh()
        }
        when (ImePreferencePolicy.learningChange(key)) {
            ImePreferencePolicy.LearningChange.PHRASE -> {
                typing.resetLearning()
                suggestions.invalidateVisible(); suggestions.refresh()
            }
            ImePreferencePolicy.LearningChange.FREQUENCY_DATA -> {
                typing.resetWordLearning(); suggestions.invalidateVisible(); suggestions.refresh()
            }
            ImePreferencePolicy.LearningChange.FREQUENCY_OPTION -> {
                typing.resetLearning(); suggestions.invalidateVisible(); suggestions.refresh()
            }
            ImePreferencePolicy.LearningChange.DICTIONARY_DATA, ImePreferencePolicy.LearningChange.PERSONAL_OPTION -> {
                if (key == PersonalDictionaryStore.KEY) typing.resetWordLearning()
                else { typing.resetLearning(); personalDictionary.clearPending() }
                suggestions.invalidateVisible()
                if (activeInput && isInputViewShown) {
                    if (key == "personal_dictionary") render() else suggestions.refresh()
                }
            }
            ImePreferencePolicy.LearningChange.NONE -> Unit
        }
        if ((key == VoiceRevisionMode.PREF || key == "voice_commands" || key == "voice_prefer_online") && voice.open) cancelVoice()
        if (key == EditHistory.PREF) clearEditHistory()
        if (key == GeminiEconomy.REUSE_PREF) writing.clearReuse()
        if (key?.startsWith("autocorrect") == true) typing.clearCorrectionState()
        if (key == "capitalization") {
            cancelCapitalizationRefresh()
            if (activeInput && windowVisible && !clipboardOpen && !writing.panelVisible) updateCapitalization()
        }
        if (ImePreferencePolicy.affectsGeometry(key) || key == KeyboardPaletteDefaults.PREF) {
            if (activeInput && isInputViewShown) render()
        }
        if (key == "clipboard_history" && !prefs.bool("clipboard_history", false)) clipboardTools.clearHistory()
        if (key in setOf(TypingTouchPolicy.SENSITIVITY, TypingTouchPolicy.ADAPTIVE, TypingTouchPolicy.FAST, TypingTouchPolicy.COMPENSATE)) {
            adaptiveTouch.clearWord(); suggestions.invalidateVisible()
            if (key == TypingTouchPolicy.SENSITIVITY || key == TypingTouchPolicy.FAST) {
                if (activeInput && isInputViewShown) render()
            } else suggestions.refresh()
        }
        if (key == "suggestions" && !prefs.bool("suggestions")) suggestions.invalidateEditor()
        if (ImePreferencePolicy.affectsToolbar(key)) {
            if (!prefs.bool("toolbar_voice")) endVoice()
            if (!prefs.bool("toolbar_clipboard")) clipboardOpen = false
            if (!prefs.bool("toolbar_ai")) { writing.close(); writing.clearReuse() }
            clipboardTools.syncListener()
            if (activeInput && isInputViewShown) { clipboardTools.capture(); render() }
        }
    }
    private fun isPrivateEditor(info: EditorInfo?) =
        KeyboardEditorLayout.isSensitive(info) || KeyboardEditorLayout.noPersonalizedLearning(info)
    private fun canUseClipboard() = activeInput && windowVisible && clipboardEditorReady && isInputViewShown && !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("toolbar_clipboard")
    override fun onWindowShown() {
        CrashDiagnostics.event(DiagnosticEvent.WINDOW_SHOWN_ENTER)
        super.onWindowShown()
        imeLifecycle.windowShown()
        ImeWindowDiagnostics.record(ImeWindowEvent.WINDOW_SHOWN)
        if (activeInput && !boardReadyForVisibleWindow) render()
        clipboardTools.syncListener(); clipboardTools.capture(); updateEmojiQuick(); suggestions.refresh()
        CrashDiagnostics.event(DiagnosticEvent.WINDOW_SHOWN_DONE)
    }
    override fun onWindowHidden() {
        CrashDiagnostics.event(DiagnosticEvent.WINDOW_HIDDEN)
        imeLifecycle.windowHidden()
        ImeWindowDiagnostics.record(ImeWindowEvent.WINDOW_HIDDEN)
        suspendBoard()
        cancelPendingCapture()
        resetTouchSession()
        clearEditHistory()
        endVoice()
        writing.clearReuse()
        cancelCapitalizationRefresh()
        pages.cancelInteractions(); emojiTools.releasePanel()
        typing.clearCorrectionState(); typing.resetLearning()
        if (clipboardOpen || writing.open || writing.applied || page == KeyboardLayoutRules.EMOJI) { writing.close(); clipboardOpen = false; page = KeyboardLayoutRules.LETTERS }
        suggestions.invalidateEditor()
        LearningPersistence.flushPending()
        super.onWindowHidden()
    }
    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        if (!restarting) pasteUndo.clear()
        CrashDiagnostics.event(DiagnosticEvent.START_INPUT_ENTER)
        // Revoke the old session before cancelling tools that can request a redraw.
        imeLifecycle.beginEditor(isPrivateEditor(attribute))
        suspendBoard()
        cancelPendingCapture()
        resetTouchSession()
        clearEditHistory()
        endVoice()
        cancelCapitalizationRefresh()
        // Evaluate editor privacy even if the IME window will remain hidden.
        writing.close(); writing.clearReuse()
        typing.reset(attribute?.initialSelStart ?: -1, attribute?.initialSelEnd ?: -1)
        pages.cancelInteractions(); emojiTools.releasePanel(); suggestions.invalidateEditor()
        clipboardOpen = false
        clipboardTools.releasePanel()
        super.onStartInput(attribute, restarting)
        clipboardTools.syncListener()
        if (clipboardPrivateEditor != false) clipboardTools.capture()
        CrashDiagnostics.event(DiagnosticEvent.START_INPUT_DONE)
    }
    private val views by lazy { KeyboardViews(this) }
    private val board get() = views.board
    private fun dp(n: Int) = views.dp(n)
    private fun row(parent: LinearLayout, horizontalPadding: Int = 0) = views.row(parent, horizontalPadding)
    override fun onCreate() {
        CrashDiagnostics.event(DiagnosticEvent.SERVICE_CREATE_ENTER)
        super.onCreate()
        keyFeedback.prepare()
        prefs.store.registerOnSharedPreferenceChangeListener(toolPrefsListener)
        clipboardTools.syncListener()
        // Asset is bundled at build time. Load it off the UI thread, without editor data.
        val assetManager = applicationContext.assets
        val activityManager = getSystemService(ActivityManager::class.java)
        val auxiliaryLimit = AuxiliaryIndexPolicy.termLimit(activityManager?.isLowRamDevice ?: true,
            activityManager?.memoryClass ?: 0)
        val lexiconDiagnosticGeneration = KeyboardDiagnostics.counters.generation()
        Thread({
            fun notifyReady() = callbackGate.post {
                if (!destroyed) personalDictionary.removeAutomaticErrors()
                if (!destroyed && activeInput) {
                    suggestions.clearVisible()
                    suggestions.refresh()
                }
            }
            ImeLexiconLoader.load(
                bundled = { BundledLexicons.ensure { path -> assetManager.open(path).reader(Charsets.UTF_8) } },
                cities = { BundledLexicons.ensureNational { assetManager.open("lexicon/municipios.txt").reader(Charsets.UTF_8) } },
                frequency = { KeyboardLogic.ensureFrequencyDictionary(factory = { dictionary ->
                    SymSpellKtAdapter.build(dictionary, auxiliaryLimit)
                }) { assetManager.open("lexicon/pt_br.tsv").reader(Charsets.UTF_8) } },
                clearCache = KeyboardLogic::clearSuggestionCache,
                ready = { notifyReady() },
                failure = { stage, error ->
                    KeyboardDiagnostics.counters.lexiconFailed(lexiconDiagnosticGeneration)
                    val message = when (stage) {
                        ImeLexiconLoader.Stage.BUNDLED -> "Bases locais indisponíveis; digitação sem correção"
                        ImeLexiconLoader.Stage.FREQUENCY -> "Dicionário ampliado indisponível; usando base local"
                    }
                    CrashDiagnostics.failure(if (stage == ImeLexiconLoader.Stage.BUNDLED) DiagnosticEvent.LEXICON_BUNDLED_FAILURE else DiagnosticEvent.LEXICON_FREQUENCY_FAILURE, error)
                    android.util.Log.w("UaiTeclado", message, error)
                }
            )
        }, "uai-lexicon").apply { priority = Thread.MIN_PRIORITY; start() }
        CrashDiagnostics.event(DiagnosticEvent.SERVICE_CREATE_DONE)
    }
    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        if (!destroyed && views.refreshPalette()) render()
    }
    override fun onEvaluateFullscreenMode() = false
    override fun onCreateInputView(): View {
        CrashDiagnostics.event(DiagnosticEvent.ROOT_CREATE_ENTER)
        // Keep the service and view receivers separate: View.getHandler() can be
        // null until Android attaches the new input view to its window.
        val newRoot = LinearLayout(this)
        cancelPendingCapture()
        newRoot.orientation = LinearLayout.VERTICAL
        newRoot.isMotionEventSplittingEnabled = true
        mainHandler.removeCallbacks(renderTask)
        renderGate.cancelPending()
        suggestions.detach()
        pages.release(); detachVoicePanel(); emojiTools.releasePanel(); clipboardTools.releasePanel()
        root?.let(::retireBoard)
        boardReadyForVisibleWindow = false
        root = newRoot
        ImeWindowDiagnostics.record(ImeWindowEvent.ROOT_CREATED)
        safeInsets = AndroidXInsets.of(0, 0, 0, 0)
        ViewCompat.setOnApplyWindowInsetsListener(newRoot) { view, insets ->
            // Use the insets delivered to this IME view, not a fixed navbar height
            // or the host application's IME inset (which includes this keyboard).
            if (root === view && !destroyed) {
                safeInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout())
                applyBoardPadding(view)
            }
            insets
        }
        newRoot.doOnAttach { if (root === it && !destroyed) ViewCompat.requestApplyInsets(it) }
        // Android may create the view before it starts the editor session.
        if (activeInput) renderForOpening()
        CrashDiagnostics.event(DiagnosticEvent.ROOT_CREATE_DONE)
        return newRoot
    }
    private fun applyBoardPadding(view: View) {
        val left = dp(3) + safeInsets.left
        val top = dp(4)
        val right = dp(3) + safeInsets.right
        val bottom = dp(5) + safeInsets.bottom
        if (view.paddingLeft != left || view.paddingTop != top || view.paddingRight != right || view.paddingBottom != bottom) {
            view.setPadding(left, top, right, bottom)
        }
    }
    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        CrashDiagnostics.event(DiagnosticEvent.START_VIEW_ENTER)
        imeLifecycle.finishInput()
        suspendBoard()
        ImeWindowDiagnostics.record(ImeWindowEvent.INPUT_VIEW_STARTED)
        cancelPendingCapture()
        clearEditHistory()
        endVoice()
        super.onStartInputView(info, restarting)
        cancelCapitalizationRefresh()
        writing.close()
        imeLifecycle.startInputView(isPrivateEditor(info))
        typing.ensureSelection(info?.initialSelStart ?: -1, info?.initialSelEnd ?: -1)
        suggestions.cancel()
        KeyboardLogic.clearSuggestionCache()
        clipboardOpen = false
        page = KeyboardLayoutRules.pageFor(KeyboardLayoutRules.LETTERS, KeyboardEditorLayout.field(info), prefs.bool("toolbar_emoji"))
        caps = false; lastShift = 0; shift = shouldCapitalize(); renderForOpening()
        root?.let { ViewCompat.requestApplyInsets(it) }
        clipboardTools.syncListener()
        clipboardTools.capture()
        CrashDiagnostics.event(DiagnosticEvent.START_VIEW_DONE)
    }
    private fun clearInputState() {
        imeLifecycle.finishInput()
        suspendBoard()
        cancelPendingCapture()
        resetTouchSession()
        clearEditHistory()
        endVoice()
        cancelCapitalizationRefresh()
        writing.close(); writing.clearReuse()
        typing.reset()
        clipboardOpen = false; clipboardTools.releasePanel()
        pages.cancelInteractions(); emojiTools.releasePanel()
        suggestions.invalidateEditor()
        LearningPersistence.flushPending()
    }
    override fun onFinishInputView(finishingInput: Boolean) {
        CrashDiagnostics.event(DiagnosticEvent.FINISH_VIEW)
        ImeWindowDiagnostics.record(ImeWindowEvent.INPUT_VIEW_FINISHED)
        clearInputState(); super.onFinishInputView(finishingInput)
    }
    override fun onFinishInput() { CrashDiagnostics.event(DiagnosticEvent.FINISH_INPUT); clearInputState(); super.onFinishInput() }
    override fun onDestroy() {
        CrashDiagnostics.event(DiagnosticEvent.SERVICE_DESTROY_ENTER)
        imeLifecycle.destroy()
        callbackGate.close()
        clipboardTools.stopListener()
        prefs.store.unregisterOnSharedPreferenceChangeListener(toolPrefsListener)
        clearInputState()
        voice.destroy()
        writing.destroy()
        suggestions.close(); suggestionExecutor.shutdownNow()
        mainHandler.removeCallbacksAndMessages(null)
        root?.let(::retireBoard)
        root = null; detachVoicePanel(); emojiTools.resetQuick(); pages.release()
        keyFeedback.release()
        super.onDestroy()
        CrashDiagnostics.event(DiagnosticEvent.SERVICE_DESTROY_DONE)
    }
    override fun onUpdateSelection(oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        val update = { handleSelectionUpdate(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd) }
        if (privateField || isPrivateEditor(currentInputEditorInfo)) update()
        else KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.SELECTION_UPDATE, update)
    }
    private fun handleSelectionUpdate(oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int) {
        val changed = CapitalizationRules.selectionChanged(typing.cursorStart, typing.cursorEnd, newSelStart, newSelEnd)
        val refresh = SelectionRefreshRules.needsRefresh(typing.cursorStart, typing.cursorEnd,
            oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        if (changed || candidatesStart >= 0 || candidatesEnd >= 0) adaptiveTouch.clearWord()
        typing.updateSelection(newSelStart, newSelEnd)
        writing.selectionChanged(newSelStart,newSelEnd)
        // Acknowledgements of our own edits do not trigger another capitalization query.
        if (changed && voice.open) cancelVoice()
        if (changed && prefs.bool(GlideWords.PREF, false)) pages.cancelGlide()
        if (changed) deferCapitalizationRefresh()
        if (refresh) suggestions.refresh()
    }
    private fun capitalizationFlags(): Int {
        if (privateField || !prefs.bool("capitalization")) return 0
        val flags = currentInputEditorInfo?.inputType ?: 0
        if (flags and InputType.TYPE_MASK_CLASS != InputType.TYPE_CLASS_TEXT) return 0
        val requested = flags and (InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or InputType.TYPE_TEXT_FLAG_CAP_WORDS or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS)
        // In ordinary prose, allow sentence capitalization even when the editor did not request it.
        return if (requested == 0 && smartPunctuationAllowed() && prefs.bool("automatic_prose")) InputType.TYPE_TEXT_FLAG_CAP_SENTENCES else requested
    }
    private fun shouldCapitalize(): Boolean {
        val requested = capitalizationFlags()
        if (requested == 0) return false
        val query = { try { (currentInputConnection?.getCursorCapsMode(requested) ?: 0) != 0 } catch (_: RuntimeException) { false } }
        return if (privateField || isPrivateEditor(currentInputEditorInfo)) query()
        else KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.CAPITALIZATION, query)
    }
    private val keyFeedback by lazy { KeyboardFeedback(this, prefs) }
    private fun feedback(v: View) {
        if (privateField || isPrivateEditor(currentInputEditorInfo)) keyFeedback.perform(v)
        else KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.KEY_FEEDBACK) { keyFeedback.perform(v) }
    }
    private val emojiTools by lazy { ImeEmojiController(this, views, ::emojiAllowed, ::emojiPersonal,
        { prefs.bool("emoji_context", false) && allowsLanguageTools(currentInputEditorInfo) }, { page == KeyboardLayoutRules.LETTERS },
        ::insertEmoji, ::erase, ::closeEmojiPanel, ::captureKeyboard) }
    private fun closeEmojiPanel() {
        if (activeInput && !destroyed && page == KeyboardLayoutRules.EMOJI) {
            clipboardOpen = false
            switchPage(KeyboardLayoutRules.LETTERS)
        }
    }
    private fun updateEmojiQuick(context: KeyboardLogic.SuggestionContext? = null) = emojiTools.update(context)
    private fun emojiPersonal() = !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("emoji_history", true)
    private fun emojiAllowed() = activeInput && windowVisible && !destroyed && !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("toolbar_emoji") && KeyboardEditorLayout.field(currentInputEditorInfo) == KeyboardLayoutRules.Field.TEXT
    private fun insertEmoji(glyph: String) {
        if (!emojiAllowed() || !EmojiCatalog.valid(glyph)) return
        if (writing.cancelQuick()) render()
        if (writing.dismissUndo()) render()
        if (recordEdit { typing.paste(editorPort(), glyph) }) emojiTools.record(glyph)
        updateEmojiQuick(); updateCapitalization(); suggestions.refresh()
    }
    private val pages by lazy { KeyboardPages(this, prefs, views, mainHandler,
        { activeInput && windowVisible && !destroyed }, { !privateField && prefs.bool("preview") },
        ::feedback, ::commit, ::erase, ::toggleShift, ::switchPage, ::enter, ::emojiAllowed, ::openSettings, ::moveCursor, ::glideAllowed, ::commitGlide, ::touchAllowed, ::commitTouch, { eventTime ->
            if (!privateField && !isPrivateEditor(currentInputEditorInfo))
                KeyboardDiagnostics.counters.releaseAge(eventTime, SystemClock.uptimeMillis())
        }, previewTiming = { operation, action ->
            if (privateField || isPrivateEditor(currentInputEditorInfo)) action()
            else KeyboardDiagnostics.counters.measureUi(operation, action)
        }, touchDiagnostic = { event ->
            if (!privateField && !isPrivateEditor(currentInputEditorInfo)) KeyboardDiagnostics.counters.touchEvent(event)
        }) }
    private fun touchAllowed() = prefs.bool(TypingTouchPolicy.ADAPTIVE) && BundledLexicons.ready && activeInput && windowVisible && !destroyed && !privateField &&
        !isPrivateEditor(currentInputEditorInfo) && allowsLanguageTools(currentInputEditorInfo) && canSuggest() &&
        currentInputEditorInfo?.packageName != packageName && page == KeyboardLayoutRules.LETTERS &&
        !voice.open && !clipboardOpen && !writing.open && !writing.applied
    private fun touchCorrection(raw: String): String? {
        if (!prefs.bool(TypingTouchPolicy.COMPENSATE) || !touchAllowed() || typing.cursorStart != typing.cursorEnd) return null
        val evidence = adaptiveTouch.evidence(raw, typing.cursorStart, touchLearningAllowed())
        val candidate = AdaptiveTouch.uniqueStrongCandidate(raw, evidence, KeyboardLogic::isKnownWord) {
            personalDictionary.protects(it) || KeyboardLogic.hasKnownFoldedWord(it) || VocabularyLexicon.recognizes(it) || CityLexicon.contains(it)
        } ?: return null
        // Reuse the existing frequency and ambiguity safety gate, without a fuzzy scan.
        return KeyboardLogic.confidentAutomaticTypo(raw, listOf(candidate), prefs.store.getString("autocorrect_level", "balanced") == "strong")
    }
    private fun touchLearningAllowed() = prefs.bool(AdaptiveTouch.PERSIST) || (frequencyAllowed() && frequency.correctionsEnabled())
    private fun commitTouch(text: String, tap: AdaptiveTouch.Tap) = commitWithTouch(text, tap)
    private fun glideAllowed() = prefs.bool(GlideWords.PREF, false) && BundledLexicons.ready &&
        activeInput && windowVisible && !destroyed && !privateField && !isPrivateEditor(currentInputEditorInfo) &&
        allowsLanguageTools(currentInputEditorInfo) && page == KeyboardLayoutRules.LETTERS &&
        !voice.open && !clipboardOpen && !writing.open && !writing.applied
    private fun commitGlide(word: String) {
        if (!glideAllowed()) return
        val editor = editorPort() ?: return
        if (typing.cursorStart < 0 || typing.cursorStart != typing.cursorEnd) return
        val text = runCatching {
            if (!editor.selectedText().isNullOrEmpty()) return
            val before = editor.before(1) ?: return
            val after = editor.after(1) ?: return
            GlideWords.insertion(word, before, after)
        }.getOrNull() ?: return
        recordEdit { typing.paste(editor, text) }
        updateCapitalization(); suggestions.refresh()
    }
    private fun openSettings() = openSettingsScreen("open_settings")
    private fun openAppearance() = openSettingsScreen("open_appearance")
    private fun launchSettings(extra: String) {
        startActivity(Intent(this, MainActivity::class.java).putExtra(extra, true).addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
    }
    private fun openSettingsScreen(extra: String) {
        if (voice.open) cancelVoice()
        closeWriting()
        launchSettings(extra)
    }
    private fun moveCursor(direction: Int) {
        adaptiveTouch.clearWord()
        if (!activeInput || !windowVisible || destroyed) return
        if (voice.open) cancelVoice()
        clearEditHistory()
        typing.reset(); suggestions.invalidateVisible()
        sendDownUpKeyEvents(if (direction < 0) android.view.KeyEvent.KEYCODE_DPAD_LEFT else android.view.KeyEvent.KEYCODE_DPAD_RIGHT)
        updateCapitalization(); suggestions.refresh()
    }
    private fun toggleShift() {
        if (voice.open) cancelVoice()
        cancelCapitalizationRefresh()
        val now = SystemClock.elapsedRealtime()
        if (now - lastShift < 350 && lastShift != 0L) { caps = true; shift = true }
        else { shift = !shift; caps = false }
        lastShift = now
        pages.updateCase(shift, caps)
    }
    private fun pasteCurrent(): Boolean {
        if (!canUseClipboard() || destroyed) return false
        val connection = currentInputConnection ?: return false
        suggestions.invalidateVisible()
        pasteUndo.record(clipboardText(), selectedText())
        return recordEdit { typing.pasteCurrent { connection.performContextMenuAction(android.R.id.paste) } }
    }
    private fun quickPaste() {
        if (!canUseClipboard() || destroyed) return
        val panelWasOpen = writing.open || writing.applied || clipboardOpen
        writing.close(); clipboardOpen = false
        val requested = pasteCurrent()
        if (panelWasOpen) render()
        updateCapitalization(); suggestions.refresh()
        if (!requested) android.widget.Toast.makeText(this, "O campo não aceitou a solicitação de colagem.", android.widget.Toast.LENGTH_SHORT).show()
    }
    private fun closeClipboard(pasted: Boolean) {
        clipboardOpen = false; render()
        if (pasted) { updateCapitalization(); suggestions.refresh() }
    }
    private fun switchPage(next: Int) {
        if (voice.open) cancelVoice()
        cancelCapitalizationRefresh()
        writing.close()
        page = KeyboardLayoutRules.pageFor(next, KeyboardEditorLayout.field(currentInputEditorInfo), prefs.bool("toolbar_emoji"))
        if (page == KeyboardLayoutRules.LETTERS && !caps) shift = shouldCapitalize()
        render()
    }
    private fun render() = renderInternal(opening = false)
    private fun renderForOpening() = renderInternal(opening = true)
    private fun renderInternal(opening: Boolean) {
        if (destroyed) return
        val outer = root ?: return
        // Opening is the only exception to the visible-window requirement: Android
        // measures the board before showing it. Ordinary callbacks stay gated.
        when (renderGate.begin(imeLifecycle.canRender(opening))) {
            ImeViewRenderGate.Decision.HIDDEN -> {
                ImeWindowDiagnostics.record(ImeWindowEvent.RENDER_HIDDEN)
                return
            }
            ImeViewRenderGate.Decision.COALESCED -> {
                ImeWindowDiagnostics.record(ImeWindowEvent.RENDER_COALESCED)
                return
            }
            ImeViewRenderGate.Decision.START -> Unit
        }
        mainHandler.removeCallbacks(renderTask)
        val initial = opening || !boardReadyForVisibleWindow
        if (initial) CrashDiagnostics.event(DiagnosticEvent.INITIAL_RENDER_ENTER)
        try {
            renderBoard(outer)
            if (root === outer && activeInput && !destroyed) {
                boardReadyForVisibleWindow = windowVisible
                ImeWindowDiagnostics.record(ImeWindowEvent.RENDER_COMPLETED)
                if (initial) CrashDiagnostics.event(DiagnosticEvent.INITIAL_RENDER_DONE)
            }
        } catch (error: RuntimeException) {
            CrashDiagnostics.failure(DiagnosticEvent.RENDER_FAILURE, error)
            throw error
        } finally {
            if (renderGate.finish() && activeInput && windowVisible && !destroyed) mainHandler.post(renderTask)
        }
    }
    private fun renderBoard(outer: LinearLayout) {
        adaptiveTouch.clearWord()
        views.refreshPalette()
        // The IME owns this window; Android may override the color in edge-to-edge mode.
        window?.window?.let { w ->
            @Suppress("DEPRECATION")
            w.navigationBarColor = views.board
            androidx.core.view.WindowCompat.getInsetsController(w, w.decorView).isAppearanceLightNavigationBars = !views.dark
        }
        if (clipboardOpen || writing.panelVisible || page != KeyboardLayoutRules.LETTERS) cancelCapitalizationRefresh()
        suggestions.detach()
        pages.release()
        emojiTools.releasePanel()
        emojiTools.resetQuick()
        detachVoicePanel()
        outer.removeAllViews()
        outer.setBackgroundColor(board)
        applyBoardPadding(outer)
        clipboardTools.releasePanel()
        page = KeyboardLayoutRules.pageFor(page, KeyboardEditorLayout.field(currentInputEditorInfo), prefs.bool("toolbar_emoji"))
        if ((writing.open || writing.applied) && !canUseWriting()) writing.close()
        if (clipboardOpen && !canUseClipboard()) clipboardOpen = false
        val height = KeyboardGeometry.panelHeight(dp(prefs.height()), dp(KeyboardGeometry.KEY_MARGIN_Y),
            if ((page == KeyboardLayoutRules.LETTERS || page == KeyboardLayoutRules.NUMBERS) && canSuggest()) dp(KeyboardGeometry.SUGGESTION_HEIGHT) else 0)
        if (voice.open && !voiceAllowed()) endVoice()
        if (page == KeyboardLayoutRules.EMOJI && (privateField || isPrivateEditor(currentInputEditorInfo))) page = KeyboardLayoutRules.LETTERS
        val mode = prefs.oneHandMode()
        val availableDp = resources.configuration.screenWidthDp - 6 -
            ((safeInsets.left + safeInsets.right) / resources.displayMetrics.density).toInt()
        val compactAllowed = !voice.open && !writing.panelVisible && !clipboardOpen && page != KeyboardLayoutRules.EMOJI
        val base = when {
            compactAllowed && mode == OneHandMode.FLOATING && FloatingBoardRules.available(availableDp, resources.configuration.screenHeightDp) ->
                FloatingKeyboardBoard(this, prefs, views, ::dp) { prefs.put(OneHandMode.PREF, OneHandMode.FULL.name) }.attach(outer)
            compactAllowed && mode.compact(availableDp) -> oneHandBoard(outer, mode)
            else -> outer
        }
        if (voice.open) {
            voicePanel.render(base, voice, ::cancelVoice, ::startVoice, prefs.bool("voice_punctuation"), voiceMode.label) { enabled ->
                prefs.store.edit().putBoolean("voice_punctuation", enabled).apply(); voiceChanged(); render()
            }
            voicePanelAttached = true
            pages.render(base, page, shift, caps, KeyboardEditorLayout.enter(currentInputEditorInfo), KeyboardEditorLayout.restrictedRows(currentInputEditorInfo))
            return
        }
        if (writing.panelVisible) {
            WritingPanel(this,views).render(base,height,writing,::closeWriting,::openGeminiSettings)
            return
        }
        if (clipboardOpen) {
            clipboardTools.render(base, height, views, ::closeClipboard, ::pasteCurrent,
                { text -> val selected = selectedText()
                    recordEdit { typing.paste(editorPort(), text) }.also { done -> if (done) pasteUndo.record(text, selected) } })
            return
        }
        if (page == KeyboardLayoutRules.EMOJI) {
            // Dedicated panel: reclaim the ordinary toolbar's vertical space.
            emojiTools.render(base, EmojiLayoutRules.panelHeight(height,
                dp(KeyboardGeometry.TOOL_HEIGHT) + 2 * dp(KeyboardGeometry.TOOL_PADDING_Y)))
            return
        }
        renderTools(base)
        if (page == KeyboardLayoutRules.LETTERS && !privateField && prefs.bool("toolbar_emoji") && prefs.bool("emoji_quick", false) && KeyboardEditorLayout.field(currentInputEditorInfo) == KeyboardLayoutRules.Field.TEXT) {
            emojiTools.attachQuick(row(base))
        }
        if(writing.applied) {
            WritingPanel(this,views).renderUndo(base,writing::undo, { writing.dismissUndo(); render() })
        } else if(canSuggest() && page == KeyboardLayoutRules.LETTERS) {
            val strip = SuggestionStrip(this, views, row(base).apply { minimumHeight = dp(KeyboardGeometry.SUGGESTION_HEIGHT) }, ::acceptSuggestion)
            suggestions.attachExpanded { words, add, extra ->
                if (privateField || isPrivateEditor(currentInputEditorInfo)) strip.show(words, add, extra)
                else KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.SUGGESTION_RENDER) { strip.show(words, add, extra) }
            }
            suggestions.refresh()
        }
        pages.render(base, page, shift, caps, KeyboardEditorLayout.enter(currentInputEditorInfo), KeyboardEditorLayout.restrictedRows(currentInputEditorInfo))
    }
    private fun oneHandBoard(outer: LinearLayout, mode: OneHandMode): LinearLayout {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            gravity = android.view.Gravity.CENTER_VERTICAL
            isMotionEventSplittingEnabled = true
        }
        outer.addView(container, LinearLayout.LayoutParams(-1, -2))
        val keys = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            isMotionEventSplittingEnabled = true
        }
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            setPadding(dp(3), 0, dp(3), 0)
        }
        fun control(symbol: String, description: String, target: OneHandMode) {
            val button = views.label(symbol, 24f, views.specialColor).apply {
                contentDescription = description
                setOnClickListener {
                    if (!destroyed && activeInput && windowVisible && isAttachedToWindow) {
                        prefs.put(OneHandMode.PREF, target.name)
                    }
                }
            }
            controls.addView(button, LinearLayout.LayoutParams(-1, dp(48)).apply {
                topMargin = dp(4); bottomMargin = dp(4)
            })
        }
        control("↔", "Restaurar largura completa", OneHandMode.FULL)
        control(if (mode == OneHandMode.LEFT) "→" else "←", "Mover teclado para o outro lado", mode.opposite())
        fun addKeys() = container.addView(keys, LinearLayout.LayoutParams(0, -2, OneHandMode.KEYBOARD_WEIGHT))
        fun addControls() = container.addView(controls, LinearLayout.LayoutParams(0, -2, OneHandMode.CONTROL_WEIGHT))
        if (mode == OneHandMode.LEFT) { addKeys(); addControls() } else { addControls(); addKeys() }
        return keys
    }
    private val toolbar by lazy { KeyboardToolbar(this, views) }
    private fun renderTools(base: LinearLayout) {
        val textField = KeyboardEditorLayout.field(currentInputEditorInfo) == KeyboardLayoutRules.Field.TEXT
        val state = KeyboardToolbarState(
            ai = textField && !privateField && !isPrivateEditor(currentInputEditorInfo) && currentInputEditorInfo?.packageName != packageName && KeyboardEditorLayout.writingTools(currentInputEditorInfo) && prefs.bool("toolbar_ai"),
            paste = !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("toolbar_clipboard"),
            emoji = textField && !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("toolbar_emoji"),
            clipboard = prefs.bool("toolbar_clipboard"),
            settings = prefs.bool("toolbar_settings"),
            clipboardOpen = clipboardOpen,
            emojiOpen = page == KeyboardLayoutRules.EMOJI && !clipboardOpen && !writing.panelVisible,
            aiOpen = writing.panelVisible,
            aiBusy = writing.quickActive && writing.busy,
            quickCorrection = prefs.bool(QuickWritingRules.PREF, QuickWritingRules.DEFAULT_ENABLED),
            showLabels = prefs.bool(KeyboardGeometry.TOOL_LABELS_PREF, false),
            voice = voiceAllowed(),
            history = historyAllowed()
        )
        toolbar.render(base, state,
            onAi = ::toggleWriting,
            onAiLong = ::openFullWriting,
            onTranslate = { openWriting(WritingEntry.TRANSLATE) },
            onImprove = { openWriting(WritingEntry.IMPROVE_MENU) },
            onPaste = ::quickPaste,
            onEmoji = { if (emojiAllowed()) { clipboardOpen = false; switchPage(if (page == KeyboardLayoutRules.EMOJI) KeyboardLayoutRules.LETTERS else KeyboardLayoutRules.EMOJI) } },
            onClipboard = { if (canUseClipboard()) {
                writing.close(); typing.clearCorrectionState(); typing.resetLearning(); if (!clipboardOpen) clipboardTools.capture(); clipboardOpen = !clipboardOpen; render()
            } },
            onVoice = ::startVoice,
            onSettings = ::openSettings, pins = ToolPins.decode(prefs.store.getString(ToolPins.PREF, null)), onCustomize = { openAppearance() }, onVoiceSettings = { openAppearance() },
            onUndo = { requestHistory(false) }, onRedo = { requestHistory(true) },
            menuOrder = ToolPins.decodeMenu(prefs.store.getString(ToolPins.MENU_PREF, null)),
            unpinnedFirst = prefs.bool(ToolPins.MENU_UNPINNED_FIRST_PREF, false),
            onCapture = ::captureKeyboard)
    }
    private var captureBusy = false
    private var pendingCaptureCancel: (() -> Unit)? = null
    private fun cancelPendingCapture() { pendingCaptureCancel?.invoke() }
    private fun keyboardCaptureAllowed(): Boolean {
        val flags = window?.window?.attributes?.flags ?: return false
        if (currentInputEditorInfo == null) return false
        return activeInput && !destroyed && !privateField && !isPrivateEditor(currentInputEditorInfo) &&
            !voice.open && !clipboardOpen && !writing.panelVisible &&
            flags and android.view.WindowManager.LayoutParams.FLAG_SECURE == 0
    }
    private fun captureKeyboard() {
        fun notifyCapture(message: String) = android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
        val diagnostics = KeyboardDiagnostics.counters
        val generation = diagnostics.generation()
        fun denyCapture(message: String) { diagnostics.captureDenied(generation); notifyCapture(message) }
        if (captureBusy || pendingCaptureCancel != null) { denyCapture("Uma captura já está em andamento."); return }
        if (!keyboardCaptureAllowed() || !isInputViewShown) {
            denyCapture("Captura indisponível neste campo. Abra um campo de texto comum."); return
        }
        val outer = root ?: run { denyCapture("Teclado ainda não está pronto."); return }
        val connection = currentInputConnection ?: run { denyCapture("Campo de texto indisponível."); return }
        val session = imeLifecycle.captureSession() ?: run { denyCapture("Abra o teclado novamente para capturar."); return }
        fun sameSession() = imeLifecycle.isCaptureSessionCurrent(session) && root === outer &&
            currentInputConnection === connection && isInputViewShown && keyboardCaptureAllowed()
        // The expanded menu collapses before this action. Wait for its new layout.
        // One terminal outcome per accepted request, even if no pre-draw ever arrives.
        val ticket = CaptureDrawTicket()
        var listener: OneShotPreDrawListener? = null
        lateinit var timeout: Runnable
        fun settle(): Boolean {
            if (!ticket.claim()) return false
            pendingCaptureCancel = null
            mainHandler.removeCallbacks(timeout)
            listener?.removeListener()
            listener = null
            return true
        }
        pendingCaptureCancel = {
            if (settle()) diagnostics.captureDiscarded(generation)
        }
        timeout = Runnable {
            if (settle()) {
                diagnostics.captureDiscarded(generation)
                if (sameSession()) notifyCapture("Tempo de captura esgotado. Tente novamente.")
            }
        }
        fun performCapture() {
            if (captureBusy || !sameSession()) {
                diagnostics.captureDiscarded(generation)
                return
            }
            val bitmap = KeyboardCapture.render(outer)
            if (bitmap == null) {
                diagnostics.captureFinished(generation, false)
                android.widget.Toast.makeText(this, "Não foi possível capturar o teclado.", android.widget.Toast.LENGTH_SHORT).show()
                return
            }
            captureBusy = true
            val app = applicationContext
            Thread({
                val saved = try { KeyboardCapture.save(app, bitmap) } catch (_: Exception) { null }
                finally { bitmap.recycle() }
                diagnostics.captureFinished(generation, saved != null)
                callbackGate.post {
                    captureBusy = false
                    if (!destroyed) {
                        if (saved == null) android.widget.Toast.makeText(this, "Não foi possível salvar a captura.", android.widget.Toast.LENGTH_LONG).show()
                        else if (android.os.Build.VERSION.SDK_INT >= 29) android.widget.Toast.makeText(this, "Captura salva em Imagens / UaiTeclado.", android.widget.Toast.LENGTH_LONG).show()
                        else if (sameSession()) {
                            try { startActivity(KeyboardCapture.shareIntent(saved)) }
                            catch (_: RuntimeException) { android.widget.Toast.makeText(this, "Não foi possível abrir o compartilhamento.", android.widget.Toast.LENGTH_LONG).show() }
                        }
                    }
                }
            }, "uai-capture").start()
        }
        // The emoji header does not collapse or rebuild the panel. Capture its current layout directly.
        if (page == KeyboardLayoutRules.EMOJI && outer.isLaidOut && !outer.isLayoutRequested) {
            if (settle()) performCapture()
            return
        }
        listener = outer.doOnPreDraw {
            if (!settle()) return@doOnPreDraw
            performCapture()
        }
        if (!mainHandler.postDelayed(timeout, CaptureDrawTicket.TIMEOUT_MS)) cancelPendingCapture()
        outer.requestLayout()
        outer.invalidate()
    }
    private fun historyAllowed() = activeInput && windowVisible && !destroyed && !privateField &&
        !isPrivateEditor(currentInputEditorInfo) &&
        KeyboardEditorLayout.field(currentInputEditorInfo) == KeyboardLayoutRules.Field.TEXT &&
        currentInputConnection != null

    // Optional local history for verified plain-text edits; native history remains the default.
    private fun requestHistory(redo: Boolean) {
        if (!historyAllowed() || !isInputViewShown) return
        val connection = currentInputConnection ?: return
        if (voice.open) endVoice()
        writing.close(); clipboardOpen = false
        if (!historyAllowed() || currentInputConnection !== connection) return
        typing.clearCorrectionState(); typing.resetLearning()
        suggestions.invalidateVisible()
        if (!redo && undoPaste(connection)) {
            render(); updateCapitalization(); suggestions.refresh()
            return
        }
        val local = localHistoryAllowed()
        val accepted = if (local) {
            val editor = historyEditor(connection)
            val plan = if (historyConnection === connection) editHistory.plan(editor.capture(), redo) else null
            if (plan == null) false else {
                val result = editor.replace(plan.expected, plan.span, plan.replacement, plan.desired.selection)
                val confirmed = (result as? WritingEditResult.Confirmed)?.snapshot
                val ok = editHistory.complete(plan, confirmed)
                if (ok) typing.reset(plan.desired.selection.start, plan.desired.selection.end) else typing.reset()
                ok
            }
        } else {
            clearEditHistory()
            runCatching { connection.performContextMenuAction(if (redo) android.R.id.redo else android.R.id.undo) }.getOrDefault(false)
        }
        render(); updateCapitalization(); suggestions.refresh()
        if (!accepted) android.widget.Toast.makeText(this,
            if (local) "Nenhuma alteração local confirmada disponível." else "O campo não aceitou a solicitação de edição.", android.widget.Toast.LENGTH_SHORT).show()
    }
    private fun erase() {
        if (privateField || isPrivateEditor(currentInputEditorInfo)) eraseInternal()
        else KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.ERASE) { eraseInternal() }
    }
    private fun eraseInternal() {
        if (voice.open) cancelVoice()
        if (writing.cancelQuick()) render()
        if (writing.dismissUndo()) render()
        recordEdit { typing.erase(editorPort(), privateField, canAutoCorrect(),
            rejected = if (frequencyAllowed()) frequency::reject else null) }
        updateCapitalization(); suggestions.refresh()
    }
    private fun commit(text: String) = commitWithTouch(text, null)
    private fun commitWithTouch(text: String, tap: AdaptiveTouch.Tap?) {
        if (privateField || isPrivateEditor(currentInputEditorInfo)) commitWithTouchInternal(text, tap)
        else KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.COMMIT) { commitWithTouchInternal(text, tap) }
    }
    private fun commitWithTouchInternal(text: String, tap: AdaptiveTouch.Tap?) {
        if (voice.open) cancelVoice()
        if (writing.cancelQuick()) render()
        if (writing.dismissUndo()) render()
        val start = typing.cursorStart.takeIf { it == typing.cursorEnd } ?: -1
        val sample = tap?.takeIf { touchAllowed() && text == it.letter.toString() }
        // Keep geometry until the validated boundary edit has consulted it, then discard it.
        recordEdit(preserveTouch = sample != null || (AutoCorrection.isBoundary(text) && touchAllowed())) { commitRecorded(text) }
        if (sample != null && typing.cursorStart == typing.cursorEnd && touchAllowed())
            adaptiveTouch.append(sample, start, typing.cursorStart)
        else adaptiveTouch.clearWord()
    }
    private fun commitRecorded(text: String) {
        val previousStart = typing.cursorStart
        val previousEnd = typing.cursorEnd
        val editor = if (text == " ") EditorReadCache.scoped(editorPort()) else editorPort()
        if (text == " " && activeInput && windowVisible && !destroyed && !privateField &&
            !isPrivateEditor(currentInputEditorInfo) && currentInputEditorInfo?.packageName != packageName &&
            allowsLanguageTools(currentInputEditorInfo) && prefs.bool(TextShortcuts.ENABLED, true) &&
            typing.expandShortcut(editor, prefs.textShortcuts())) {
            updateCapitalization(); suggestions.refresh(); return
        }
        typing.commit(editor, text, if (AutoCorrection.isBoundary(text)) activeCorrectionOptions() else null, suggestions::readySuggestions,
            learn = if (canLearnWord()) ::observeTypedWord else null,
            learnContext = if (frequencyAllowed() && frequency.contextEnabled()) ::observeContext else null,
            learnPhrase = if (phraseAllowed()) ::observePhrase else null,
            smartPunctuation = smartPunctuationAllowed(),
            doubleSpace = prefs.bool("double_space_period"),
            prosePeriodSpacing = prefs.bool("automatic_prose"))
        updateCapitalizationAfterCommit(text, previousStart, previousEnd)
        suggestions.refresh(typing = text.length == 1 && text[0].isLetterOrDigit())
    }
    private fun setAutomaticShift(next: Boolean) {
        if (shift != next) { shift = next; pages.updateCase(shift, caps) }
    }
    private fun updateCapitalizationAfterCommit(text: String, previousStart: Int, previousEnd: Int) {
        if (page != KeyboardLayoutRules.LETTERS || caps) { cancelCapitalizationRefresh(); return }
        val flags = capitalizationFlags()
        if (CapitalizationRules.canInferLowercase(text, previousStart, previousEnd, typing.cursorStart, typing.cursorEnd,
                flags and (InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or InputType.TYPE_TEXT_FLAG_CAP_WORDS) != 0,
                flags and InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS != 0)) {
            setAutomaticShift(false)
            // The editor remains authoritative: reconcile after a brief pause without retaining text.
            deferCapitalizationRefresh()
        } else updateCapitalization()
    }
    private fun updateCapitalization() {
        cancelCapitalizationRefresh()
        if (page != KeyboardLayoutRules.LETTERS || caps) return
        setAutomaticShift(shouldCapitalize())
    }
    private fun smartPunctuationAllowed() = activeInput && !privateField && allowsLanguageTools(currentInputEditorInfo) && prefs.bool("smart_punctuation")
    private fun readEditorSnapshot(): TypingController.EditorSnapshot? {
        if (!canSuggest()) return null
        val read = { typing.snapshot(editorPort(), personalSuggestionsAllowed(), addressField(), searchField(), phraseAllowed(), smartPunctuationAllowed(), phoneField()) }
        return if (privateField || isPrivateEditor(currentInputEditorInfo)) read()
        else KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.SNAPSHOT, read)
    }
    private fun suggestionRequest(context: KeyboardLogic.SuggestionContext): SuggestionRequest {
        // All checks are on the main thread, scoped to this request; no cross-session preference cache.
        val learnFrequency = frequencyAllowed()
        val canLearnSuggestion = learnFrequency && !context.personalOnly
        val canUseTouch = touchAllowed() && typing.cursorStart == typing.cursorEnd
        val protectedPrefix = (canLearnSuggestion || canUseTouch) && personalDictionary.protects(context.prefix)
        return SuggestionRequest(
            context, KeyboardLogic.suggestionCacheEpoch(),
            if (personalSuggestionsAllowed()) personalDictionary.suggestionIndex() else null,
            if (learnFrequency) frequency.index() else null,
            if (canLearnSuggestion && !protectedPrefix)
                frequency.suggestion(context.prefix) else null,
            if (learnFrequency) frequency.contextIndex() else null,
            if (phraseAllowed()) phrases.index() else null, allowAddWord = manualWordAllowed(),
            touch = if (canUseTouch && !protectedPrefix)
                adaptiveTouch.evidence(context.prefix, typing.cursorStart, touchLearningAllowed()) else null,
            app = if (!context.personalOnly && (learnFrequency || phraseAllowed()))
                appLearning.index(learningApp(), learnFrequency, learnFrequency && frequency.contextEnabled(), phraseAllowed()) else null)
    }
    private fun acceptSuggestion(index: Int) {
        val choice = suggestions.choice(index) ?: return
        val context = choice.context
        val word = choice.word
        val quickCancelled = writing.cancelQuick()
        if (canSuggest()) {
            val editor = editorPort()
            val learnFrequency = frequencyAllowed()
            // Share only preliminary learning reads. The actual edit revalidates against
            // the original port, and post-edit learning reads the editor again.
            val learningEditor = if (learnFrequency || learningAllowed()) EditorReadCache.scoped(editor) else null
            val typed = if ((learnFrequency || learningAllowed()) && !context.personalOnly && !addressField())
                runCatching { typing.learningCandidate(learningEditor) }.getOrNull()?.takeIf { it == context.prefix } else null
            val add = choice.addToDictionary && manualWordAllowed()
            val learnSelection = learnFrequency && !context.personalOnly && !context.phraseOnly && !choice.spacing && !choice.punctuation && !add &&
                !personalDictionary.protects(context.prefix) && word.isNotEmpty() && word.all(Char::isLetter)
            val previous = if (learnSelection && frequency.contextEnabled()) typing.learningPrevious(learningEditor, context) else null
            val touchEvidence = if (touchLearningAllowed() && touchAllowed() && !choice.spacing && !choice.punctuation && !add &&
                !context.personalOnly && !context.phraseOnly && !personalDictionary.protects(context.prefix) &&
                !KeyboardLogic.hasKnownFoldedWord(context.prefix) && typing.cursorStart == typing.cursorEnd)
                adaptiveTouch.evidence(context.prefix, typing.cursorStart, true) else null
            if (recordEdit { typing.acceptSuggestion(editor, context, word, personalSuggestionsAllowed(), addressField(), searchField(), phraseAllowed(), choice.spacing, choice.punctuation, smartPunctuationAllowed(), phoneField(),
                    // Device completions are already observed below.
                    if (phraseAllowed() && !add && !context.personalOnly && DeviceCompletions.suggest(context.prefix).none { it.equals(word, true) }) ::observePhrase else null) }) {
                if (personalSuggestionsAllowed() && !choice.spacing && !choice.punctuation && !add)
                    personalDictionary.observeContactChoice(word)
                if (phraseAllowed() && !choice.spacing && !choice.punctuation && !add && !context.personalOnly) {
                    if (DeviceCompletions.suggest(context.prefix).any { it.equals(word, true) }) observePhrase(word.split(' '))
                    context.phrase?.let { query ->
                        if (word != context.prefix && word.split(' ').all { SuggestionPipeline.learnableInPhrase(it) }) {
                            phrases.feedback(query, word, choice.offered)
                            appLearning.phraseChoice(learningApp(), query, word, choice.offered)
                        }
                    }
                }
                if (touchEvidence != null && (word == context.prefix || (KeyboardLogic.isKnownWord(word) && !PersonalDictionaryLogic.isEditorialError(word))) &&
                    adaptiveTouch.observe(touchEvidence, word) && prefs.bool(AdaptiveTouch.PERSIST)) {
                    // Explicit choices are infrequent; flush with the existing local persistence gate.
                    val persistence = LearningPersistence.get(this)
                    persistence.mark(AdaptiveTouch.PROFILE, adaptiveTouch::encode)
                    persistence.flushKey(AdaptiveTouch.PROFILE)
                }
                if (learningAllowed() && typed != null && !add && !choice.spacing && !choice.punctuation && !context.phraseOnly)
                    personalDictionary.observeChoice(word, typed == word)
                if (add && manualWordAllowed()) {
                    val saved = personalDictionary.add(word)
                    android.widget.Toast.makeText(this, if (saved) "Palavra adicionada ao dicionário" else "Palavra já salva ou limite do dicionário atingido", android.widget.Toast.LENGTH_SHORT).show()
                } else if (learnSelection && frequencyAllowed() && (typed != null || previous != null)) {
                    if (typed != null) {
                        frequency.observeChoice(typed, word, choice.offered)
                        appLearning.wordChoice(learningApp(), typed, word, choice.offered)
                    } else {
                        frequency.observe(word)
                        appLearning.word(learningApp(), word)
                    }
                    if (previous != null) {
                        frequency.observeContextChoice(previous, word, choice.offered)
                        appLearning.pairChoice(learningApp(), previous, word, choice.offered)
                    }
                    if (frequency.contextEnabled() && KeyboardLogic.isKnownWord(word) && !PersonalDictionaryLogic.isEditorialError(word) && !PhraseMemory.sensitive(word))
                        typing.rememberLearningChoice(editor, word)
                }
            }
        }
        if (quickCancelled) render()
        suggestions.clearVisible()
        updateCapitalization(); suggestions.refresh()
    }
    private fun enter() {
        if (voice.open) cancelVoice()
        if (writing.cancelQuick()) render()
        cancelCapitalizationRefresh()
        if (writing.dismissUndo()) render()
        try { enterInternal() } catch (_: RuntimeException) {
            // The editor may already have consumed part of the operation. Do not retry.
            typing.reset(); suggestions.refresh()
        } finally { adaptiveTouch.clearWord() }
    }
    private fun enterInternal() {
        typing.clearCorrectionUndo()
        val info = currentInputEditorInfo
        val enter = KeyboardEditorLayout.enter(info)
        val action = enter.action
        if (action != null) {
            val connection = currentInputConnection ?: return
            val session = imeLifecycle.visibleSession()
            clearEditHistory()
            val editor = EditorReadCache.scoped(editorPort())
            val phrase = if (phraseAllowed()) typing.phraseCandidate(editor) else null
            val candidate = if (canLearnWord()) typing.learningCandidate(editor) else null
            var replacement = phrase?.lastOrNull()
            val corrected = typing.correctBoundary(editor, "", activeCorrectionOptions(), suggestions::readySuggestions) { change ->
                replacement = change.replacement.takeIf { change.original == phrase?.lastOrNull() }
            }
            val completedPhrase = if (phrase != null) typing.finishPhraseForAction(editor, phrase, replacement) else null
            if (corrected) typing.resetLearning()
            val handled = if (privateField || isPrivateEditor(info)) connection.performEditorAction(action)
                else KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.ENTER_ACTION) { connection.performEditorAction(action) }
            typing.clearCorrectionState(); typing.resetLearning()
            if (handled && !corrected && candidate != null) observeTypedWord(candidate)
            if (handled && completedPhrase != null && phraseAllowed()) phrases.observe(completedPhrase)
            // Ask Android to close the IME after a submitted search. Do not manipulate
            // the IME window position or hide a different editor that has since opened.
            if (KeyboardLayoutRules.closeAfterSearch(enter, info?.actionLabel?.toString(), handled) &&
                session != null && imeLifecycle.isVisibleSessionCurrent(session) &&
                currentInputConnection === connection && isInputViewShown) {
                requestHideSelf(0)
            }
            if (!handled) suggestions.refresh()
            return // Do not insert a newline or retry an explicitly requested action.
        }
        if (KeyboardEditorLayout.field(currentInputEditorInfo) != KeyboardLayoutRules.Field.TEXT || !KeyboardEditorLayout.multiline(currentInputEditorInfo)) {
            // Single-line and restricted fields must dispatch an actual key, not insert a literal newline.
            sendDownUpKeyEvents(android.view.KeyEvent.KEYCODE_ENTER)
        } else commit("\n")
    }
}
