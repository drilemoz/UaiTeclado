package alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
class ExpandedSuggestions068Test : LexiconTestBase() {
    @Test fun expansionRetainsVisibleSlotsAndSeparatesEvidence() {
        val context = KeyboardLogic.SuggestionContext("ca", emptyList())
        val request = SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null)
        val result = SuggestionPipeline.compute(request)
        val visible = KeyboardLogic.suggestions(context)
        // Curated vocabulary already outranks ordinary completions for this prefix.
        assertEquals(listOf("ca", "Canva", "CapCut"), result.words)
        assertEquals(visible, result.linguistic)
        assertTrue(result.extra.containsAll(visible.drop(1)))
        assertTrue(result.extra.isNotEmpty())
        assertTrue((result.words + result.extra).size <= 13)
        assertEquals((result.words + result.extra).distinct(), result.words + result.extra)
        assertTrue(result.extra.none { it in result.automatic })
        assertEquals(KeyboardLogic.verifiedAutomaticEvidence(context.prefix, visible), result.automatic)
    }
    @Test fun structuredAndPhraseOnlyDoNotExpand() {
        val context = KeyboardLogic.SuggestionContext("ca", emptyList(), personalOnly = true)
        val request = SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null)
        assertTrue(SuggestionPipeline.compute(request).extra.isEmpty())
        assertTrue(SuggestionPipeline.compute(request.copy(context = context.copy(personalOnly = false, phraseOnly = true))).extra.isEmpty())
    }
    @Test fun extrasPreserveCapitalizationAndTypedAccents() {
        val context = KeyboardLogic.SuggestionContext("Cá", emptyList())
        val words = KeyboardLogic.expandedSuggestions(context, KeyboardLogic.suggestionCacheEpoch())
        assertTrue(words.all { it.startsWith("Cá") })
        assertEquals(KeyboardLogic.suggestions(context), words.take(3))
    }
}
