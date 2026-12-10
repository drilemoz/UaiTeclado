package alsistemas.uaiteclado

import android.content.Context
import android.graphics.Paint
import android.view.Gravity
import android.view.View
import android.widget.BaseAdapter
import android.widget.ListView
import android.view.ViewGroup
import android.graphics.Color
import android.graphics.drawable.StateListDrawable
import android.widget.LinearLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.PopupWindow

/** IME-owned search: no focus change, no editor writes until a glyph is selected. */
internal class EmojiPanel(private val context: Context, private val views: KeyboardViews, private val store: EmojiStore,
    private val allowed: () -> Boolean, private val personal: () -> Boolean, private val insert: (String) -> Unit,
    private val erase: () -> Unit, private val close: () -> Unit, private val capture: () -> Unit) {
    private var popup: PopupWindow? = null
    private var tab = EmojiLayoutRules.defaultTab
    private var query = ""
    private var searching = false
    private val paint = Paint()
    private val supported = mutableMapOf<String, Boolean>()
    private fun visible(glyph: String) = EmojiCatalog.isText(glyph) || supported.getOrPut(glyph) { paint.hasGlyph(glyph) }
    fun release() { popup?.dismiss(); popup = null; query = ""; searching = false; supported.clear() }
    fun render(parent: LinearLayout, height: Int) {
        val body = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        parent.addView(body, LinearLayout.LayoutParams(-1, height))
        var refreshResults: (Boolean) -> Unit = {}
        fun widthDp() = if (body.width > 0) (body.width / context.resources.displayMetrics.density).toInt().coerceAtLeast(1)
            else (context.resources.configuration.screenWidthDp - 16).coerceAtLeast(1)
        var categoryColumns = 0
        fun redraw() {
            popup?.dismiss(); popup = null
            body.removeAllViews()
            val top = views.row(body)
            fun control(row: LinearLayout, text: String, desc: String, weight: Float = 1f, exit: Boolean = false, action: () -> Unit): TextView {
                return views.label(text, 15f, views.specialColor).apply {
                    contentDescription = desc; maxLines = 1
                    setAutoSizeTextTypeUniformWithConfiguration(9, 15, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                    // Leaving the panel must not depend on emoji insertion permission.
                    setOnClickListener { if (isAttachedToWindow && (exit || allowed())) action() }
                    if (exit) {
                        background = views.enterBackground(0, 0)
                        setTextColor(views.onAccent)
                    }
                    row.addView(this, LinearLayout.LayoutParams(0, views.dp(EmojiLayoutRules.HEADER_HEIGHT), weight).apply { setMargins(views.dp(2),0,views.dp(2),0) })
                }
            }
            control(top, "‹ Letras", "Voltar ao teclado de letras (ABC)", 1.9f, exit = true) { close() }
            val searchLabel = control(top, if (searching) query.ifBlank { "Buscar emoji…" } else "Buscar", "Buscar emojis em português", 3.2f) { searching = !searching; query = ""; redraw() }
            searchLabel.ellipsize = android.text.TextUtils.TruncateAt.START
            fun changeQuery(next: String) {
                query = next.take(40)
                searchLabel.text = query.ifBlank { "Buscar emoji…" }
                refreshResults(false)
            }
            if (searching) control(top, "×", "Fechar busca e voltar às categorias") { searching = false; query = ""; redraw() }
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
            }, LinearLayout.LayoutParams(views.dp(40), views.dp(EmojiLayoutRules.HEADER_HEIGHT)).apply { setMargins(views.dp(2), 0, views.dp(2), 0) })
            if (searching) {
                // Compact local QWERTY: the app's input connection is never used for search.
                listOf("qwertyuiop", "asdfghjkl", "zxcvbnm").forEach { letters ->
                    val row = views.row(body)
                    letters.forEach { c -> control(row, c.toString(), "Buscar: $c") { if (query.length < 40) { changeQuery(query + c) } }.layoutParams.height = views.dp(EmojiLayoutRules.SEARCH_KEY_HEIGHT) }
                    if (letters.startsWith("z")) control(row, "␣", "Espaço na busca") { if (query.length < 40) { changeQuery(query + " ") } }.layoutParams.height = views.dp(EmojiLayoutRules.SEARCH_KEY_HEIGHT)
                }
            } else {
                val categories = EmojiLayoutRules.categories(personal())
                categoryColumns = EmojiLayoutRules.categoryColumns(widthDp(), categories.size)
                categories.chunked(categoryColumns).forEach { section ->
                    val row = views.row(body, 2)
                    section.forEach { category ->
                        row.addView(views.label(category.label, 11f, views.panelColor).apply {
                            contentDescription = category.name; tooltipText = category.name
                            isSelected = tab == category.name; maxLines = 1
                            setPadding(views.dp(1), 0, views.dp(1), 0)
                            setAutoSizeTextTypeUniformWithConfiguration(8, 11, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                            background = flatBackground(isSelected)
                            setOnClickListener { if (allowed() && isAttachedToWindow) { tab = category.name; redraw() } }
                        }, LinearLayout.LayoutParams(0, views.dp(EmojiLayoutRules.CATEGORY_HEIGHT), 1f).apply { setMargins(views.dp(1), views.dp(1), views.dp(1), views.dp(1)) })
                    }
                    repeat(categoryColumns - section.size) {
                        row.addView(View(context), LinearLayout.LayoutParams(0, views.dp(EmojiLayoutRules.CATEGORY_HEIGHT), 1f))
                    }
                }
            }
            val status = views.label("", 12f, views.panelColor).apply {
                isClickable = false; background = null; gravity = Gravity.CENTER_VERTICAL or Gravity.START
                setPadding(views.dp(8), 0, views.dp(8), 0)
            }
            body.addView(status, LinearLayout.LayoutParams(-1, views.dp(EmojiLayoutRules.STATUS_HEIGHT)))
            val list = ListView(context).apply {
                divider = null; dividerHeight = 0; cacheColorHint = Color.TRANSPARENT
                selector = android.graphics.drawable.ColorDrawable(Color.TRANSPARENT)
                isVerticalScrollBarEnabled = true
                setPadding(views.dp(4), 0, views.dp(4), 0)
            }
            body.addView(list, LinearLayout.LayoutParams(-1, 0, 1f))
            val adapter = GlyphRowsAdapter { anchor, glyph -> options(anchor, glyph) { refreshResults(true) } }
            list.adapter = adapter
            refreshResults = { preserveScroll ->
                val previousPosition = if (preserveScroll) list.firstVisiblePosition else 0
                val previousTop = if (preserveScroll) list.getChildAt(0)?.top ?: 0 else 0
                popup?.dismiss(); popup = null
                val glyphs = when {
                    searching -> EmojiCatalog.search(query).map { it.glyph }
                    tab == "Todos" -> EmojiCatalog.all.map { it.glyph }
                    tab == "Recentes" && personal() -> store.recent()
                    tab == "Favoritos" && personal() -> store.favorites()
                    tab == "Frequentes" && personal() -> store.frequent()
                    else -> EmojiCatalog.groups.firstOrNull { it.name == tab }?.entries?.map { it.glyph } ?: EmojiCatalog.defaults
                }.filter(::visible)
                status.text = if (searching) "${glyphs.size} resultados" else "$tab · ${glyphs.size}"
                val (textItems, emojiItems) = glyphs.partition(EmojiCatalog::isText)
                val widthDp = widthDp()
                val emojiColumns = EmojiLayoutRules.emojiColumns(widthDp)
                val rows = emojiItems.chunked(emojiColumns).map { GlyphRow(it, emojiColumns, false) } +
                    EmojiLayoutRules.textRows(textItems, widthDp).map { GlyphRow(it.glyphs, it.columns, true) }
                adapter.replace(rows, when {
                    searching && query.isBlank() -> "Digite uma palavra"
                    tab == "Favoritos" && !searching -> "Segure um emoji para fixar"
                    tab == "Recentes" && !searching -> "Nenhum emoji recente. Abra Carinhas ou Todos."
                    tab == "Frequentes" && !searching -> "Use emojis para preencher esta lista"
                    else -> "Nenhum emoji encontrado"
                })
                list.setSelectionFromTop(previousPosition.coerceIn(0, (adapter.count - 1).coerceAtLeast(0)), previousTop)
            }
            refreshResults(false)
        }
        redraw()
        // Reflow using the real IME width, including safe insets and split-screen changes.
        body.addOnLayoutChangeListener { _, left, _, right, _, oldLeft, _, oldRight, _ ->
            if (right > left && right - left != oldRight - oldLeft) {
                body.post {
                    if (body.isAttachedToWindow && allowed()) {
                        val next = EmojiLayoutRules.categoryColumns(widthDp(), EmojiLayoutRules.categories(personal()).size)
                        if (!searching && next != categoryColumns) redraw() else refreshResults(true)
                    }
                }
            }
        }
    }
    private fun flatBackground(selected: Boolean = false) = StateListDrawable().apply {
        addState(intArrayOf(android.R.attr.state_pressed), views.rounded(views.pressed, 8))
        addState(intArrayOf(), views.rounded(if (selected) views.specialColor else Color.TRANSPARENT, 8))
    }
    private data class GlyphRow(val glyphs: List<String>, val columns: Int, val text: Boolean)
    private inner class GlyphRowsAdapter(private val onOptions: (View, String) -> Unit) : BaseAdapter() {
        private var rows = emptyList<GlyphRow>()
        private var emptyMessage = ""
        fun replace(next: List<GlyphRow>, message: String) {
            rows = next; emptyMessage = message; notifyDataSetChanged()
        }
        override fun getCount() = rows.size.coerceAtLeast(1)
        override fun getItem(position: Int): GlyphRow? = rows.getOrNull(position)
        override fun getItemId(position: Int) = position.toLong()
        override fun areAllItemsEnabled() = false
        override fun isEnabled(position: Int) = getItem(position) != null
        override fun getViewTypeCount() = 3
        override fun getItemViewType(position: Int) = getItem(position)?.let { if (it.text) 1 else 0 } ?: 2
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val data = getItem(position)
            if (data == null) return ((convertView as? TextView) ?: views.label("", 14f, views.panelColor).apply {
                background = null; isClickable = false; setPadding(views.dp(6), views.dp(4), views.dp(6), views.dp(4))
            }).apply { text = emptyMessage }
            val row = (convertView as? LinearLayout) ?: LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            }
            val text = data.text
            val cellHeight = views.dp(if (text) EmojiLayoutRules.TEXT_FACE_HEIGHT else EmojiLayoutRules.GLYPH_HEIGHT)
            val size = if (text) 17 else 25
            if (row.childCount != data.columns) {
                row.removeAllViews()
                repeat(data.columns) {
                    row.addView(views.label("", size.toFloat(), views.panelColor).apply {
                        includeFontPadding = true
                        maxLines = if (text) 2 else 1
                        setPadding(views.dp(3), views.dp(2), views.dp(3), views.dp(2))
                        setAutoSizeTextTypeUniformWithConfiguration(7, size, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                        background = flatBackground()
                    }, LinearLayout.LayoutParams(0, cellHeight, 1f))
                }
            }
            repeat(data.columns) { i ->
                val label = row.getChildAt(i) as TextView
                val glyph = data.glyphs.getOrNull(i)
                label.cancelPendingInputEvents()
                label.text = glyph.orEmpty()
                label.visibility = if (glyph == null) View.INVISIBLE else View.VISIBLE
                label.contentDescription = glyph?.let(EmojiCatalog::description)
                label.setOnClickListener(if (glyph == null) null else View.OnClickListener {
                    if (allowed() && label.isAttachedToWindow) insert(glyph)
                })
                label.setOnLongClickListener(if (glyph == null) null else View.OnLongClickListener {
                    if (!allowed() || !label.isAttachedToWindow) false else { onOptions(label, glyph); true }
                })
            }
            return row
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
