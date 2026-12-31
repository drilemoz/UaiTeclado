package alsistemas.uaiteclado

import java.text.Normalizer
import java.util.Locale

internal object VoiceTextRules {
    // Explicit prefix avoids converting ordinary mentions of punctuation.
    private val commands = linkedMapOf("novo parágrafo" to "\n\n", "nova linha" to "\n", "ponto de interrogação" to "?", "ponto de exclamação" to "!", "ponto final" to ".", "dois pontos" to ":", "ponto e vírgula" to ";", "vírgula" to ",")
    private const val sentenceMarks = ".,!?;:"
    private val combiningMarks = Regex("\\p{M}+")
    private val whitespace = Regex("\\s+")
    private fun fold(text: String) = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(combiningMarks, "")
    private val commandsByKey = commands.mapKeys { fold(it.key) }
    private fun spokenPattern(text: String) = text.map { c ->
        when (c) {
            'á' -> "[aá]"; 'ã' -> "[aã]"; 'ç' -> "[cç]"; 'í' -> "[ií]"
            ' ' -> "\\s+"
            else -> Regex.escape(c.toString())
        }
    }.joinToString("")
    private val marker = Regex("(?iu)\\bcomando\\s+(" + commands.keys.joinToString("|") { spokenPattern(it) } + ")(?=\\b)")
    fun convert(text: String, punctuation: Boolean, enabled: Boolean): String {
        if (!enabled) return normalize(text, punctuation)
        val source = Normalizer.normalize(text, Normalizer.Form.NFC)
        val matches = marker.findAll(source).toList()
        if (matches.isEmpty()) return normalize(text, punctuation)
        val out = StringBuilder()
        var pos = 0
        for (match in matches) {
            val explicit = commandsByKey.getValue(fold(match.groupValues[1]).replace(whitespace, " "))
            val part = normalize(source.substring(pos, match.range.first), punctuation)
                .let { if (explicit.first() in sentenceMarks) it.trimEnd { c -> c.isWhitespace() || c in sentenceMarks } else it }
            if (part.isNotEmpty()) {
                if (out.isNotEmpty() && !out.last().isWhitespace()) out.append(' ')
                out.append(part)
            }
            out.append(explicit)
            pos = match.range.last + 1
            // Ignore punctuation attached by the speech service to the command itself.
            while (pos < source.length && source[pos] in sentenceMarks) pos++
            // Some providers separate automatic marks from the spoken command by spaces.
            // Preserve real line breaks and avoid swallowing a decimal beginning with a mark.
            var probe = pos
            while (probe < source.length && source[probe] in " \t") probe++
            while (probe < source.length && source[probe] in sentenceMarks &&
                !(source[probe] in ".," && source.getOrNull(probe + 1)?.isDigit() == true)) {
                pos = ++probe
                while (probe < source.length && source[probe] in " \t") probe++
            }
        }
        val tail = normalize(source.substring(pos), punctuation)
        if (tail.isNotEmpty()) {
            if (out.isNotEmpty() && !out.last().isWhitespace()) out.append(' ')
            out.append(tail)
        }
        return out.toString()
    }
    /** Keeps the newest words visible in the two-line preview. */
    fun tail(text: String, limit: Int = 64): String {
        if (text.length <= limit) return text
        val cut = text.takeLast(limit)
        val space = cut.indexOf(' ')
        return "…" + if (space in 0 until cut.length - 1) cut.substring(space + 1) else cut
    }
    fun deleteCommand(text: String, enabled: Boolean) = enabled &&
        fold(normalize(text, false)) == "comando apagar ultima palavra"
    enum class Action { DELETE_SENTENCE, UNDO, SEND }
    private val actions = mapOf("comando apagar frase" to Action.DELETE_SENTENCE,
        "comando desfazer" to Action.UNDO, "comando enviar" to Action.SEND)
    /** Actions only count when they are the whole utterance. */
    fun action(text: String, enabled: Boolean): Action? = if (enabled) actions[fold(normalize(text, false))] else null
    fun sentenceLength(before: String): Int = Regex("[^.!?\\n]*[.!?]*[ \\t]*$").find(before)?.value?.length ?: 0
    fun deleteLength(before: String): Int = Regex("[\\p{L}\\p{M}\\p{N}]+(?:[-'’][\\p{L}\\p{M}\\p{N}]+)*\\s*$")
        .find(before)?.value?.length ?: 0
    // Prefix is stable across revisions of the same composing segment.
    fun chunk(text: String, previous: Boolean, before: String?, composing: String?): String {
        if (text.isEmpty()) return ""
        val space = if (composing != null) composing.startsWith(' ') else
            previous && (before == null || before.lastOrNull()?.isWhitespace() == false)
        return if (space && text.first() !in ".,!?;:\n") " $text" else text
    }
    // Keep meaningful numeric separators and internal apostrophes/hyphens; remove sentence punctuation.
    fun normalize(text: String, punctuation: Boolean): String {
        if (punctuation) return text.trim()
        return buildString {
            text.forEachIndexed { i, c ->
                val before = text.getOrNull(i - 1)
                val after = text.getOrNull(i + 1)
                val numericSeparator = c in ".,:/-" && before?.isDigit() == true && after?.isDigit() == true
                val numericSuffix = c == '%' && before?.isDigit() == true
                val negative = c == '-' && after?.isDigit() == true && (before == null || before.isWhitespace() || before in "([=")
                val word = c in "-'’" && before?.isLetter() == true && after?.isLetter() == true
                val punct = Character.getType(c) in setOf(20, 21, 22, 23, 24, 29, 30)
                if (!punct || numericSeparator || numericSuffix || negative || word) append(c)
                else if (before?.isLetterOrDigit() == true && after?.isLetterOrDigit() == true) append(' ')
            }
        }.replace(whitespace, " ").trim()
    }
}
