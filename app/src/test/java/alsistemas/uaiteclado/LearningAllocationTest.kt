package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class LearningAllocationTest {
    private fun word(i: Int) = "termo" + ('a' + i / 676) + ('a' + (i / 26) % 26) + ('a' + i % 26)
    @Test fun frequencyWeakEvidenceReusesIndexButConfirmationAndEvictionInvalidate() {
        val model = PersonalFrequency()
        val initial = model.index()
        repeat(2) { assertTrue(model.observe("bicicleta") { true }); assertSame(initial, model.index()) }
        model.observe("bicicleta") { true }
        val confirmed = model.index()
        assertFalse(initial === confirmed)
        val ctx = KeyboardLogic.SuggestionContext("", listOf("minha"))
        val base = listOf("casa", "bicicleta")
        assertEquals(listOf("bicicleta", "casa"), confirmed.rank(ctx, base, emptyList()))
        for (i in 0 until PersonalFrequency.LIMIT - 1) { model.observe(word(i)) { true }; assertSame(confirmed, model.index()) }
        model.observe(word(PersonalFrequency.LIMIT - 1)) { true }
        assertFalse(confirmed === model.index())
        assertEquals(base, model.index().rank(ctx, base, emptyList()))
        assertEquals(listOf("bicicleta", "casa"), confirmed.rank(ctx, base, emptyList()))
        assertEquals(PersonalFrequency.LIMIT, model.size)
    }
    @Test fun contextualWeakPairsKeepSnapshotUntilThresholdOrConfirmedEviction() {
        val model = PersonalContext()
        val initial = model.index()
        repeat(2) { model.observe("energia", "solar") { true }; assertSame(initial, model.index()) }
        model.observe("energia", "solar") { true }
        val confirmed = model.index()
        val ctx = KeyboardLogic.SuggestionContext("", listOf("energia"))
        assertFalse(initial === confirmed)
        assertEquals(listOf("solar"), confirmed.rank(ctx, emptyList(), emptyList()) { true })
        for (i in 0 until PersonalContext.LIMIT - 1) { model.observe("energia", word(i)) { true }; assertSame(confirmed, model.index()) }
        model.observe("energia", word(PersonalContext.LIMIT - 1)) { true }
        assertFalse(confirmed === model.index())
        assertTrue(model.index().rank(ctx, emptyList(), emptyList()) { true }.isEmpty())
        assertEquals(listOf("solar"), confirmed.rank(ctx, emptyList(), emptyList()) { true })
    }
    @Test fun phraseWeakRecordsStayPersistedAndConfirmedEvictionInvalidatesSnapshot() {
        val model = PhraseMemory()
        val initial = model.index()
        repeat(2) { model.observe(listOf("vou", "comprar", "bicicleta")); assertSame(initial, model.index()) }
        assertEquals("vou comprar bicicleta\t2", model.encode())
        model.observe(listOf("vou", "comprar", "bicicleta"))
        val confirmed = model.index()
        val query = PhraseMemory.Query(listOf("vou", "comprar"), "")
        assertEquals(listOf("bicicleta"), confirmed.suggest(query))
        for (i in 0 until PhraseMemory.LIMIT - 1) { model.observe(listOf("vou", "comprar", word(i))); assertSame(confirmed, model.index()) }
        model.observe(listOf("vou", "comprar", word(PhraseMemory.LIMIT - 1)))
        assertFalse(confirmed === model.index())
        assertTrue(model.index().suggest(query).isEmpty())
        assertEquals(listOf("bicicleta"), confirmed.suggest(query))
        assertEquals(PhraseMemory.LIMIT, model.entries().size)
    }
    @Test fun serializationPreservesOrderTabsAccentsAndNoTrailingNewline() {
        val frequency = "café\t1\nbicicleta\t3\nônibus\t2"
        val context = "quero\tcafé\t2\nenergia\tsolar\t3"
        val phrases = "vou comprar café\t2\nquero uma bicicleta\t4"
        val corrections = "bicileta\tbicicleta\t2\ntrabalo\ttrabalho\t3"
        assertEquals(frequency, PersonalFrequency().apply { restore(frequency) }.encode())
        assertEquals(context, PersonalContext().apply { restore(context) }.encode())
        assertEquals(phrases, PhraseMemory().apply { restore(phrases) }.encode())
        assertEquals(corrections, LearnedCorrections().apply { restore(corrections) }.encode())
        assertEquals("", PersonalFrequency().encode())
        assertEquals("", PersonalContext().encode())
        assertEquals("", PhraseMemory().encode())
        assertEquals("", LearnedCorrections().encode())
    }
}
