package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

/** Exercises the actual Maven dependency in the Gradle JVM test task. */
class SymSpellKtAdapterTest : LexiconTestBase() {
    @Test fun realLibraryReturnsTwoEditCandidateAndUaiRecoversAccents() {
        val dictionary = listOf(LexiconIndex.Entry("aplicação", "aplicacao", 0, 200000))
        val lookup = requireNotNull(SymSpellKtAdapter.build(dictionary))
        assertTrue(lookup("aplicaoo").contains("aplicacao"))
        assertEquals(listOf("aplicação"), HybridSpellingSearch(lookup)
            .twoEdits(dictionary, "aplicaoo", "aplicaoo", 1, emptySet()))
    }
    @Test fun emptyMeasuredDictionaryDoesNotCreateIndex() {
        assertNull(SymSpellKtAdapter.build(LexiconIndex.fallbackDictionary))
    }
    @Test fun realIndexHonorsVocabularyBudget() {
        val dictionary = listOf(
            LexiconIndex.Entry("aplicação", "aplicacao", 0, 200000),
            LexiconIndex.Entry("aplicador", "aplicador", 1, 100000)
        )
        assertNull(SymSpellKtAdapter.build(dictionary, 0))
        val lookup = requireNotNull(SymSpellKtAdapter.build(dictionary, 1))
        assertTrue(lookup("aplicaoo").contains("aplicacao"))
        assertFalse(lookup("aplicaoo").contains("aplicador"))
    }
}
