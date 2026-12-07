package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test
import java.text.Normalizer
import java.util.Locale

class TypingOptimization069Test {
    @Test fun normalizationAndCaseMatchReference() {
        val samples = (0..127).map { it.toChar().toString() } + listOf(
            "ABC", "A-1B", "café", "A\u0301GUA", "İ", "ẞ", "ΣΟΣ", "👍🏽", "❤️", "São João", "", "A", "123", "Aç", "ÁÇ", "\uD800")
        val marks = Regex("\\p{M}+")
        for (text in samples) {
            assertEquals(Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(marks, ""), WordForms.fold(text))
            assertEquals(text.count { it.isLetter() } > 1 && text.filter { it.isLetter() }.all { it.isUpperCase() }, WordForms.allUppercase(text))
        }
    }
    private fun reference(a: String, b: String): Boolean {
        if (a == b || a.any { it !in 'a'..'z' } || b.any { it !in 'a'..'z' }) return false
        if (a.length == b.length) {
            val differences = a.indices.filter { a[it] != b[it] }
            return (differences.size == 1 && SpellingSearch.substitutionPenalty(a[differences[0]], b[differences[0]]) == 0) ||
                (differences.size == 2 && differences[1] == differences[0]+1 && a[differences[0]] == b[differences[1]] && a[differences[1]] == b[differences[0]])
        }
        if (kotlin.math.abs(a.length - b.length) != 1) return false
        val longer = if (a.length > b.length) a else b
        val shorter = if (a.length > b.length) b else a
        return longer.indices.any { longer.removeRange(it, it+1) == shorter }
    }
    @Test fun oneEditMatchesReferenceExhaustivelyOnSmallAlphabet() {
        val words = mutableListOf("")
        repeat(4) { length -> words.addAll(words.filter { it.length == length }.flatMap { w -> "aqw".map { w + it } }) }
        for (a in words + listOf("á", "A", "1")) for (b in words) assertEquals(reference(a,b), SpellingSearch.oneCloseEdit(a,b))
    }
}
