package alsistemas.uaiteclado

/** Small, conservative prose-only edits. No dictionary or Android access. */
internal object SmartPunctuation {
    const val DOUBLE_SPACE_MS = 700L
    const val READ_LIMIT = 96
    data class Edit(val remove: Int, val insert: String, val undo: Boolean = false)
    fun spacesAfter(text: String?): Boolean = text?.length == 1 && text[0] in ",;!?"
    private val word = Regex("[\\p{L}\\p{M}]{2,32}\\z")
    private fun proseWord(before: String): Boolean {
        val match = word.find(before) ?: return false
        if (before.length >= READ_LIMIT && match.range.first == 0) return false
        return EditorTextRules.safePrefixLeft(before.substring(0, match.range.first))
    }
    fun decide(before: String, after: String, input: String, previous: String?, elapsedMs: Long,
               doubleSpace: Boolean): Edit? {
        // Never change text in the middle of a token or across a selection.
        if (after.isNotEmpty()) return null
        if (input.length != 1) return null
        if (input[0] in ",.;:!?" && before.endsWith(' ')) {
            val left = before.trimEnd(' ')
            val count = before.length - left.length
            if (count in 1..3 && proseWord(left)) return Edit(count, input)
        }
        if (doubleSpace && input == " " && previous == " " && elapsedMs in 0..DOUBLE_SPACE_MS &&
            before.endsWith(' ') && proseWord(before.dropLast(1))) return Edit(1, ". ", true)
        // Only a supported mark explicitly typed in this session, after a plain word.
        // Do not infer spacing after periods: domains, abbreviations and versions are common.
        if (spacesAfter(previous) && input[0].isLetter() && before.endsWith(previous!!) &&
            proseWord(before.dropLast(1))) return Edit(0, " $input")
        return null
    }
}
