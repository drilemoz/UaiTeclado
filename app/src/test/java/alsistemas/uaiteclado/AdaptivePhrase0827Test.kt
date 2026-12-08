package alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test

class AdaptivePhrase0827Test : LexiconTestBase() {
    private val sentence = "Agora uma descrição de cem caracteres com hashtags juntos para publicar no canal hoje"
    private val tail = "com hashtags juntos para publicar no canal hoje"
    private val before = "Agora uma descrição de cem caracteres "
    private fun train(memory: PhraseMemory, text: String, times: Int) {
        val tokens = text.split(' ')
        repeat(times) { tokens.indices.forEach { i -> memory.observe(tokens.take(i + 1).takeLast(PhraseMemory.MAX_WORDS)) } }
    }
    private fun predict(memory: PhraseMemory, text: String) = memory.index().suggest(PhraseMemory.query(text)!!)
    @Test fun learnsLongStartAndContinuation() {
        val memory = PhraseMemory(); train(memory, sentence, 2)
        assertTrue(predict(memory, "Ago").isEmpty())
        train(memory, sentence, 1)
        assertEquals(sentence, predict(memory, "Ago").first())
        assertEquals(tail, predict(memory, before).first())
        train(memory, "preciso de cem caracteres com texto curto", 8)
        assertEquals(tail, predict(memory, before + "co").first())
        assertTrue(predict(memory, before + "có").isEmpty())
    }
    @Test fun longRecordsPersistAndStayBounded() {
        val memory = PhraseMemory(); train(memory, sentence, 3)
        val restored = PhraseMemory().apply { restore(memory.encode()) }
        assertEquals(memory.entries(), restored.entries())
        assertEquals(sentence, predict(restored, "Ago").first())
        assertEquals(memory.encode(), PhraseArchive.decode(PhraseArchive.encode(memory.encode())))
        assertTrue(restored.entries().all { it.text.split(' ').size <= PhraseMemory.MAX_WORDS })
        assertTrue(restored.remove(sentence))
        assertTrue(predict(restored, "Ago").isEmpty())
    }
    @Test fun longLearningSessionChecksExactTypedSpan() {
        val session = PhraseLearningSession(); val tokens = sentence.split(' ')
        var typed = ""; var observed: List<String>? = null
        for (token in tokens) {
            token.forEach { session.append(it.toString()) }; typed += token
            val candidate = session.candidate(typed, "")
            assertNotNull(candidate)
            typed += " "
            observed = session.complete(candidate, token, " ", typed)
        }
        assertEquals(tokens, observed)
        assertNull(PhraseMemory.query("Agora uma descrição de minha senha "))
        assertFalse(PhraseMemory().observe(tokens.dropLast(1) + "123456"))
    }
    @Test fun longPhraseIsExplicitAndDisabledWithoutMemory() {
        val memory = PhraseMemory(); train(memory, sentence, 3)
        assertTrue(sentence.split(' ').all(SuggestionPipeline::knownForPhrasePrediction))
        val context = KeyboardLogic.suggestionContext(before)!!.copy(phrase = PhraseMemory.query(before))
        val request = SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null, memory.index())
        val result = SuggestionPipeline.compute(request)
        assertTrue("Suggestions: ${result.words}", tail in result.words)
        assertFalse(tail in result.automatic)
        assertFalse(tail in SuggestionPipeline.compute(request.copy(phrases = null)).words)
    }
}
