package com.alsistemas.uaiteclados

import org.junit.Assert.*
import org.junit.Test

class KeyboardLayoutRulesTest {
    private val rules = KeyboardLayoutRules
    @Test fun punctuationConsistentAndOnlyOneReturn() {
        for (page in 0..3) {
            val keys = rules.bottomLabels(page,"↵")
            assertEquals(listOf(",","espaço",".","↵"),keys.drop(1))
            assertEquals(if(page == 0) 0 else 1,keys.count { it == "ABC" })
            assertEquals(5, rules.bottomWeights.size)
        }
    }
    @Test fun allPreviousSymbolsRemainAvailable() {
        val previous = "1234567890-/:;()$&@\".,?!'[]{}#%^*+=_\\|~<>€£¥•"
        val now = (rules.numberRows + rules.symbolRows + listOf(",.")).joinToString("")
        assertTrue(previous.all { it in now })
        assertEquals("1234567890",rules.numberRows.first())
        assertTrue(rules.numberRows.last().indexOf('?') >= rules.numberRows.last().length / 2)
        assertFalse(rules.numberRows.any { ',' in it || '.' in it })
    }
    @Test fun restrictedNumberFlags() {
        val n = KeyboardLayoutRules.Field.NUMBER
        assertEquals("1234567890",rules.restrictedRows(n,false,false).joinToString(""))
        assertEquals("-+0",rules.restrictedRows(n,true,false).last())
        assertEquals("0.,",rules.restrictedRows(n,false,true).last())
        assertEquals("-+0.,",rules.restrictedRows(n,true,true).last())
    }
    @Test fun dateTimeAndPhoneHaveSeparateKeys() {
        assertEquals("*0#+,;",rules.restrictedRows(KeyboardLayoutRules.Field.PHONE,false,false).last())
        assertEquals("0/.-",rules.restrictedRows(KeyboardLayoutRules.Field.DATE,false,false).last())
        assertEquals("0:",rules.restrictedRows(KeyboardLayoutRules.Field.TIME,false,false).last())
        assertTrue(rules.restrictedRows(KeyboardLayoutRules.Field.TEXT,false,false).isEmpty())
    }
    @Test fun pageTransitionsRespectFieldAndPreference() {
        for (page in 0..3) {
            assertEquals(1,rules.pageFor(page,KeyboardLayoutRules.Field.NUMBER,true))
            assertEquals(1,rules.pageFor(page,KeyboardLayoutRules.Field.PHONE,true))
        }
        assertEquals(0,rules.pageFor(3,KeyboardLayoutRules.Field.TEXT,false))
        assertEquals(3,rules.pageFor(3,KeyboardLayoutRules.Field.TEXT,true))
        assertEquals(0,rules.pageFor(8,KeyboardLayoutRules.Field.TEXT,true))
    }
    @Test fun contextualActionsAndCustomActions() {
        val names = listOf("ir","buscar","enviar","próximo","OK","anterior")
        for (action in 2..7) {
            assertEquals(names[action-2],rules.enter(false,false,action).label)
            assertEquals(action,rules.enter(false,false,action).action)
        }
        assertEquals(42,rules.enter(false,false,0,"Publicar",42).action)
        assertEquals("Publicar",rules.enter(false,false,0,"Publicar",42).label)
    }
    @Test fun newlineOverridesAction() {
        for (action in 0..7) {
            assertNull(rules.enter(true,false,action,"Enviar",42).action)
            assertNull(rules.enter(false,true,action).action)
            assertEquals("↵",rules.enter(false,true,action).label)
        }
        assertNull(rules.enter(false,false,0).action)
        assertNull(rules.enter(false,false,1).action)
        assertNull(rules.enter(false,false,99).action)
    }
}
