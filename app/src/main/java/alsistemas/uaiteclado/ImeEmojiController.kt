package alsistemas.uaiteclado

import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/** Main-thread owner of emoji panel, usage store and reusable quick slots. */
internal class ImeEmojiController(private val context: Context, private val views: KeyboardViews,
    private val allowed: () -> Boolean, private val personal: () -> Boolean,
    private val contextEnabled: () -> Boolean, private val lettersPage: () -> Boolean,
    private val insert: (String) -> Unit, private val erase: () -> Unit, private val close: () -> Unit, private val capture: () -> Unit) {
    private val store by lazy { EmojiStore(context) }
    private var panel: EmojiPanel? = null
    private var panelGeneration = 0L
    private var quickRow: LinearLayout? = null
    private var quickGlyphs = emptyList<String>()
    private val quickEmojiViews = mutableListOf<TextView>()
    private val quickState = QuickEmojiState()
    fun releasePanel() { panelGeneration++; panel?.release(); panel = null }
    fun resetQuick() { quickRow = null; quickEmojiViews.clear(); quickGlyphs = emptyList(); quickState.invalidate() }
    fun attachQuick(row: LinearLayout) { resetQuick(); quickRow = row; update() }
    fun record(glyph: String) { if (allowed() && personal()) { store.record(glyph); quickState.invalidate() } }
    fun render(parent: LinearLayout, height: Int) {
        releasePanel()
        val generation = panelGeneration
        panel = EmojiPanel(context, views, store, { generation == panelGeneration && allowed() },
            personal, insert, erase, { if (generation == panelGeneration) close() }, capture).also { it.render(parent, height) }
    }
    fun update(context: KeyboardLogic.SuggestionContext? = null) {
        val row = quickRow ?: return
        if (!allowed()) { row.visibility = View.GONE; quickGlyphs = emptyList(); quickState.invalidate(); return }
        val suggested = if (contextEnabled())
            EmojiCatalog.contextual(context?.let { it.prefix.ifBlank { it.previous.lastOrNull().orEmpty() } }.orEmpty()) else emptyList()
        val usePersonal = personal()
        val base = quickState.base(usePersonal) { if (usePersonal) store.quick() else EmojiCatalog.defaults }
        val glyphs = QuickEmojiState.merge(suggested, base)
        if (glyphs == quickGlyphs) return
        quickGlyphs = glyphs; row.visibility = View.VISIBLE
        if (quickEmojiViews.isEmpty()) repeat(8) { index ->
            val slot = views.label("", 21f, views.panelColor).apply {
                includeFontPadding = true; maxLines = 1
                setAutoSizeTextTypeUniformWithConfiguration(7, 21, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                background = android.graphics.drawable.StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_pressed), views.rounded(views.pressed, 6))
                    addState(intArrayOf(), views.rounded(android.graphics.Color.TRANSPARENT, 6))
                }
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
                    if (isAttachedToWindow && lettersPage() && quickRow === row && current != null && (expected == null || expected == current)) insert(current)
                }
            }
            quickEmojiViews.add(slot)
            row.addView(slot, LinearLayout.LayoutParams(0, views.dp(38), 1f))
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
}
