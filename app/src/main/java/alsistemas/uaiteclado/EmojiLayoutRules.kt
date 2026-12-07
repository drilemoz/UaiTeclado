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
    fun emojiColumns(widthDp: Int) = (widthDp / 52).coerceIn(3, 8)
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
