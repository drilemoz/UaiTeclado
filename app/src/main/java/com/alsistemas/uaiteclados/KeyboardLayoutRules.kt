package com.alsistemas.uaiteclados

/** Pure layout policy shared by rendering and tests. */
internal object KeyboardLayoutRules {
    const val LETTERS = 0
    const val NUMBERS = 1
    const val SYMBOLS = 2
    const val EMOJI = 3
    val numberRows = listOf("1234567890", "@#$%&-+()\"", "/:;!?'")
    val symbolRows = listOf("[]{}^*=<>\\", "_|~€£¥•", "!?'")
    // Comma and period are always in the same bottom-row positions on text pages.
    val bottomWeights = listOf(1.35f, 1f, 5f, 1f, 1.65f)
    fun bottomLabels(page: Int, enter: String) = listOf(if (page == LETTERS) "123" else "ABC", ",", "espaço", ".", enter)
    enum class Field { TEXT, NUMBER, PHONE, DATE, TIME, DATETIME }
    fun restrictedRows(field: Field, signed: Boolean, decimal: Boolean): List<String> = when (field) {
        Field.NUMBER -> listOf("123", "456", "789", buildString { if (signed) append("-+"); append('0'); if (decimal) append(".,") })
        Field.PHONE -> listOf("123", "456", "789", "*0#+,;")
        Field.DATE -> listOf("123", "456", "789", "0/.-")
        Field.TIME -> listOf("123", "456", "789", "0:")
        Field.DATETIME -> listOf("123", "456", "789", "0/.-: ")
        Field.TEXT -> emptyList()
    }
    fun pageFor(requested: Int, field: Field, emojiEnabled: Boolean): Int = when {
        field != Field.TEXT -> NUMBERS
        requested !in LETTERS..EMOJI || (requested == EMOJI && !emojiEnabled) -> LETTERS
        else -> requested
    }
    data class Enter(val label: String, val description: String, val action: Int?)
    fun enter(noAction: Boolean, multiline: Boolean, action: Int, customLabel: String? = null, customId: Int = 0): Enter {
        if (noAction || multiline) return Enter("↵", "Enter: nova linha", null)
        if (!customLabel.isNullOrBlank()) return Enter(customLabel, customLabel, customId)
        // Stable Android EditorInfo IME_ACTION_* values; unknown actions fall back to Enter.
        val label = when (action) { 2 -> "ir"; 3 -> "buscar"; 4 -> "enviar"; 5 -> "próximo"; 6 -> "OK"; 7 -> "anterior"; else -> null }
        return if (label == null) Enter("↵", "Enter: nova linha", null) else Enter(label, if (action == 6) "Concluir" else label, action)
    }
}
