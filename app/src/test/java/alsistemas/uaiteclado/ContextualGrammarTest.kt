package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class ContextualGrammarTest : LexiconTestBase() {
    @Test fun proposesCuratedConstructions() {
        for ((raw, expected) in listOf(
            "Espero que você está" to "Espero que você esteja", "Espero que tudo está bem" to "Espero que tudo esteja bem",
            "Quando eu ver você" to "Quando eu vir você", "Se você fazer isso" to "Se você fizer isso",
            "Vou a escola" to "Vou à escola", "Gosto música" to "Gosto de música", "Obedeço o regulamento" to "Obedeço ao regulamento",
            "Quero ir mais não posso" to "Quero ir, mas não posso", "Não quero mas nada" to "Não quero mais nada",
            "Ele passou mau" to "Ele passou mal", "Foi um mal exemplo" to "Foi um mau exemplo",
            "Agente vai viajar" to "A gente vai viajar", "O a gente de saúde" to "O agente de saúde",
            "Porque você saiu" to "Por que você saiu?", "Você saiu por que" to "Você saiu por quê?",
            "Não entendi o porque" to "Não entendi o porquê", "Fiquei em casa por que choveu" to "Fiquei em casa porque choveu",
            "Houveram problemas" to "Houve problemas", "Há dois anos atrás" to "Há dois anos",
            "Preciso de de ajuda" to "Preciso de ajuda")) {
            val span = ContextualGrammar.span(raw)!!
            assertEquals(raw, span.original); assertEquals(expected, span.replacement); assertEquals(ContextualPunctuation.Kind.GRAMMAR, span.kind)
        }
    }
    @Test fun handlesExplicitAgreementAndRejectsAmbiguousConjugations() {
        for ((raw, expected) in listOf("Eles vem" to "Eles vêm", "Ela têm" to "Ela tem", "Nós fez" to "Nós fizemos",
            "A gente fomos" to "A gente foi", "Vocês recebeu" to "Vocês receberam", "Os arquivos nova" to "Os arquivos novos",
            "As baterias caro" to "As baterias caras", "Tudo certo. Eles vem" to "Eles vêm")) assertEquals(expected, ContextualGrammar.span(raw)?.replacement)
        for (raw in listOf("Nós vimos", "Eles vimos", "Ele viu", "Eu disse", "Ela disse", "Eles vêm", "A gente foi", "As baterias caras",
            "Espero que você esteja", "Vou a pé", "O agente vai viajar", "Quero mais café", "Ele é mau", "Não fui porque choveu",
            "Muito muito bom", "Eu preciso de de", "Eu vou de de casa para para escola", "Eu e ela fomos", "https://vou a escola",
            "Vou a Escola", "VOU A ESCOLA", "Vou\ta escola", "Vou a escola 123", "Vou a escola!", "x".repeat(96) + " Vou a escola")) assertNull(raw, ContextualGrammar.span(raw))
        assertNull(ContextualGrammar.span("Vou a escola", limit = 12))
    }
    @Test fun manualGrammarDoesNotChangeAutomaticEvidenceAndRespectsPersonalWords() {
        val context = KeyboardLogic.suggestionContext("Vou a escola")!!
        val span = ContextualGrammar.span("Vou a escola")!!
        val req = SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null)
        val baseline = SuggestionPipeline.compute(req)
        val enhanced = SuggestionPipeline.compute(req.copy(context = context.copy(punctuation = span)))
        assertEquals(span.replacement, enhanced.punctuationChoice); assertTrue(span.replacement in enhanced.words)
        assertEquals(baseline.automatic, enhanced.automatic); assertEquals(baseline.linguistic, enhanced.linguistic)
        assertTrue(enhanced.words.size <= 3); assertTrue(enhanced.words.size + enhanced.extra.size <= 13)
        assertNull(SuggestionPipeline.compute(req.copy(context = context.copy(punctuation = span, personalOnly = true))).punctuationChoice)
        assertNull(SuggestionPipeline.compute(req.copy(context = context.copy(punctuation = span), learned = "outra")).punctuationChoice)
        val personal = PersonalDictionaryLogic.SuggestionIndex(listOf(PersonalDictionaryLogic.Entry("escola", true)))
        assertFalse(ContextualGrammar.eligible(span, personal))
        assertNull(SuggestionPipeline.compute(req.copy(context = context.copy(punctuation = span), personal = personal)).punctuationChoice)
    }
}
