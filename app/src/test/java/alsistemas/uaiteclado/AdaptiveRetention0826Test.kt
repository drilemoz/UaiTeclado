package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class AdaptiveRetention0826Test : LexiconTestBase() {
    private fun term(i: Int) = "termo" + ('a' + i / 676) + ('a' + (i / 26) % 26) + ('a' + i % 26)
    @Test fun retentionProtectsFrequentOldRecordsAndRecentNewcomers() {
        val records = linkedMapOf("habitual" to 30, "antigo" to 2, "outro" to 2, "novo" to 1, "recente" to 1, "ultimo" to 1)
        assertEquals(2, AdaptiveRetention.evictOldestWeakest(records) { it })
        assertEquals(listOf("habitual", "outro", "novo", "recente", "ultimo"), records.keys.toList())
        assertEquals(1, AdaptiveRetention.evictOldestWeakest(records) { it })
        assertTrue("habitual" in records && "ultimo" in records)
    }
    @Test fun allConfirmedCapacityStillAdmitsNewWordsAndInvalidatesSnapshot() {
        val f = PersonalFrequency().apply { restore((0 until PersonalFrequency.LIMIT).joinToString("\n") { "${term(it)}\t${if (it == 0) 20 else 3}" }) }
        val snapshot = f.index()
        assertTrue(f.observe("cicloviagem") { true })
        assertEquals(PersonalFrequency.LIMIT, f.size)
        assertTrue(f.encode().startsWith("${term(0)}\t20\n"))
        assertFalse(f.encode().contains("${term(1)}\t"))
        assertTrue(f.encode().endsWith("cicloviagem\t1"))
        assertFalse(snapshot === f.index())
    }
    @Test fun recentEqualFrequencyWordWinsAndPersistsWithoutTimestamps() {
        val f = PersonalFrequency().apply { restore("bicudo\t100\nbicarbonato\t100") }
        val q = KeyboardLogic.SuggestionContext("bic", emptyList())
        val base = listOf("bic", "bicicleta")
        val old = f.index()
        assertEquals("bicarbonato", old.rank(q, base, emptyList()).last())
        assertTrue(f.observe("bicudo") { true })
        assertEquals("bicudo", f.index().rank(q, base, emptyList()).last())
        assertEquals("bicarbonato", old.rank(q, base, emptyList()).last())
        assertEquals("bicudo", PersonalFrequency().apply { restore(f.encode()) }.index().rank(q, base, emptyList()).last())
        assertFalse(f.observe("bicudo") { true })
    }
    @Test fun recentContextWinsTieButCannotOverrideStrongerFrequency() {
        val c = PersonalContext().apply { restore("energia\tsolar\t30\nenergia\tlimpa\t30") }
        val q = KeyboardLogic.SuggestionContext("", listOf("energia"))
        val old = c.index()
        assertEquals("limpa", old.rank(q, emptyList(), emptyList()) { true }.first())
        c.observe("energia", "solar") { true }
        assertEquals("solar", c.index().rank(q, emptyList(), emptyList()) { true }.first())
        assertEquals("limpa", old.rank(q, emptyList(), emptyList()) { true }.first())
        c.restore("energia\tsolar\t20\nenergia\tlimpa\t10")
        assertEquals("solar", c.index().rank(q, emptyList(), emptyList()) { true }.first())
    }
    @Test fun frequentPhraseSurvivesOneOffPhrasesAndRetainsPersistence() {
        val p = PhraseMemory()
        repeat(10) { p.observe(listOf("vou", "comprar", "bicicleta")) }
        for (i in 0 until PhraseMemory.LIMIT + 20) p.observe(listOf("vou", "comprar", term(i)))
        assertEquals(PhraseMemory.LIMIT, p.entries().size)
        val q = PhraseMemory.Query(listOf("vou", "comprar"), "")
        assertEquals(listOf("bicicleta"), p.index().suggest(q))
        assertEquals(listOf("bicicleta"), PhraseMemory().apply { restore(p.encode()) }.index().suggest(q))
    }
}
