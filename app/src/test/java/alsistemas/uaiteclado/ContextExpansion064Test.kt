package alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
class ContextExpansion064Test : LexiconTestBase() {
    private fun predict(text: String) = KeyboardLogic.suggestions(KeyboardLogic.suggestionContext(text)!!)
    @Test fun newEverydayPredictions() {
        assertEquals(listOf("esteja", "consiga", "tenha"), predict("espero que você "))
        assertEquals(listOf("banho", "café", "suco"), predict("vou tomar um "))
        assertEquals(listOf("horário", "encontro", "dia"), predict("vamos marcar um "))
        assertEquals(listOf("médico", "profissional", "presencial"), predict("preciso de atendimento "))
        assertEquals(listOf("sopa", "chá", "açúcar"), predict("uma colher de "))
    }
    @Test fun newTechnologyPredictions() {
        assertEquals(listOf("celular", "aplicativo", "sistema"), predict("vou reiniciar o "))
        assertEquals(listOf("palavra", "frase", "etapa"), predict("previsão da próxima "))
        assertEquals(listOf("código", "layout", "funcionamento"), predict("sem alterar o "))
        assertEquals(listOf("vídeo", "áudio", "teste"), predict("vou gravar um "))
    }
    @Test fun prefixAccentAndBoundaries() {
        assertEquals("café", predict("vou tomar um ca")[1])
        assertEquals("CAFÉ", predict("vou tomar um CA")[1])
        assertFalse("café" in predict("vou tomar um câ"))
        assertEquals(predict("espero que você "), predict("espero que voce "))
        assertEquals(listOf("Eu", "Olá", "Tudo"), predict("vou tomar um! "))
        assertEquals(listOf("Eu", "Olá", "Tudo"), predict("vou tomar um\n"))
    }
    @Test fun predictionDoesNotSupplyAutomaticEvidence() {
        val context = KeyboardLogic.suggestionContext("vou tomar um ")!!
        fun result(c: KeyboardLogic.SuggestionContext) = SuggestionPipeline.compute(SuggestionRequest(c, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null))
        assertEquals(listOf("banho", "café", "suco"), result(context).words)
        assertTrue(result(context).automatic.isEmpty())
        assertTrue(result(context.copy(personalOnly = true)).words.isEmpty())
        assertTrue(result(context.copy(personalOnly = true)).automatic.isEmpty())
    }
}
