package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class CapitalizationRulesTest {
    private fun infer(text: String, before: Int = 4, endBefore: Int = before,
                      after: Int = 5, endAfter: Int = after,
                      wordOrSentence: Boolean = true, allCaps: Boolean = false) =
        CapitalizationRules.canInferLowercase(text, before, endBefore, after, endAfter, wordOrSentence, allCaps)

    @Test fun ordinaryAndAccentedLettersInferLowercase() {
        for (letter in listOf("a", "B", "ã", "Ç", "é")) assertTrue(infer(letter))
    }
    @Test fun boundariesNumbersAndMultiCharacterEditsKeepEditorAuthority() {
        for (text in listOf(" ", ".", "!", "\n", "1", "😀", "abc", "")) assertFalse(infer(text))
    }
    @Test fun uncertainCursorOrRejectedEditCannotInfer() {
        assertFalse(infer("a", before = -1))
        assertFalse(infer("a", endBefore = 6))
        assertFalse(infer("a", after = 4))
        assertFalse(infer("a", after = -1))
        assertFalse(infer("a", after = 7))
        assertFalse(infer("a", endAfter = 6))
    }
    @Test fun characterModeAndDisabledCapitalizationAreNotInferred() {
        assertFalse(infer("a", allCaps = true))
        assertFalse(infer("a", wordOrSentence = false))
    }
    @Test fun acknowledgementDoesNotScheduleAnotherQueryButCursorMoveDoes() {
        assertFalse(CapitalizationRules.selectionChanged(5, 5, 5, 5))
        assertTrue(CapitalizationRules.selectionChanged(5, 5, 0, 0))
        assertTrue(CapitalizationRules.selectionChanged(5, 5, 5, 8))
        assertTrue(CapitalizationRules.selectionChanged(-1, -1, 5, 5))
    }
    @Test fun tenLettersAvoidTenSynchronousQueriesInKnownEditor() {
        val word = "tecnologia"
        val queries = word.mapIndexed { i, c -> !infer(c.toString(), before = i, after = i + 1) }.count { it }
        assertEquals(0, queries)
        assertEquals(120L, CapitalizationRules.RECONCILE_MS)
    }
}
