package alsistemas.uaiteclado

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.PopupWindow
import android.widget.ScrollView

/** Three reusable native slots. Rendering is independent of editor and worker state. */
internal class SuggestionStrip(private val context: Context, private val views: KeyboardViews, val bar: LinearLayout, private val onAccept: (Int) -> Unit) {
    private val normalTypeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
    private val primaryTypeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
    private val suggestionViews = mutableListOf<TextView>()
    private val suggestionDividers = mutableListOf<View>()
    private var popup: PopupWindow? = null
    private var extraWords = emptyList<String>()
    private var visibleCount = 0
    private var shownWords = emptyList<String>()
    private var shownAdd: String? = null
    private val more = TextView(context).apply {
        text = "⌄"; textSize = 22f; gravity = Gravity.CENTER; setTextColor(views.ink)
        contentDescription = "Mais sugestões"; visibility = View.GONE
        setOnClickListener { if (popup != null) closePopup() else openPopup() }
    }
    init {
        repeat(3) { index ->
            if (index > 0) {
                val divider = View(context).apply { setBackgroundColor(views.divider); visibility = View.GONE }
                suggestionDividers.add(divider)
                bar.addView(divider, LinearLayout.LayoutParams(views.dp(1), views.dp(20)))
            }
            val slot = TextView(context).apply {
                textSize = 15f; includeFontPadding = false; gravity = Gravity.CENTER; setTextColor(views.ink); maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                visibility = View.GONE
                setOnClickListener { onAccept(index) }
            }
            suggestionViews.add(slot)
            bar.addView(slot, LinearLayout.LayoutParams(0, views.dp(KeyboardGeometry.SUGGESTION_HEIGHT), 1f))
        }
        bar.addView(more, LinearLayout.LayoutParams(views.dp(36), views.dp(KeyboardGeometry.SUGGESTION_HEIGHT)))
        bar.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) = Unit
            override fun onViewDetachedFromWindow(v: View) = closePopup()
        })
    }
    private fun closePopup() { val old = popup; popup = null; old?.dismiss() }
    private fun openPopup() {
        if (!bar.isAttachedToWindow || bar.width <= 0) return
        // Preview expressions already in the compact strip, preserving choice indices.
        val items = shownWords.mapIndexedNotNull { index, word ->
            if (word.contains(' ')) index to word else null
        } + extraWords.mapIndexed { index, word -> visibleCount + index to word }
        if (items.isEmpty()) return
        val content = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val scroll = ScrollView(context).apply { addView(content) }
        val width = bar.width
        val height = views.dp(44 * maxOf(items.size.coerceAtMost(4), if (items.any { it.second.length > 40 && it.second.contains(' ') }) 3 else 1))
        val window = PopupWindow(scroll, width, height, false).apply {
            setBackgroundDrawable(views.surfaceBackground()); isOutsideTouchable = true
            elevation = views.dp(6).toFloat(); inputMethodMode = PopupWindow.INPUT_METHOD_NOT_NEEDED
        }
        items.forEach { (index, word) ->
            val item = views.label(word, 16f, views.panelColor).apply {
                contentDescription = word
                if (word.contains(' ')) {
                    minHeight = views.dp(44)
                    setPadding(views.dp(8), views.dp(6), views.dp(8), views.dp(6))
                } else {
                    maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
                }
                setOnClickListener {
                    if (popup === window) { closePopup(); onAccept(index) }
                }
            }
            content.addView(item, LinearLayout.LayoutParams(-1, if (word.contains(' ')) -2 else views.dp(44)))
        }
        popup = window
        window.setOnDismissListener { if (popup === window) popup = null }
        try { window.showAsDropDown(bar, 0, -bar.height - height, Gravity.START) }
        catch (_: RuntimeException) { closePopup() }
    }
    fun show(words: List<String>, addWord: String? = null, extra: List<String> = emptyList()) {
        closePopup()
        if (extraWords != extra) extraWords = extra.toList()
        visibleCount = words.size
        val moreVisibility = if (extra.isEmpty() && words.none { it.contains(' ') }) View.GONE else View.VISIBLE
        if (more.visibility != moreVisibility) more.visibility = moreVisibility
        // A context change still dismisses the popup, even if its labels match.
        if (shownWords == words && shownAdd == addWord) return
        val oldWords = shownWords
        val oldAdd = shownAdd
        shownWords = words.toList(); shownAdd = addWord
        suggestionViews.forEachIndexed { index, view ->
            val word = words.getOrNull(index)
            val add = word != null && word == addWord
            val oldWord = oldWords.getOrNull(index)
            if (oldWord == word && (oldWord != null && oldWord == oldAdd) == add) return@forEachIndexed
            val label = if (add) "+ $word" else word.orEmpty()
            val description = if (add) "Adicionar $word ao dicionário pessoal" else word
            if (!android.text.TextUtils.equals(view.contentDescription, description)) view.contentDescription = description
            if (!android.text.TextUtils.equals(view.text, label)) {
                val expression = word?.contains(' ') == true
                view.maxLines = if (expression) 2 else 1
                view.textSize = if (expression) 12f else 15f
                view.text = label
            }
            val primary = index == 1 && word != null && !add
            val color = if (primary) views.accent else views.ink
            if (view.currentTextColor != color) view.setTextColor(color)
            val face = if (primary) primaryTypeface else normalTypeface
            if (view.typeface !== face) view.typeface = face
            val visible = if (word == null) View.GONE else View.VISIBLE
            if (view.visibility != visible) view.visibility = visible
        }
        suggestionDividers.forEachIndexed { index, view ->
            val visible = if (words.size > index + 1) View.VISIBLE else View.GONE
            if (view.visibility != visible) view.visibility = visible
        }
    }
}
