package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class PersonalFrequencyTest : LexiconTestBase() {
    private fun ctx(prefix: String, previous: List<String> = emptyList(), personal: Boolean = false) =
        KeyboardLogic.SuggestionContext(prefix, previous, personalOnly = personal)
    private fun learn(f: PersonalFrequency, word: String, n: Int = 3) { repeat(n) { assertTrue(f.observe(word) { true }) } }
    @Test fun rejectsInvalidAndUnknownWords() {
        val f = PersonalFrequency()
        for (word in listOf("CPF", "12345", "abc1", "a@b.com", "site.com", "duas palavras", "a", "x".repeat(33)))
            assertFalse(f.observe(word) { true })
        assertFalse(f.observe("desconhecida") { false }); assertEquals(0, f.size)
    }
    @Test fun thresholdAndProtectedFirstAlternative() {
        val f = PersonalFrequency(); val base = listOf("bic", "bicicleta", "bicudo")
        learn(f, "bicarbonato", 2); assertEquals(base, f.index().rank(ctx("bic"), base, emptyList()))
        learn(f, "bicarbonato", 1); assertEquals(listOf("bic", "bicicleta", "bicarbonato"), f.index().rank(ctx("bic"), base, emptyList()))
        assertEquals(listOf("Bic", "Bicicleta", "Bicarbonato"), f.index().rank(ctx("Bic"), listOf("Bic", "Bicicleta", "Bicudo"), emptyList()))
    }
    @Test fun guardsManualVocabularyStructuredFieldsAndAccents() {
        val f = PersonalFrequency(); learn(f, "bicarbonato"); learn(f, "avante")
        val base = listOf("bic", "bicicleta", "bicudo")
        assertEquals(base, f.index().rank(ctx("bic", personal = true), base, emptyList()))
        assertEquals(base, f.index().rank(ctx("bic"), base, listOf("bicicleta")))
        val accent = listOf("avá", "avá", "aválico")
        assertEquals(accent, f.index().rank(ctx("avá"), accent, emptyList()))
        val correction = listOf("bic", "bicicleta", "bico de pato")
        assertEquals(correction, f.index().rank(ctx("bic"), correction, emptyList()))
    }
    @Test fun reordersOnlyExistingContextPredictions() {
        val f = PersonalFrequency(); learn(f, "pedal", 4); learn(f, "código", 8)
        val base = listOf("trabalho", "pedal", "estudo")
        assertEquals(listOf("pedal", "trabalho", "estudo"), f.index().rank(ctx("", listOf("meu")), base, emptyList()))
        assertEquals(base, f.index().rank(ctx(""), base, emptyList()))
    }
    @Test fun boundedCountsRecencyAndPersistence() {
        val f = PersonalFrequency(); repeat(150) { f.observe("primeiro") { true } }
        assertEquals("primeiro\t100", f.encode())
        for (i in 0 until PersonalFrequency.LIMIT) learn(f, "termo" + ('a' + i / 676) + ('a' + (i / 26) % 26) + ('a' + i % 26), 1)
        assertEquals(PersonalFrequency.LIMIT, f.size); assertTrue(f.encode().contains("primeiro\t100"))
        val other = PersonalFrequency(); other.restore(f.encode()); assertEquals(f.encode(), other.encode())
        other.restore("palavra\t3\ninvalid1\t4\ncontagem\t101\nfrase inteira\t4"); assertEquals("palavra\t3", other.encode())
    }
    @Test fun snapshotAndClear() {
        val f = PersonalFrequency(); learn(f, "bicarbonato"); val old = f.index()
        assertTrue(old === f.index()); f.clear(); assertEquals(0, f.size)
        val base = listOf("bic", "bicicleta", "bicudo")
        assertEquals(base, f.index().rank(ctx("bic"), base, emptyList()))
        assertEquals(listOf("bic", "bicicleta", "bicarbonato"), old.rank(ctx("bic"), base, emptyList()))
    }
    @Test fun saturatedWordAvoidsRedundantWriteButKeepsRecency() {
        val f = PersonalFrequency(); learn(f, "primeiro", 100)
        val snapshot = f.index()
        assertFalse(f.observe("primeiro") { true })
        assertTrue(snapshot === f.index())
        learn(f, "segundo", 100)
        val both = f.index()
        assertTrue(f.observe("primeiro") { true })
        assertEquals("segundo\t100\nprimeiro\t100", f.encode())
        assertFalse(both === f.index())
        val restored = PersonalFrequency().apply { restore(f.encode()) }
        assertFalse(restored.observe("primeiro") { true })
    }
    @Test fun indexedRankingPreservesCountAndRecentTieBreak() {
        val f = PersonalFrequency(); learn(f, "bicudo", 4); learn(f, "bicarbonato", 4)
        learn(f, "bicampeão", 5); learn(f, "abacate", 20)
        val base = listOf("bic", "bicicleta")
        assertEquals(listOf("bic", "bicicleta", "bicampeão"), f.index().rank(ctx("bic"), base, emptyList()))
        assertEquals(listOf("bic", "bicampeão", "bicarbonato"), f.index().rank(ctx("bic"), listOf("bic", "bicampeão"), emptyList()))
    }
}
