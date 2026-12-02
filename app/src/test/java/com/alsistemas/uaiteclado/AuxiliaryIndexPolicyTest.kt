package com.alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
class AuxiliaryIndexPolicyTest : LexiconTestBase() {
    @Test fun boundsIndexAccordingToHeapClass() {
        assertEquals(0, AuxiliaryIndexPolicy.termLimit(true, 256))
        assertEquals(0, AuxiliaryIndexPolicy.termLimit(false, 64))
        assertEquals(6000, AuxiliaryIndexPolicy.termLimit(false, 128))
        assertEquals(12000, AuxiliaryIndexPolicy.termLimit(false, 192))
    }
    @Test fun selectsMeasuredFormsInRankOrderAndDeduplicatesAccents() {
        val dictionary = listOf(
            LexiconIndex.Entry("café", "cafe", 0, 1000),
            LexiconIndex.Entry("cafe", "cafe", 1, 100),
            LexiconIndex.Entry("teclado", "teclado", 2, 90),
            LexiconIndex.Entry("texto", "texto", 3, 80),
            LexiconIndex.Entry("editorial", "editorial", 4),
            LexiconIndex.Entry("a", "a", 5, 5),
            LexiconIndex.Entry("abc1", "abc1", 6, 5)
        ).reversed()
        assertEquals(mapOf("cafe" to 1000L, "teclado" to 90L), AuxiliaryIndexPolicy.selectTerms(dictionary, 2))
        assertEquals(mapOf("cafe" to 1000L, "teclado" to 90L, "texto" to 80L), AuxiliaryIndexPolicy.selectTerms(dictionary, 20000))
        assertTrue(AuxiliaryIndexPolicy.selectTerms(dictionary, 0).isEmpty())
    }
}
