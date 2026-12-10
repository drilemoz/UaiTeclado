package alsistemas.uaiteclado

/** Pure layout policy shared by rendering and tests. */
internal object KeyboardLayoutRules {
    const val LETTERS = 0
    const val NUMBERS = 1
    const val SYMBOLS = 2
    const val EMOJI = 3
    const val SPECIALS = 4
    val numberRows = listOf("1234567890", "@#$%&-+()\"", "/:;!?'")
    val symbolRows = listOf("[]{}^*=<>\\", "_|~€£¥•", "!?'")
    fun textPageToggle(page: Int): Int = if (page == LETTERS) NUMBERS else LETTERS
    val specialRows = listOf("ºª°¹²³⁴⁵⁶⁷", "⁸⁹⁰½¼¾⅓⅔§¬", "±×÷©®™")
    fun symbolPageToggle(page: Int): Int = when (page) {
        NUMBERS -> SYMBOLS
        SYMBOLS -> SPECIALS
        else -> NUMBERS
    }
    fun symbolPageLabel(page: Int): String = when (page) {
        NUMBERS -> "#+="
        SYMBOLS -> "ºª°"
        else -> "123"
    }
    fun symbolPageDescription(page: Int): String = when (page) {
        NUMBERS -> "Símbolos comuns"
        SYMBOLS -> "Caracteres especiais"
        else -> "Números"
    }
    fun numericHold(key: String): String? = when (key) {
        "0" -> "ºª°⁰"
        "1" -> "¹½¼⅓"
        "2" -> "²½⅔"
        "3" -> "³¾⅓"
        "4" -> "⁴¼"
        "5" -> "⁵"
        "6" -> "⁶"
        "7" -> "⁷"
        "8" -> "⁸"
        "9" -> "⁹"
        else -> null
    }
    // The text page keeps only the essentials on the bottom row; emoji and comma
    // stay on the numeric/symbol pages where quick punctuation is expected.
    data class BottomKey(val label: String, val weight: Float)
    fun bottomKeys(page: Int, enter: String, emoji: Boolean, settings: Boolean): List<BottomKey> {
        return buildList {
            add(BottomKey(if (page == LETTERS) "123" else "ABC", 1.35f))
            if (page == LETTERS) {
                add(BottomKey("espaço", 6f))
            } else {
                if (emoji) add(BottomKey("☺", 1f))
                add(BottomKey(",", 1f))
                add(BottomKey("espaço", 5f - if (emoji) 1f else 0f))
            }
            add(BottomKey(".", 1f))
            add(BottomKey(enter, 1.65f))
        }
    }
    enum class Field { TEXT, NUMBER, PHONE, DATE, TIME, DATETIME }
    fun restrictedRows(field: Field, signed: Boolean, decimal: Boolean): List<String> = when (field) {
        Field.NUMBER -> listOf("123", "456", "789", buildString { if (signed) append("-+"); append('0'); if (decimal) append(".,") })
        Field.PHONE -> listOf("123", "456", "789", "*0#+,;")
        Field.DATE -> listOf("123", "456", "789", "0/.-")
        Field.TIME -> listOf("123", "456", "789", "0:")
        Field.DATETIME -> listOf("123", "456", "789", "0/.-: ")
        Field.TEXT -> emptyList()
    }
    // Three equal digit columns plus a dedicated action column. Only characters
    // allowed by restrictedRows are exposed, including all phone/date separators.
    data class SideKeys(val labels: List<String>, val span: Int = 1)
    data class NumericGrid(val digits: List<List<Char?>>, val side: List<SideKeys>)
    fun numericGrid(rows: List<String>): NumericGrid {
        require(rows.size == 4 && rows.take(3) == listOf("123", "456", "789"))
        val symbols = rows.last().filter { it != '0' }.toMutableList()
        fun take(vararg choices: Char): Char? {
            val selected = choices.firstOrNull { it in symbols } ?: return null
            symbols.remove(selected)
            return selected
        }
        val left = take(',', '*', '/', ':', '-')
        val right = take('.', '#', '+', '-', ':')
        val side = mutableListOf(SideKeys(listOf("⌫"), if (symbols.isEmpty()) 2 else 1))
        when (symbols.size) {
            0 -> side.add(SideKeys(listOf("ENTER"), 2))
            1 -> { side.add(SideKeys(listOf(symbols[0].toString()))); side.add(SideKeys(listOf("ENTER"), 2)) }
            else -> {
                side.add(SideKeys(listOf(symbols[0].toString())))
                side.add(SideKeys(symbols.drop(1).map { it.toString() }))
                side.add(SideKeys(listOf("ENTER")))
            }
        }
        return NumericGrid(rows.take(3).map { it.toList() } + listOf(listOf(left, '0', right)), side)
    }
    fun pageFor(requested: Int, field: Field, emojiEnabled: Boolean): Int = when {
        field != Field.TEXT -> NUMBERS
        requested !in LETTERS..SPECIALS || (requested == EMOJI && !emojiEnabled) -> LETTERS
        else -> requested
    }
    data class Enter(val label: String, val description: String, val action: Int?)
    // Standard IME_ACTION_SEARCH (3) completes a search; custom IDs can collide.
    fun closeAfterSearch(enter: Enter, customLabel: String?, handled: Boolean): Boolean =
        handled && enter.action == 3 && customLabel.isNullOrBlank()
    fun enter(noAction: Boolean, multiline: Boolean, action: Int, customLabel: String? = null, customId: Int = 0): Enter {
        if (noAction || (multiline && action != 3)) return Enter("↵", "Enter: nova linha", null)
        if (!customLabel.isNullOrBlank()) return Enter(customLabel, customLabel, customId)
        // Stable Android EditorInfo IME_ACTION_* values; unknown actions fall back to Enter.
        val label = when (action) { 2 -> "ir"; 3 -> "buscar"; 4 -> "enviar"; 5 -> "próximo"; 6 -> "OK"; 7 -> "anterior"; else -> null }
        return if (label == null) Enter("↵", "Enter: nova linha", null) else Enter(label, if (action == 6) "Concluir" else label, action)
    }
}
