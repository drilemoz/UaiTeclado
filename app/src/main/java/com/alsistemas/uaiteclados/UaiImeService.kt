package com.alsistemas.uaiteclados

import android.content.Intent
import android.content.ClipboardManager
import android.content.ComponentName
import android.provider.Settings
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.InputType
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.Toast
import android.widget.PopupWindow
import android.widget.TextView
import android.media.AudioManager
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
    private var suggestionBar: LinearLayout? = null
    private val suggestionViews = mutableListOf<TextView>()
    private val suggestionDividers = mutableListOf<View>()
    private var shownContext: KeyboardLogic.SuggestionContext? = null
    private var shownWords: List<String> = emptyList()
    private val letterViews = mutableListOf<Pair<Char, TextView>>()
    private var shiftKey: TextView? = null
    private var activeInput = false
    private var windowVisible = false
    private var destroyed = false
    private var refreshPending = false
    private data class SuggestionRequest(val context: KeyboardLogic.SuggestionContext, val cacheEpoch: Long)
    private val suggestionExecutor = java.util.concurrent.Executors.newSingleThreadExecutor { task ->
        Thread(task, "uai-suggestions").apply { priority = Thread.NORM_PRIORITY - 1 }
    }
    private val suggestionWorker = LatestSuggestionWorker<SuggestionRequest, List<String>>(
        suggestionExecutor, { task -> handler.post { task() } },
        { request -> KeyboardLogic.suggestions(request.context, request.cacheEpoch) }
    )
    private val suggestionRefresh = Runnable {
        refreshPending = false
        if (activeInput) refreshSuggestionsNow()
    }
    private var previewLabel: TextView? = null
    private var shift = false
    private var caps = false
    private var lastShift = 0L
    private var page = 0
    private var privateField = false
    private var correctionUndo: AutoCorrection.Undo? = null
    private var undoSelection = -1
    private var restoredWord: AutoCorrection.Undo? = null
    private var restoredSelection = -1
    private var cursorStart = -1
    private var cursorEnd = -1
    private fun clearCorrectionUndo() { correctionUndo = null; undoSelection = -1 }
    private fun clearRestoredWord() { restoredWord = null; restoredSelection = -1 }
    private fun clearCorrectionState() { clearCorrectionUndo(); clearRestoredWord() }
    private fun trackCommit(removed: Int, inserted: Int) {
        if (cursorStart >= 0 && cursorEnd >= 0) {
            val end = (minOf(cursorStart, cursorEnd) - removed + inserted).coerceAtLeast(0)
            cursorStart = end; cursorEnd = end
        }
    }
    private fun canAutoCorrect(): Boolean {
        val info = currentInputEditorInfo ?: return false
        val type = info.inputType
        if (!activeInput || privateField || isPrivateEditor(info) || !prefs.bool("autocorrect")) return false
        if (type and InputType.TYPE_MASK_CLASS != InputType.TYPE_CLASS_TEXT ||
            type and (InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or InputType.TYPE_TEXT_FLAG_AUTO_COMPLETE) != 0) return false
        return (type and InputType.TYPE_MASK_VARIATION) in listOf(
            InputType.TYPE_TEXT_VARIATION_NORMAL, InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE,
            InputType.TYPE_TEXT_VARIATION_LONG_MESSAGE, InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT,
            InputType.TYPE_TEXT_VARIATION_EMAIL_SUBJECT)
    }
    private fun correctionOptions() = AutoCorrection.Options(prefs.bool("autocorrect"),
        prefs.bool("autocorrect_accents"), prefs.bool("autocorrect_spelling"),
        prefs.store.getString("autocorrect_level", "balanced") ?: "balanced")
    // Returns true only when we consumed the delimiter in an attempted correction.
    private fun correctBoundary(separator: String): Boolean {
        if (!canAutoCorrect() || (separator.isNotEmpty() && !AutoCorrection.isBoundary(separator))) return false
        val ic = currentInputConnection ?: return false
        if (cursorStart < 0 || cursorStart != cursorEnd || !ic.getSelectedText(0).isNullOrEmpty()) return false
        val before = ic.getTextBeforeCursor(96, 0)?.toString() ?: return false
        val after = ic.getTextAfterCursor(24, 0)?.toString() ?: return false
        val restored = restoredWord
        if (restored != null && cursorStart == restoredSelection && cursorEnd == restoredSelection &&
            restored.matches(before, after, false)) { clearRestoredWord(); return false }
        clearRestoredWord()
        val context = if (shownWords.isNotEmpty()) KeyboardLogic.suggestionContext(before) else null
        val ready = if (context != null && context == shownContext) shownWords else emptyList()
        val change = AutoCorrection.decide(before, after, correctionOptions(), ready, separator = separator) ?: return false
        ic.beginBatchEdit()
        try {
            if (!ic.deleteSurroundingText(change.original.length, 0)) return false
            if (ic.commitText(change.replacement + separator, 1)) {
                trackCommit(change.original.length, change.replacement.length + separator.length)
                if (separator.isNotEmpty() && cursorStart >= 0) {
                    correctionUndo = change.undo(separator); undoSelection = cursorStart
                }
            } else {
                // Best-effort recovery for editors that reject commit after accepting deletion.
                if (ic.commitText(change.original + separator, 1)) trackCommit(change.original.length, change.original.length + separator.length)
                else { cursorStart = -1; cursorEnd = -1 }
            }
            return true
        } finally { ic.endBatchEdit() }
    }
    private fun undoCorrection(): Boolean {
        val undo = correctionUndo ?: return false
        val expected = undoSelection
        clearCorrectionUndo()
        val ic = currentInputConnection ?: return false
        if (!canAutoCorrect() || expected < 0 || cursorStart != expected || cursorEnd != expected) return false
        if (!undo.matches(ic.getTextBeforeCursor(96, 0)?.toString(), ic.getTextAfterCursor(24, 0)?.toString(),
                !ic.getSelectedText(0).isNullOrEmpty())) return false
        ic.beginBatchEdit()
        try {
            if (!ic.deleteSurroundingText(undo.deleteLength, 0)) return false
            if (ic.commitText(undo.original, 1)) {
                trackCommit(undo.deleteLength, undo.original.length)
                restoredWord = AutoCorrection.Undo(undo.original, undo.expectedBefore.dropLast(undo.deleteLength) + undo.original, undo.expectedAfter, undo.original.length)
                restoredSelection = cursorStart
            }
            else { ic.commitText(undo.expectedBefore.takeLast(undo.deleteLength), 1); cursorStart = -1; cursorEnd = -1 }
            return true
        } finally { ic.endBatchEdit() }
    }
    private var clipboardOpen = false
    private var clipboardEditorReady = false
    // Retain the last known editor privacy state even when its keyboard is hidden.
    private var clipboardPrivateEditor = false
    private val clipboard by lazy { getSystemService(CLIPBOARD_SERVICE) as ClipboardManager }
    private val clipboardHistory by lazy { ClipboardHistory.get(this) }
    private var clipboardListening = false
    private var clipboardList: LinearLayout? = null
    private val clipboardExpiry = Runnable { refreshClipboardList() }
    private val clipboardListener = ClipboardManager.OnPrimaryClipChangedListener { captureClipboard() }
    private fun isDefaultIme(): Boolean = runCatching {
        val id = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        id != null && ComponentName.unflattenFromString(id) == ComponentName(this, UaiImeService::class.java)
    }.getOrDefault(false)
    private fun captureClipboard() {
        if (!ClipboardCaptureRules.allowed(prefs.bool("clipboard_history", false), prefs.bool("toolbar_clipboard"),
                isDefaultIme(), clipboardPrivateEditor, destroyed)) return
        if (clipboardHistory.captureCurrent(clipboard) && clipboardOpen) refreshClipboardList()
    }
    private val toolPrefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key?.startsWith("autocorrect") == true) clearCorrectionState()
        if (key == "clipboard_history" && !prefs.bool("clipboard_history", false)) clipboardHistory.clear()
        if (key == "suggestions" && !prefs.bool("suggestions")) { cancelSuggestionRefresh(); KeyboardLogic.clearSuggestionCache() }
        if (key in setOf("toolbar_language", "toolbar_clipboard", "toolbar_settings", "clipboard_history", "suggestions")) {
            if (!prefs.bool("toolbar_clipboard")) clipboardOpen = false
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
    private fun canUseClipboard() = activeInput && clipboardEditorReady && isInputViewShown && !privateField && !isPrivateEditor(currentInputEditorInfo) && prefs.bool("toolbar_clipboard")
    private fun syncClipboardListener() {
        val wanted = !destroyed && prefs.bool("toolbar_clipboard") && prefs.bool("clipboard_history", false)
        if (wanted && !clipboardListening) {
            clipboardListening = runCatching { clipboard.addPrimaryClipChangedListener(clipboardListener); true }.getOrDefault(false)
        } else if (!wanted) stopClipboardListener()
    }
    private fun stopClipboardListener() {
        if (clipboardListening) { runCatching { clipboard.removePrimaryClipChangedListener(clipboardListener) }; clipboardListening = false }
    }
    override fun onWindowShown() { super.onWindowShown(); windowVisible = true; syncClipboardListener(); captureClipboard(); refreshSuggestions() }
    override fun onWindowHidden() {
        windowVisible = false
        clearCorrectionState()
        if (clipboardOpen) { clipboardOpen = false; render() }
        cancelSuggestionRefresh(); showSuggestions(null, emptyList()); KeyboardLogic.clearSuggestionCache()
        super.onWindowHidden()
    }
    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        // Evaluate editor privacy even if the IME window will remain hidden.
        clearCorrectionState(); cursorStart = attribute?.initialSelStart ?: -1; cursorEnd = attribute?.initialSelEnd ?: -1
        activeInput = false; cancelSuggestionRefresh(); showSuggestions(null, emptyList()); KeyboardLogic.clearSuggestionCache()
        clipboardPrivateEditor = isPrivateEditor(attribute); clipboardEditorReady = false; clipboardOpen = false
        clipboardList?.removeAllViews(); handler.removeCallbacks(clipboardExpiry)
        super.onStartInput(attribute, restarting)
        syncClipboardListener()
    }
    private var popup: PopupWindow? = null
    private var preview: PopupWindow? = null
    private val dark get() = prefs.dark()
    private val ink get() = if(dark) 0xFFF5F5F7.toInt() else 0xFF17181C.toInt()
    private val board get() = if(dark) 0xFF292A2D.toInt() else 0xFFD1D3DA.toInt()
    private val keyColor get() = if(dark) 0xFF515256.toInt() else Color.WHITE
    private val specialColor get() = if(dark) 0xFF3A3B40.toInt() else 0xFFAAB0BB.toInt()
    private fun dp(n: Int) = (n * resources.displayMetrics.density + .5f).toInt()
    private fun rounded(color: Int, radius: Int = 6) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    override fun onCreate() {
        super.onCreate()
        prefs.store.registerOnSharedPreferenceChangeListener(toolPrefsListener)
        syncClipboardListener()
        // Asset is bundled at build time. Load it off the UI thread, without editor data.
        val assetManager = applicationContext.assets
        Thread({
            val count = try {
                assetManager.open("lexicon/pt_br.tsv").reader(Charsets.UTF_8).use {
                    KeyboardLogic.installFrequencyDictionary(it)
                }
            } catch (e: java.io.IOException) {
                android.util.Log.w("UaiTeclados", "Dicionário ampliado indisponível; usando base local", e)
                0
            }
            if (count > 0) handler.post {
                if (!destroyed && activeInput) {
                    // Invalidate the displayed prefix, not the current editor selection.
                    showSuggestions(null, emptyList())
                    refreshSuggestions()
                }
            }
        }, "uai-lexicon").apply { priority = Thread.MIN_PRIORITY; start() }
    }
    override fun onEvaluateFullscreenMode() = false
    override fun onCreateInputView(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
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
        activeInput = true
        if (cursorStart < 0 || cursorEnd < 0) { cursorStart = info?.initialSelStart ?: -1; cursorEnd = info?.initialSelEnd ?: -1 }
        cancelSuggestionRefresh()
        KeyboardLogic.clearSuggestionCache()
        val type = info?.inputType ?: 0
        val klass = type and InputType.TYPE_MASK_CLASS
        privateField = isPrivateEditor(info)
        clipboardPrivateEditor = privateField
        clipboardEditorReady = true
        clipboardOpen = false
        page = if(klass in listOf(InputType.TYPE_CLASS_NUMBER, InputType.TYPE_CLASS_PHONE, InputType.TYPE_CLASS_DATETIME)) 1 else 0
        caps = false; lastShift = 0; shift = shouldCapitalize(); render()
        root?.let { ViewCompat.requestApplyInsets(it) }
        syncClipboardListener()
        captureClipboard()
    }
    private fun clearInputState() {
        clearCorrectionState(); cursorStart = -1; cursorEnd = -1
        activeInput = false
        clipboardEditorReady = false; clipboardOpen = false; clipboardList = null
        handler.removeCallbacksAndMessages(null)
        cancelSuggestionRefresh()
        closePopups()
        showSuggestions(null, emptyList())
        KeyboardLogic.clearSuggestionCache()
    }
    override fun onFinishInputView(finishingInput: Boolean) { clearInputState(); super.onFinishInputView(finishingInput) }
    override fun onFinishInput() { clearInputState(); super.onFinishInput() }
    override fun onDestroy() { destroyed = true; stopClipboardListener(); prefs.store.unregisterOnSharedPreferenceChangeListener(toolPrefsListener); clearInputState(); suggestionWorker.close(); suggestionExecutor.shutdownNow(); super.onDestroy() }
    override fun onUpdateSelection(oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        if (correctionUndo != null && (newSelStart != undoSelection || newSelEnd != undoSelection)) clearCorrectionUndo()
        if (restoredWord != null && (newSelStart != restoredSelection || newSelEnd != restoredSelection)) clearRestoredWord()
        cursorStart = newSelStart; cursorEnd = newSelEnd
        refreshSuggestions()
    }
    private fun shouldCapitalize(): Boolean {
        if(privateField || !prefs.bool("capitalization")) return false
        val flags = currentInputEditorInfo?.inputType ?: 0
        val requested = flags and (InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or InputType.TYPE_TEXT_FLAG_CAP_WORDS or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS)
        return requested != 0 && (currentInputConnection?.getCursorCapsMode(requested) ?: 0) != 0
    }
    private fun closePopups() { popup?.dismiss(); popup = null; preview?.dismiss(); preview = null; previewLabel = null }
    private fun row(parent: LinearLayout, horizontalPadding: Int = 0) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(dp(horizontalPadding), 0, dp(horizontalPadding), 0)
        parent.addView(this, LinearLayout.LayoutParams(-1, -2))
    }
    private fun label(text: String, size: Float, backgroundColor: Int) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(ink); gravity = Gravity.CENTER; includeFontPadding = false
        typeface = Typeface.create("sans-serif", Typeface.NORMAL); background = rounded(backgroundColor); isClickable = true
        minHeight = 0; minimumWidth = 0; elevation = dp(1).toFloat()
    }
    private fun feedback(v: View) {
        if(prefs.bool("vibration")) v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        if(prefs.bool("sound", false)) (getSystemService(AUDIO_SERVICE) as AudioManager).playSoundEffect(AudioManager.FX_KEY_CLICK, 0.35f)
    }
    private fun key(parent: LinearLayout, text: String, weight: Float = 1f, special: Boolean = false, size: Float = if(special) 15f else 23f, action: () -> Unit): TextView {
        val v = label(text, size, if(special) specialColor else keyColor)
        v.contentDescription = when(text) { "⌫" -> "Apagar"; "⇧", "⬆" -> "Maiúsculas"; "↵" -> "Retorno"; "☺" -> "Emojis"; "🌐" -> "Trocar teclado"; "⚙" -> "Ajustes"; else -> text }
        parent.addView(v, LinearLayout.LayoutParams(0, dp(prefs.height()), weight).apply { setMargins(dp(2), dp(3), dp(2), dp(3)) })
        v.setOnClickListener { feedback(v); action() }
        return v
    }
    private fun switchPage(next: Int) {
        page = next
        if (page == 0 && !caps) shift = shouldCapitalize()
        render()
    }
    private fun render() {
        val base = root ?: return
        cancelSuggestionRefresh()
        closePopups(); base.removeAllViews(); base.setBackgroundColor(board); applyBoardPadding(base); suggestionBar = null
        suggestionViews.clear(); suggestionDividers.clear(); letterViews.clear(); shiftKey = null
        shownContext = null; shownWords = emptyList()
        handler.removeCallbacks(clipboardExpiry); clipboardList = null
        if (clipboardOpen && !canUseClipboard()) clipboardOpen = false
        if (clipboardOpen) {
            renderClipboard(base)
            renderTools(base)
            return
        }
        if(prefs.bool("suggestions") && !privateField && page == 0) {
            suggestionBar = row(base).apply { minimumHeight = dp(37) }; createSuggestionViews(); refreshSuggestions()
        }
        when(page) {
            0 -> {
                KeyboardLogic.letters.forEachIndexed { index, letters ->
                    val r = row(base, if(index == 1) 16 else 0)
                    if(index == 2) shiftKey = key(r, if(caps || shift) "⬆" else "⇧", 1.35f, true, 24f) { val now = SystemClock.elapsedRealtime(); if(now - lastShift < 350 && lastShift != 0L) { caps = true; shift = true } else { shift = !shift; caps = false }; lastShift = now; updateCase() }
                    letters.forEach { c -> letterKey(r, if(shift || caps) c.uppercaseChar().toString() else c.toString(), c) }
                    if(index == 2) deleteKey(r)
                }
            }
            1, 2 -> {
                val rows = if(page == 1) listOf("1234567890", "-/:;()$&@\"", ".,?!'") else listOf("[]{}#%^*+=", "_\\|~<>€£¥•", ".,?!'")
                rows.forEachIndexed { i, line -> val r = row(base); if(i == 2) key(r, if(page == 1) "#+=" else "123", 1.5f, true) { page = if(page == 1) 2 else 1; render() }; line.forEach { c -> letterKey(r, c.toString(), null) }; if(i == 2) deleteKey(r) }
            }
            else -> listOf(listOf("😀","😂","😍","🤣","😊","🥰","😎","😭"),listOf("❤️","👍","🙏","🔥","🎉","💙","🤔","😅"),listOf("😡","😴","😳","🙄","💩","👏","🚲","✅")).forEach { emojis -> val r = row(base); emojis.forEach { e -> key(r,e, size = 22f) { commit(e) } } }
        }
        val bottom = row(base)
        key(bottom, if(page == 0) "123" else "ABC", 1.35f, true) { switchPage(if(page == 0) 1 else 0) }
        key(bottom, if(page == 3) "ABC" else "☺", 1f, true, 21f) { switchPage(if(page == 3) 0 else 3) }
        key(bottom, "espaço", 4.8f, size = 15f) { commit(" ") }
        key(bottom, returnLabel(), 2.1f, true, 14f) { enter() }
        if(page == 3) deleteKey(bottom)
        renderTools(base)
    }
    private fun renderTools(base: LinearLayout) {
        val language = prefs.bool("toolbar_language")
        val clip = prefs.bool("toolbar_clipboard") && !privateField
        val settings = prefs.bool("toolbar_settings")
        if (!language && !clip && !settings) return
        val tools = row(base, 8)
        fun tool(text: String, description: String, action: () -> Unit) {
            val v = TextView(this).apply { this.text = text; textSize = 21f; setTextColor(ink); gravity = Gravity.CENTER; contentDescription = description; setOnClickListener { action() } }
            tools.addView(v, LinearLayout.LayoutParams(dp(45), dp(32)))
        }
        if (language) tool("🌐", "Trocar teclado") { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() }
        tools.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        if (clip) {
            val icon = ImageView(this).apply {
                setImageResource(R.drawable.ic_clipboard); setColorFilter(if (clipboardOpen) 0xFF3578E5.toInt() else ink)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(dp(11), dp(5), dp(11), dp(5))
                contentDescription = if (clipboardOpen) "Voltar ao teclado" else "Área de transferência"
                setOnClickListener { if (canUseClipboard()) { clearCorrectionState(); if (!clipboardOpen) captureClipboard(); clipboardOpen = !clipboardOpen; render() } }
            }
            tools.addView(icon, LinearLayout.LayoutParams(dp(45), dp(32)))
        }
        if (settings) tool("⚙", "Ajustes") { startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
    private fun clipboardButton(parent: LinearLayout, text: String, description: String = text, action: () -> Unit) {
        val button = label(text, 13f, specialColor).apply { contentDescription = description; setPadding(dp(7), 0, dp(7), 0); elevation = 0f; setOnClickListener { if (canUseClipboard()) action() } }
        parent.addView(button, LinearLayout.LayoutParams(-2, dp(34)).apply { setMargins(dp(2), dp(2), dp(2), dp(2)) })
    }
    private fun renderClipboard(base: LinearLayout) {
        // Same height as four key rows plus the optional suggestion strip; toolbar/insets unchanged.
        val height = 4 * (dp(prefs.height()) + 2 * dp(3)) + if (page == 0 && prefs.bool("suggestions")) dp(37) else 0
        val panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        base.addView(panel, LinearLayout.LayoutParams(-1, height))
        val header = row(panel, 2)
        clipboardButton(header, "‹", "Voltar ao teclado") { clipboardOpen = false; render() }
        val title = TextView(this).apply { text = "Área de transferência"; textSize = 15f; setTextColor(ink); gravity = Gravity.CENTER_VERTICAL; typeface = Typeface.DEFAULT_BOLD; maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END }
        header.addView(title, LinearLayout.LayoutParams(0, dp(38), 1f))
        if (clipboardHistory.enabled()) {
            var confirmClear = false
            val clear = label("Limpar", 13f, specialColor).apply {
                contentDescription = "Limpar histórico e fixados"; elevation = 0f; setPadding(dp(7), 0, dp(7), 0)
            }
            header.addView(clear, LinearLayout.LayoutParams(-2, dp(34)).apply { setMargins(dp(2), dp(2), dp(2), dp(2)) })
            clear.setOnClickListener {
                if (canUseClipboard()) {
                    if (!confirmClear) { confirmClear = true; clear.text = "Confirmar?"; clear.contentDescription = "Confirmar exclusão de todo o histórico e fixados" }
                    else { clipboardHistory.clear(); confirmClear = false; clear.text = "Limpar"; clear.contentDescription = "Limpar histórico e fixados"; refreshClipboardList() }
                }
            }
        }
        val actions = row(panel, 2)
        clipboardButton(actions, "Colar atual") {
            // Delegate to the editor on an explicit tap. Sensitive text is never previewed or saved.
            val pasted = currentInputConnection?.performContextMenuAction(android.R.id.paste) == true
            if (pasted) { clipboardOpen = false; render(); updateCapitalization(); refreshSuggestions() }
            else Toast.makeText(this, "O campo não aceitou a colagem.", Toast.LENGTH_SHORT).show()
        }
        if (clipboardHistory.enabled()) clipboardButton(actions, "Guardar atual") {
            val text = ClipboardHistory.readSafeText(clipboard)
            if (text == null) Toast.makeText(this, "Nenhum texto simples elegível para guardar.", Toast.LENGTH_SHORT).show()
            else { clipboardHistory.record(text); refreshClipboardList() }
        }
        val scroll = ScrollView(this).apply { isFillViewport = false }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(3), 0, dp(3), dp(3)) }
        scroll.addView(list, android.widget.FrameLayout.LayoutParams(-1, -2))
        panel.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        clipboardList = list
        refreshClipboardList()
    }
    private fun refreshClipboardList() {
        handler.removeCallbacks(clipboardExpiry)
        val list = clipboardList ?: return
        list.removeAllViews()
        if (!clipboardOpen || !canUseClipboard()) return
        fun message(text: String) {
            val v = TextView(this).apply { this.text = text; textSize = 13f; setTextColor(ink); setPadding(dp(6), dp(5), dp(6), dp(5)) }
            list.addView(v, LinearLayout.LayoutParams(-1, -2))
        }
        if (!clipboardHistory.enabled()) { message("Histórico desativado. Ative em Aparência → Barra de ferramentas, se desejar."); return }
        val entries = clipboardHistory.entries()
        if (entries.isEmpty()) message("Sem textos guardados. Copie com o teclado aberto ou toque em Guardar atual.")
        for (pinned in listOf(true, false)) {
            val group = entries.filter { it.pinned == pinned }
            if (group.isEmpty()) continue
            message(if (pinned) "Fixados" else "Recentes · até 1 hora")
            for (entry in group) {
                val item = row(list).apply { background = rounded(keyColor); setPadding(dp(3), 0, dp(3), 0) }
                val text = TextView(this).apply {
                    this.text = entry.text; textSize = 14f; setTextColor(ink); maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END
                    gravity = Gravity.CENTER_VERTICAL; setPadding(dp(6), dp(3), dp(4), dp(3))
                    setOnClickListener {
                        if (canUseClipboard() && clipboardHistory.entries().any { it.text == entry.text }) {
                            if (currentInputConnection?.commitText(entry.text, 1) == true) { clipboardOpen = false; render(); updateCapitalization(); refreshSuggestions() }
                        } else refreshClipboardList()
                    }
                }
                item.addView(text, LinearLayout.LayoutParams(0, dp(46), 1f))
                clipboardButton(item, if (pinned) "Soltar" else "Fixar", if (pinned) "Desafixar texto" else "Fixar texto") {
                    if (!clipboardHistory.togglePin(entry.text)) Toast.makeText(this, "Limite de 10 fixados ou texto expirado.", Toast.LENGTH_SHORT).show()
                    refreshClipboardList()
                }
                clipboardButton(item, "×", "Excluir texto do histórico") { clipboardHistory.remove(entry.text); refreshClipboardList() }
                (item.layoutParams as LinearLayout.LayoutParams).bottomMargin = dp(3)
            }
        }
        clipboardHistory.nextExpiry()?.let { handler.postDelayed(clipboardExpiry, it) }
    }
    private fun displayLetter(letter: Char): String = (if (shift || caps) letter.uppercaseChar() else letter).toString()
    private fun updateCase() {
        letterViews.forEach { (letter, view) ->
            val text = displayLetter(letter)
            if (view.text.toString() != text) { view.text = text; view.contentDescription = text }
        }
        shiftKey?.let { it.text = if (caps || shift) "⬆" else "⇧" }
    }
    private fun letterKey(row: LinearLayout, text: String, letter: Char?) {
        val v = key(row, text) { commit(letter?.let { displayLetter(it) } ?: text) }
        if (letter != null) letterViews.add(letter to v)
        val accents = letter?.let { KeyboardLogic.accents[it] }
        if(accents != null) v.setOnLongClickListener { preview?.dismiss(); feedback(v); showAccents(v, if(shift || caps) accents.uppercase() else accents); true }
        v.setOnTouchListener { _, event ->
            when(event.actionMasked) {
                MotionEvent.ACTION_DOWN -> if(!privateField && prefs.bool("preview")) showPreview(v)
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> preview?.dismiss()
            }; false
        }
    }
    private fun showPreview(anchor: TextView) {
        preview?.dismiss()
        if (preview == null) {
            val content = label("", 33f, keyColor)
            previewLabel = content
            preview = PopupWindow(content, dp(48), dp(62), false).apply {
                isTouchable = false; elevation = dp(6).toFloat()
                enterTransition = null; exitTransition = null
            }
        }
        previewLabel?.text = anchor.text
        preview?.showAsDropDown(anchor, (anchor.width-dp(48))/2, -anchor.height-dp(64))
    }
    private fun showAccents(anchor: View, accents: String) {
        popup?.dismiss()
        val panel = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(dp(4),dp(4),dp(4),dp(4)); background = rounded(board, 10) }
        accents.forEach { c -> val v = label(c.toString(),24f,keyColor); panel.addView(v,LinearLayout.LayoutParams(dp(40),dp(48)).apply { setMargins(dp(2),0,dp(2),0) }); v.setOnClickListener { popup?.dismiss(); commit(c.toString()) } }
        popup = PopupWindow(panel, -2, -2, true).apply { setBackgroundDrawable(rounded(board,10)); isOutsideTouchable = true; elevation = dp(8).toFloat(); showAsDropDown(anchor, 0, -anchor.height-dp(60)) }
    }
    private fun deleteKey(row: LinearLayout) {
        val v = key(row,"⌫",1.35f,true,23f) { erase() }
        var repeated = false
        val repeat = object : Runnable { override fun run() { if (!activeInput || !v.isAttachedToWindow) return; repeated = true; erase(); handler.postDelayed(this, 55) } }
        v.setOnTouchListener { _, e -> when(e.actionMasked) {
            MotionEvent.ACTION_DOWN -> { repeated = false; handler.postDelayed(repeat, 380); v.isPressed = true; true }
            MotionEvent.ACTION_UP -> { handler.removeCallbacks(repeat); v.isPressed = false; if(!repeated) v.performClick(); true }
            MotionEvent.ACTION_CANCEL -> { handler.removeCallbacks(repeat); v.isPressed = false; true }
            else -> true
        } }
    }
    private fun erase() {
        if (undoCorrection()) { updateCapitalization(); refreshSuggestions(); return }
        clearRestoredWord()
        val ic = currentInputConnection ?: return
        if (!privateField && !ic.getSelectedText(0).isNullOrEmpty()) {
            if (ic.commitText("", 1)) trackCommit(0, 0)
        } else if (privateField) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL)); ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
        } else {
            if (!ic.deleteSurroundingTextInCodePoints(1, 0)) ic.deleteSurroundingText(1, 0)
            // A code point may span two UTF-16 units; wait for the editor's selection update.
            cursorStart = -1; cursorEnd = -1
        }
        updateCapitalization(); refreshSuggestions()
    }
    private fun commit(text: String) {
        clearCorrectionUndo()
        if (!correctBoundary(text)) {
            clearRestoredWord()
            if (currentInputConnection?.commitText(text, 1) == true) trackCommit(0, text.length)
        }
        updateCapitalization()
        refreshSuggestions()
    }
    private fun updateCapitalization() {
        if (page != 0 || caps) return
        val next = shouldCapitalize()
        if (shift != next) { shift = next; updateCase() }
    }
    private data class EditorSnapshot(val context: KeyboardLogic.SuggestionContext, val after: String)
    private fun readEditorSnapshot(): EditorSnapshot? {
        if(privateField || !prefs.bool("suggestions")) return null
        val connection = currentInputConnection ?: return null
        val after = connection.getTextAfterCursor(1,0)?.toString() ?: return null
        if(KeyboardLogic.isInsideWord(after)) return null
        val before = connection.getTextBeforeCursor(96,0)?.toString() ?: return null
        val context = KeyboardLogic.suggestionContext(before) ?: return null
        return EditorSnapshot(context, after)
    }
    private fun cancelSuggestionRefresh() {
        handler.removeCallbacks(suggestionRefresh)
        refreshPending = false
        suggestionWorker.invalidate()
    }
    // Coalesce commit/selection callbacks into a single short refresh; no unbounded debounce.
    private fun refreshSuggestions() {
        if (!activeInput || !windowVisible || suggestionBar == null) return
        suggestionWorker.invalidate()
        if (refreshPending) return
        refreshPending = true
        handler.postDelayed(suggestionRefresh, 12L)
    }
    private fun createSuggestionViews() {
        val bar = suggestionBar ?: return
        repeat(3) { index ->
            if (index > 0) {
                val divider = View(this).apply { setBackgroundColor(specialColor); visibility = View.GONE }
                suggestionDividers.add(divider)
                bar.addView(divider, LinearLayout.LayoutParams(dp(1), dp(20)))
            }
            val slot = TextView(this).apply {
                textSize = 15f; gravity = Gravity.CENTER; setTextColor(ink); maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                visibility = View.GONE
                setOnClickListener { acceptSuggestion(index) }
            }
            suggestionViews.add(slot)
            bar.addView(slot, LinearLayout.LayoutParams(0, dp(37), 1f))
        }
    }
    private fun showSuggestions(context: KeyboardLogic.SuggestionContext?, words: List<String>) {
        if (shownContext == context && shownWords == words) return
        shownContext = context; shownWords = words
        suggestionViews.forEachIndexed { index, view ->
            val word = words.getOrNull(index)
            if (view.text.toString() != word.orEmpty()) view.text = word.orEmpty()
            val visible = if (word == null) View.GONE else View.VISIBLE
            if (view.visibility != visible) view.visibility = visible
        }
        suggestionDividers.forEachIndexed { index, view ->
            val visible = if (words.size > index + 1) View.VISIBLE else View.GONE
            if (view.visibility != visible) view.visibility = visible
        }
    }
    private fun refreshSuggestionsNow() {
        if (!activeInput || !windowVisible || !isInputViewShown || suggestionBar == null) return
        val ic = currentInputConnection
        if (privateField || !prefs.bool("suggestions") || ic == null || !ic.getSelectedText(0).isNullOrEmpty()) {
            showSuggestions(null, emptyList()); return
        }
        val context = readEditorSnapshot()?.context
        if (context == null) showSuggestions(null, emptyList())
        else if (context != shownContext) {
            // Do not leave a previous word tappable while the worker is busy.
            showSuggestions(null, emptyList())
            val request = SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch())
            suggestionWorker.submit(request) { words ->
                if (activeInput && windowVisible && isInputViewShown && !privateField && prefs.bool("suggestions") &&
                    suggestionBar != null && request.cacheEpoch == KeyboardLogic.suggestionCacheEpoch()) {
                    showSuggestions(context, words)
                }
            }
        }
    }
    private fun acceptSuggestion(index: Int) {
        val context = shownContext ?: return
        val p = context.prefix
        val word = shownWords.getOrNull(index) ?: return
        val connection = currentInputConnection ?: return
        // Re-read the editor at tap time; delayed UI never authorizes stale replacements.
        val snapshot = readEditorSnapshot()
        if (!activeInput || privateField || snapshot == null || context != snapshot.context || !connection.getSelectedText(0).isNullOrEmpty()) {
            showSuggestions(null, emptyList()); refreshSuggestions(); return
        }
        clearCorrectionState()
        connection.beginBatchEdit()
        try {
            if (p.isEmpty() || connection.deleteSurroundingText(p.length, 0)) connection.commitText(EditorTextRules.suggestionText(word, snapshot.after), 1)
        } finally { connection.endBatchEdit() }
        showSuggestions(null, emptyList())
        updateCapitalization()
        refreshSuggestions()
    }
    private fun returnLabel(): String = when(currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)) { EditorInfo.IME_ACTION_SEARCH -> "buscar"; EditorInfo.IME_ACTION_SEND -> "enviar"; EditorInfo.IME_ACTION_GO -> "ir"; EditorInfo.IME_ACTION_DONE -> "OK"; EditorInfo.IME_ACTION_NEXT -> "próximo"; else -> "retorno" }
    private fun enter() {
        clearCorrectionUndo()
        val options = currentInputEditorInfo?.imeOptions ?: 0
        val action = options and EditorInfo.IME_MASK_ACTION
        if (options and EditorInfo.IME_FLAG_NO_ENTER_ACTION == 0 && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
            correctBoundary("")
            if (sendDefaultEditorAction(true)) { clearCorrectionState(); return }
        }
        commit("\n")
    }
}
