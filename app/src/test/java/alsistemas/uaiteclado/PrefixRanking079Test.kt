package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class PrefixRanking079Test : LexiconTestBase() {
    @Test fun shortlistMatchesFullReferenceSort() {
        val dictionary = LexiconIndex.fallbackDictionary
        val prefixes = ('a'..'z').map(Char::toString) + listOf("co", "re", "pro", "ca", "é", "á", "avó", "aç", "não", "zzzz")
        for (raw in prefixes) {
            val folded = WordForms.fold(raw)
            val matches = dictionary.filter { it.folded.startsWith(folded) }
            val eligible = matches.filter { WordForms.preservesTypedAccents(it.word, raw, folded) && it.word !in CorrectionLexicon.typos }
            val expected = eligible.filter { it.word != raw }.sortedWith(compareBy<LexiconIndex.Entry> {
                when { it.folded == folded -> 0; it.word.startsWith(raw) -> 1; else -> 2 }
            }.thenBy { it.rank }).take(SuggestionRanking.CANDIDATE_LIMIT)
            val actual = SuggestionRanking.prefixes(dictionary, raw, folded)
            assertEquals(raw, expected, actual.candidates)
            assertEquals(matches.any { it.folded == folded }, actual.knownWord)
            assertEquals(eligible.any { it.word in LexiconIndex.editorialWords }, actual.trustedMatch)
            assertEquals(eligible.any { it.frequency != null }, actual.measuredMatch)
            assertEquals(eligible.mapNotNull { it.frequency }.maxOrNull() ?: 0L, actual.highestFrequency)
        }
    }
}
