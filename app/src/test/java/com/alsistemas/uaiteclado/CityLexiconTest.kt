package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class CityLexiconTest : LexiconTestBase() {
    private fun result(prefix: String, personalOnly: Boolean = false) = SuggestionPipeline.compute(
        SuggestionRequest(KeyboardLogic.SuggestionContext(prefix, emptyList(), personalOnly = personalOnly),
            KeyboardLogic.suggestionCacheEpoch(), null, null, null, null))
    @Test fun examplesAppearWithCorrectCaseAndAccents() {
        for ((raw, city) in listOf("uberlandia" to "Uberlândia", "uberaba" to "Uberaba", "iguatama" to "Iguatama", "bambui" to "Bambuí")) {
            val result = result(raw)
            assertTrue(result.words.contains(city))
            assertFalse(result.linguistic.contains(city))
            assertEquals(raw, result.words.first())
        }
    }
    @Test fun prefixAndMultiword() {
        assertEquals(listOf("Uberlândia"), CityLexicon.suggest("uberl", false))
        assertEquals(listOf("Belo Horizonte"), CityLexicon.suggest("belo", false))
        assertEquals(listOf("UBERLÂNDIA"), CityLexicon.suggest("UBERLANDIA", false))
    }
    @Test fun ordinaryShortWordsAndPrivateFields() {
        assertTrue(CityLexicon.suggest("sao", true).isEmpty())
        assertTrue(CityLexicon.suggest("ig", false).isEmpty())
        assertFalse(result("iguatama", true).words.contains("Iguatama"))
    }
    @Test fun preservesExplicitAccentsAndExactSpelling() {
        assertTrue(CityLexicon.suggest("uberlándia", false).isEmpty())
        assertTrue(CityLexicon.contains("uberlandia"))
        assertTrue(CityLexicon.contains("Iguatama"))
        assertFalse(CityLexicon.contains("iguatam"))
    }
    @Test fun invalidNationalAssetDoesNotReplaceSeed() {
        assertEquals(0, CityLexicon.install(java.io.StringReader("Iguatama\n")))
        assertEquals(listOf("Iguatama"), CityLexicon.suggest("iguat", false))
    }
}
