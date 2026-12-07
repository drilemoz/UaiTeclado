package alsistemas.uaiteclado

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/** Three reusable native slots. Rendering is independent of editor and worker state. */
internal class SuggestionStrip(context: Context, private val views: KeyboardViews, val bar: LinearLayout, onAccept: (Int) -> Unit) {
    private val normalTypeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL)
    private val primaryTypeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
    private val suggestionViews = mutableListOf<TextView>()
    private val suggestionDividers = mutableListOf<View>()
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
    }
    fun show(words: List<String>, addWord: String? = null) {
        suggestionViews.forEachIndexed { index, view ->
            val word = words.getOrNull(index)
            val add = word != null && word == addWord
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
