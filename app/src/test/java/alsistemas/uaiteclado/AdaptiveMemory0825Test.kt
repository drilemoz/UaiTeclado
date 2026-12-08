package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class AdaptiveMemory0825Test : LexiconTestBase() {
    private fun term(i: Int) = "termo" + ('a' + i / 676) + ('a' + (i / 26) % 26) + ('a' + i % 26)
    @Test fun expandedCapacityRoundTripsWithoutTruncation() {
        val f = PersonalFrequency(); val c = PersonalContext(); val p = PhraseMemory()
        for (i in 0 until PersonalFrequency.LIMIT) f.observe(term(i)) { true }
        for (i in 0 until PersonalContext.LIMIT) c.observe("energia", term(i)) { true }
        for (i in 0 until PhraseMemory.LIMIT) p.observe(listOf("vou", "estudar", term(i)))
        assertEquals(PersonalFrequency.LIMIT, f.size)
        assertEquals(PersonalContext.LIMIT, c.size)
        assertEquals(PhraseMemory.LIMIT, p.entries().size)
        val data = LearningArchive.Data(f.encode(), c.encode(), "")
        assertEquals(data, LearningArchive.decode(LearningArchive.encode(data)))
        assertEquals(p.encode(), PhraseArchive.decode(PhraseArchive.encode(p.encode())))
    }
    @Test fun indexedPhraseStartRespectsFrequencyAccentsAndImmutableSnapshots() {
        val p = PhraseMemory().apply { restore("agora uma descrição\t4\nagora uma lista\t3\nágora antiga praça\t9\nassunto muito diferente\t30") }
        val q = PhraseMemory.Query(emptyList(), "agor")
        val old = p.index()
        assertEquals(listOf("ágora antiga praça", "agora uma descrição", "agora uma lista"), old.suggest(q))
        assertEquals(listOf("ágora antiga praça"), old.suggest(PhraseMemory.Query(emptyList(), "ágor")))
        repeat(8) { p.observe(listOf("agora", "uma", "lista")) }
        assertEquals("agora uma lista", p.index().suggest(q).first())
        assertEquals("ágora antiga praça", old.suggest(q).first())
    }
    @Test fun exactTechnicalVocabularyCanLearnButSecretsAndTyposCannot() {
        assertTrue(SuggestionPipeline.knownForPersonalLearning("firmware"))
        assertTrue(SuggestionPipeline.knownForPersonalLearning("cicloviagem"))
        assertFalse(SuggestionPipeline.knownForPersonalLearning("senha"))
        assertFalse(SuggestionPipeline.knownForPersonalLearning("Zorvexina"))
        assertFalse(SuggestionPipeline.knownForPersonalLearning("nao"))
    }
}
