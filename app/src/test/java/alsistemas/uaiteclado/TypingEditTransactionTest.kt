package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class TypingEditTransactionTest {
    private class Port(private val replies: MutableList<Boolean> = mutableListOf(true), private val deletion: Boolean = true,
                       private val throwsOnCommit: Boolean = false) : EditorPort {
        val events = mutableListOf<String>()
        override fun selectedText(): String? = error("unexpected read")
        override fun before(limit: Int): String? = error("unexpected read")
        override fun after(limit: Int): String? = error("unexpected read")
        override fun beginBatch() { events += "begin" }
        override fun endBatch() { events += "end" }
        override fun deleteBefore(units: Int): Boolean { events += "delete:$units"; return deletion }
        override fun deleteCodePoint(): Boolean = error("unexpected delete")
        override fun commit(text: String): Boolean { events += "commit:$text"; if (throwsOnCommit) error("editor gone"); return replies.removeAt(0) }
        override fun sendDelete() { error("unexpected key event") }
    }
    @Test fun deletionRefusedDoesNotCommitOrRunCallback() {
        val p = Port(deletion = false)
        val result = p.typingBatch { p.replaceTypingText(3, "não ", "nao ") { error("callback") } }
        assertEquals(TypingEditOutcome.DELETE_REFUSED, result)
        assertEquals(listOf("begin", "delete:3", "end"), p.events)
    }
    @Test fun successCallsHookBeforeCommitAndDoesNotRestore() {
        val p = Port()
        assertEquals(TypingEditOutcome.APPLIED, p.typingBatch { p.replaceTypingText(3, "não ", "nao ") { p.events += "hook" } })
        assertEquals(listOf("begin", "delete:3", "hook", "commit:não ", "end"), p.events)
    }
    @Test fun recoveryIsAttemptedExactlyOnce() {
        for (recover in listOf(true, false)) {
            val p = Port(mutableListOf(false, recover))
            assertEquals(if (recover) TypingEditOutcome.RECOVERED else TypingEditOutcome.UNRECOVERED,
                p.typingBatch { p.replaceTypingText(3, "não ", "nao ") })
            assertEquals(listOf("begin", "delete:3", "commit:não ", "commit:nao ", "end"), p.events)
        }
    }
    @Test fun insertionFailureWithoutRecoveryNeverRetries() {
        val p = Port(mutableListOf(false))
        assertEquals(TypingEditOutcome.UNRECOVERED, p.typingBatch { p.replaceTypingText(0, "oi", null) })
        assertEquals(listOf("begin", "commit:oi", "end"), p.events)
    }
    @Test fun uncertainCommitEndsBatchWithoutRetry() {
        val p = Port(throwsOnCommit = true)
        try { p.typingBatch { p.replaceTypingText(3, "não", "nao") }; fail("expected exception") }
        catch (_: IllegalStateException) { }
        assertEquals(listOf("begin", "delete:3", "commit:não", "end"), p.events)
    }
    @Test fun nonLocalReturnStillEndsBatch() {
        val p = Port()
        fun early(): Boolean { p.typingBatch { return false } }
        assertFalse(early()); assertEquals(listOf("begin", "end"), p.events)
    }
}
