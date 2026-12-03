package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class WritingPanelRulesTest {
    @Test fun onlyThreePrimaryOperationsInOrder() {
        assertEquals(listOf(WritingCommand.GRAMMAR, WritingCommand.IMPROVE, WritingCommand.TRANSLATE), WritingPanelRules.operations.map { it.first })
        assertEquals(listOf("Corrigir", "Melhorar", "Traduzir"), WritingPanelRules.operations.map { it.second })
    }
    @Test fun resultTitlesDistinguishOperations() {
        assertEquals("Tradução", WritingPanelRules.resultTitle(WritingCommand.TRANSLATE,true,false))
        assertEquals("Texto melhorado", WritingPanelRules.resultTitle(WritingCommand.IMPROVE,true,false))
        assertEquals("Texto revisado", WritingPanelRules.resultTitle(WritingCommand.GRAMMAR,true,false))
    }
    @Test fun staleAndUnchangedResultsCannotOfferReplacement() {
        for (command in WritingCommand.entries) {
            assertEquals("Resultado anterior", WritingPanelRules.resultTitle(command,false,false))
            assertEquals("Sem alterações", WritingPanelRules.resultTitle(command,true,true))
        }
        assertFalse(WritingPanelRules.canOfferReplacement(false,false))
        assertFalse(WritingPanelRules.canOfferReplacement(false,true))
        assertFalse(WritingPanelRules.canOfferReplacement(true,true))
        assertTrue(WritingPanelRules.canOfferReplacement(true,false))
    }
}
