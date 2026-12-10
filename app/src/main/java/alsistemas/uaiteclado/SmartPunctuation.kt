package alsistemas.uaiteclado

/** Small, conservative prose-only edits. No dictionary or Android access. */
internal object SmartPunctuation {
    const val DOUBLE_SPACE_MS = 700L
    const val READ_LIMIT = 96
    data class Edit(val remove: Int, val insert: String, val undo: Boolean = false)
    // Track the last manually entered mark; eligibility depends on the full suffix.
    fun tracksMark(text: String?): Boolean = text?.length == 1 && text[0] in ",.;:!?…"
    internal val colonCues = setOf("atenção", "atencao", "aviso", "exemplo", "observação", "observacao", "resumo", "importante", "nota", "lembrete", "resultado", "pergunta", "resposta")
    private val expressiveSuffix = Regex("[!?]{1,3}\\z")
    private fun spacingLeft(before: String, previous: String): String? {
        if (!before.endsWith(previous)) return null
        return when (previous) {
            ",", ";", "…" -> before.dropLast(1)
            "!", "?" -> expressiveSuffix.find(before)?.let { before.substring(0, it.range.first) }
            "." -> before.takeIf { it.endsWith("...") }?.dropLast(3)
            ":" -> before.dropLast(1).takeIf { left ->
                word.find(left)?.value?.lowercase(java.util.Locale.ROOT) in colonCues
            }
            else -> null
        }
    }
    private val word = Regex("[\\p{L}\\p{M}]{2,32}\\z")
    private fun proseWord(before: String): Boolean {
        val match = word.find(before) ?: return false
        if (before.length >= READ_LIMIT && match.range.first == 0) return false
        return EditorTextRules.safePrefixLeft(before.substring(0, match.range.first))
    }
    fun decide(before: String, after: String, input: String, previous: String?, elapsedMs: Long,
               doubleSpace: Boolean, prosePeriodSpacing: Boolean = false): Edit? {
        // Never change text in the middle of a token or across a selection.
        if (after.isNotEmpty()) return null
        if (input.length != 1) return null
        if (tracksMark(input) && before.endsWith(' ')) {
            val left = before.trimEnd(' ')
            val count = before.length - left.length
            if (count in 1..3 && proseWord(left)) return Edit(count, input, true)
        }
        if (doubleSpace && input == " " && previous == " " && elapsedMs in 0..DOUBLE_SPACE_MS &&
            before.endsWith(' ') && proseWord(before.dropLast(1))) return Edit(1, ". ", true)
        // A full stop followed by an explicit capital may end a prose sentence.
        // Restrict this to greetings or multiple plain words; never split a domain.
        if (prosePeriodSpacing && previous == "." && input[0].isUpperCase() && before.endsWith('.') && !before.endsWith("..")) {
            val body = before.dropLast(1).substringAfterLast('\n').substringAfterLast(". ")
            if (body.length < READ_LIMIT - 1 && Regex("[\\p{L}\\p{M}]+(?: [\\p{L}\\p{M}]+)*").matches(body) &&
                (body.contains(' ') || body.lowercase(java.util.Locale.ROOT) in setOf("olá", "ola", "oi"))) return Edit(0, " $input")
        }
        // A single period is never sufficient: domains, abbreviations and versions are common.
        // Colon spacing is restricted to a few prose cues, not protocols or identifiers.
        if (previous != null && tracksMark(previous) && input[0].isLetter() &&
            spacingLeft(before, previous)?.let(::proseWord) == true) return Edit(0, " $input")
        return null
    }
}
