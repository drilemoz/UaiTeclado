package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class WritingAlternativesTest {
    private val values = mapOf(WritingStyle.NATURAL to "Uma frase natural.", WritingStyle.DIRECT to "Frase direta.", WritingStyle.ELABORATE to "Uma frase mais desenvolvida.")
    @Test fun ordersThreeStylesAndSelectsExactText() {
        val options = WritingAlternatives.validate(values.toList().reversed().toMap())!!
        assertEquals(WritingStyle.entries.toList(), options.map { it.style })
        assertEquals("Frase direta.", WritingAlternatives.select(options, WritingStyle.DIRECT)?.text)
    }
    @Test fun rejectsMissingBlankOversizedAndObjectReplacementFields() {
        assertNull(WritingAlternatives.validate(values - WritingStyle.DIRECT))
        for (bad in listOf(" ", "a".repeat(WritingRules.MAX_OUTPUT + 1), "a\uFFFCb")) {
            assertNull(WritingAlternatives.validate(values + (WritingStyle.DIRECT to bad)))
        }
    }
    @Test fun removesDuplicatesWithoutInventingVersions() {
        val options = WritingAlternatives.validate(values + (WritingStyle.DIRECT to "Uma frase natural. "))!!
        assertEquals(listOf(WritingStyle.NATURAL, WritingStyle.ELABORATE), options.map { it.style })
        assertNull(WritingAlternatives.select(options, WritingStyle.DIRECT))
    }
    @Test fun preservesFormattingOfSelectedText() {
        val text = "  Primeira linha\nSegunda linha.  "
        val options = WritingAlternatives.validate(values + (WritingStyle.NATURAL to text))!!
        assertEquals(text, options.first().text)
    }
    @Test fun replacementRequiresValidSourceAndChangedText() {
        val snapshot = WritingSnapshot("Antes. Original. Depois.", WritingSpan(7,16))
        val span = WritingSpan(7,16)
        assertTrue(WritingAlternatives.canReplace(snapshot,span,"Nova frase."))
        assertFalse(WritingAlternatives.canReplace(snapshot,span,"Original."))
        assertFalse(WritingAlternatives.canReplace(null,span,"Nova frase."))
        assertFalse(WritingAlternatives.canReplace(snapshot,null,"Nova frase."))
        assertFalse(WritingAlternatives.canReplace(snapshot,span,null))
        assertFalse(WritingAlternatives.canReplace(snapshot,WritingSpan(-1,16),"Nova frase."))
        assertFalse(WritingAlternatives.canReplace(snapshot,span,"a\uFFFCb"))
    }
    @Test fun eachAlternativeMustRespectTotalEditorLimit() {
        val text = "a".repeat(WritingRules.MAX_EDITOR)
        val span = WritingSpan(0,2)
        val snapshot = WritingSnapshot(text,span)
        assertTrue(WritingAlternatives.canReplace(snapshot,span,"b"))
        assertFalse(WritingAlternatives.canReplace(snapshot,span,"bbb"))
    }
}
