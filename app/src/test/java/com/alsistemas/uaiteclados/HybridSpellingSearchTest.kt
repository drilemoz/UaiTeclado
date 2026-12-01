package com.alsistemas.uaiteclados

import org.junit.Assert.*
import org.junit.Test

class HybridSpellingSearchTest {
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
}
