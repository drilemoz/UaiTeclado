package alsistemas.uaiteclado

import java.text.Normalizer
import java.util.Locale

/** Pure text rules: no Android dependencies, editor access or saved text. */
object EditorTextRules {
    data class Clause(val punctuation: Char, val cue: String)
    private val whitespace = Regex("[ \t]+")
    private val previousPattern = Regex("""(?<![\p{L}\p{M}\p{N}_/@#.:+&%=-])(?:[\p{L}\p{M}]+[ \t]+){1,3}\z""")
    private val cuePattern = Regex("""[\p{L}\p{M}]+\z""")
    private val marks = Regex("\\p{M}+")
    private fun canonical(text: String) = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFC)
    private fun fold(text: String) = Normalizer.normalize(canonical(text), Normalizer.Form.NFD).replace(marks, "")
    private val commaCues = mapOf(
        "ola" to listOf("tudo", "como", "bom"),
        "oi" to listOf("tudo", "como", "boa"),
        "bom" to listOf("então", "vamos", "eu"),
        "sim" to listOf("eu", "pode", "claro"),
        "nao" to listOf("eu", "mas", "obrigado"),
        "entao" to listOf("vamos", "como", "eu"),
        "obrigado" to listOf("amigo", "pela", "de"),
        "obrigada" to listOf("amiga", "pela", "de")
    )
    internal fun safePrefixLeft(left: String): Boolean =
        left.isEmpty() || left.last().isWhitespace() || left.last() in "([{«“\""

    internal fun safeSuggestionRight(after: String): Boolean =
        CorrectionContext.safeRight(after) || when (after.firstOrNull()) {
            '"', '\'', '…', ':' -> after.length == 1 || after[1].isWhitespace() || after[1] in ".,;!?)]}»”’"
            else -> false
        }

    fun context(before: String, prefix: String, requestedLength: Int): KeyboardLogic.SuggestionContext? {
        val prior = before.dropLast(prefix.length)
        if (prefix.isNotEmpty() && !safePrefixLeft(prior)) return null
        // Do not predict a new word immediately after a symbol without a separator.
        // This avoids joining predictions to URLs, decimals and punctuation.
        if (prefix.isEmpty() && prior.isNotEmpty() && !prior.last().isWhitespace()) return null
        val trimmed = prior.trimEnd(' ', '\t')
        val punctuation = trimmed.lastOrNull()
        val clause = if (trimmed.length < prior.length && punctuation != null && punctuation in ",;:") {
            val cueText = trimmed.dropLast(1).trimEnd(' ', '\t')
            val cueMatch = cuePattern.find(cueText)?.takeIf { safePrefixLeft(cueText.substring(0, it.range.first)) }
            val cue = cueMatch?.takeUnless { before.length >= requestedLength && it.range.first == 0 }
                ?.value?.takeIf { it.length <= 32 }?.let(::fold).orEmpty()
            Clause(punctuation, cue)
        } else null
        val match = previousPattern.find(prior)
        val previous = if (match == null) emptyList() else {
            val tokens = match.value.trim().split(whitespace)
            val complete = if (before.length >= requestedLength && match.range.first == 0) tokens.drop(1) else tokens
            complete.takeLastWhile { it.length <= 32 }.map(::canonical)
        }
        return KeyboardLogic.SuggestionContext(prefix, previous, clause,
            spacing = SpacingCorrection.span(before, prefix, requestedLength))
    }
    fun predictClause(clause: Clause, prefix: String): List<String> {
        val words = when (clause.punctuation) {
            ',' -> commaCues[clause.cue] ?: listOf("mas", "e", "também")
            ';' -> listOf("porém", "entretanto", "também")
            ':' -> listOf("o", "a", "um")
            else -> emptyList()
        }
        val normalized = fold(prefix)
        return words.filter { fold(it).startsWith(normalized) }
    }
    /** Keep existing separators; only add the usual space at a safe boundary. */
    fun suggestionText(word: String, after: String): String {
        val next = after.firstOrNull()
        return if (next != null && (next.isWhitespace() || next in ".,;:!?…)]}»”’\"'")) word else "$word "
    }
}
