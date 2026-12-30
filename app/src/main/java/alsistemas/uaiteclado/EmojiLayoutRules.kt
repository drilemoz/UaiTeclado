package alsistemas.uaiteclado

/** Responsive grid sizing: long text faces get an entire row, not a narrow emoji cell. */
internal object EmojiLayoutRules {
    /** Used glyphs (including skin tones) by descending count; the rest keep catalog order. */
    fun ordered(catalog: List<String>, usage: Map<String, Int>): List<String> =
        usage.entries.filter { it.value > 0 }.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .map { it.key }.plus(catalog).distinct()
    /** Consecutive items of the same kind, so emoji and text faces can mix without reordering. */
    fun runs(glyphs: List<String>, isText: (String) -> Boolean): List<Pair<Boolean, List<String>>> {
        val result = mutableListOf<Pair<Boolean, MutableList<String>>>()
        for (glyph in glyphs) {
            val text = isText(glyph)
            if (result.lastOrNull()?.first != text) result.add(text to mutableListOf())
            result.last().second.add(glyph)
        }
        return result
    }
    data class TextRow(val glyphs: List<String>, val columns: Int)
    // Compact grid, with at least 44 dp per emoji on ordinary phone widths.
    const val HEADER_HEIGHT = 44
    const val SEARCH_KEY_HEIGHT = 30
    const val STATUS_HEIGHT = 18
    const val GLYPH_HEIGHT = 44
    const val TEXT_FACE_HEIGHT = 44
    fun emojiColumns(widthDp: Int) = (widthDp / 44).coerceIn(3, 10)
    fun panelHeight(boardHeightPx: Int, toolbarHeightPx: Int) = boardHeightPx + toolbarHeightPx
    fun fitsQuick(glyph: String) = glyph.codePointCount(0, glyph.length) <= 3
    /** Short faces share a dense row; long ones keep a whole row. Order never changes. */
    fun textColumns(glyph: String, widthDp: Int): Int {
        val length = glyph.codePointCount(0, glyph.length)
        return when {
            widthDp < 240 || length >= 8 -> 1
            length <= 3 -> (widthDp / 60).coerceIn(3, 6)
            else -> (widthDp / 115).coerceIn(2, 3)
        }
    }
    fun textRows(glyphs: List<String>, widthDp: Int): List<TextRow> = buildList {
        var pending = mutableListOf<String>()
        var columns = 0
        fun flush() {
            if (pending.isNotEmpty()) { add(TextRow(pending.toList(), columns)); pending = mutableListOf() }
        }
        for (glyph in glyphs) {
            val own = textColumns(glyph, widthDp)
            if (pending.isNotEmpty() && pending.size >= minOf(columns, own)) flush()
            columns = if (pending.isEmpty()) own else minOf(columns, own)
            pending.add(glyph)
        }
        flush()
    }
}
