package alsistemas.uaiteclado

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
    @Test fun knownOpinionTyposDoNotOfferLearningOrWrongAccentVariant() {
        val personal = PersonalDictionaryLogic().suggestionIndex()
        for (raw in listOf("opniao", "opnião", "OPNIAO")) {
            val result = SuggestionPipeline.compute(request(raw, personal).copy(allowAddWord = true))
            assertEquals(raw, result.words.first())
            assertTrue(result.words.any { it.equals("opinião", ignoreCase = true) })
            assertFalse(result.words.drop(1).any { it.equals("opnião", ignoreCase = true) || it.equals("opniao", ignoreCase = true) })
            assertNull(result.addWord)
            assertTrue(PersonalDictionaryLogic.isEditorialError(raw))
            assertTrue(AutoCorrection.decide(raw,"",AutoCorrection.Options())?.replacement.equals("opinião",ignoreCase=true))
            assertNull(AutoCorrection.decide(raw,"",AutoCorrection.Options(protectedWord = { true })))
        }
    }
    @Test fun coincidentContextualReplacementHasOneExplicitEditKind() {
        val ctx = KeyboardLogic.suggestionContext("bom   dia")!!
        val overlap = ctx.copy(punctuation = ContextualPunctuation.Span("bom   dia", "bom dia", ContextualPunctuation.Kind.COMMA))
        val result = SuggestionPipeline.compute(request("dia").copy(context = overlap))
        assertEquals("bom dia", result.spacingChoice)
        assertNull(result.punctuationChoice)
        assertEquals(1, (result.words + result.extra).count { it == "bom dia" })
        assertFalse("bom dia" in result.automatic)
    }
}
