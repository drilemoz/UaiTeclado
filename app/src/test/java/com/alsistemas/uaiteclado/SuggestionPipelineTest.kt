package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class SuggestionPipelineTest : LexiconTestBase() {
    private fun request(prefix: String, personal: PersonalDictionaryLogic.SuggestionIndex? = null,
        learned: String? = null, address: Boolean = false) = SuggestionRequest(
        KeyboardLogic.SuggestionContext(prefix, emptyList(), personalOnly = address),
        KeyboardLogic.suggestionCacheEpoch(), personal, null, learned, null)

    @Test fun noPersonalizationKeepsLinguisticPath() {
        val r = request("tecldo")
        val baseline = KeyboardLogic.suggestions(r.context, r.cacheEpoch)
        val result = SuggestionPipeline.compute(r)
        assertEquals(baseline, result.words)
        assertEquals(baseline, result.linguistic)
    }
    @Test fun learnedRankingDoesNotAlterCorrectionEvidence() {
        val r = request("tecldo", learned = "teclado")
        val result = SuggestionPipeline.compute(r)
        assertEquals(listOf("tecldo", "teclado"), result.words.take(2))
        assertEquals(KeyboardLogic.suggestions(r.context, r.cacheEpoch), result.linguistic)
    }
    @Test fun personalAddressDoesNotProduceLinguisticEvidence() {
        val dictionary = PersonalDictionaryLogic().apply { add("teste@example.org"); add("testeira") }
        val result = SuggestionPipeline.compute(request("test", dictionary.suggestionIndex(), address = true))
        assertEquals(listOf("teste@example.org"), result.words)
        assertTrue(result.linguistic.isEmpty())
    }
    @Test fun manualDictionaryKeepsPriorityOverLearnedAlternative() {
        val dictionary = PersonalDictionaryLogic().apply { add("tecldox") }
        val result = SuggestionPipeline.compute(request("tecldo", dictionary.suggestionIndex(), learned = "teclado"))
        assertEquals(listOf("tecldo", "tecldox"), result.words.take(2))
        assertFalse(result.linguistic.contains("tecldox"))
    }
}
