package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class ContextualPunctuationTest : LexiconTestBase() {
    @Test fun suggestsCommasWithoutChangingLetters() {
        for ((raw, expected) in listOf("Por isso vamos" to "Por isso, vamos", "Olá amigo" to "Olá, amigo", "Bom dia pessoal" to "Bom dia, pessoal", "Amigo você sabe" to "Amigo, você sabe", "Eu fui mas voltei" to "Eu fui, mas voltei", "Ale\u0301m disso vamos" to "Ale\u0301m disso, vamos", "Uai que bom" to "Uai, que bom")) {
            val span = ContextualPunctuation.span(raw)!!
            assertEquals(raw, span.original); assertEquals(expected, span.replacement); assertEquals(ContextualPunctuation.Kind.COMMA, span.kind)
        }
    }
    @Test fun suggestsQuestionsColonClosuresAndEllipsis() {
        for ((raw, expected) in listOf("Como você está" to "Como você está?", "Você pode ajudar" to "Você pode ajudar?", "Onde fica isso" to "Onde fica isso?", "Lembrete" to "Lembrete:", "(bom dia" to "(bom dia)", "Eu disse “olá mundo" to "Eu disse “olá mundo”", "\"bom dia" to "\"bom dia\"", "«bom dia" to "«bom dia»", "Não sei... " to "Não sei…")) assertEquals(expected, ContextualPunctuation.span(raw)?.replacement)
        assertEquals("Como você está?", ContextualPunctuation.span("Tudo bem. Como você está")?.replacement)
    }
    @Test fun protectsStructuredTruncatedAndAmbiguousFragments() {
        for (raw in listOf("Não quero", "Bom dia de trabalho", "Não só fui mas voltei", "https://onde fica isso", "abc_olá amigo", "12:30", "3,14", "(abc_def", "Eu disse \"olá\"", "Olá\tamigo", "OLÁ AMIGO", "Onde fica", "Como você está?", "x".repeat(96) + " Olá amigo", "Não sei.... ")) assertNull(raw, ContextualPunctuation.span(raw))
    }
    @Test fun pipelineKeepsManualChoiceSeparateFromAutomaticEvidence() {
        val ctx = KeyboardLogic.suggestionContext("Como você está")!!
        val span = ContextualPunctuation.span("Como você está")!!
        fun request(context: KeyboardLogic.SuggestionContext) = SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null)
        val baseline = SuggestionPipeline.compute(request(ctx))
        val result = SuggestionPipeline.compute(request(ctx.copy(punctuation = span)))
        assertEquals(span.replacement, result.punctuationChoice)
        assertTrue(span.replacement in result.words)
        assertEquals(baseline.automatic, result.automatic)
        assertEquals(baseline.linguistic, result.linguistic)
        assertTrue(result.words.size <= 3); assertTrue(result.words.size + result.extra.size <= 13)
        assertNull(SuggestionPipeline.compute(request(ctx)).punctuationChoice)
    }
    @Test fun expandsExplicitColonSpacingWithoutTouchingProtocols() {
        for (cue in listOf("Lembrete", "Importante", "Resultado", "Pergunta", "Resposta", "Nota"))
            assertEquals(SmartPunctuation.Edit(0, " t"), SmartPunctuation.decide("$cue:", "", "t", ":", 100, true))
        for (cue in listOf("https", "12", "arquivo.nota")) assertNull(SmartPunctuation.decide("$cue:", "", "t", ":", 100, true))
    }
}
