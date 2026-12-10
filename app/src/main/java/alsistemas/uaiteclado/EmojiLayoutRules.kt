package alsistemas.uaiteclado

/** Responsive grid sizing: long text faces get an entire row, not a narrow emoji cell. */
internal object EmojiLayoutRules {
    const val defaultTab = "Carinhas"
    data class Category(val name: String, val label: String)
    fun categories(personal: Boolean): List<Category> =
        (if (personal) listOf(Category("Recentes", "Recentes"), Category("Favoritos", "Favoritos"), Category("Frequentes", "Usados")) else emptyList()) +
            listOf(Category("Todos", "Todos"), Category("Carinhas", "Carinhas"), Category("Emoticons", "Emoticons"),
                Category("Pessoas", "Pessoas"), Category("Natureza", "Natureza"), Category("Comida", "Comida"),
                Category("Objetos", "Objetos"), Category("Símbolos", "Símbolos"), Category("Bandeiras", "Bandeiras"))
    data class TextRow(val glyphs: List<String>, val columns: Int)
    // Compact grid, with at least 44 dp per emoji on ordinary phone widths.
    const val HEADER_HEIGHT = 44
    const val CATEGORY_HEIGHT = 28
    const val SEARCH_KEY_HEIGHT = 30
    const val STATUS_HEIGHT = 18
    const val GLYPH_HEIGHT = 44
    const val TEXT_FACE_HEIGHT = 52
    fun emojiColumns(widthDp: Int) = (widthDp / 44).coerceIn(3, 10)
    fun categoryColumns(widthDp: Int, count: Int): Int {
        val total = count.coerceAtLeast(1)
        val max = (widthDp / 53).coerceIn(2, 6).coerceAtMost(total)
        val rows = (total + max - 1) / max
        return (total + rows - 1) / rows
    }
    fun panelHeight(boardHeightPx: Int, toolbarHeightPx: Int) = boardHeightPx + toolbarHeightPx
    fun fitsQuick(glyph: String) = glyph.codePointCount(0, glyph.length) <= 3
    fun textRows(glyphs: List<String>, widthDp: Int): List<TextRow> = buildList {
        val columns = if (widthDp >= 240) 2 else 1
        var pending = mutableListOf<String>()
        fun flush() {
            if (pending.isNotEmpty()) { add(TextRow(pending.toList(), columns)); pending = mutableListOf() }
        }
        for (glyph in glyphs) {
            if (columns == 1 || glyph.codePointCount(0, glyph.length) >= 8) {
                flush(); add(TextRow(listOf(glyph), 1))
            } else {
                pending.add(glyph)
                if (pending.size == columns) flush()
            }
        }
        flush()
    }
}
