package com.alsistemas.uaiteclados

import org.junit.Assert.*
import org.junit.Test

class WritingTransactionTest {
    private val original = WritingSnapshot("A errado Z", WritingSpan(3,3))
    private val target = WritingSpan(2,8)
    private class Port(var state: WritingSnapshot?) : WritingEditPort {
        var commits = 0; var selects = 0
        var finish: () -> Boolean = { true }
        var selection: (WritingSpan) -> Boolean = { span -> state = state?.copy(selection = span); true }
        var write: (String) -> Boolean = { text -> state = state?.let { WritingRules.expected(it,it.selection,text) }; true }
        override fun capture() = state
        override fun finishComposition() = finish()
        override fun select(span: WritingSpan): Boolean { selects++; return selection(span) }
        override fun commit(text: String): Boolean { commits++; return write(text) }
    }
    @Test fun successfulEditAndUndoRestoreCursor() {
        val p = Port(original)
        val after = WritingTransaction.replace(p, original, target, "correto") as WritingEditResult.Confirmed
        assertEquals("A correto Z",after.snapshot.text)
        assertEquals(WritingEditResult.Confirmed(original), WritingTransaction.replace(p,after.snapshot,WritingSpan(2,9),"errado",original.selection))
        assertEquals(2,p.commits)
    }
    @Test fun staleSnapshotDoesNotWriteOrMoveCursor() {
        val p = Port(original.copy(selection=target))
        assertEquals(WritingEditResult.Refused, WritingTransaction.replace(p,original,target,"correto"))
        assertEquals(target,p.state!!.selection); assertEquals(0,p.commits); assertEquals(0,p.selects)
    }
    @Test fun composingChangePreventsCommit() {
        val p = Port(original); p.finish = { p.state = original.copy(text="A outro Z"); true }
        assertEquals(WritingEditResult.Refused, WritingTransaction.replace(p,original,target,"correto"))
        assertEquals(0,p.commits)
    }
    @Test fun failedSelectionRestoresOnlyProvenSelection() {
        val p = Port(original); p.selection = { span -> p.state = original.copy(selection=span); span != target }
        assertEquals(WritingEditResult.Refused, WritingTransaction.replace(p,original,target,"correto"))
        assertEquals(original,p.state); assertEquals(0,p.commits)
    }
    @Test fun concurrentTextChangeIsNotOverwritten() {
        val p = Port(original); p.selection = { span -> p.state = original.copy(text="A outro Z",selection=span); true }
        assertEquals(WritingEditResult.Refused, WritingTransaction.replace(p,original,target,"correto"))
        assertEquals("A outro Z",p.state!!.text); assertEquals(0,p.commits)
    }
    @Test fun commitFalseAfterMutationIsNeverRetried() {
        val p = Port(original); p.write = { p.state = WritingRules.expected(original,target,it); false }
        assertEquals(WritingEditResult.Unconfirmed, WritingTransaction.replace(p,original,target,"correto"))
        assertEquals(1,p.commits); assertEquals("A correto Z",p.state!!.text)
    }
    @Test fun transformedCommitIsUnconfirmed() {
        val p = Port(original); p.write = { p.state = WritingRules.expected(original,target,it.uppercase()); true }
        assertEquals(WritingEditResult.Unconfirmed, WritingTransaction.replace(p,original,target,"correto"))
        assertEquals(1,p.commits)
    }
    @Test fun disconnectedEditorDoesNotCommit() {
        val p = Port(original); p.selection = { p.state = null; true }
        assertEquals(WritingEditResult.Refused, WritingTransaction.replace(p,original,target,"correto"))
        assertEquals(0,p.commits)
    }
    @Test fun alreadySelectedTextDoesNotRequireAnotherSelectionCommand() {
        val selected = original.copy(selection=target)
        val p = Port(selected); p.selection = { false }
        assertEquals(WritingEditResult.Confirmed(WritingRules.expected(selected,target,"correto")!!), WritingTransaction.replace(p,selected,target,"correto"))
        assertEquals(0,p.selects); assertEquals(1,p.commits)
    }
    @Test fun verifiedLiveSelectionAllowsCommitDespiteStaleExtractedSelection() {
        val p = Port(original)
        p.selection = { span ->
            p.state = WritingRules.snapshotFromFragments(original.text,original.text.substring(0,span.start),original.text.substring(span.start,span.end),original.text.substring(span.end)); true
        }
        assertEquals(WritingEditResult.Confirmed(WritingRules.expected(original,target,"correto")!!),WritingTransaction.replace(p,original,target,"correto"))
        assertEquals(1,p.commits)
    }
}
