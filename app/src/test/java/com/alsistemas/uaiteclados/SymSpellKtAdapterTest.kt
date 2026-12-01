package com.alsistemas.uaiteclados

import org.junit.Assert.*
import org.junit.Test

/** Exercises the actual Maven dependency in the Gradle JVM test task. */
class SymSpellKtAdapterTest {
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
}
