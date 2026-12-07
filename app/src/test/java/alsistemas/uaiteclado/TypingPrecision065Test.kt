package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class TypingPrecision065Test : LexiconTestBase() {
    private fun entry(word: String, rank: Int) = LexiconIndex.Entry(word, WordForms.fold(word), rank, 50000)
    @Test fun doubleRepeatedTapIsRankedAheadOfOrdinaryErrors() {
        val words = listOf(entry("teclado", 4), entry("tecladoz", 3)).sortedBy { it.folded }
        val verifier = SpellingSearch.TwoEditVerifier("tecladdoo")
        assertEquals(0, verifier.penalty("teclado"))
        assertEquals(2, verifier.penalty("tecladoz"))
        assertEquals(listOf("teclado", "tecladoz"), SpellingSearch.twoEditWords(words, "tecladdoo", 2, emptySet()))
        assertEquals(listOf("teclado", "tecladoz"), HybridSpellingSearch { listOf("tecladoz", "teclado") }.twoEdits(words, "tecladdoo", "tecladdoo", 2, emptySet()))
    }
    @Test fun mixedEditsAndBoundaryRepeatsAgreeInBothSearchPaths() {
        val pairs = listOf("aabacat" to "abacate", "teclado" to "tecladdoo", "tecladdoo" to "teclado", "telcdao" to "teclado", "tecladooo" to "teclado", "teclaadd" to "teclado")
        for ((typed, target) in pairs) {
            val dictionary = listOf(entry(target, 0))
            val native = SpellingSearch.twoEditWords(dictionary, typed, 1, emptySet())
            assertTrue("$typed -> $target", native.isNotEmpty())
            assertEquals(native, HybridSpellingSearch { listOf(target) }.twoEdits(dictionary, typed, typed, 1, emptySet()))
        }
    }
    @Test fun joinedWordsAreManualSuggestionsOnly() {
        for ((typed, target) in listOf("voucorrigir" to "vou corrigir", "bomdia" to "bom dia", "naosei" to "não sei", "porfavor" to "por favor")) {
            assertTrue("$typed -> $target", target in KeyboardLogic.suggestions(typed))
            assertNull(AutoCorrection.decide(typed, "", AutoCorrection.Options(), KeyboardLogic.suggestions(typed), separator = " "))
            assertTrue(KeyboardLogic.verifiedAutomaticEvidence(typed, KeyboardLogic.suggestions(typed)).isEmpty())
        }
    }
    @Test fun editorialTouchExamplesAndOriginalTextRemainAvailable() {
        for ((typed, target) in listOf("relamnte" to "realmente", "pesssoa" to "pessoa", "proximov" to "próximo", "aplicatvio" to "aplicativo")) {
            val words = KeyboardLogic.suggestions(typed)
            assertEquals(typed, words.first())
            assertTrue("$typed -> $target", target in words)
            assertTrue(words.size <= 3)
        }
    }
}
