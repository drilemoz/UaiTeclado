package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class SpellingPrecisionTest : LexiconTestBase() {
    private fun entry(word: String, rank: Int) = LexiconIndex.Entry(word, WordForms.fold(word), rank, 50000)
    private fun nearby(raw: String, vararg words: LexiconIndex.Entry) =
        SpellingSearch.nearbyWords(words.sortedBy { it.folded }, raw, 2)
    @Test fun repeatedTapRanksAheadOfOrdinaryDeletion() {
        assertEquals(listOf("teclado", "teclldo"), nearby("tecllado", entry("teclldo", 3), entry("teclado", 4)))
    }
    @Test fun missingRepeatedLetterRanksAheadOfOrdinaryInsertion() {
        assertEquals(listOf("carro", "cargo"), nearby("caro", entry("cargo", 3), entry("carro", 4)))
    }
    @Test fun repeatedKeyAtEndIsStillFound() {
        assertTrue("teste" in nearby("testee", entry("teste", 1)))
        assertTrue("testee" in nearby("teste", entry("testee", 1)))
    }
    @Test fun swapsAndNeighborsRemainEligibleButDistantKeysDoNot() {
        assertTrue(SpellingSearch.oneCloseEdit("tecaldo", "teclado"))
        assertTrue(SpellingSearch.oneCloseEdit("teclaso", "teclado"))
        assertFalse(SpellingSearch.oneCloseEdit("teclapo", "teclado"))
        assertTrue(SpellingSearch.oneCloseEdit("tecllado", "teclado"))
        assertTrue(SpellingSearch.oneCloseEdit("tecldo", "teclado"))
    }
    @Test fun rareExactCorpusWordIsNotReplacedInStrongMode() {
        try {
            assertTrue(KeyboardLogic.installFrequencyDictionary("abacate\t90000\nabacste\t1\n".reader(), 2) > 0)
            val ready = listOf("abacste", "abacate")
            assertNull(KeyboardLogic.confidentAutomaticTypo("abacste", ready, true))
            assertNull(KeyboardLogic.confidentAutomaticTypo("abacste", ready, false))
            assertEquals("abacste", KeyboardLogic.suggestions("abacste").first())
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun hiddenAccentAlternativeBlocksAutomaticGuess() {
        try {
            assertTrue(KeyboardLogic.installFrequencyDictionary("sabia\t90000\nsábia\t10000\n".reader(), 2) > 0)
            assertNull(KeyboardLogic.confidentAutomaticTypo("sabua", listOf("sabua", "sabia"), true))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun unknownUnambiguousWordStillCorrectsWithEvidence() {
        try {
            assertTrue(KeyboardLogic.installFrequencyDictionary("abacate\t90000\n".reader(), 1) > 0)
            assertEquals("abacate", KeyboardLogic.confidentAutomaticTypo("abacste", listOf("abacste", "abacate"), false))
            assertNull(KeyboardLogic.confidentAutomaticTypo("abacat", listOf("abacat", "abacate"), true))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
}
