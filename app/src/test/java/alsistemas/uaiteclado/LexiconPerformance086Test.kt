package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class LexiconPerformance086Test : LexiconTestBase() {
    @Test fun aliasesOnlyResolveUniqueNontrivialKeys() {
        val model = EditorialBigramIndex(linkedMapOf("avó" to listOf("boa"), "avô" to listOf("bom"),
            "ação" to listOf("rápida"), "sabia" to listOf("disso"), "sábia" to listOf("mulher"), "está" to listOf("bem")),
            mapOf("sábia" to listOf("mulher inteligente"), "ação" to listOf("muito rápida")))
        assertTrue(model.predict(listOf("avo"), "").isEmpty())
        assertEquals(listOf("rápida"), model.predict(listOf("acao"), ""))
        assertTrue(model.predict(listOf("esta"), "").isEmpty())
        assertEquals(listOf("disso"), model.predict(listOf("sabia"), ""))
        assertTrue(model.predictPhrases(listOf("sabia"), "").isEmpty())
        assertEquals(listOf("muito rápida"), model.predictPhrases(listOf("acao"), "m"))
    }
    @Test fun repeatedEditorialStringsAreSharedWithoutChangingOrder() {
        val model = ContextWords.prepare(listOf("vou testar\tagora\t+mais tarde", "quero testar\tagora\t+mais tarde")).model
        assertSame(model.predict(listOf("vou", "testar"), "").first(), model.predict(listOf("quero", "testar"), "").first())
        assertSame(model.predictPhrases(listOf("vou", "testar"), "").first(), model.predictPhrases(listOf("quero", "testar"), "").first())
    }
    @Test fun frequencyRanksAndDuplicatesArePreserved() {
        val index = LexiconIndex.load("banana\t2\nabacate\t3\nbanana\t5\nágua\t3\n".reader(), 3)!!
        assertEquals(0, index.first { it.word == "banana" }.rank)
        assertEquals(5L, index.first { it.word == "banana" }.frequency)
        assertEquals(1, index.first { it.word == "abacate" }.rank)
        assertEquals(2, index.first { it.word == "água" }.rank)
    }
    @Test fun rejectsOversizedCorpus() {
        val data = buildString {
            repeat(50001) { n ->
                var value = n
                repeat(4) { append('a' + value % 26); value /= 26 }
                append("\t1\n")
            }
        }
        assertNull(LexiconIndex.load(data.reader(), 1))
    }
}
