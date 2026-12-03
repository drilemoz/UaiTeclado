package com.alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test

class LongContextPredictionTest : LexiconTestBase() {
    private fun predict(text: String) = KeyboardLogic.suggestions(KeyboardLogic.suggestionContext(text)!!)
    @Test fun longestContextAndFallback() {
        val model = EditorialBigramIndex(linkedMapOf("a chave da" to listOf("API", "conta"), "chave da" to listOf("porta", "conta"), "da" to listOf("casa")))
        assertEquals(listOf("API", "conta"), model.predict(listOf("a", "chave", "da"), ""))
        assertEquals(listOf("porta", "conta"), model.predict(listOf("outra", "chave", "da"), ""))
        assertEquals(listOf("porta"), model.predict(listOf("a", "chave", "da"), "po"))
        assertEquals(listOf("casa"), model.predict(listOf("a", "chave", "da"), "cas"))
    }
    @Test fun editorialExamples() {
        assertEquals(listOf("acha", "quer", "precisa"), predict("o que você "))
        assertEquals(listOf("APK", "arquivo", "relatório"), predict("gerar um novo "))
        assertEquals(listOf("Gemini", "GitHub", "Google"), predict("a API do "))
        assertEquals(listOf("Corinthians", "Cruzeiro", "Flamengo"), predict("o jogo do "))
        assertEquals(listOf("energia", "memória", "bateria"), predict("o consumo de "))
        assertEquals(predict("não sei como "), predict("nao sei como "))
    }
    @Test fun prefixAndExplicitCorrection() {
        assertEquals("GitHub", predict("a API do Git")[1])
        assertEquals("Git", predict("a API do Git").first())
        assertEquals("memória", predict("o consumo de mem")[1])
        assertEquals("memória", predict("o consumo de memoria")[1])
        assertFalse("memória" in predict("o consumo de mém"))
        assertTrue("MEMÓRIA" in predict("o consumo de MEM"))
    }
    @Test fun boundedContextAndBoundaries() {
        fun previous(text: String, limit: Int = 96) = KeyboardLogic.suggestionContext(text, limit)!!.previous
        assertEquals(listOf("o", "consumo", "de"), previous("sobre o consumo de "))
        assertEquals(listOf("consumo", "de"), previous("o consumo de ", 13))
        assertEquals(listOf("consumo", "de"), previous("o. consumo de "))
        assertEquals(listOf("de"), previous("o " + "a".repeat(33) + " de "))
        assertEquals(emptyList<String>(), previous("o consumo de! "))
        assertEquals(emptyList<String>(), previous("o consumo de\n"))
        assertNull(KeyboardLogic.suggestionContext("https://example.com"))
    }
    @Test fun noAutomaticEvidenceFromNextWord() {
        val context = KeyboardLogic.suggestionContext("o jogo do ")!!
        val result = SuggestionPipeline.compute(SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null))
        assertEquals(listOf("Corinthians", "Cruzeiro", "Flamengo"), result.words)
        assertTrue(result.automatic.isEmpty())
        val privateResult = SuggestionPipeline.compute(SuggestionRequest(context.copy(personalOnly = true), KeyboardLogic.suggestionCacheEpoch(), null, null, null, null))
        assertTrue(privateResult.words.isEmpty())
        assertTrue(privateResult.automatic.isEmpty())
    }
}
