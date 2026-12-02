package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class HybridSpellingSearchTest : LexiconTestBase() {
    private val dictionary = listOf(
        LexiconIndex.Entry("aplicação", "aplicacao", 0, 200000),
        LexiconIndex.Entry("aplicado", "aplicado", 1, 100000),
        LexiconIndex.Entry("aplicativo", "aplicativo", 2, 50000)
    ).sortedBy { it.folded }

    @Test fun recoversOriginalAccentsAndRejectsInvalidCandidates() {
        val search = HybridSpellingSearch { listOf("inventado", "aplicao", "aplicacao", "aplicativo") }
        assertEquals(listOf("aplicação"), search.twoEdits(dictionary, "aplicaoo", "aplicaoo", 1, emptySet()))
    }
    @Test fun emptyProviderFallsBackToUai() {
        val expected = SpellingSearch.twoEditWords(dictionary, "aplicaoo", 2, emptySet())
        assertTrue(expected.isNotEmpty())
        assertEquals(expected, HybridSpellingSearch { emptyList() }.twoEdits(dictionary, "aplicaoo", "aplicaoo", 2, emptySet()))
    }
    @Test fun failureDisablesProviderAndKeepsFallback() {
        var calls = 0
        val search = HybridSpellingSearch { calls++; error("test") }
        val expected = SpellingSearch.twoEditWords(dictionary, "aplicaoo", 2, emptySet())
        repeat(2) { assertEquals(expected, search.twoEdits(dictionary, "aplicaoo", "aplicaoo", 2, emptySet())) }
        assertEquals(1, calls)
    }
    @Test fun excludedAndAccentedInputsAreNotSentAsCandidates() {
        var calls = 0
        val search = HybridSpellingSearch { calls++; listOf("aplicacao") }
        val excluded = setOf("aplicação")
        assertFalse(search.twoEdits(dictionary, "aplicaoo", "aplicaoo", 2, excluded).contains("aplicação"))
        search.twoEdits(dictionary, "aplicãoo", "aplicaoo", 2, emptySet())
        search.twoEdits(dictionary, "abc123", "abc123", 2, emptySet())
        assertEquals(1, calls)
    }
    @Test fun failedFactoryLeavesNativeEngineAvailable() {
        val search = HybridSpellingSearch.build(dictionary) { error("test") }
        assertEquals(SpellingSearch.twoEditWords(dictionary, "aplicaoo", 2, emptySet()),
            search.twoEdits(dictionary, "aplicaoo", "aplicaoo", 2, emptySet()))
    }
    @Test fun partialProviderDoesNotPromoteRareCandidateAboveNativeRanking() {
        val words = listOf(
            LexiconIndex.Entry("aplicação", "aplicacao", 0, 200000),
            LexiconIndex.Entry("aplicador", "aplicador", 50, 1000)
        ).sortedBy { it.folded }
        val expected = SpellingSearch.twoEditWords(words, "aplicaoo", 2, emptySet())
        assertEquals(listOf("aplicação", "aplicador"), expected)
        val search = HybridSpellingSearch { listOf("aplicador") }
        assertEquals(expected, search.twoEdits(words, "aplicaoo", "aplicaoo", 2, emptySet()))
    }
    @Test fun reusableVerifierMatchesTrieForMixedEdits() {
        val typed = "teclado"
        val verifier = SpellingSearch.TwoEditVerifier(typed)
        val variants = listOf("teclado", "tecldao", "telcdao", "tecladdoo", "tclad", "teclxdo", "teckxdo", "zzzzzzz", "tecladoabc", "teclaodx")
        repeat(3) { round ->
            for (word in variants.shuffled(kotlin.random.Random(round))) {
                val entry = LexiconIndex.Entry(word, word, 0, 1000)
                assertEquals("$typed -> $word", SpellingSearch.twoEditWords(listOf(entry), typed, 1, emptySet()).isNotEmpty(), verifier.penalty(word) != null)
            }
        }
        assertEquals(0, verifier.penalty("telcdao"))
        assertEquals(2, verifier.penalty("tecladdoo"))
        assertNull(verifier.penalty("tecldao"))
    }
}
