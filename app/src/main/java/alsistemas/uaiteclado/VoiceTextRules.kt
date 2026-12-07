package alsistemas.uaiteclado

internal object VoiceTextRules {
    // Explicit prefix avoids converting ordinary mentions of punctuation.
    private val commands = linkedMapOf("novo parágrafo" to "\n\n", "nova linha" to "\n", "ponto de interrogação" to "?", "ponto de exclamação" to "!", "ponto final" to ".", "dois pontos" to ":", "ponto e vírgula" to ";", "vírgula" to ",")
    private val marker = Regex("(?iu)\\bcomando\\s+(" + commands.keys.joinToString("|") { Regex.escape(it) } + ")(?=\\b)")
    fun convert(text: String, punctuation: Boolean, enabled: Boolean): String {
        if (!enabled) return normalize(text, punctuation)
        val matches = marker.findAll(text).toList()
        if (matches.isEmpty()) return normalize(text, punctuation)
        val out = StringBuilder()
        var pos = 0
        for (match in matches) {
            val explicit = commands.getValue(match.groupValues[1].lowercase(java.util.Locale.ROOT))
            val part = normalize(text.substring(pos, match.range.first), punctuation)
                .let { if (explicit.first() in ".,!?;:" ) it.trimEnd('.', ',', '!', '?', ';', ':').trimEnd() else it }
            if (part.isNotEmpty()) {
                if (out.isNotEmpty() && !out.last().isWhitespace()) out.append(' ')
                out.append(part)
            }
            out.append(explicit)
            pos = match.range.last + 1
            // Ignore punctuation attached by the speech service to the command itself.
            while (pos < text.length && text[pos] in ".,!?;:") pos++
        }
        val tail = normalize(text.substring(pos), punctuation)
        if (tail.isNotEmpty()) {
            if (out.isNotEmpty() && !out.last().isWhitespace()) out.append(' ')
            out.append(tail)
        }
        return out.toString()
    }
    fun deleteCommand(text: String, enabled: Boolean) = enabled &&
        normalize(text, false).equals("comando apagar última palavra", ignoreCase = true)
    fun deleteLength(before: String): Int = Regex("[\\p{L}\\p{M}\\p{N}]+(?:[-'’][\\p{L}\\p{M}\\p{N}]+)*\\s*$")
        .find(before)?.value?.length ?: 0
    // Prefix is stable across revisions of the same composing segment.
    fun chunk(text: String, previous: Boolean, before: String?, composing: String?): String {
        if (text.isEmpty()) return ""
        val space = if (composing != null) composing.startsWith(' ') else
            previous && (before == null || before.lastOrNull()?.isWhitespace() == false)
        return if (space && text.first() !in ".,!?;:\n") " $text" else text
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
