package alsistemas.uaiteclado

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.graphics.drawable.StateListDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

/** Native view styling shared by keyboard, toolbar and panels. */
internal class KeyboardViews(private val context: Context) {
    private val normalTypeface = Typeface.create("sans-serif", Typeface.NORMAL)
    private val prefs = Prefs(context)
    private var palette = AndroidKeyboardTheme.resolve(context, prefs.keyboardTheme())
    private var radius = prefs.keyRadius()
    fun refreshPalette(): Boolean {
        val next = AndroidKeyboardTheme.resolve(context, prefs.keyboardTheme())
        val nextRadius = prefs.keyRadius()
        if (next == palette && nextRadius == radius) return false
        palette = next; radius = nextRadius; return true
    }
    val onAccent get() = palette.onAccent
    val pressed get() = palette.pressed
    val dark get() = palette.dark
    val ink get() = palette.ink
    val board get() = palette.board
    val keyColor get() = palette.key
    val specialColor get() = palette.special
    val toolbarColor get() = palette.toolbar
    val panelColor get() = palette.panel
    val accent get() = palette.accent
    val border get() = palette.border
    val divider get() = palette.divider
    fun dp(n: Int) = (n * context.resources.displayMetrics.density + .5f).toInt()
    fun rounded(color: Int, radius: Int = 8, stroked: Boolean = false, strokeColor: Int = border) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        if (stroked) setStroke(dp(1).coerceAtLeast(1), strokeColor)
    }
    fun keyBackground(special: Boolean = false) = StateListDrawable().apply {
        addState(intArrayOf(android.R.attr.state_pressed), rounded(pressed, radius))
        addState(intArrayOf(), rounded(if (special) specialColor else keyColor, radius))
    }
    fun keyCellBackground(special: Boolean = false) = InsetDrawable(
        keyBackground(special), dp(KeyboardGeometry.KEY_MARGIN_X), dp(KeyboardGeometry.KEY_MARGIN_Y),
        dp(KeyboardGeometry.KEY_MARGIN_X), dp(KeyboardGeometry.KEY_MARGIN_Y))
    fun enterBackground() = InsetDrawable(StateListDrawable().apply {
        // Preserve text contrast while pressed; use the same accent face.
        addState(intArrayOf(android.R.attr.state_pressed), rounded(accent, radius, true, onAccent))
        addState(intArrayOf(), rounded(accent, radius))
    }, dp(KeyboardGeometry.KEY_MARGIN_X), dp(KeyboardGeometry.KEY_MARGIN_Y),
        dp(KeyboardGeometry.KEY_MARGIN_X), dp(KeyboardGeometry.KEY_MARGIN_Y))
    fun fitKeyLabel(view: TextView, size: Int) {
        view.maxLines = 1
        view.setAutoSizeTextTypeUniformWithConfiguration(KeyboardGeometry.KEY_MIN_FIT_TEXT,
            KeyboardGeometry.keyFitMax(size), 1, android.util.TypedValue.COMPLEX_UNIT_SP)
    }
    fun surfaceBackground(color: Int = panelColor, radius: Int = 12) = rounded(color, radius, stroked = false)
    fun row(parent: LinearLayout, horizontalPadding: Int = 0) = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        setPadding(dp(horizontalPadding), 0, dp(horizontalPadding), 0)
        parent.addView(this, LinearLayout.LayoutParams(-1, -2))
    }
    fun label(text: String, size: Float, backgroundColor: Int) = TextView(context).apply {
        this.text = text
        textSize = size
        setTextColor(ink)
        gravity = Gravity.CENTER
        includeFontPadding = false
        typeface = normalTypeface
        background = when (backgroundColor) {
            specialColor -> keyBackground(true)
            keyColor -> keyBackground(false)
            else -> rounded(backgroundColor)
        }
        isClickable = true
        minHeight = 0
        minimumWidth = 0
        elevation = 0f
    }
}
