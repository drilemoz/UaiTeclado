package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class PersonalContextTest : LexiconTestBase() {
    private val known: (String) -> Boolean = { it in setOf("energia", "solar", "limpa", "salva", "sólida", "dia", "bom") }
    private fun trained() = PersonalContext().apply { repeat(3) { observe("energia", "solar", known) } }
    @Test fun thresholdAndDifferentContext() {
        val model = PersonalContext()
        val ctx = KeyboardLogic.SuggestionContext("", listOf("energia"))
        val base = listOf("limpa", "dia", "bom")
        repeat(2) { assertTrue(model.observe("energia", "solar", known)) }
        assertEquals(base, model.index().rank(ctx, base, emptyList(), known))
        model.observe("energia", "solar", known)
        assertEquals(listOf("solar", "limpa", "dia"), model.index().rank(ctx, base, emptyList(), known))
        assertEquals(base, model.index().rank(ctx.copy(previous = listOf("bom")), base, emptyList(), known))
    }
    @Test fun prefixPreservesOriginalCorrectionAndCase() {
        val ctx = KeyboardLogic.SuggestionContext("So", listOf("energia"))
        val index = trained().index()
        assertEquals(listOf("So", "Só", "Solar"), index.rank(ctx, listOf("So", "Só", "Sonho"), emptyList(), known))
        assertEquals(listOf("Só"), index.rank(ctx.copy(prefix = "Só"), listOf("Só"), emptyList(), known))
        val base = listOf("So", "Só", "Sou")
        assertEquals(base, index.rank(ctx, base, listOf("Sou"), known))
    }
    @Test fun strongEvidencePromotesCompletionWithoutDisplacingSpelling() {
        val model = trained()
        val ctx = KeyboardLogic.SuggestionContext("so", listOf("energia"))
        val base = listOf("so", "sonho", "som")
        assertEquals(listOf("so", "sonho", "solar"), model.index().rank(ctx, base, emptyList(), known))
        repeat(2) { model.observe("energia", "solar", known) }
        assertEquals(listOf("so", "solar", "sonho"), model.index().rank(ctx, base, emptyList(), known))
        assertEquals(listOf("so", "só", "solar"), model.index().rank(ctx, listOf("so", "só", "sonho"), emptyList(), known))
    }
    @Test fun refusesStructuredUnknownAndClause() {
        val model = trained(); val index = model.index()
        val ctx = KeyboardLogic.SuggestionContext("", listOf("energia"))
        val base = listOf("limpa")
        assertFalse(model.observe("energia", "1234", known))
        assertFalse(model.observe("energia", "desconhecida", known))
        assertFalse(model.observe("https://", "solar", { true }))
        assertEquals(base, index.rank(ctx.copy(personalOnly = true), base, emptyList(), known))
        assertEquals(base, index.rank(ctx.copy(clause = EditorTextRules.Clause(',', "energia")), base, emptyList(), known))
        assertEquals(base, index.rank(ctx, base, emptyList(), { it != "solar" }))
    }
    @Test fun boundedRoundtripAndImmutableSnapshot() {
        val model = trained(); val ctx = KeyboardLogic.SuggestionContext("", listOf("energia"))
        val snapshot = model.index(); val restored = PersonalContext().apply { restore(model.encode()) }
        assertEquals(listOf("solar"), restored.index().rank(ctx, emptyList(), emptyList(), known))
        model.clear(); assertEquals(0, model.size)
        assertEquals(listOf("solar"), snapshot.rank(ctx, emptyList(), emptyList(), known))
        for (i in 0..PersonalContext.LIMIT) {
            val word = "a" + ('a' + i / 676) + ('a' + (i / 26) % 26) + ('a' + i % 26)
            restored.observe(word, "solar", { true })
        }
        assertEquals(PersonalContext.LIMIT, restored.size)
        restored.restore("energia\tsolar\t999\nenergia\t123\t3\nenergia\tlimpa\t3")
        assertEquals(1, restored.size)
    }
    @Test fun saturatedPairRefreshesRecencyAndRebuildsRankingSnapshot() {
        val model = PersonalContext()
        repeat(PersonalContext.MAX_COUNT) { model.observe("energia", "solar", known) }
        model.observe("energia", "limpa", known)
        val prior = model.index()
        assertTrue(model.observe("energia", "solar", known))
        assertFalse(prior === model.index())
        val refreshed = model.index()
        assertTrue(model.encode().endsWith("energia\tsolar\t${PersonalContext.MAX_COUNT}"))
        assertFalse(model.observe("energia", "solar", known))
        model.observe("energia", "limpa", known)
        assertSame(refreshed, model.index()) // still below the ranking threshold
        model.observe("energia", "limpa", known)
        assertFalse(refreshed === model.index())
    }
    @Test fun explicitChoiceValidatesEachWordOnlyOnceAndPreservesFeedback() {
        val model = trained()
        repeat(3) { model.observe("energia", "limpa", known) }
        val checked = mutableListOf<String>()
        val before = model.index()
        assertTrue(model.observeChoice("Energia", "Solar", listOf("limpa", "limpa", "solar")) {
            checked.add(it); known(it)
        })
        assertEquals(listOf("energia", "solar"), checked)
        assertEquals("energia\tlimpa\t2\nenergia\tsolar\t4", model.encode())
        val context = KeyboardLogic.SuggestionContext("", listOf("energia"))
        assertEquals(listOf("limpa", "solar"), before.rank(context, emptyList(), emptyList(), known))
        assertEquals(listOf("solar"), model.index().rank(context, emptyList(), emptyList(), known))
    }
    @Test fun sortedBucketsStopAfterThreeEligibleWordsAndIgnoreUnrelatedPrefixes() {
        val values = linkedMapOf("energia" to "solar" to 5, "energia" to "sólida" to 7,
            "energia" to "salva" to 8, "energia" to "sombria" to 6,
            "energia" to "limpa" to 20, "energia" to "sonho" to 4)
        val index = PersonalContext.Index(values)
        val seen = mutableListOf<String>()
        val ctx = KeyboardLogic.SuggestionContext("so", listOf("energia"))
        assertEquals(listOf("so", "sólida", "sombria"), index.rank(ctx, listOf("so"), emptyList()) { seen.add(it); true })
        assertEquals(listOf("energia", "sólida", "sombria", "solar"), seen)
        seen.clear()
        assertEquals(listOf("so", "sombria", "solar"), index.rank(ctx, listOf("so"), emptyList()) { seen.add(it); it != "sólida" })
        assertEquals(listOf("energia", "sólida", "sombria", "solar", "sonho"), seen)
    }

}
