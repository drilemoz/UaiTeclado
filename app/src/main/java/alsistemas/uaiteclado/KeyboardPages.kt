package alsistemas.uaiteclado

import android.content.Context
import android.os.Handler
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.widget.LinearLayout
import android.widget.HorizontalScrollView
import android.graphics.Rect
import android.widget.PopupWindow
import android.widget.TextView

/** Native key pages and transient touch state; the service owns editor and page selection. */
internal class KeyboardPages(
    private val context: Context, private val prefs: Prefs, private val views: KeyboardViews,
    private val handler: Handler, private val interactive: () -> Boolean,
    private val previewAllowed: () -> Boolean, private val feedback: (View) -> Unit,
    private val commit: (String) -> Unit, private val erase: () -> Unit,
    private val onShift: () -> Unit, private val onPage: (Int) -> Unit, private val enter: () -> Unit, private val emojiAllowed: () -> Boolean, private val onSettings: () -> Unit, private val cursor: (Int) -> Unit,
    private val glideAllowed: () -> Boolean, private val glideCommit: (String) -> Unit,
    private val touchAllowed: () -> Boolean, private val touchCommit: (String, AdaptiveTouch.Tap) -> Unit,
    private val releaseAge: (Long) -> Unit = {},
    private val previewTiming: (UiDiagnosticOperation, () -> Unit) -> Unit = { _, action -> action() },
    private val touchDiagnostic: (TouchDiagnosticEvent) -> Unit = {}
) {
    private val letterViews = mutableListOf<Pair<Char, TextView>>()
    private var shiftKey: TextView? = null
    private var glideTrail: GlideTrail? = null
    private var shift = false
    private var caps = false
    private var popup: PopupWindow? = null
    private var preview: PopupWindow? = null
    private var previewLabel: TextView? = null
    private var previewAnchor: TextView? = null
    private var previewPending = false
    private var lastKeyDown = Long.MIN_VALUE
    private val previewTask = Runnable {
        previewPending = false
        val anchor = previewAnchor
        if (anchor != null && anchor.isAttachedToWindow && anchor.isPressed && interactive() && previewAllowed()) showPreview(anchor)
    }
    private val touchSelector = TouchGeometry.Selector()
    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private val activePresses = mutableSetOf<() -> Unit>()
    private val activeGlides = mutableSetOf<() -> Unit>()
    private val activeHolds = mutableSetOf<() -> Unit>()
    fun cancelGlide() { if (activeGlides.isNotEmpty()) { activeGlides.toList().forEach { it() }; activeGlides.clear() } }
    private fun interruptHolds() {
        if (activeHolds.isNotEmpty()) {
            activeHolds.toList().forEach { it() }; activeHolds.clear()
        }
    }
    private val keyColor get() = views.keyColor
    private val specialColor get() = views.specialColor
    private fun dp(n: Int) = views.dp(n)
    private fun row(parent: LinearLayout, padding: Int = 0) = views.row(parent, padding).apply {
        isMotionEventSplittingEnabled = true
    }
    private fun label(text: String, size: Float, color: Int) = views.label(text, size, color)
    fun cancelInteractions() {
        activePresses.toList().forEach { it() }; activePresses.clear(); activeGlides.clear()
        glideTrail?.clear()
        interruptHolds()
        popup?.dismiss(); popup = null
        cancelPreview(); preview = null; previewLabel = null
    }
    fun release() { cancelInteractions(); glideTrail = null; letterViews.clear(); shiftKey = null; lastKeyDown = Long.MIN_VALUE }
    fun render(base: LinearLayout, page: Int, shift: Boolean, caps: Boolean, returnKey: KeyboardLayoutRules.Enter, restrictedRows: List<String>) {
        release()
        this.shift = shift; this.caps = caps
        if (restrictedRows.isNotEmpty()) {
            renderNumeric(base, KeyboardLayoutRules.numericGrid(restrictedRows), returnKey)
            return
        }
        when(page) {
            KeyboardLayoutRules.LETTERS -> {
                val letterGroup = if (prefs.bool(GlideWords.PREF, false)) {
                    LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        isMotionEventSplittingEnabled = true
                        base.addView(this, LinearLayout.LayoutParams(-1, -2))
                        glideTrail = GlideTrail(this, views.accent, dp(4).toFloat(), dp(2).toFloat())
                    }
                } else base
                KeyboardLogic.letters.forEachIndexed { index, letters ->
                    val r = row(letterGroup)
                    if(index == 2) shiftKey = key(r, if(caps || shift) "⬆" else "⇧", 1.35f, true, 24f) { onShift() }
                    letters.forEach { c -> letterKey(r, if(shift || caps) c.uppercaseChar().toString() else c.toString(), c) }
                    if(index == 2) deleteKey(r)
                    // The side inset of the second row belongs to its edge letters, not to a dead zone.
                    if(index == 1) {
                        widenKey(r.getChildAt(0) as TextView, dp(KeyboardGeometry.SECOND_ROW_INSET), 0)
                        widenKey(r.getChildAt(r.childCount - 1) as TextView, 0, dp(KeyboardGeometry.SECOND_ROW_INSET))
                    }
                }
            }
            KeyboardLayoutRules.NUMBERS, KeyboardLayoutRules.SYMBOLS, KeyboardLayoutRules.SPECIALS -> {
                val rows = when (page) {
                    KeyboardLayoutRules.NUMBERS -> KeyboardLayoutRules.numberRows
                    KeyboardLayoutRules.SYMBOLS -> KeyboardLayoutRules.symbolRows
                    else -> KeyboardLayoutRules.specialRows
                }
                rows.forEachIndexed { i, line ->
                    val r = row(base)
                    if(i == 2) key(r, KeyboardLayoutRules.symbolPageLabel(page), 1.5f, true) {
                        onPage(KeyboardLayoutRules.symbolPageToggle(page))
                    }.apply {
                        contentDescription = KeyboardLayoutRules.symbolPageDescription(page)
                        controlTouch(this)
                    }
                    line.forEach { c -> letterKey(r, c.toString(), null,
                        if (page == KeyboardLayoutRules.NUMBERS) KeyboardLayoutRules.numericHold(c.toString()) else null) }
                    if(i == 2) deleteKey(r)
                }
            }
            else -> return // EmojiPanel owns the emoji page.
        }
        val bottom = row(base)
        val emoji = emojiAllowed()
        val settings = prefs.bool("toolbar_settings")
        val keys = KeyboardLayoutRules.bottomKeys(page, returnKey.label, emoji, settings)
        keys.forEachIndexed { index, spec ->
            if (index == keys.lastIndex) enterKey(bottom, returnKey, spec.weight)
            else when (spec.label) {
                "123", "ABC" -> key(bottom, spec.label, spec.weight, true) { onPage(KeyboardLayoutRules.textPageToggle(page)) }.apply {
                    if (page == KeyboardLayoutRules.LETTERS) hold(this) { onPage(KeyboardLayoutRules.SYMBOLS) }
                }
                "⚙" -> key(bottom, spec.label, spec.weight, true) { onSettings() }
                "☺" -> key(bottom, spec.label, spec.weight, true, 22f) { onPage(KeyboardLayoutRules.EMOJI) }.apply {
                    hold(this) { choices(this, listOf(":)", ":D", ";)", ":(", "^_^", "<3")) { commit(it) } }
                }
                "," -> key(bottom, ",", spec.weight, commitFirst = true) { commit(",") }.apply {
                    if (settings) hold(this) { onSettings() }
                    controlTouch(this, longPress = settings)
                }
                "." -> key(bottom, ".", spec.weight, true, prefs.keyTextSize().toFloat(), commitFirst = true) { commit(".") }.apply {
                    hold(this) { choices(this, listOf("!", "?", ":", ";", "…")) { commit(it) } }
                    controlTouch(this, longPress = true)
                }
                "espaço" -> key(bottom, spec.label, spec.weight, size = 15f, commitFirst = true) { commit(" ") }.apply {
                    hold(this) { choices(this, listOf("←", "→")) { cursor(if (it == "←") -1 else 1) } }
                    controlTouch(this, longPress = true)
                }
            }
        }
    }
    private fun hold(view: View, action: () -> Unit) {
        view.setOnLongClickListener { if (!interactive() || !view.isAttachedToWindow) false else { feedback(view); action(); true } }
    }
    private fun choices(anchor: View, values: List<String>, select: (String) -> Unit) {
        popup?.dismiss()
        val panel = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        values.forEach { value ->
            val item = label(value, 18f, views.specialColor).apply { views.fitKeyLabel(this, 18) }
            panel.addView(item, LinearLayout.LayoutParams(dp(42), dp(44)))
            item.setOnClickListener { popup?.dismiss(); popup = null; if (interactive() && anchor.isAttachedToWindow) select(value) }
        }
        showChoicesPopup(anchor, panel, values.size * dp(42), dp(48), 12)
    }

    private fun renderNumeric(base: LinearLayout, grid: KeyboardLayoutRules.NumericGrid, returnKey: KeyboardLayoutRules.Enter) {
        val columns = row(base).apply { gravity = android.view.Gravity.TOP }
        fun column(weight: Float) = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            isMotionEventSplittingEnabled = true
            columns.addView(this, LinearLayout.LayoutParams(0, -2, weight))
        }
        val numbers = column(3f)
        val actions = column(1f)
        val height = dp(prefs.height())
        val margin = dp(KeyboardGeometry.KEY_MARGIN_Y)
        grid.digits.forEach { line ->
            val r = row(numbers)
            line.forEach { c ->
                if (c == null) {
                    // Empty restricted cells stay inert; keep their full grid allocation.
                    r.addView(View(context), LinearLayout.LayoutParams(
                        KeyboardGeometry.cellWidthBase(dp(KeyboardGeometry.KEY_MARGIN_X)),
                        KeyboardGeometry.cellHeight(height, margin), 1f))
                } else key(r, c.toString(), special = !c.isDigit(), commitFirst = true) { commit(c.toString()) }.also { controlTouch(it) }
            }
        }
        grid.side.forEach { control ->
            val r = row(actions)
            val keyHeight = KeyboardGeometry.spannedFaceHeight(control.span, height, margin)
            control.labels.forEach { label ->
                when (label) {
                    "⌫" -> deleteKey(r, weight = 1f, heightPx = keyHeight)
                    "ENTER" -> enterKey(r, returnKey, 1f, heightPx = keyHeight)
                    else -> key(r, if (label == " ") "␣" else label, special = true, heightPx = keyHeight, commitFirst = true) { commit(label) }.also { controlTouch(it) }
                }
            }
        }
    }
    private fun enterKey(parent: LinearLayout, enterKey: KeyboardLayoutRules.Enter, weight: Float, heightPx: Int = dp(prefs.height())) {
        key(parent, enterKey.label, weight, true, if (enterKey.action == null) 22f else 13f, heightPx,
            commitFirst = true, enterFace = enterKey.action != null, fitSize = if (enterKey.action == null) 24 else 13) { enter() }.apply {
            contentDescription = enterKey.description
            controlTouch(this)
        }
    }
    private fun key(parent: LinearLayout, text: String, weight: Float = 1f, special: Boolean = false, size: Float = if(special) 15f else prefs.keyTextSize().toFloat(), heightPx: Int = dp(prefs.height()), commitFirst: Boolean = false, enterFace: Boolean = false, fitSize: Int = size.toInt(), action: () -> Unit): TextView {
        val v = views.label(text, size, if(special) specialColor else keyColor, styledBackground = false)
        if (text.length == 1 && text[0].let { it.isLetterOrDigit() || it in ",." }) {
            v.typeface = android.graphics.Typeface.DEFAULT
        }
        // Fit all key labels, including ABC, 123, #+= and espaço, without changing hit targets.
        views.fitKeyLabel(v, fitSize)
        v.contentDescription = when(text) { "⌫" -> "Apagar"; "⇧", "⬆" -> "Maiúsculas"; "↵" -> "Enter: nova linha"; "☺" -> "Emojis"; "⚙" -> "Ajustes"; else -> text }
        // Keep the same visible face and weighted geometry, but include the old margins in the hit area.
        // Android dispatches directly to the clickable TextView, including its inset background.
        val mx = dp(KeyboardGeometry.KEY_MARGIN_X)
        val my = dp(KeyboardGeometry.KEY_MARGIN_Y)
        val insetX = dp(prefs.keyInsetX())
        val insetY = dp(prefs.keyInsetY())
        v.background = if (enterFace) views.enterBackground(insetX, insetY) else views.keyCellBackground(special, insetX, insetY)
        if (enterFace) v.setTextColor(views.onAccent)
        v.setPadding(insetX, insetY, insetX, insetY)
        val tint = if (enterFace) views.onAccent else views.ink
        when (text) {
            "⇧" -> views.keyIcon(v, R.drawable.ic_key_shift, tint)
            "⬆" -> views.keyIcon(v, R.drawable.ic_key_shift_on, tint)
            "⌫" -> views.keyIcon(v, R.drawable.ic_key_delete, tint)
            "↵" -> views.keyIcon(v, R.drawable.ic_key_return, tint)
        }
        parent.addView(v, LinearLayout.LayoutParams(KeyboardGeometry.cellWidthBase(mx),
            KeyboardGeometry.cellHeight(heightPx, my), weight))
        v.isSoundEffectsEnabled = false
        v.isHapticFeedbackEnabled = prefs.bool("vibration")
        v.setOnClickListener { if (interactive() && v.isAttachedToWindow) {
            if (commitFirst) { action(); feedback(v) } else { feedback(v); action() }
        } }
        return v
    }
    /** Grows only the touch cell; the visible face keeps its size and position. */
    private fun widenKey(v: TextView, left: Int, right: Int) {
        val insetX = dp(prefs.keyInsetX())
        val insetY = dp(prefs.keyInsetY())
        v.layoutParams.width += left + right
        v.background = android.graphics.drawable.InsetDrawable(views.keyBackground(false), insetX + left, insetY, insetX + right, insetY)
        v.setPadding(insetX + left, insetY, insetX + right, insetY)
    }
    // Width added by widenKey on each side; zero for ordinary keys.
    private fun extraLeft(v: View) = (v.paddingLeft - v.paddingRight).coerceAtLeast(0)
    private fun extraRight(v: View) = (v.paddingRight - v.paddingLeft).coerceAtLeast(0)
    private fun faceWidth(v: View) = v.width - extraLeft(v) - extraRight(v)
    private fun displayLetter(letter: Char): String = (if (shift || caps) letter.uppercaseChar() else letter).toString()
    fun updateCase(shift: Boolean, caps: Boolean) {
        val wasUpper = this.shift || this.caps
        this.shift = shift; this.caps = caps
        if (wasUpper == (shift || caps)) return
        letterViews.forEach { (letter, view) ->
            val text = displayLetter(letter)
            if (view.text.toString() != text) { view.text = text; view.contentDescription = text }
        }
        shiftKey?.let { views.keyIcon(it, if (caps || shift) R.drawable.ic_key_shift_on else R.drawable.ic_key_shift) }
    }
    private data class GlideCell(val letter: Char, val left: Float, val top: Float, val right: Float, val bottom: Float)
    private fun glideCells(anchor: View): List<GlideCell> {
        val origin = IntArray(2); val location = IntArray(2)
        anchor.getLocationOnScreen(origin)
        return letterViews.mapNotNull { (letter, view) ->
            if (!view.isAttachedToWindow || view.width <= 0 || view.height <= 0) return@mapNotNull null
            view.getLocationOnScreen(location)
            val x = location[0] - origin[0]; val y = location[1] - origin[1]
            val mx = faceWidth(view) * .16f; val my = view.height * .16f
            val left = x + extraLeft(view)
            GlideCell(letter, left + mx, y + my, left + faceWidth(view) - mx, y + view.height - my)
        }
    }
    private fun glideHit(x: Float, y: Float, cells: List<GlideCell>): Char? {
        for (cell in cells) if (x >= cell.left && x < cell.right && y >= cell.top && y < cell.bottom) return cell.letter
        return null
    }
    private fun letterKey(row: LinearLayout, text: String, letter: Char?, extraChoices: String? = null) {
        var physicalTap: AdaptiveTouch.Tap? = null
        val sensitivity = prefs.touchSensitivity()
        val fast = prefs.bool(TypingTouchPolicy.FAST)
        fun letterDiagnostic(event: TouchDiagnosticEvent) { if (letter != null) touchDiagnostic(event) }
        val v = key(row, text, commitFirst = true) {
            val output = letter?.let { displayLetter(it) } ?: text
            val tap = physicalTap
            if (tap != null && touchAllowed()) touchCommit(output, tap) else commit(output)
        }
        if (letter != null) letterViews.add(letter to v)
        fun releaseSlop() = if (letter == null) touchSlop else TypingTouchPolicy.releaseSlop(touchSlop, v.width, v.height, sensitivity)
        val accents = letter?.let { KeyboardLogic.accents[it] } ?: extraChoices
        if(accents != null) v.setOnLongClickListener { if (!interactive() || !v.isAttachedToWindow) false else { cancelPreview(); showAccents(v, if(letter != null && (shift || caps)) accents.uppercase() else accents); true } }
        // Commit on this UP rather than Android's deferred click runnable. Preserve
        // performClick/performLongClick for accessibility and alternate input.
        val press = KeyPressState()
        val pointers = KeyPointerState()
        var trace: GlideTrace? = null
        var cells = emptyList<GlideCell>()
        var glideArmed = false
        var downX = 0f; var downY = 0f
        fun sample(event: MotionEvent, index: Int) {
            if (!glideArmed || letter == null) return
            if (!glideAllowed() || press.longConsumed) { glideTrail?.clear(v); return }
            if (trace == null) {
                // A normal tap should not allocate the geometry of every key or start a trail.
                val moved = KeyTouchRules.glideStarted(event.getX(index) - downX, event.getY(index) - downY, touchSlop) ||
                    (0 until event.historySize).any { i -> KeyTouchRules.glideStarted(event.getHistoricalX(index, i) - downX, event.getHistoricalY(index, i) - downY, touchSlop) }
                if (!moved) return
                trace = GlideTrace().apply { visit(letter) }
                cells = glideCells(v)
                glideTrail?.begin(v, downX, downY)
            }
            val active = trace ?: return
            for (i in 0 until event.historySize) {
                val x = event.getHistoricalX(index, i); val y = event.getHistoricalY(index, i)
                active.visit(glideHit(x, y, cells)); glideTrail?.sample(v, x, y)
            }
            active.visit(glideHit(event.getX(index), event.getY(index), cells)); glideTrail?.sample(v, event.getX(index), event.getY(index))
            if (active.moved) glideTrail?.show(v)
        }

        val longTask = Runnable {
            if (press.active && v.isAttachedToWindow && interactive() && accents != null) {
                if (press.consumeLong()) {
                    glideTrail?.clear(v)
                    v.isPressed = false
                    v.performLongClick()
                }
            }
        }
        val interruptHold: () -> Unit = { press.interruptHold(); handler.removeCallbacks(longTask) }
        fun stopHold() { interruptHold(); activeHolds.remove(interruptHold) }
        val interruptGlide: () -> Unit = {
            press.interruptGlide(trace?.moved == true)
            if (trace?.moved == true) stopHold()
            trace = null; cells = emptyList(); glideArmed = false; glideTrail?.clear(v)
        }
        fun clearPrimary(dismissPreview: Boolean = true) {
            activeGlides.remove(interruptGlide)
            glideTrail?.clear(v)
            trace = null; cells = emptyList(); glideArmed = false; press.cancel(); stopHold(); v.isPressed = false
            if (dismissPreview && previewAnchor === v) cancelPreview()
        }
        val cancel: () -> Unit = { pointers.clear(); clearPrimary() }
        fun commitTap(xPx: Float, yPx: Float) {
            if (letter != null && touchAllowed() && v.width > 0 && v.height > 0) {
                val x = ((xPx - extraLeft(v)) / faceWidth(v)).coerceIn(0f, 1f); val y = yPx / v.height
                val hint = if (TouchGeometry.nearEdge(x, y, sensitivity)) {
                    val originX = row.left + v.left + extraLeft(v)
                    val originY = row.top + v.top
                    touchSelector.begin(letter, x, y, sensitivity)
                    for ((other, view) in letterViews) {
                        val otherRow = view.parent as? View
                        if (other == letter || otherRow == null || otherRow.parent !== row.parent ||
                            !view.isAttachedToWindow || view.width <= 0 || view.height <= 0) continue
                        val cx = (otherRow.left + view.left + extraLeft(view) - originX + faceWidth(view) / 2f) / faceWidth(v)
                        val cy = (otherRow.top + view.top - originY + view.height / 2f) / v.height
                        touchSelector.consider(other, cx, cy)
                    }
                    touchSelector.finish()
                } else null
                if (hint != null) letterDiagnostic(TouchDiagnosticEvent.HINT)
                physicalTap = AdaptiveTouch.Tap(displayLetter(letter)[0], hint)
            }
            try { v.performClick() } finally { physicalTap = null }
        }
        v.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    if (!interactive() || !v.isAttachedToWindow) return@setOnTouchListener false
                    cancel(); activePresses.remove(cancel)
                    val overlapping = activePresses.isNotEmpty()
                    // A second finger disables glide and holds; both ordinary taps remain valid.
                    if (overlapping) { cancelGlide(); interruptHolds() }
                    if (!overlapping && letter != null && glideAllowed()) {
                        downX = event.x; downY = event.y
                        glideArmed = true
                        activeGlides.add(interruptGlide)
                    }
                    pointers.start(event.getPointerId(0)); press.start(); activePresses.add(cancel); v.isPressed = true
                    val gap = if (lastKeyDown == Long.MIN_VALUE) Long.MAX_VALUE else event.eventTime - lastKeyDown
                    lastKeyDown = event.eventTime
                    if (overlapping || !TypingTouchPolicy.previewDuringBurst(fast, gap)) cancelPreview()
                    else if (previewAllowed()) schedulePreview(v, fast)
                    if (overlapping) press.interruptHold()
                    else if (accents != null) {
                        activeHolds.add(interruptHold)
                        handler.postDelayed(longTask, ViewConfiguration.getLongPressTimeout().toLong())
                    }
                    true
                }
                MotionEvent.ACTION_POINTER_DOWN -> {
                    if (interactive() && pointers.active) {
                        // A second pointer outside all child bounds can also be routed here.
                        // Only a new finger actually starting on this cell qualifies as a tap.
                        val index = event.actionIndex
                        if (!press.longConsumed && KeyTouchRules.inside(event.getX(index), event.getY(index), v.width, v.height, 0))
                            pointers.add(event.getPointerId(index))
                        cancelGlide()
                        interruptHolds()
                        stopHold()
                        if (previewAnchor === v) cancelPreview()
                    }
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val index = if (pointers.primaryId >= 0) event.findPointerIndex(pointers.primaryId) else -1
                    if (index < 0) return@setOnTouchListener true
                    val x = event.getX(index); val y = event.getY(index)
                    if (glideArmed && press.active && !press.longConsumed && glideAllowed()) {
                        sample(event, index)
                        if (trace?.moved == true || !KeyTouchRules.inside(x, y, v.width, v.height, touchSlop)) {
                            stopHold(); v.isPressed = false; if (previewAnchor === v) cancelPreview()
                        }
                    } else {
                        glideTrail?.clear(v)
                        if (glideArmed) { interruptGlide(); activeGlides.remove(interruptGlide) }
                        val inside = KeyTouchRules.inside(x, y, v.width, v.height, releaseSlop())
                        // Extra tolerance applies to the short tap, not to accents/long holds.
                        if (!KeyTouchRules.inside(x, y, v.width, v.height, touchSlop)) {
                            stopHold()
                            if (previewAnchor === v) cancelPreview()
                        }
                        if (!inside) v.isPressed = false
                        else if (press.active && !press.longConsumed) v.isPressed = true
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                    val index = event.actionIndex
                    val x = event.getX(index); val y = event.getY(index)
                    val valid = (event.flags and MotionEvent.FLAG_CANCELED) == 0
                    val inside = valid && KeyTouchRules.inside(x, y, v.width, v.height, releaseSlop())
                    val standardInside = valid && KeyTouchRules.inside(x, y, v.width, v.height, touchSlop)
                    letterDiagnostic(TouchDiagnosticEvent.RELEASE)
                    val released = pointers.release(event.getPointerId(index))
                    var word: String? = null
                    var click = false
                    var slipped = false
                    when (released) {
                        KeyPointerState.Release.PRIMARY -> {
                            if (glideArmed && !glideAllowed()) interruptGlide()
                            if (valid && press.active && !press.longConsumed) sample(event, index)
                            val moved = trace?.moved == true
                            if (valid && moved && press.active && !press.longConsumed && glideAllowed()) word = trace?.decode()
                            // A slip across only two keys can never decode to a word: keep it as a tap.
                            val slip = valid && moved && trace?.slip == true
                            val tapped = press.release()
                            click = tapped && ((!moved && inside) || slip)
                            if (click && slip) { slipped = true }
                            // Put text insertion before a potentially expensive popup dismissal.
                            clearPrimary(dismissPreview = !click && word == null)
                        }
                        KeyPointerState.Release.SECONDARY -> click = inside
                        KeyPointerState.Release.UNKNOWN -> Unit
                    }
                    if (event.actionMasked == MotionEvent.ACTION_UP || !pointers.active) {
                        pointers.clear()
                        if (released != KeyPointerState.Release.PRIMARY) clearPrimary()
                        activePresses.remove(cancel)
                    }
                    val available = interactive() && v.isAttachedToWindow
                    val decodedWord = word
                    val classified = when {
                        !valid || !available || released == KeyPointerState.Release.UNKNOWN -> TouchDiagnosticEvent.IGNORED
                        click -> TouchDiagnosticEvent.ACCEPTED
                        decodedWord != null -> TouchDiagnosticEvent.GLIDE_OR_HOLD
                        !inside -> TouchDiagnosticEvent.OUTSIDE
                        else -> TouchDiagnosticEvent.GLIDE_OR_HOLD
                    }
                    letterDiagnostic(classified)
                    if (classified == TouchDiagnosticEvent.ACCEPTED && !standardInside) letterDiagnostic(TouchDiagnosticEvent.RECOVERED)
                    try {
                        if (available) {
                            val decoded = word
                            if (decoded != null && glideAllowed()) {
                                glideCommit(if (caps) decoded.uppercase(WordForms.locale) else if (shift) decoded.replaceFirstChar(Char::uppercaseChar) else decoded)
                                feedback(v)
                            } else if (click) {
                                releaseAge(event.eventTime)
                                if (slipped) commitTap(v.width / 2f, v.height / 2f) else commitTap(x, y)
                            }
                        }
                    } finally {
                        if (released == KeyPointerState.Release.PRIMARY && previewAnchor === v) cancelPreview()
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    letterDiagnostic(TouchDiagnosticEvent.CANCELED)
                    cancel(); activePresses.remove(cancel); true
                }
                else -> true
            }
        }
    }
    private fun cancelPreview() {
        if (previewPending) handler.removeCallbacks(previewTask)
        previewPending = false; previewAnchor = null
        val shown = preview
        if (shown?.isShowing == true) previewTiming(UiDiagnosticOperation.KEY_PREVIEW_DISMISS) { shown.dismiss() }
    }
    private fun schedulePreview(anchor: TextView, fast: Boolean) {
        cancelPreview()
        previewAnchor = anchor
        previewPending = true
        handler.postDelayed(previewTask, TypingTouchPolicy.previewDelay(fast))
    }
    private fun showPreview(anchor: TextView) {
        if (preview?.isShowing == true) return
        previewTiming(UiDiagnosticOperation.KEY_PREVIEW_SHOW) {
            if (preview == null) {
                val content = views.label("", 31f, keyColor, styledBackground = false).apply {
                    background = views.surfaceBackground(views.keyColor, 14); elevation = dp(4).toFloat()
                    isClickable = false; importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                }
                previewLabel = content
                preview = PopupWindow(content, dp(52), dp(66), false).apply {
                    isTouchable = false; elevation = dp(6).toFloat()
                    enterTransition = null; exitTransition = null
                }
            }
            previewLabel?.let { if (it.text != anchor.text) it.text = anchor.text }
            preview?.showAsDropDown(anchor, extraLeft(anchor) + (faceWidth(anchor)-dp(52))/2, -anchor.height-dp(68))
        }
    }
    private fun showChoicesPopup(anchor: View, panel: LinearLayout, desiredWidth: Int, offset: Int, radius: Int) {
        val frame = Rect()
        anchor.getWindowVisibleDisplayFrame(frame)
        val available = (if (frame.width() > 0) frame.width() else context.resources.displayMetrics.widthPixels) - dp(8)
        val width = KeyboardGeometry.popupWidth(desiredWidth, available)
        val scroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = desiredWidth > width
            addView(panel, android.widget.FrameLayout.LayoutParams(-2, -2))
        }
        popup = PopupWindow(scroll, width, -2, true).apply {
            setBackgroundDrawable(views.surfaceBackground(views.panelColor, radius))
            isOutsideTouchable = true
            elevation = dp(8).toFloat()
            showAsDropDown(anchor, (anchor.width - width) / 2, -anchor.height - offset)
        }
    }
    private fun showAccents(anchor: View, accents: String) {
        popup?.dismiss()
        val panel = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL; setPadding(dp(6),dp(6),dp(6),dp(6)); background = views.surfaceBackground(views.panelColor, 16) }
        accents.forEach { c -> val v = label(c.toString(),24f,keyColor).apply { isSoundEffectsEnabled = false; isHapticFeedbackEnabled = prefs.bool("vibration") }; panel.addView(v,LinearLayout.LayoutParams(dp(42),dp(50)).apply { setMargins(dp(3),0,dp(3),0) }); v.setOnClickListener { if (interactive() && anchor.isAttachedToWindow && panel.parent === popup?.contentView) { feedback(v); popup?.dismiss(); commit(c.toString()) } } }
        showChoicesPopup(anchor, panel, accents.length * (dp(42) + 2 * dp(3)) + 2 * dp(6), dp(64), 16)
    }
    /** Explicit pointer handling for controls, punctuation and restricted digits, including cancellation on page/session changes. */
    private fun controlTouch(v: TextView, longPress: Boolean = false, repeatAction: (() -> Unit)? = null) {
        val state = ControlPressState()
        val holdTask = object : Runnable {
            override fun run() {
                if (!interactive() || !v.isAttachedToWindow || !state.beginHold()) return
                if (repeatAction != null) {
                    repeatAction()
                    if (state.canHold && interactive() && v.isAttachedToWindow) handler.postDelayed(this, 55L)
                } else if (longPress) v.performLongClick()
            }
        }
        val interrupt: () -> Unit = { state.interruptHold(); handler.removeCallbacks(holdTask) }
        fun stopHold() { interrupt(); activeHolds.remove(interrupt) }
        val cancel: () -> Unit = { state.clear(); stopHold(); v.isPressed = false }
        v.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    if (!interactive() || !v.isAttachedToWindow) return@setOnTouchListener false
                    cancel(); activePresses.remove(cancel)
                    val overlapping = activePresses.isNotEmpty()
                    if (overlapping) { cancelGlide(); interruptHolds(); cancelPreview() }
                    val allowHold = !overlapping && (longPress || repeatAction != null)
                    state.start(event.getPointerId(0), allowHold)
                    activePresses.add(cancel); v.isPressed = true
                    if (state.canHold) {
                        activeHolds.add(interrupt)
                        handler.postDelayed(holdTask, if (repeatAction != null) 380L else ViewConfiguration.getLongPressTimeout().toLong())
                    }
                    true
                }
                MotionEvent.ACTION_POINTER_DOWN -> {
                    val index = event.actionIndex
                    stopHold(); cancelGlide(); interruptHolds(); cancelPreview()
                    if (interactive() && KeyTouchRules.inside(event.getX(index), event.getY(index), v.width, v.height, 0))
                        state.add(event.getPointerId(index))
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val index = if (state.primaryId >= 0) event.findPointerIndex(state.primaryId) else -1
                    if (index >= 0) {
                        val inside = KeyTouchRules.inside(event.getX(index), event.getY(index), v.width, v.height, touchSlop)
                        if (!inside) stopHold()
                        v.isPressed = inside
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                    val index = event.actionIndex
                    val id = event.getPointerId(index)
                    if (id == state.primaryId) stopHold()
                    val valid = (event.flags and MotionEvent.FLAG_CANCELED) == 0 &&
                        KeyTouchRules.inside(event.getX(index), event.getY(index), v.width, v.height, touchSlop)
                    val click = state.release(id, valid)
                    if (event.actionMasked == MotionEvent.ACTION_UP || !state.active) {
                        cancel(); activePresses.remove(cancel)
                    }
                    if (click && interactive() && v.isAttachedToWindow) { releaseAge(event.eventTime); v.performClick() }
                    true
                }
                MotionEvent.ACTION_CANCEL -> { cancel(); activePresses.remove(cancel); true }
                else -> true
            }
        }
    }
    private fun deleteKey(row: LinearLayout, weight: Float = 1.35f, heightPx: Int = dp(prefs.height())) {
        val v = key(row, "⌫", weight, true, 23f, heightPx, commitFirst = true) { erase() }
        controlTouch(v, repeatAction = erase)
    }
}
