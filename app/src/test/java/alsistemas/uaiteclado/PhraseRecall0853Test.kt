package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class PhraseRecall0853Test {
    private val sentence = "Me fala uma legenda com 100 caracteres incluindo 5 hashtags no máximo"
    private val words = sentence.split(' ')

    @Test fun repeatedSentenceIsOfferedFromTheFirstWord() {
        val memory = PhraseMemory()
        repeat(3) { for (n in 2..words.size) memory.observe(words.take(n)) }
        val first = memory.index().suggest(PhraseMemory.query("Me ")!!) { true }.first()
        assertTrue(first, first.startsWith("fala uma legenda com 100 caracteres"))
        val rest = memory.index().suggest(PhraseMemory.query("Me fala uma legenda com 100 caracteres incluindo 5 ")!!) { true }
        assertTrue(rest.toString(), rest.first().startsWith("hashtags"))
    }
    @Test fun tappingASuggestionKeepsThePhrase() {
        val session = PhraseLearningSession()
        "fal".forEach { session.append(it.toString()) }
        assertEquals(listOf("fala"), session.accept("fal", "fala", "fala "))
        "um".forEach { session.append(it.toString()) }
        assertEquals(listOf("fala", "uma"), session.accept("um", "uma", "fala uma "))
        assertEquals(listOf("fala", "uma", "legenda", "com"), session.accept("", "legenda com", "fala uma legenda com "))
    }
    @Test fun unprovenTextIsNotJoined() {
        val session = PhraseLearningSession()
        "fal".forEach { session.append(it.toString()) }
        assertNull(session.accept("outra", "fala", "fala "))
    }
    @Test fun wordsMissingFromDictionaryCanBelongToAPhrase() {
        assertTrue(SuggestionPipeline.learnableInPhrase("hashtagz"))
        assertFalse(SuggestionPipeline.learnableInPhrase("senha"))
    }
}
