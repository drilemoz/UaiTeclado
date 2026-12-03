package alsistemas.uaiteclado

import android.app.ActivityManager
import android.content.Intent
import android.content.ClipboardManager
import android.content.ComponentName
import android.provider.Settings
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

class UaiImeService : InputMethodService() {
    private val prefs by lazy { Prefs(this) }
    private val handler = Handler(Looper.getMainLooper())
    private var root: LinearLayout? = null
    // InputMethodService has its own nested Insets class; use the AndroidX alias explicitly.
    private var safeInsets: AndroidXInsets = AndroidXInsets.of(0, 0, 0, 0)
    private var suggestionStrip: SuggestionStrip? = null
    private var shownContext: KeyboardLogic.SuggestionContext? = null
    private var shownWords: List<String> = emptyList()
    private var shownLinguisticWords: List<String> = emptyList()
    private var shownAddWord: String? = null
    private val imeLifecycle = ImeLifecycle()
    private val activeInput get() = imeLifecycle.activeInput
    private val windowVisible get() = imeLifecycle.windowVisible
    private val destroyed get() = imeLifecycle.destroyed
    private val privateField get() = imeLifecycle.privateField
    private val clipboardEditorReady get() = imeLifecycle.clipboardEditorReady
    private val clipboardPrivateEditor get() = imeLifecycle.clipboardPrivateEditor
    private var refreshPending = false
    private val suggestionExecutor = java.util.concurrent.Executors.newSingleThreadExecutor { task ->
        Thread(task, "uai-suggestions").apply { priority = Thread.NORM_PRIORITY - 1 }
    }
    private val suggestionWorker = LatestSuggestionWorker<SuggestionRequest, SuggestionResult>(
        suggestionExecutor, { task -> handler.post { task() } }, SuggestionPipeline::compute
    )
    private val suggestionRefresh = Runnable {
        refreshPending = false
        if (activeInput) refreshSuggestionsNow()
    }
    private val capitalizationRefresh = Runnable {
        if (activeInput && windowVisible && !destroyed && !clipboardOpen && !writing.panelVisible) updateCapitalization()
    }
    private fun cancelCapitalizationRefresh() { handler.removeCallbacks(capitalizationRefresh) }
    private fun deferCapitalizationRefresh() {
        cancelCapitalizationRefresh()
        if (activeInput && windowVisible && !destroyed && page == 0 && !caps && !clipboardOpen && !writing.panelVisible && capitalizationFlags() != 0)
            handler.postDelayed(capitalizationRefresh, CapitalizationRules.RECONCILE_MS)
    }
    private var shift = false
    private var caps = false
    private var lastShift = 0L
    private var page = 0
    private val typing = TypingController()
    private fun canUseWriting() = activeInput && windowVisible && !destroyed && !privateField &&
        currentInputEditorInfo?.packageName != packageName && allowsLanguageTools(currentInputEditorInfo) && prefs.bool("toolbar_ai")
    private val writing by lazy { WritingSession(this, WritingEditor({ currentInputConnection }, ::canUseWriting),
        ::canUseWriting, ::render, { typing.reset(); updateCapitalization() }) }
    private fun openGeminiSettings() {
        writing.close(); render()
        startActivity(Intent(this, MainActivity::class.java).putExtra("open_gemini", true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP))
    }
    private fun closeWriting() { writing.close(); render() }
    private fun toggleWriting() = openWriting(WritingEntry.CORRECT, prefs.bool(QuickWritingRules.PREF, QuickWritingRules.DEFAULT_ENABLED))
    private fun openFullWriting() = openWriting(WritingEntry.FULL)
    private fun openWriting(entry: WritingEntry, quick: Boolean = false) {
        if (!canUseWriting()) return
        if (writing.quickActive) { closeWriting(); return }
        if (writing.open) { closeWriting(); return }
        clipboardOpen = false; typing.clearCorrectionState(); typing.resetLearning()
        writing.start(prefs.store.getString(WritingRules.CUSTOM_PREF, "").orEmpty(), entry, quick)
    }
    private fun editorPort() = currentInputConnection?.let(::AndroidEditorPort)
    private fun languageMode(info: EditorInfo? = currentInputEditorInfo) =
        KeyboardEditorLayout.languageMode(info, isPrivateEditor(info))
    private fun allowsLanguageTools(info: EditorInfo?) = languageMode(info) == EditorLanguagePolicy.Mode.LANGUAGE
    private val personalDictionary by lazy { PersonalDictionaryStore.get(this) }
    private fun addressField() = languageMode() == EditorLanguagePolicy.Mode.ADDRESS
    private fun searchField() = languageMode() == EditorLanguagePolicy.Mode.SEARCH
    private fun personalEnabled() = prefs.bool("personal_dictionary")
    private fun manualWordAllowed() = BundledLexicons.ready && activeInput && windowVisible && !destroyed && !privateField &&
        !isPrivateEditor(currentInputEditorInfo) && personalEnabled() && currentInputEditorInfo?.packageName != packageName &&
        allowsLanguageTools(currentInputEditorInfo)
    private fun learningAllowed() = BundledLexicons.ready && activeInput && windowVisible && !privateField && personalEnabled() &&
        prefs.bool("personal_learning", false) && currentInputEditorInfo?.packageName != packageName &&
        (allowsLanguageTools(currentInputEditorInfo) || (addressField() && prefs.bool("personal_addresses", false)))
    private val frequency by lazy { PersonalFrequencyStore.get(this) }
    private fun frequencyAllowed() = BundledLexicons.ready && activeInput && windowVisible && !privateField && prefs.bool(PersonalFrequencyStore.ENABLED, false) &&
        currentInputEditorInfo?.packageName != packageName && allowsLanguageTools(currentInputEditorInfo)
    private val phrases by lazy { PhraseMemoryStore.get(this) }
    private fun phraseAllowed() = activeInput && windowVisible && !privateField && prefs.bool(PhraseMemoryStore.ENABLED, false) &&
        currentInputEditorInfo?.packageName != packageName && allowsLanguageTools(currentInputEditorInfo)
    private fun observeTypedWord(word: String) {
        if (learningAllowed()) personalDictionary.observe(word)
        if (frequencyAllowed()) frequency.observe(word)
    }
    private fun canLearnWord() = learningAllowed() || frequencyAllowed()
    private fun canAutoCorrect() = BundledLexicons.ready && activeInput && !privateField && prefs.bool("autocorrect") && allowsLanguageTools(currentInputEditorInfo)
    private fun canSuggest() = activeInput && !privateField && prefs.bool("suggestions") &&
        (allowsLanguageTools(currentInputEditorInfo) || searchField() || (personalEnabled() && addressField()))
    private fun correctionOptions() = AutoCorrection.Options(prefs.bool("autocorrect"),
        prefs.bool("autocorrect_accents"), prefs.bool("autocorrect_spelling"),
        prefs.store.getString("autocorrect_level", "balanced") ?: "balanced",
        protectedWord = { personalDictionary.protects(it) },
        learnedWord = { if (frequencyAllowed()) frequency.replacement(it) else null })
    private fun activeCorrectionOptions() = if (canAutoCorrect()) correctionOptions() else null
    private fun readySuggestions(before: String): List<String> {
        val context = if (shownWords.isNotEmpty()) KeyboardLogic.suggestionContext(before) else null
        return if (context != null && context == shownContext?.copy(phrase = null, phraseOnly = false)) shownLinguisticWords else emptyList()
    }
    private var clipboardOpen = false
    private val clipboard by lazy { getSystemService(CLIPBOARD_SERVICE) as ClipboardManager }
    private val clipboardHistory by lazy { ClipboardHistory.get(this) }
    private var clipboardListening = false
    private val clipboardListener = ClipboardManager.OnPrimaryClipChangedListener { captureClipboard() }
    private fun isDefaultIme(): Boolean = runCatching {
        val id = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        id != null && ComponentName.unflattenFromString(id) == ComponentName(this, UaiImeService::class.java)
    }.getOrDefault(false)
    private fun captureClipboard() {
        val enabled = prefs.bool("clipboard_history", false)
        val shortcut = prefs.bool("toolbar_clipboard")
        if (!enabled || !shortcut || destroyed || !isDefaultIme()) return
        if (!ClipboardCaptureRules.allowed(enabled, shortcut, true, clipboardPrivateEditor, destroyed)) {
            // Do not read text in an unknown or private editor. Consume metadata when Android permits it.
            clipboardHistory.skipCurrent(clipboard)
            return
        }
        if (clipboardHistory.captureCurrent(clipboard) && clipboardOpen) clipboardPanel?.refresh()
    }
    private val toolPrefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        // Automatic persistence is not an external edit: do not reset a word being typed.
        if (LearningPersistence.isAutomaticNotification(key)) return@OnSharedPreferenceChangeListener
        when (ImePreferencePolicy.learningChange(key)) {
            ImePreferencePolicy.LearningChange.PHRASE -> {
                if (key == PhraseMemoryStore.ENABLED || prefs.store.getString(PhraseMemoryStore.DATA, "").isNullOrEmpty()) typing.resetLearning()
                invalidateVisibleSuggestions(); refreshSuggestions()
            }
            ImePreferencePolicy.LearningChange.FREQUENCY_DATA -> {
                typing.resetWordLearning(); invalidateVisibleSuggestions(); refreshSuggestions()
            }
            ImePreferencePolicy.LearningChange.FREQUENCY_OPTION -> {
                typing.resetLearning(); invalidateVisibleSuggestions(); refreshSuggestions()
            }
            ImePreferencePolicy.LearningChange.DICTIONARY_DATA, ImePreferencePolicy.LearningChange.PERSONAL_OPTION -> {
                if (key == PersonalDictionaryStore.KEY) typing.resetWordLearning()
                else { typing.resetLearning(); personalDictionary.clearPending() }
                invalidateVisibleSuggestions()
                if (activeInput && isInputViewShown) {
                    if (key == "personal_dictionary") render() else refreshSuggestions()
                }
            }
            ImePreferencePolicy.LearningChange.NONE -> Unit
        }
        if (key == GeminiEconomy.REUSE_PREF) writing.clearReuse()
        if (key?.startsWith("autocorrect") == true) typing.clearCorrectionState()
        if (key == "capitalization") {
            cancelCapitalizationRefresh()
            if (activeInput && windowVisible && !clipboardOpen && !writing.panelVisible) updateCapitalization()
        }
        if (ImePreferencePolicy.affectsGeometry(key)) {
            if (activeInput && isInputViewShown) render()
        }
        if (key == "clipboard_history" && !prefs.bool("clipboard_history", false)) clipboardHistory.clear()
        if (key == "suggestions" && !prefs.bool("suggestions")) { cancelSuggestionRefresh(); KeyboardLogic.clearSuggestionCache() }
        if (ImePreferencePolicy.affectsToolbar(key)) {
            if (!prefs.bool("toolbar_clipboard")) clipboardOpen = false
            if (!prefs.bool("toolbar_ai")) { writing.close(); writing.clearReuse() }
            syncClipboardListener()
            if (activeInput && isInputViewShown) { captureClipboard(); render() }
        }
    }
    private fun isPrivateEditor(info: EditorInfo?): Boolean {
        if (info == null) return true
        val type = info.inputType
        val variation = type and InputType.TYPE_MASK_VARIATION
        val klass = type and InputType.TYPE_MASK_CLASS
        return (klass == InputType.TYPE_CLASS_TEXT && variation in listOf(InputType.TYPE_TEXT_VARIATION_PASSWORD, InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD, InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)) || (klass == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD) || (info.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING != 0)
    }
    private fun canUseClipboard() = activeInput && windowVisible && clipboardEditorReady && isInputViewShown && !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("toolbar_clipboard")
    private fun syncClipboardListener() {
        val wanted = !destroyed && prefs.bool("toolbar_clipboard") && prefs.bool("clipboard_history", false)
        if (wanted && !clipboardListening) {
            clipboardListening = runCatching { clipboard.addPrimaryClipChangedListener(clipboardListener); true }.getOrDefault(false)
        } else if (!wanted) stopClipboardListener()
    }
    private fun stopClipboardListener() {
        if (clipboardListening) { runCatching { clipboard.removePrimaryClipChangedListener(clipboardListener) }; clipboardListening = false }
    }
    override fun onWindowShown() { super.onWindowShown(); imeLifecycle.windowShown(); syncClipboardListener(); captureClipboard(); updateEmojiQuick(); refreshSuggestions() }
    override fun onWindowHidden() {
        imeLifecycle.windowHidden()
        writing.clearReuse()
        cancelCapitalizationRefresh()
        pages.cancelInteractions(); releaseEmojiPanel()
        typing.clearCorrectionState(); typing.resetLearning()
        if (clipboardOpen || writing.open || writing.applied || page == KeyboardLayoutRules.EMOJI) { writing.close(); clipboardOpen = false; page = 0; render() }
        invalidateEditorSuggestions()
        LearningPersistence.flushPending()
        super.onWindowHidden()
    }
    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        cancelCapitalizationRefresh()
        // Evaluate editor privacy even if the IME window will remain hidden.
        writing.close(); writing.clearReuse()
        typing.reset(attribute?.initialSelStart ?: -1, attribute?.initialSelEnd ?: -1)
        imeLifecycle.beginEditor(isPrivateEditor(attribute))
        pages.cancelInteractions(); releaseEmojiPanel(); invalidateEditorSuggestions()
        clipboardOpen = false
        releaseClipboardPanel()
        super.onStartInput(attribute, restarting)
        syncClipboardListener()
        if (clipboardPrivateEditor != false) captureClipboard()
    }
    private val views by lazy { KeyboardViews(this) }
    private val board get() = views.board
    private fun dp(n: Int) = views.dp(n)
    private fun row(parent: LinearLayout, horizontalPadding: Int = 0) = views.row(parent, horizontalPadding)
    override fun onCreate() {
        super.onCreate()
        keyFeedback.prepare()
        prefs.store.registerOnSharedPreferenceChangeListener(toolPrefsListener)
        syncClipboardListener()
        // Asset is bundled at build time. Load it off the UI thread, without editor data.
        val assetManager = applicationContext.assets
        val activityManager = getSystemService(ActivityManager::class.java)
        val auxiliaryLimit = AuxiliaryIndexPolicy.termLimit(activityManager?.isLowRamDevice ?: true,
            activityManager?.memoryClass ?: 0)
        Thread({
            fun notifyReady() = handler.post {
                if (!destroyed) personalDictionary.removeAutomaticErrors()
                if (!destroyed && activeInput) {
                    showSuggestions(null, emptyList())
                    refreshSuggestions()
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
                    val message = when (stage) {
                        ImeLexiconLoader.Stage.BUNDLED -> "Bases locais indisponíveis; digitação sem correção"
                        ImeLexiconLoader.Stage.FREQUENCY -> "Dicionário ampliado indisponível; usando base local"
                    }
                    android.util.Log.w("UaiTeclado", message, error)
                }
            )
        }, "uai-lexicon").apply { priority = Thread.MIN_PRIORITY; start() }
    }
    override fun onEvaluateFullscreenMode() = false
    override fun onCreateInputView(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        isMotionEventSplittingEnabled = true
        root?.let { ViewCompat.setOnApplyWindowInsetsListener(it, null); it.removeAllViews() }
        root = this
        safeInsets = AndroidXInsets.of(0, 0, 0, 0)
        ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
            // Use the insets delivered to this IME view, not a fixed navbar height
            // or the host application's IME inset (which includes this keyboard).
            safeInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars() or WindowInsetsCompat.Type.displayCutout())
            applyBoardPadding(view)
            insets
        }
        doOnAttach { ViewCompat.requestApplyInsets(it) }
        render()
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
        super.onStartInputView(info, restarting)
        cancelCapitalizationRefresh()
        writing.close()
        imeLifecycle.startInputView(isPrivateEditor(info))
        typing.ensureSelection(info?.initialSelStart ?: -1, info?.initialSelEnd ?: -1)
        cancelSuggestionRefresh()
        KeyboardLogic.clearSuggestionCache()
        clipboardOpen = false
        page = KeyboardLayoutRules.pageFor(0, KeyboardEditorLayout.field(info), prefs.bool("toolbar_emoji"))
        caps = false; lastShift = 0; shift = shouldCapitalize(); render()
        root?.let { ViewCompat.requestApplyInsets(it) }
        syncClipboardListener()
        captureClipboard()
    }
    private fun clearInputState() {
        cancelCapitalizationRefresh()
        writing.close(); writing.clearReuse()
        typing.reset()
        imeLifecycle.finishInput()
        clipboardOpen = false; releaseClipboardPanel()
        pages.cancelInteractions(); releaseEmojiPanel()
        invalidateEditorSuggestions()
        LearningPersistence.flushPending()
    }
    override fun onFinishInputView(finishingInput: Boolean) { clearInputState(); super.onFinishInputView(finishingInput) }
    override fun onFinishInput() { clearInputState(); super.onFinishInput() }
    override fun onDestroy() {
        imeLifecycle.destroy()
        stopClipboardListener()
        prefs.store.unregisterOnSharedPreferenceChangeListener(toolPrefsListener)
        clearInputState()
        writing.destroy()
        suggestionWorker.close(); suggestionExecutor.shutdownNow()
        handler.removeCallbacksAndMessages(null)
        root?.let { ViewCompat.setOnApplyWindowInsetsListener(it, null); it.removeAllViews() }
        root = null; suggestionStrip = null; resetQuickEmojiViews(); pages.release()
        keyFeedback.release()
        super.onDestroy()
    }
    override fun onUpdateSelection(oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        val changed = CapitalizationRules.selectionChanged(typing.cursorStart, typing.cursorEnd, newSelStart, newSelEnd)
        val refresh = SelectionRefreshRules.needsRefresh(typing.cursorStart, typing.cursorEnd,
            oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        typing.updateSelection(newSelStart, newSelEnd)
        writing.selectionChanged(newSelStart,newSelEnd)
        // Acknowledgements of our own edits do not trigger another capitalization query.
        if (changed) deferCapitalizationRefresh()
        if (refresh) refreshSuggestions()
    }
    private fun capitalizationFlags(): Int {
        if (privateField || !prefs.bool("capitalization")) return 0
        val flags = currentInputEditorInfo?.inputType ?: 0
        if (flags and InputType.TYPE_MASK_CLASS != InputType.TYPE_CLASS_TEXT) return 0
        return flags and (InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or InputType.TYPE_TEXT_FLAG_CAP_WORDS or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS)
    }
    private fun shouldCapitalize(): Boolean {
        val requested = capitalizationFlags()
        return requested != 0 && try { (currentInputConnection?.getCursorCapsMode(requested) ?: 0) != 0 } catch (_: RuntimeException) { false }
    }
    private val keyFeedback by lazy { KeyboardFeedback(this, prefs) }
    private fun feedback(v: View) = keyFeedback.perform(v)
    private var clipboardPanel: ClipboardPanel? = null
    private val emojiStore by lazy { EmojiStore(this) }
    private var emojiPanel: EmojiPanel? = null
    private var emojiQuickRow: LinearLayout? = null
    private var quickGlyphs = emptyList<String>()
    private val quickEmojiViews = mutableListOf<android.widget.TextView>()
    private var quickBase: List<String>? = null
    private fun releaseEmojiPanel() {
        emojiPanel?.release()
        emojiPanel = null
    }
    private fun releaseClipboardPanel() {
        clipboardPanel?.release()
        clipboardPanel = null
    }
    private fun resetQuickEmojiViews() {
        emojiQuickRow = null
        quickEmojiViews.clear()
        quickGlyphs = emptyList()
        quickBase = null
    }
    private fun emojiPersonal() = !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("emoji_history", true)
    private fun emojiAllowed() = activeInput && windowVisible && !destroyed && !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("toolbar_emoji") && KeyboardEditorLayout.field(currentInputEditorInfo) == KeyboardLayoutRules.Field.TEXT
    private fun insertEmoji(glyph: String) {
        if (!emojiAllowed() || !EmojiCatalog.valid(glyph)) return
        if (writing.cancelQuick()) render()
        if (writing.dismissUndo()) render()
        if (typing.paste(editorPort(), glyph) && emojiPersonal()) { emojiStore.record(glyph); quickBase = null }
        updateEmojiQuick(); updateCapitalization(); refreshSuggestions()
    }
    private fun updateEmojiQuick(context: KeyboardLogic.SuggestionContext? = null) {
        val row = emojiQuickRow ?: return
        if (!emojiAllowed()) { row.visibility = View.GONE; quickGlyphs = emptyList(); return }
        val suggested = if (prefs.bool("emoji_context", false) && allowsLanguageTools(currentInputEditorInfo))
            EmojiCatalog.contextual(context?.let { it.prefix.ifBlank { it.previous.lastOrNull().orEmpty() } }.orEmpty()) else emptyList()
        val base = quickBase ?: (if (emojiPersonal()) emojiStore.quick() else EmojiCatalog.defaults).also { quickBase = it }
        val glyphs = (suggested + base).distinct().take(8)
        if (glyphs == quickGlyphs) return
        quickGlyphs = glyphs; row.visibility = View.VISIBLE
        if (quickEmojiViews.isEmpty()) repeat(8) { index ->
            val slot = views.label("", 21f, views.panelColor).apply {
                var pressedGlyph: String? = null
                setOnTouchListener { _, event ->
                    when (event.actionMasked) {
                        android.view.MotionEvent.ACTION_DOWN -> pressedGlyph = quickGlyphs.getOrNull(index)
                        android.view.MotionEvent.ACTION_CANCEL -> pressedGlyph = null
                    }
                    false
                }
                setOnClickListener {
                    val current = quickGlyphs.getOrNull(index)
                    val expected = pressedGlyph; pressedGlyph = null
                    if (isAttachedToWindow && page == 0 && current != null && (expected == null || expected == current)) insertEmoji(current)
                }
            }
            quickEmojiViews.add(slot)
            row.addView(slot, LinearLayout.LayoutParams(0, dp(34), 1f))
        }
        quickEmojiViews.forEachIndexed { index, slot ->
            val glyph = glyphs.getOrNull(index)
            val label = glyph.orEmpty()
            if (slot.text.toString() != label) {
                slot.cancelPendingInputEvents()
                slot.text = label
                slot.contentDescription = glyph?.let { "Inserir $it" }
            }
            val visibility = if (glyph == null) View.GONE else View.VISIBLE
            if (slot.visibility != visibility) slot.visibility = visibility
        }
    }
    private val pages by lazy { KeyboardPages(this, prefs, views, handler,
        { activeInput && windowVisible && !destroyed }, { !privateField && prefs.bool("preview") },
        ::feedback, ::commit, ::erase, ::toggleShift, ::switchPage, ::enter) }
    private fun toggleShift() {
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
        invalidateVisibleSuggestions()
        return typing.pasteCurrent { connection.performContextMenuAction(android.R.id.paste) }
    }
    private fun quickPaste() {
        if (!canUseClipboard() || destroyed) return
        val panelWasOpen = writing.open || writing.applied || clipboardOpen
        writing.close(); clipboardOpen = false
        val requested = pasteCurrent()
        if (panelWasOpen) render()
        updateCapitalization(); refreshSuggestions()
        if (!requested) android.widget.Toast.makeText(this, "O campo não aceitou a solicitação de colagem.", android.widget.Toast.LENGTH_SHORT).show()
    }
    private fun closeClipboard(pasted: Boolean) {
        clipboardOpen = false; render()
        if (pasted) { updateCapitalization(); refreshSuggestions() }
    }
    private fun switchPage(next: Int) {
        cancelCapitalizationRefresh()
        writing.close()
        page = KeyboardLayoutRules.pageFor(next, KeyboardEditorLayout.field(currentInputEditorInfo), prefs.bool("toolbar_emoji"))
        if (page == 0 && !caps) shift = shouldCapitalize()
        render()
    }
    private fun render() {
        val base = root ?: return
        if (clipboardOpen || writing.panelVisible || page != 0) cancelCapitalizationRefresh()
        cancelSuggestionRefresh()
        pages.release()
        releaseEmojiPanel()
        resetQuickEmojiViews()
        base.removeAllViews()
        base.setBackgroundColor(board)
        applyBoardPadding(base)
        suggestionStrip = null
        resetShownSuggestions()
        releaseClipboardPanel()
        page = KeyboardLayoutRules.pageFor(page, KeyboardEditorLayout.field(currentInputEditorInfo), prefs.bool("toolbar_emoji"))
        if ((writing.open || writing.applied) && !canUseWriting()) writing.close()
        if (clipboardOpen && !canUseClipboard()) clipboardOpen = false
        val height = KeyboardGeometry.panelHeight(dp(prefs.height()), dp(KeyboardGeometry.KEY_MARGIN_Y),
            if (page == 0 && canSuggest()) dp(KeyboardGeometry.SUGGESTION_HEIGHT) else 0)
        if (writing.panelVisible) {
            WritingPanel(this,views).render(base,height,writing,::closeWriting,::openGeminiSettings)
            return
        }
        if (clipboardOpen) {
            clipboardPanel = ClipboardPanel(this, views, handler, clipboardHistory,
                { clipboardOpen && canUseClipboard() }, { ClipboardHistory.readCurrent(clipboard) }, ::closeClipboard,
                ::pasteCurrent,
                { typing.paste(editorPort(), it) }).also { it.render(base, height) }
            return
        }
        if (page == KeyboardLayoutRules.EMOJI && (privateField || isPrivateEditor(currentInputEditorInfo))) page = 0
        renderTools(base)
        if (page == KeyboardLayoutRules.EMOJI) {
            emojiPanel = EmojiPanel(this, views, emojiStore, ::emojiAllowed, ::emojiPersonal, ::insertEmoji, ::erase) { switchPage(0) }
                .also { it.render(base, height) }
            return
        }
        if (page == 0 && !privateField && prefs.bool("toolbar_emoji") && prefs.bool("emoji_quick", false) && KeyboardEditorLayout.field(currentInputEditorInfo) == KeyboardLayoutRules.Field.TEXT) {
            emojiQuickRow = row(base); updateEmojiQuick()
        }
        if(writing.applied) {
            WritingPanel(this,views).renderUndo(base,writing::undo, { writing.dismissUndo(); render() })
        } else if(canSuggest() && page == 0) {
            suggestionStrip = SuggestionStrip(this, views, row(base).apply { minimumHeight = dp(KeyboardGeometry.SUGGESTION_HEIGHT) }, ::acceptSuggestion); refreshSuggestions()
        }
        pages.render(base, page, shift, caps, KeyboardEditorLayout.enter(currentInputEditorInfo), KeyboardEditorLayout.restrictedRows(currentInputEditorInfo))
    }
    private val toolbar by lazy { KeyboardToolbar(this, views) }
    private fun renderTools(base: LinearLayout) {
        val textField = KeyboardEditorLayout.field(currentInputEditorInfo) == KeyboardLayoutRules.Field.TEXT
        val state = KeyboardToolbarState(
            ai = textField && currentInputEditorInfo?.packageName != packageName && allowsLanguageTools(currentInputEditorInfo) && prefs.bool("toolbar_ai"),
            paste = !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("toolbar_clipboard"),
            emoji = textField && !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("toolbar_emoji"),
            clipboard = prefs.bool("toolbar_clipboard"),
            settings = prefs.bool("toolbar_settings"),
            clipboardOpen = clipboardOpen,
            emojiOpen = page == KeyboardLayoutRules.EMOJI && !clipboardOpen && !writing.panelVisible,
            aiOpen = writing.panelVisible,
            aiBusy = writing.quickActive && writing.busy,
            quickCorrection = prefs.bool(QuickWritingRules.PREF, QuickWritingRules.DEFAULT_ENABLED),
            showLabels = prefs.bool(KeyboardGeometry.TOOL_LABELS_PREF)
        )
        toolbar.render(base, state,
            onAi = ::toggleWriting,
            onAiLong = ::openFullWriting,
            onTranslate = { openWriting(WritingEntry.TRANSLATE) },
            onImprove = { openWriting(WritingEntry.IMPROVE_MENU) },
            onPaste = ::quickPaste,
            onEmoji = { if (emojiAllowed()) { clipboardOpen = false; switchPage(if (page == KeyboardLayoutRules.EMOJI) 0 else KeyboardLayoutRules.EMOJI) } },
            onClipboard = { if (canUseClipboard()) {
                writing.close(); typing.clearCorrectionState(); typing.resetLearning(); if (!clipboardOpen) captureClipboard(); clipboardOpen = !clipboardOpen; render()
            } },
            onSettings = { closeWriting(); startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) })
    }
    private fun erase() {
        if (writing.cancelQuick()) render()
        if (writing.dismissUndo()) render()
        typing.erase(editorPort(), privateField, canAutoCorrect(),
            rejected = if (frequencyAllowed()) frequency::reject else null)
        updateCapitalization(); refreshSuggestions()
    }
    private fun commit(text: String) {
        if (writing.cancelQuick()) render()
        if (writing.dismissUndo()) render()
        val previousStart = typing.cursorStart
        val previousEnd = typing.cursorEnd
        typing.commit(editorPort(), text, if (AutoCorrection.isBoundary(text)) activeCorrectionOptions() else null, ::readySuggestions,
            learn = if (canLearnWord()) ::observeTypedWord else null,
            learnContext = if (frequencyAllowed() && frequency.contextEnabled()) frequency::observeContext else null,
            learnPhrase = if (phraseAllowed()) phrases::observe else null,
            smartPunctuation = activeInput && !privateField && allowsLanguageTools(currentInputEditorInfo) && prefs.bool("smart_punctuation"),
            doubleSpace = prefs.bool("double_space_period"))
        updateCapitalizationAfterCommit(text, previousStart, previousEnd); refreshSuggestions()
    }
    private fun setAutomaticShift(next: Boolean) {
        if (shift != next) { shift = next; pages.updateCase(shift, caps) }
    }
    private fun updateCapitalizationAfterCommit(text: String, previousStart: Int, previousEnd: Int) {
        cancelCapitalizationRefresh()
        if (page != 0 || caps) return
        val flags = capitalizationFlags()
        if (CapitalizationRules.canInferLowercase(text, previousStart, previousEnd, typing.cursorStart, typing.cursorEnd,
                flags and (InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or InputType.TYPE_TEXT_FLAG_CAP_WORDS) != 0,
                flags and InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS != 0)) {
            setAutomaticShift(false)
            // The editor remains authoritative: reconcile after a brief pause without retaining text.
            deferCapitalizationRefresh()
        } else setAutomaticShift(shouldCapitalize())
    }
    private fun updateCapitalization() {
        cancelCapitalizationRefresh()
        if (page != 0 || caps) return
        setAutomaticShift(shouldCapitalize())
    }
    private fun readEditorSnapshot(): TypingController.EditorSnapshot? {
        if (!canSuggest()) return null
        return typing.snapshot(editorPort(), personalEnabled() && !searchField(), addressField(), searchField(), phraseAllowed())
    }
    /** Clear the currently displayed result and invalidate any queued worker result. */
    private fun invalidateVisibleSuggestions() {
        cancelSuggestionRefresh()
        showSuggestions(null, emptyList())
    }
    /** Used at editor boundaries, where the shared linguistic cache also expires. */
    private fun invalidateEditorSuggestions() {
        invalidateVisibleSuggestions()
        KeyboardLogic.clearSuggestionCache()
    }
    /** Render replaces the strip; do not update a detached view. */
    private fun resetShownSuggestions() {
        shownContext = null
        shownWords = emptyList()
        shownLinguisticWords = emptyList()
        shownAddWord = null
    }
    private fun cancelSuggestionRefresh() {
        handler.removeCallbacks(suggestionRefresh)
        refreshPending = false
        suggestionWorker.invalidate()
    }
    // Fixed 40 ms window coalesces commit/selection callbacks without postponing indefinitely.
    private fun refreshSuggestions() {
        if (!activeInput || !windowVisible || suggestionStrip == null) return
        suggestionWorker.invalidate()
        if (refreshPending) return
        refreshPending = true
        handler.postDelayed(suggestionRefresh, 40L)
    }
    private fun showSuggestions(context: KeyboardLogic.SuggestionContext?, words: List<String>, linguistic: List<String> = words, addWord: String? = null) {
        shownLinguisticWords = linguistic
        if (shownContext == context && shownWords == words && shownAddWord == addWord) return
        shownContext = context; shownWords = words; shownAddWord = addWord
        suggestionStrip?.show(words, addWord)
    }
    private fun refreshSuggestionsNow() {
        if (!activeInput || !windowVisible || !isInputViewShown || suggestionStrip == null) return
        if (!canSuggest()) {
            showSuggestions(null, emptyList()); return
        }
        if (!BundledLexicons.ready) { showSuggestions(null, emptyList()); return }
        val context = readEditorSnapshot()?.context
        updateEmojiQuick(context)
        if (context == null) showSuggestions(null, emptyList())
        else if (context != shownContext) {
            // Do not leave a previous word tappable while the worker is busy.
            showSuggestions(null, emptyList())
            val request = SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(),
                if (personalEnabled() && !searchField()) personalDictionary.suggestionIndex() else null,
                if (frequencyAllowed()) frequency.index() else null,
                if (frequencyAllowed() && !context.personalOnly && !personalDictionary.protects(context.prefix))
                    frequency.suggestion(context.prefix) else null,
                if (frequencyAllowed()) frequency.contextIndex() else null,
                if (phraseAllowed()) phrases.index() else null, allowAddWord = manualWordAllowed())
            suggestionWorker.submit(request) { result ->
                if (activeInput && windowVisible && isInputViewShown && canSuggest() &&
                    suggestionStrip != null && request.cacheEpoch == KeyboardLogic.suggestionCacheEpoch()) {
                    showSuggestions(context, result.words, result.automatic, result.addWord)
                }
            }
        }
    }
    private fun acceptSuggestion(index: Int) {
        val context = shownContext ?: return
        val word = shownWords.getOrNull(index) ?: return
        val quickCancelled = writing.cancelQuick()
        if (canSuggest()) {
            val editor = editorPort()
            val typed = if (frequencyAllowed() && !context.personalOnly && !addressField())
                runCatching { typing.learningCandidate(editor) }.getOrNull()?.takeIf { it == context.prefix } else null
            val add = word == shownAddWord && word == context.prefix && manualWordAllowed()
            if (typing.acceptSuggestion(editor, context, word, personalEnabled() && !searchField(), addressField(), searchField(), phraseAllowed())) {
                if (add && manualWordAllowed()) {
                    val saved = personalDictionary.add(word)
                    android.widget.Toast.makeText(this, if (saved) "Palavra adicionada ao dicionário" else "Palavra já salva ou limite do dicionário atingido", android.widget.Toast.LENGTH_SHORT).show()
                } else if (typed != null && frequencyAllowed() && !context.phraseOnly && !word.contains(' ')) frequency.observeChoice(typed, word)
            }
        }
        if (quickCancelled) render()
        showSuggestions(null, emptyList())
        updateCapitalization(); refreshSuggestions()
    }
    private fun enter() {
        if (writing.cancelQuick()) render()
        cancelCapitalizationRefresh()
        if (writing.dismissUndo()) render()
        try { enterInternal() } catch (_: RuntimeException) {
            // The editor may already have consumed part of the operation. Do not retry.
            typing.reset(); refreshSuggestions()
        }
    }
    private fun enterInternal() {
        typing.clearCorrectionUndo()
        val action = KeyboardEditorLayout.enter(currentInputEditorInfo).action
        if (action != null) {
            val candidate = if (canLearnWord()) typing.learningCandidate(editorPort()) else null
            val phrase = if (phraseAllowed()) typing.phraseCandidate(editorPort()) else null
            var replacement = phrase?.lastOrNull()
            val corrected = typing.correctBoundary(editorPort(), "", activeCorrectionOptions(), ::readySuggestions) { change ->
                replacement = change.replacement.takeIf { change.original == phrase?.lastOrNull() }
            }
            val completedPhrase = if (phrase != null) typing.finishPhraseForAction(editorPort(), phrase, replacement) else null
            if (corrected) typing.resetLearning()
            val handled = currentInputConnection?.performEditorAction(action) == true
            typing.clearCorrectionState(); typing.resetLearning()
            if (handled && !corrected && candidate != null) observeTypedWord(candidate)
            if (handled && completedPhrase != null && phraseAllowed()) phrases.observe(completedPhrase)
            if (!handled) refreshSuggestions()
            return // Do not insert a newline or retry an explicitly requested action.
        }
        if (KeyboardEditorLayout.field(currentInputEditorInfo) != KeyboardLayoutRules.Field.TEXT) {
            // Restricted fields cannot accept a literal newline; let the editor handle Enter.
            sendDownUpKeyEvents(android.view.KeyEvent.KEYCODE_ENTER)
        } else commit("\n")
    }
}
