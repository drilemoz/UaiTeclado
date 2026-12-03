package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class QuickWritingRulesTest {
    private val snapshot = WritingSnapshot("Ola mundo", WritingSpan(9, 9))
    private val span = WritingSpan(0, 9)
    private fun decide(output: String?, enabled: Boolean = true, authorized: Boolean = true,
                       command: WritingCommand = WritingCommand.GRAMMAR, source: WritingSnapshot? = snapshot,
                       target: WritingSpan? = span) = QuickWritingRules.completion(enabled, authorized, command, source, target, output)
    @Test fun requiresExplicitPreferenceAndConsent() {
        assertTrue(QuickWritingRules.start(true, true, true, false))
        assertFalse(QuickWritingRules.start(false, true, true, false))
        assertFalse(QuickWritingRules.start(true, false, true, false))
        assertFalse(QuickWritingRules.start(true, true, false, false))
        assertFalse(QuickWritingRules.start(true, true, true, true))
    }
    @Test fun fluencyIsOptionalAndPreservesMeaning() {
        val plain = QuickWritingRules.instruction(WritingCommand.GRAMMAR.instruction, false)
        val fluent = QuickWritingRules.instruction(WritingCommand.GRAMMAR.instruction, true)
        assertFalse(plain.contains("Melhore levemente"))
        assertTrue(fluent.contains("Melhore levemente"))
        assertTrue(plain.contains("Não acrescente nem omita"))
        assertTrue(fluent.contains("Não acrescente nem omita"))
        assertTrue(QuickWritingRules.DEFAULT_ENABLED)
    }
    @Test fun validGrammarCorrectionMayApply() { assertEquals(QuickWritingRules.Completion.APPLY, decide("Olá mundo.")) }
    @Test fun unchangedDoesNotEdit() { assertEquals(QuickWritingRules.Completion.UNCHANGED, decide("Ola mundo")) }
    @Test fun revokedPreferenceOrAuthorizationPreventsApply() {
        assertEquals(QuickWritingRules.Completion.REVIEW, decide("Olá mundo.", enabled = false))
        assertEquals(QuickWritingRules.Completion.REVIEW, decide("Olá mundo.", authorized = false))
    }
    @Test fun noOtherOperationCanAutoApply() {
        for (command in WritingCommand.entries.filter { it != WritingCommand.GRAMMAR })
            assertEquals(QuickWritingRules.Completion.REVIEW, decide("Olá mundo.", command = command))
    }
    @Test fun invalidOutputNeverApplies() {
        for (output in listOf(null, "", "   ", "\uFFFC", "a".repeat(WritingRules.MAX_OUTPUT + 1)))
            assertEquals(QuickWritingRules.Completion.REVIEW, decide(output))
    }
    @Test fun missingOrInvalidTargetNeverApplies() {
        assertEquals(QuickWritingRules.Completion.REVIEW, decide("Olá mundo.", source = null))
        assertEquals(QuickWritingRules.Completion.REVIEW, decide("Olá mundo.", target = null))
        assertEquals(QuickWritingRules.Completion.REVIEW, decide("Olá mundo.", target = WritingSpan(0, 99)))
    }
}
