package alsistemas.uaiteclado

internal object VoiceTextRules {
    // Prefix is stable across revisions of the same composing segment.
    fun chunk(text: String, previous: Boolean, before: String?, composing: String?): String {
        if (text.isBlank()) return ""
        val space = if (composing != null) composing.startsWith(' ') else
            previous && (before == null || before.lastOrNull()?.isWhitespace() == false)
        return if (space) " $text" else text
    }
    // Keep decimal separators and internal apostrophes/hyphens, but remove sentence punctuation.
    fun normalize(text: String, punctuation: Boolean): String {
        if (punctuation) return text.trim()
        return buildString {
            text.forEachIndexed { i, c ->
                val before = text.getOrNull(i - 1)
                val after = text.getOrNull(i + 1)
                val decimal = c in ".," && before?.isDigit() == true && after?.isDigit() == true
                val word = c in "-'’" && before?.isLetter() == true && after?.isLetter() == true
                val punct = Character.getType(c) in setOf(20, 21, 22, 23, 24, 29, 30)
                if (!punct || decimal || word) append(c)
                else if (before?.isLetterOrDigit() == true && after?.isLetterOrDigit() == true) append(' ')
            }
        }.replace(Regex("\\s+"), " ").trim()
    }
}
