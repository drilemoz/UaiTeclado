package alsistemas.uaiteclado

import java.io.InputStream
import java.util.Locale

/** Explicit import of vocabulary only: never store raw files or whole lines. */
internal object VocabularyTextImport {
    const val MAX_BYTES = 512 * 1024
    const val MAX_CANDIDATES = 100
    data class Candidate(val word: String, val count: Int)
    private val word = Regex("[\\p{L}][\\p{L}\\p{M}]{2,31}")
    private val unsafeLine = Regex("[0-9@:/=\\\\]|https?\\b|www\\.|\\b[A-Za-z0-9-]+\\.[A-Za-z]{2,24}\\b", RegexOption.IGNORE_CASE)
    fun eligible(text: String): Boolean = word.matches(text) && PersonalDictionaryLogic.kind(text) == PersonalDictionaryLogic.Kind.WORD &&
        !PhraseMemory.sensitive(text) && !PersonalDictionaryLogic.isEditorialError(text)
    fun read(input: InputStream): List<Candidate>? = LearningArchive.readText(input, MAX_BYTES)?.let(::extract)
    fun extract(text: String): List<Candidate>? {
        if (text.length > MAX_BYTES || text.toByteArray(Charsets.UTF_8).size > MAX_BYTES || text.any { it.isISOControl() && it !in "\n\r\t" }) return null
        val counts = LinkedHashMap<String, Candidate>()
        for (line in text.lineSequence()) {
            if (unsafeLine.containsMatchIn(line)) continue
            val tokens = line.split(Regex("[^\\p{L}\\p{M}]+"))
            if (tokens.any(PhraseMemory::sensitive)) continue
            for (raw in tokens) {
                if (!eligible(raw)) continue
                val key = WordForms.canonical(raw.lowercase(Locale.ROOT))
                val previous = counts[key]
                if (previous == null && counts.size >= 8192) continue
                counts[key] = Candidate(previous?.word ?: raw, ((previous?.count ?: 0) + 1).coerceAtMost(PersonalDictionaryLogic.MAX_USES))
            }
        }
        return counts.values.sortedByDescending { it.count }.take(MAX_CANDIDATES)
    }
}

/** Normalize only a user-selected contact; never infer a number from typed text. */
internal object ContactCompletion {
    fun normalizePhone(raw: String): String? {
        val text = raw.trim()
        if (text.length > 40 || !Regex("\\+?[0-9 ()-]+").matches(text)) return null
        val digits = text.filter { it in '0'..'9' }
        if (text.startsWith("+") && !(digits.length == 13 && digits.startsWith("55"))) return null
        val local = if (digits.length == 13 && digits.startsWith("55")) digits.drop(2) else digits
        return local.takeIf { PersonalDictionaryLogic.kind(it) == PersonalDictionaryLogic.Kind.PHONE }
    }
    fun normalizeEmail(raw: String) = raw.trim().takeIf { PersonalDictionaryLogic.kind(it) == PersonalDictionaryLogic.Kind.EMAIL }
}
