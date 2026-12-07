package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class SuggestionRanking063Test : LexiconTestBase() {
    @Test fun shortlistIsBoundedAndSortedBeyondVisibleSlots() {
        val entries = ('a'..'z').mapIndexed { i, c -> LexiconIndex.Entry("teste$c", "teste$c", 25 - i) }
        val result = SuggestionRanking.prefixes(entries, "teste", "teste")
        assertEquals(12, result.candidates.size)
        assertEquals((0..11).toList(), result.candidates.map { it.rank })
    }
    @Test fun frequentEditorialTyposDoNotConsumeCompletionSlots() {
        try {
            val data = "travalhe\t90000\ntravalho\t80000\ntrabalho\t70000\ntrabalhar\t60000\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(data.reader(), 4) > 0)
            assertEquals(listOf("tra", "trabalho", "trabalhar"), KeyboardLogic.suggestions("tra"))
            assertEquals("trabalhe", KeyboardLogic.suggestions("travalhe")[1])
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun duplicateEditorialCorrectionLeavesRoomForAnotherWord() {
        try {
            KeyboardLogic.installFrequencyDictionary("propriaa\t100000\nprópria\t90000\npropriamente\t80000\n".reader(), 3)
            val result = KeyboardLogic.suggestions("propria")
            assertEquals("propria", result.first())
            assertTrue(result.contains("própria"))
            assertEquals(3, result.size)
            assertFalse(result.contains("propriaa"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun typedAccentsAndThreeSlotContractRemain() {
        val result = KeyboardLogic.suggestions("pró")
        assertEquals("pró", result.first())
        assertTrue(result.size <= 3)
        assertTrue(result.drop(1).all { it.startsWith("pró") })
        assertEquals(result, KeyboardLogic.suggestions("pró"))
        val context = KeyboardLogic.SuggestionContext("pre", listOf("eu"))
        assertTrue(KeyboardLogic.suggestions(context).size <= 3)
    }
}
