package alsistemas.uaiteclado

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
    private class DeadlineHarness {
        var now = 0L
        var scheduled = 0
        var cancelled = 0
        var reconciled = 0
        var due: Pair<Runnable, Long>? = null
        val reconcile = CapitalizationReconcile({ now }, { task, delay ->
            check(due == null); scheduled++; due = task to (now + delay)
        }, { task ->
            check(due?.first == task); cancelled++; due = null
        }, { reconciled++ })
        fun advance(to: Long) {
            while (due?.second?.let { it <= to } == true) {
                val next = requireNotNull(due); now = next.second; due = null; next.first.run()
            }
            now = to
        }
    }
    @Test fun fastBurstUsesSingleCallbackUntilOriginalDeadline() {
        val h = DeadlineHarness()
        repeat(100) { h.advance(it.toLong()); h.reconcile.defer() }
        assertEquals(1, h.scheduled); assertEquals(0, h.cancelled)
        h.advance(120); assertEquals(2, h.scheduled); assertEquals(0, h.reconciled)
        h.advance(218); assertEquals(0, h.reconciled)
        h.advance(219); assertEquals(1, h.reconciled); assertNull(h.due)
    }
    @Test fun cancellationAndRestartDoNotLeaveOldCallback() {
        val h = DeadlineHarness(); h.reconcile.defer(); h.advance(70)
        h.reconcile.cancel(); h.reconcile.cancel(); h.advance(150)
        assertEquals(1, h.cancelled); assertEquals(0, h.reconciled)
        h.reconcile.defer(); h.advance(270); assertEquals(1, h.reconciled)
        h.reconcile.cancel(); assertEquals(1, h.cancelled)
    }
    @Test fun pauseBetweenBurstsReconcilesEachTime() {
        val h = DeadlineHarness(); h.reconcile.defer(); h.advance(120)
        h.advance(300); h.reconcile.defer(); h.advance(420)
        assertEquals(2, h.scheduled); assertEquals(2, h.reconciled); assertNull(h.due)
    }
}
