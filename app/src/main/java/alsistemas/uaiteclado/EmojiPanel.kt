package alsistemas.uaiteclado

import android.content.Context
import android.graphics.Paint
import android.view.Gravity
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.PopupWindow

/** IME-owned search: no focus change, no editor writes until a glyph is selected. */
internal class EmojiPanel(private val context: Context, private val views: KeyboardViews, private val store: EmojiStore,
    private val allowed: () -> Boolean, private val personal: () -> Boolean, private val insert: (String) -> Unit,
    private val erase: () -> Unit, private val close: () -> Unit, private val capture: () -> Unit) {
    private var popup: PopupWindow? = null
    private var tab = if (personal()) "Recentes" else "Carinhas"
    private var query = ""
    private var searching = false
    private val paint = Paint()
    private val supported = mutableMapOf<String, Boolean>()
    private fun visible(glyph: String) = EmojiCatalog.isText(glyph) || supported.getOrPut(glyph) { paint.hasGlyph(glyph) }
    fun release() { popup?.dismiss(); popup = null; query = ""; searching = false }
    fun render(parent: LinearLayout, height: Int) {
        val body = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        parent.addView(body, LinearLayout.LayoutParams(-1, height))
        var refreshResults: (Boolean) -> Unit = {}
        fun redraw() {
            popup?.dismiss(); popup = null
            body.removeAllViews()
            val top = views.row(body)
            fun control(row: LinearLayout, text: String, desc: String, weight: Float = 1f, action: () -> Unit): TextView {
                return views.label(text, 15f, views.specialColor).apply {
                    contentDescription = desc; maxLines = 1
                    setAutoSizeTextTypeUniformWithConfiguration(9, 15, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                    setOnClickListener { if (allowed() && isAttachedToWindow) action() }
                    row.addView(this, LinearLayout.LayoutParams(0, views.dp(36), weight).apply { setMargins(views.dp(2),0,views.dp(2),0) })
                }
            }
            control(top, "ABC", "Voltar às letras") { close() }
            val searchLabel = control(top, if (searching) query.ifBlank { "Buscar emoji…" } else "Buscar", "Buscar emojis em português", 4f) { searching = !searching; query = ""; redraw() }
            searchLabel.ellipsize = android.text.TextUtils.TruncateAt.START
            fun changeQuery(next: String) {
                query = next.take(40)
                searchLabel.text = query.ifBlank { "Buscar emoji…" }
                refreshResults(false)
            }
            if (searching) control(top, "×", "Limpar busca") { changeQuery("") }
            control(top, "⌫", if (searching) "Apagar letra da busca" else "Apagar no texto") {
                if (searching) { changeQuery(query.dropLast(1)) } else erase()
            }
            top.addView(ImageView(context).apply {
                setImageResource(R.drawable.ic_toolbar_capture)
                setColorFilter(views.ink); background = views.keyBackground(true)
                val pad = views.dp(8); setPadding(pad, pad, pad, pad)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = "Capturar painel de emojis e emoticons"
                tooltipText = "Salvar imagem do teclado"
                setOnClickListener { if (allowed() && isAttachedToWindow) { popup?.dismiss(); popup = null; capture() } }
            }, LinearLayout.LayoutParams(views.dp(40), views.dp(36)).apply { setMargins(views.dp(2), 0, views.dp(2), 0) })
            if (searching) {
                // Compact local QWERTY: the app's input connection is never used for search.
                listOf("qwertyuiop", "asdfghjkl", "zxcvbnm").forEach { letters ->
                    val row = views.row(body)
                    letters.forEach { c -> control(row, c.toString(), "Buscar: $c") { if (query.length < 40) { changeQuery(query + c) } }.layoutParams.height = views.dp(25) }
                    if (letters.startsWith("z")) control(row, "␣", "Espaço na busca") { if (query.length < 40) { changeQuery(query + " ") } }.layoutParams.height = views.dp(25)
                }
            } else {
                val tabs = HorizontalScrollView(context).apply { isHorizontalScrollBarEnabled = false }
                val items = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                tabs.addView(items); body.addView(tabs, LinearLayout.LayoutParams(-1, views.dp(37)))
                val categories = (if (personal()) listOf("Recentes" to "◷", "Favoritos" to "★", "Frequentes" to "↗") else emptyList()) + (listOf(EmojiCatalog.groups.last()) + EmojiCatalog.groups.dropLast(1)).map { it.name to it.icon }
                categories.forEach { (name, icon) ->
                    items.addView(views.label(icon, 19f, if (tab == name) views.specialColor else views.panelColor).apply {
                        contentDescription = name; tooltipText = name; isSelected = tab == name
                        includeFontPadding = true; maxLines = 1
                        setAutoSizeTextTypeUniformWithConfiguration(10, 19, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                        setOnClickListener { if (allowed()) { tab = name; redraw() } }
                    }, LinearLayout.LayoutParams(views.dp(48), -1))
                }
                tabs.post { if (tabs.isAttachedToWindow) tabs.scrollTo((categories.indexOfFirst { it.first == tab } * views.dp(48) - views.dp(96)).coerceAtLeast(0),0) }
            }
            val scroll = ScrollView(context).apply { isFillViewport = false }
            val grid = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
            body.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f)); scroll.addView(grid)
            val status = views.label("", 12f, views.panelColor).apply { isClickable = false }
            body.addView(status, 1, LinearLayout.LayoutParams(-1, views.dp(20)))
            refreshResults = { preserveScroll ->
                val previousScroll = if (preserveScroll) scroll.scrollY else 0
                popup?.dismiss(); popup = null
                grid.removeAllViews()
                val glyphs = when {
                    searching -> EmojiCatalog.search(query).map { it.glyph }
                    tab == "Recentes" && personal() -> store.recent().ifEmpty { EmojiCatalog.defaults }
                    tab == "Favoritos" && personal() -> store.favorites()
                    tab == "Frequentes" && personal() -> store.frequent()
                    else -> EmojiCatalog.groups.firstOrNull { it.name == tab }?.entries?.map { it.glyph } ?: EmojiCatalog.defaults
                }.filter(::visible)
                status.text = if (searching) "${glyphs.size} resultados" else "$tab · ${glyphs.size}"
                if (glyphs.isEmpty()) grid.addView(views.label(if (searching && query.isBlank()) "Digite uma palavra" else if (tab == "Favoritos" && !searching) "Segure um emoji para fixar" else "Nenhum emoji encontrado", 14f, views.panelColor), LinearLayout.LayoutParams(-1, views.dp(42)))
                fun addRow(group: List<String>, columns: Int, text: Boolean) {
                    val row = views.row(grid)
                    val cellHeight = views.dp(if (text) 56 else 48)
                    group.forEach { glyph ->
                        val size = if (text) 17 else 25
                        val label = views.label(glyph, size.toFloat(), views.keyColor).apply {
                            includeFontPadding = true
                            maxLines = if (text) 2 else 1; contentDescription = EmojiCatalog.description(glyph)
                            setPadding(views.dp(3), views.dp(2), views.dp(3), views.dp(2))
                            setAutoSizeTextTypeUniformWithConfiguration(7, size, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                            setOnClickListener { if (allowed() && isAttachedToWindow) insert(glyph) }
                            setOnLongClickListener {
                                if (!allowed() || !isAttachedToWindow) false else { options(this, glyph) { refreshResults(true) }; true }
                            }
                        }
                        row.addView(label, LinearLayout.LayoutParams(0, cellHeight, 1f).apply {
                            setMargins(views.dp(2), views.dp(1), views.dp(2), views.dp(1))
                        })
                    }
                    repeat(columns - group.size) { row.addView(View(context), LinearLayout.LayoutParams(0, cellHeight, 1f).apply {
                        setMargins(views.dp(2), views.dp(1), views.dp(2), views.dp(1))
                    }) }
                }
                val (textItems, emojiItems) = glyphs.partition(EmojiCatalog::isText)
                val widthDp = if (body.width > 0) (body.width / context.resources.displayMetrics.density).toInt().coerceAtLeast(1)
                    else (context.resources.configuration.screenWidthDp - 16).coerceAtLeast(1)
                val emojiColumns = EmojiLayoutRules.emojiColumns(widthDp)
                emojiItems.chunked(emojiColumns).forEach { addRow(it, emojiColumns, false) }
                EmojiLayoutRules.textRows(textItems, widthDp).forEach { addRow(it.glyphs, it.columns, true) }
                if (preserveScroll) scroll.post { if (scroll.isAttachedToWindow) scroll.scrollTo(0, previousScroll) }
                else scroll.scrollTo(0, 0)
            }
            refreshResults(false)
        }
        redraw()
        // Reflow using the real IME width, including safe insets and split-screen changes.
        body.addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
            if (right > left && right - left != oldRight - oldLeft) {
                body.post { if (body.isAttachedToWindow && allowed()) refreshResults(true) }
            }
        }
    }
    private fun options(anchor: View, glyph: String, refresh: () -> Unit) {
        popup?.dismiss()
        val content = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(views.dp(6),views.dp(6),views.dp(6),views.dp(6)); background = views.surfaceBackground() }
        val variants = EmojiCatalog.choices(glyph).filter(::visible)
        variants.chunked(4).forEach { chunk ->
            val row = views.row(content)
            chunk.forEach { value -> row.addView(views.label(value, 22f, views.keyColor).apply {
                includeFontPadding = true; maxLines = 1
                setAutoSizeTextTypeUniformWithConfiguration(7, 22, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                setOnClickListener { if (allowed()) { popup?.dismiss(); insert(value) } }
            }, LinearLayout.LayoutParams(0, views.dp(44), 1f)) }
        }
        if (personal()) content.addView(views.label(if (glyph in store.favorites()) "Remover favorito" else "Fixar favorito ★", 15f, views.specialColor).apply {
            setOnClickListener { if (allowed() && personal()) { store.toggle(glyph); popup?.dismiss(); refresh() } }
        }, LinearLayout.LayoutParams(-1, views.dp(40)))
        if (content.childCount == 0) return
        val width = minOf(views.dp(300), context.resources.displayMetrics.widthPixels - views.dp(16)).coerceAtLeast(views.dp(100))
        popup = PopupWindow(content, width, -2, false).apply { setBackgroundDrawable(views.surfaceBackground()); isOutsideTouchable = true; elevation = views.dp(6).toFloat(); content.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)); showAsDropDown(anchor, 0, -anchor.height - content.measuredHeight - views.dp(4), Gravity.START) }
    }
}
