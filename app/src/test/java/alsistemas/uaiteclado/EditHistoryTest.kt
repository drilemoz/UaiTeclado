package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EditHistoryTest {
    private fun snap(text: String, start: Int = text.length, end: Int = start) = WritingSnapshot(text, WritingSpan(start, end))
    @Test fun undoRedoAndBranch() {
        val h = EditHistory(); val a = snap(""); val b = snap("a"); val c = snap("ab")
        h.record(a,b); h.record(b,c)
        val undo = h.plan(c,false)!!
        assertEquals(WritingSpan(1,2),undo.span); assertEquals("",undo.replacement)
        assertTrue(h.complete(undo,b))
        val redo = h.plan(b,true)!!
        assertEquals("b",redo.replacement); assertTrue(h.complete(redo,c))
        assertTrue(h.complete(h.plan(c,false)!!,b))
        h.record(b,snap("ax")); assertNull(h.plan(snap("ax"),true))
    }
    @Test fun selectionAndEmoji() {
        val h = EditHistory(); val a = snap("a😀b",1,3); val b = snap("a😃b",3)
        h.record(a,b); val plan = h.plan(b,false)!!
        assertEquals(WritingSpan(1,3),plan.span); assertEquals("😀",plan.replacement)
        assertEquals(a.selection,plan.desired.selection); assertTrue(h.complete(plan,a))
    }
    @Test fun externalChangesAndFailedConfirmationDiscardHistory() {
        val h = EditHistory(); val a = snap("a"); val b = snap("ab")
        h.record(a,b); assertNull(h.plan(snap("ab",0),false)); assertNull(h.plan(b,false))
        h.record(a,b); assertFalse(h.complete(h.plan(b,false)!!,null)); assertNull(h.plan(b,false))
        h.record(a,b); h.record(snap("x"),snap("xy")); assertTrue(h.complete(h.plan(snap("xy"),false)!!,snap("x")))
        assertNull(h.plan(snap("x"),false))
    }
    @Test fun limitsAndClear() {
        val h = EditHistory()
        for (i in 0..24) h.record(snap("a".repeat(i)),snap("a".repeat(i+1)))
        for (i in 25 downTo 6) assertTrue(h.complete(h.plan(snap("a".repeat(i)),false)!!,snap("a".repeat(i-1))))
        assertNull(h.plan(snap("aaaaa"),false)); h.clear(); assertNull(h.plan(snap("aaaaa"),true))
        h.record(snap(""),snap("a".repeat(EditHistory.MAX_TEXT+1))); assertNull(h.plan(snap("a".repeat(EditHistory.MAX_TEXT+1)),false))
        h.record(snap(""),snap("a")); h.record(snap("a"),null); assertNull(h.plan(snap("a"),false))
    }
}
