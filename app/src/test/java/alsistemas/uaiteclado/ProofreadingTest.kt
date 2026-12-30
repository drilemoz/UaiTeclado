package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class ProofreadingTest {
    private val text = "eu foi la. nois vai volta"
    private val snapshot = WritingSnapshot(text, WritingSpan(text.length, text.length))

    @Test fun correctionCoversEverySentenceOfTheParagraph() {
        val scope = WritingRules.commandScope(snapshot, WritingCommand.GRAMMAR, WritingScope.SENTENCE)
        assertEquals(WritingSpan(0, text.length), WritingRules.span(snapshot, scope))
        assertEquals(WritingScope.SENTENCE, WritingRules.commandScope(snapshot, WritingCommand.IMPROVE, WritingScope.PARAGRAPH))
    }
    @Test fun oversizedParagraphFallsBackToTheSentence() {
        val long = "a".repeat(WritingRules.MAX_INPUT) + ". Fim."
        val big = WritingSnapshot(long, WritingSpan(long.length, long.length))
        assertEquals(WritingScope.SENTENCE, WritingRules.commandScope(big, WritingCommand.GRAMMAR, WritingScope.SENTENCE))
    }
    @Test fun onlyProofreadingGetsReasoningRoom() {
        val quick = QuickWritingRules.instruction(WritingCommand.GRAMMAR.instruction, true)
        assertTrue(quick.length <= 1000)
        assertTrue(GeminiEconomy.proofreading(quick))
        assertFalse(GeminiEconomy.proofreading(WritingCommand.IMPROVE.instruction))
    }
}
