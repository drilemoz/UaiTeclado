package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class WritingPanelRulesTest {
    @Test fun onlyThreePrimaryOperationsInOrder() {
        assertEquals(listOf(WritingCommand.GRAMMAR, WritingCommand.IMPROVE, WritingCommand.TRANSLATE), WritingPanelRules.operations.map { it.first })
        assertEquals(listOf("Corrigir", "Melhorar", "Traduzir"), WritingPanelRules.operations.map { it.second })
    }
    @Test fun toolbarEntriesIgnoreUnrelatedSavedCommand() {
        for (preferred in WritingCommand.entries) {
            assertEquals(WritingCommand.GRAMMAR, WritingEntry.CORRECT.command(preferred))
            assertEquals(WritingCommand.IMPROVE, WritingEntry.IMPROVE_MENU.command(preferred))
            assertEquals(WritingCommand.TRANSLATE, WritingEntry.TRANSLATE.command(preferred))
            assertEquals(preferred, WritingEntry.FULL.command(preferred))
        }
    }
    @Test fun menusAndTranslatorNeverAutoSubmit() {
        assertFalse(WritingEntry.IMPROVE_MENU.autoSubmit(WritingCommand.IMPROVE))
        assertFalse(WritingEntry.TRANSLATE.autoSubmit(WritingCommand.TRANSLATE))
        assertTrue(WritingEntry.CORRECT.autoSubmit(WritingCommand.GRAMMAR))
        assertTrue(WritingEntry.FULL.autoSubmit(WritingCommand.IMPROVE))
    }
    @Test fun improvementsIncludeStylesAndSizeWithoutDuplicates() {
        val tools = WritingPanelRules.improvementTools
        assertEquals(9, tools.distinct().size)
        assertEquals(WritingCommand.IMPROVE, tools.first())
        assertTrue(tools.containsAll(listOf(WritingCommand.SHORTEN, WritingCommand.EXPAND, WritingCommand.PROFESSIONAL, WritingCommand.INFORMAL, WritingCommand.SUMMARY)))
        assertFalse(tools.contains(WritingCommand.TRANSLATE))
        assertEquals("3 alternativas", WritingPanelRules.toolTitle(WritingCommand.IMPROVE))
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
