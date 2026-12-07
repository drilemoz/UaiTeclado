package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class GrammarExpansion082Test : LexiconTestBase() {
    private fun checkCases(cases: Map<String, String>) {
        for ((raw, expected) in cases) {
            val span = ContextualGrammar.span(raw)
            assertNotNull(raw, span)
            assertEquals(raw, raw, span!!.original)
            assertEquals(raw, expected, span.replacement)
            assertEquals(ContextualPunctuation.Kind.GRAMMAR, span.kind)
            assertNull(expected, ContextualGrammar.span(expected))
        }
    }
    @Test fun expandedVerbalAgreementWithNegation() = checkCases(mapOf(
        "Eles não tem" to "Eles não têm", "Nós não pode" to "Nós não podemos",
        "A gente não somos" to "A gente não é", "Vocês está" to "Vocês estão",
        "Eu sabem" to "Eu sei", "Ele foram" to "Ele foi", "Elas não mantém" to "Elas não mantêm",
        "Nós não veio" to "Nós não viemos", "Eles prevê" to "Eles preveem",
        "Ela não leem" to "Ela não lê", "Vocês não dá" to "Vocês não dão",
        "Eles não obtive" to "Eles não obtiveram", "Ela quisemos" to "Ela quis"
    ))
    @Test fun expandedNominalAgreement() = checkCases(mapOf(
        "A bicicleta novo" to "A bicicleta nova", "Os celulares quebrado" to "Os celulares quebrados",
        "Essas ferramentas pesado" to "Essas ferramentas pesadas", "O computador atualizada" to "O computador atualizado",
        "Minhas informações importante" to "Minhas informações importantes", "A foto antigos" to "A foto antiga",
        "Os pneus danificada" to "Os pneus danificados"
    ))
    @Test fun expandedConstructions() = checkCases(mapOf(
        "Espero que vocês conseguem" to "Espero que vocês consigam", "Se nós fazer isso" to "Se nós fizermos isso",
        "Quando eu poder sair" to "Quando eu puder sair", "Quando você saber a resposta" to "Quando você souber a resposta",
        "Se eu ter tempo" to "Se eu tiver tempo", "Vou a padaria" to "Vou à padaria",
        "Vou à pé" to "Vou a pé", "Comecei à estudar" to "Comecei a estudar", "À partir de amanhã" to "A partir de amanhã",
        "Obedeço as regras" to "Obedeço às regras", "Confio você" to "Confio em você",
        "Isso é para mim fazer" to "Isso é para eu fazer", "Entre você e eu" to "Entre você e mim",
        "Não tenho mas tempo" to "Não tenho mais tempo", "Haverão mudanças" to "Haverá mudanças",
        "Você fez isso por que" to "Você fez isso por quê?", "Não sei o porque" to "Não sei o porquê"
    ))
    @Test fun preserveAmbiguityAndValidForms() {
        for (raw in listOf("Eles não vimos", "Ele recebemos", "Ele conseguimos", "Eles lemos", "Eles cremos",
            "Nós não conseguimos", "Nós não recebemos", "Nós cremos", "Ele não pode", "Ele não pôde",
            "Eu não sei", "Eu e ela não sabemos", "Espero que eles venham", "Se você puder ajudar", "Para mim está bom",
            "Ele trouxe isso para mim", "Graças a sua colaboração", "Graças à sua colaboração", "Respondi a pergunta",
            "Os clientes novos", "As clientes novas", "As fotos antigas", "O caixa novo", "As ferramentas pesadas",
            "O que que aconteceu", "Preciso de de de", "Eu eu mesmo", "Agente vai sair", "Porque você está triste",
            "Vou a pé", "Comecei a estudar", "Quero mais tempo", "O agente pode tentar", "Ela é má",
            "https://vou a padaria", "VOU A PADARIA", "Vou a Padaria", "Vou a padaria 2", "Vou a padaria!"))
            assertNull(raw, ContextualGrammar.span(raw))
        assertNull(ContextualGrammar.span("Vou a padaria", limit = 13))
        assertEquals("Vou à padaria", ContextualGrammar.span("Tudo certo. Vou a padaria")?.replacement)
        assertEquals("Preciso de ajuda", ContextualGrammar.span("Preciso de de ajuda")?.replacement)
    }
    @Test fun newGrammarIsManualAndKeepsEvidence() {
        val raw = "Eles não tem"
        val context = KeyboardLogic.suggestionContext(raw)!!
        val span = ContextualGrammar.span(raw)!!
        val request = SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null)
        val original = SuggestionPipeline.compute(request)
        val enhanced = SuggestionPipeline.compute(request.copy(context = context.copy(punctuation = span)))
        assertEquals("Eles não têm", enhanced.punctuationChoice)
        assertEquals(original.automatic, enhanced.automatic)
        assertEquals(original.linguistic, enhanced.linguistic)
        assertTrue(enhanced.words.size <= 3)
        assertTrue(enhanced.words.size + enhanced.extra.size <= 13)
        val personal = PersonalDictionaryLogic.SuggestionIndex(listOf(PersonalDictionaryLogic.Entry("tem", true)))
        assertFalse(ContextualGrammar.eligible(span, personal))
        assertNull(SuggestionPipeline.compute(request.copy(context = context.copy(punctuation = span), personal = personal)).punctuationChoice)
    }
}
