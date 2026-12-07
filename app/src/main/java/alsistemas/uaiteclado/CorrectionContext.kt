package alsistemas.uaiteclado

import java.text.Normalizer
import java.util.Locale

/** Shared local context, without reading a partial or structured token as a grammatical cue. */
internal object CorrectionContext {
    private val trailing = Regex("(?<![\\p{L}\\p{M}\\p{N}_/@#.:+&%=-])(?:[\\p{L}\\p{M}]+[ \t]+){1,4}\\z")
    private val spaces = Regex("[ \t]+")
    private val prepositions = setOf("a", "ao", "aos", "de", "do", "da", "dos", "das", "para", "pra", "por", "com", "sem", "entre", "contra", "sobre", "ate", "perante", "segundo", "apos")
    private val pronouns = setOf("eu", "ele", "ela", "voce", "eles", "elas", "voces", "nos", "tu", "vos", "isso", "isto", "aquilo", "ambos", "ambas")
    private val modifiers = setOf("nao", "ja", "ainda", "sempre", "nunca", "tambem", "so", "talvez", "apenas", "realmente")
    fun fold(word: String): String = WordForms.fold(word)
    fun words(left: String, truncated: Boolean): List<String> {
        val span = trailing.find(left) ?: return emptyList()
        val words = spaces.split(Normalizer.normalize(span.value.lowercase(Locale.ROOT), Normalizer.Form.NFC).trim())
        return if (truncated && span.range.first == 0) words.drop(1) else words
    }
    // Grammar needs the preceding subject cue even after several modifiers. The
    // editor already bounds the input; retain the full contiguous word sequence.
    private val grammarTrailing = Regex("(?<![\\p{L}\\p{M}\\p{N}_/@#.:+&%=-])(?:[\\p{L}\\p{M}]+[ \t]+)+\\z")
    private const val unknown = "?"
    fun grammarWords(left: String, truncated: Boolean): List<String> {
        val span = grammarTrailing.find(left) ?: return emptyList()
        val words = spaces.split(Normalizer.normalize(span.value.lowercase(Locale.ROOT), Normalizer.Form.NFC).trim())
        // The first visible word may be partial, or its predecessor may be missing.
        // Keep an explicit unknown cue rather than interpreting the next word as
        // an independent subject or treating an article as definitely nominal.
        return if (truncated && span.range.first == 0) listOf(unknown) + words.drop(1) else words
    }
    // Only these unambiguous adverbs can intervene between subject and verb.
    private val verbModifiers = setOf("nao", "ja", "ainda", "nunca", "sempre", "tambem")
    fun verbSubjectWords(words: List<String>): List<String> = words.dropLastWhile { fold(it) in verbModifiers }
    fun unsafeSubject(words: List<String>): Boolean {
        val previous = words.getOrNull(words.lastIndex - 1)?.let(::fold) ?: return false
        return previous == unknown || previous in prepositions || previous in setOf("e", "ou", "nem")
    }
    fun objectPronoun(words: List<String>): Boolean {
        if (words.lastOrNull() !in setOf("a", "o", "as", "os")) return false
        val original = words.dropLast(1).map(::fold)
        val preceding = original.dropLastWhile { it in modifiers }
        return preceding.lastOrNull() == unknown || preceding.lastOrNull() in pronouns || (original.isNotEmpty() && preceding.isEmpty())
    }
    // A full stop before whitespace is punctuation; a dotted suffix is often a domain or identifier.
    fun safeRight(after: String): Boolean = when {
        after.isEmpty() || after.first().isWhitespace() -> true
        after.first() == '.' -> after.length == 1 || after[1].isWhitespace() || after[1] in ".!?)]}»”’"
        else -> after.first() in ",;!?)]}»”’"
    }
}
