package com.alsistemas.uaiteclados

import android.content.Intent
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
    private var destroyed = false
    private var refreshPending = false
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
        cancelSuggestionRefresh()
        KeyboardLogic.clearSuggestionCache()
        val type = info?.inputType ?: 0
        val variation = type and InputType.TYPE_MASK_VARIATION
        val klass = type and InputType.TYPE_MASK_CLASS
        privateField = (klass == InputType.TYPE_CLASS_TEXT && variation in listOf(InputType.TYPE_TEXT_VARIATION_PASSWORD, InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD, InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)) || (klass == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD) || ((info?.imeOptions ?: 0) and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING != 0)
        page = if(klass in listOf(InputType.TYPE_CLASS_NUMBER, InputType.TYPE_CLASS_PHONE, InputType.TYPE_CLASS_DATETIME)) 1 else 0
        caps = false; lastShift = 0; shift = shouldCapitalize(); render()
        root?.let { ViewCompat.requestApplyInsets(it) }
    }
    private fun clearInputState() {
        activeInput = false
        handler.removeCallbacksAndMessages(null)
        refreshPending = false
        closePopups()
        showSuggestions(null, emptyList())
        KeyboardLogic.clearSuggestionCache()
    }
    override fun onFinishInputView(finishingInput: Boolean) { clearInputState(); super.onFinishInputView(finishingInput) }
    override fun onFinishInput() { clearInputState(); super.onFinishInput() }
    override fun onDestroy() { destroyed = true; clearInputState(); super.onDestroy() }
    override fun onUpdateSelection(oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int, candidatesStart: Int, candidatesEnd: Int) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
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
    private fun render() {
        val base = root ?: return
        cancelSuggestionRefresh()
        closePopups(); base.removeAllViews(); base.setBackgroundColor(board); applyBoardPadding(base); suggestionBar = null
        suggestionViews.clear(); suggestionDividers.clear(); letterViews.clear(); shiftKey = null
        shownContext = null; shownWords = emptyList()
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
        key(bottom, if(page == 0) "123" else "ABC", 1.35f, true) { page = if(page == 0) 1 else 0; render() }
        key(bottom, if(page == 3) "ABC" else "☺", 1f, true, 21f) { page = if(page == 3) 0 else 3; render() }
        key(bottom, "espaço", 4.8f, size = 15f) { commit(" ") }
        key(bottom, returnLabel(), 2.1f, true, 14f) { enter() }
        if(page == 3) deleteKey(bottom)
        val tools = row(base, 8)
        fun tool(text: String, description: String, action: () -> Unit) {
            val v = TextView(this).apply { this.text = text; textSize = 21f; setTextColor(ink); gravity = Gravity.CENTER; contentDescription = description; setOnClickListener { action() } }
            tools.addView(v, LinearLayout.LayoutParams(dp(45), dp(32)))
        }
        tool("🌐", "Trocar teclado") { (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker() }
        tools.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        tool("⚙", "Ajustes") { startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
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
    private fun erase() { val ic = currentInputConnection ?: return; if(!privateField && !ic.getSelectedText(0).isNullOrEmpty()) ic.commitText("",1) else if(privateField) { ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_DEL)); ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP,KeyEvent.KEYCODE_DEL)) } else if(!ic.deleteSurroundingTextInCodePoints(1,0)) ic.deleteSurroundingText(1,0); refreshSuggestions() }
    private fun commit(text: String) {
        currentInputConnection?.commitText(text,1)
        updateCapitalization()
        refreshSuggestions()
    }
    private fun updateCapitalization() {
        if (page != 0 || caps) return
        val next = shouldCapitalize()
        if (shift != next) { shift = next; updateCase() }
    }
    private fun readSuggestionContext(): KeyboardLogic.SuggestionContext? {
        if(privateField || !prefs.bool("suggestions")) return null
        val connection = currentInputConnection ?: return null
        val after = connection.getTextAfterCursor(1,0)?.toString() ?: return null
        if(KeyboardLogic.isInsideWord(after)) return null
        val before = connection.getTextBeforeCursor(96,0)?.toString() ?: return null
        return KeyboardLogic.suggestionContext(before)
    }
    private fun cancelSuggestionRefresh() {
        handler.removeCallbacks(suggestionRefresh)
        refreshPending = false
    }
    // Coalesce commit/selection callbacks into a single short refresh; no unbounded debounce.
    private fun refreshSuggestions() {
        if (!activeInput || suggestionBar == null || refreshPending) return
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
        if (suggestionBar == null) return
        val ic = currentInputConnection
        if (privateField || !prefs.bool("suggestions") || ic == null || !ic.getSelectedText(0).isNullOrEmpty()) {
            showSuggestions(null, emptyList()); return
        }
        val context = readSuggestionContext()
        if (context == null) showSuggestions(null, emptyList())
        else if (context != shownContext) showSuggestions(context, KeyboardLogic.suggestions(context))
    }
    private fun acceptSuggestion(index: Int) {
        val context = shownContext ?: return
        val p = context.prefix
        val word = shownWords.getOrNull(index) ?: return
        val connection = currentInputConnection ?: return
        // Re-read the editor at tap time; delayed UI never authorizes stale replacements.
        if (!activeInput || privateField || context != readSuggestionContext() || !connection.getSelectedText(0).isNullOrEmpty()) {
            showSuggestions(null, emptyList()); refreshSuggestions(); return
        }
        connection.beginBatchEdit()
        try {
            if (p.isEmpty() || connection.deleteSurroundingText(p.length, 0)) connection.commitText("$word ", 1)
        } finally { connection.endBatchEdit() }
        showSuggestions(null, emptyList())
        updateCapitalization()
        refreshSuggestions()
    }
    private fun returnLabel(): String = when(currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)) { EditorInfo.IME_ACTION_SEARCH -> "buscar"; EditorInfo.IME_ACTION_SEND -> "enviar"; EditorInfo.IME_ACTION_GO -> "ir"; EditorInfo.IME_ACTION_DONE -> "OK"; EditorInfo.IME_ACTION_NEXT -> "próximo"; else -> "retorno" }
    private fun enter() { if(!sendDefaultEditorAction(true)) commit("\n") }
}
