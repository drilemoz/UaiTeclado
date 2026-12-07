package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class WritingIntentGuardTest {
    @Test fun questionsRemainQuestionsForBothTools() {
        val cases = listOf(
            Triple("qual e a capital do brasil", "Qual é a capital do Brasil?", "Brasília é a capital do Brasil."),
            Triple("como faco pra carregar a bateria", "Como faço para carregar a bateria?", "Conecte a bateria ao carregador."),
            Triple("voce sabe programar", "Você sabe programar?", "Sim, sei programar."),
            Triple("quanto e 2 mais 2", "Quanto é 2 mais 2?", "4"),
            Triple("O que é IA?", "O que é inteligência artificial?", "IA é inteligência artificial."),
            Triple("Quem chegou?", "Quem chegou?", "Quem chegou? João."),
            Triple("como funciona", "Como funciona?", "Claro! Como funciona?"),
            Triple("Onde fica?", "Onde fica?", "Onde fica?\nEm Minas Gerais.")
        )
        for (command in listOf(WritingCommand.GRAMMAR, WritingCommand.IMPROVE)) for ((source, good, bad) in cases) {
            assertTrue("$command valid: $good", WritingIntentGuard.accepts(command, source, good))
            assertFalse("$command invalid: $bad", WritingIntentGuard.accepts(command, source, bad))
        }
    }
    @Test fun preservesCommandsAndCalculationsWithoutExecuting() {
        for (command in listOf(WritingCommand.GRAMMAR, WritingCommand.IMPROVE)) {
            assertTrue(WritingIntentGuard.accepts(command, "me explica fisica quantica", "Explique-me a física quântica."))
            assertFalse(WritingIntentGuard.accepts(command, "me explica fisica quantica", "A física quântica estuda a matéria."))
            assertTrue(WritingIntentGuard.accepts(command, "2+2", "2 + 2"))
            assertFalse(WritingIntentGuard.accepts(command, "2+2", "4"))
        }
    }
    @Test fun doesNotBlockNormalDeclarativesOrTranslation() {
        assertTrue(WritingIntentGuard.accepts(WritingCommand.GRAMMAR, "Quando eu chegar vou ligar", "Quando eu chegar, vou ligar."))
        assertTrue(WritingIntentGuard.accepts(WritingCommand.GRAMMAR, "porque eu tava cansado", "Porque eu estava cansado."))
        assertTrue(WritingIntentGuard.accepts(WritingCommand.GRAMMAR, "Como arroz todo dia", "Como arroz todos os dias."))
        assertTrue(WritingIntentGuard.accepts(WritingCommand.GRAMMAR, "Você sabe programar.", "Você sabe programar."))
        assertTrue(WritingIntentGuard.accepts(WritingCommand.IMPROVE, "Eu gosto de bicicleta", "Gosto de andar de bicicleta."))
        assertTrue(WritingIntentGuard.accepts(WritingCommand.TRANSLATE, "Onde fica?", "Where is it?"))
        assertTrue(WritingIntentGuard.accepts(WritingCommand.SUMMARY, "Onde fica? Eu não sei.", "Local desconhecido."))
        assertTrue(WritingIntentGuard.accepts(WritingCommand.SPELLING, "qual e a capital", "qual é a capital"))
        assertTrue(WritingIntentGuard.accepts(WritingCommand.IMPROVE, "Onde fica? Eu não sei.", "Onde está? Não sei."))
    }
    @Test fun quickCorrectionCannotApplyDetectedAnswer() {
        val source = "qual e a capital do brasil"
        val span = WritingSpan(0, source.length)
        val snapshot = WritingSnapshot(source, WritingSpan(source.length, source.length))
        assertEquals(QuickWritingRules.Completion.REVIEW, QuickWritingRules.completion(true, true, WritingCommand.GRAMMAR, snapshot, span, "Brasília."))
        assertEquals(QuickWritingRules.Completion.APPLY, QuickWritingRules.completion(true, true, WritingCommand.GRAMMAR, snapshot, span, "Qual é a capital do Brasil?"))
    }
}
