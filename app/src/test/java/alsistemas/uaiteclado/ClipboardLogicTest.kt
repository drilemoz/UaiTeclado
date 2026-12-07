package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class ClipboardLogicTest {
    private var clock = 0L
    private val history = ClipboardLogic { clock }
    @Test fun recentExpiresAtOneHour() {
        history.record("primeiro"); clock = ClipboardLogic.TTL_MS - 1
        assertEquals(1, history.entries().size); assertEquals(1L, history.nextExpiry())
        clock++; assertTrue(history.entries().isEmpty()); assertNull(history.nextExpiry())
    }
    @Test fun duplicateRefreshesAndMovesToTop() {
        history.record("a"); clock = 10; history.record("b"); clock = 20; history.record("a")
        assertEquals(listOf("a", "b"), history.entries().map { it.text })
        clock = ClipboardLogic.TTL_MS + 10; assertEquals(listOf("a"), history.entries().map { it.text })
    }
    @Test fun pinSurvivesExpiryAndUnpinRestartsTtl() {
        history.record("texto"); assertTrue(history.togglePin("texto")); clock = 9_000_000
        assertEquals(listOf(ClipboardLogic.Entry("texto", true)), history.entries())
        assertTrue(history.togglePin("texto")); assertFalse(history.entries().single().pinned)
        clock += ClipboardLogic.TTL_MS; assertTrue(history.entries().isEmpty())
    }
    @Test fun boundedHistoryAndPinLimit() {
        repeat(25) { history.record("item $it") }; assertEquals(20, history.entries().size)
        assertFalse(history.entries().any { it.text == "item 0" })
        repeat(10) { assertTrue(history.togglePin("item ${it + 5}")) }
        assertFalse(history.togglePin("item 15")); assertEquals(10, history.pins().size)
    }
    @Test fun rejectsBlankAndOversizeWithoutTruncating() {
        assertFalse(history.record(" ")); assertFalse(history.record("x".repeat(ClipboardLogic.MAX_TEXT + 1)))
        assertTrue(history.record("x".repeat(ClipboardLogic.MAX_TEXT))); assertTrue(history.record("linha 1\nlinha 2"))
    }
    @Test fun longTextsRemainExactAndPinnedSurviveBudget() {
        val text = "linha 😀\n".repeat(9000)
        assertTrue(history.record(text)); assertTrue(history.togglePin(text))
        repeat(8) { history.record("$it" + "a".repeat(ClipboardLogic.MAX_TEXT - 1)) }
        assertEquals(text, history.pins().single())
        assertEquals(5, history.entries().count { !it.pinned })
        assertFalse(history.entries().any { it.text.startsWith("0a") })
        assertEquals(ClipboardLogic.MAX_TEXT, history.entries()[1].text.length)
    }
    @Test fun longTextUndoRespectsBudget() {
        val text = "x".repeat(ClipboardLogic.MAX_TEXT)
        history.record(text); val removed = history.remove(text)!!
        repeat(5) { history.record("$it" + text.drop(1)) }
        assertFalse(history.undoRemove(removed)); assertEquals(5, history.entries().size)
    }
    @Test fun previewKeepsSurrogatePairAndOriginal() {
        val text = "a".repeat(ClipboardLogic.MAX_PREVIEW - 1) + "😀restante"
        assertEquals("a".repeat(ClipboardLogic.MAX_PREVIEW - 1) + "…", ClipboardLogic.preview(text))
        history.record(text); assertEquals(text, history.entries().single().text)
        assertEquals("curto", ClipboardLogic.preview("curto"))
    }
    @Test fun restoreFiltersDuplicatesAndInvalidItems() {
        history.restorePins(listOf("a", "a", "", "x".repeat(ClipboardLogic.MAX_TEXT + 1), "b")); assertEquals(listOf("a", "b"), history.pins())
        assertFalse(history.record("a")); history.remove("a"); assertEquals(listOf("b"), history.pins())
        history.record("c"); history.clear(); assertTrue(history.entries().isEmpty()); assertTrue(history.pins().isEmpty())
    }
    @Test fun rejectsExpiredPinAndHandlesClockRollback() {
        clock = 100; history.record("texto"); clock = 99; assertFalse(history.togglePin("texto")); assertTrue(history.entries().isEmpty())
        history.record("outro"); clock += ClipboardLogic.TTL_MS; assertFalse(history.togglePin("outro"))
    }
    @Test fun undoRecentKeepsOriginalExpiryAndPosition() {
        history.record("a"); clock = 10; history.record("b")
        val removed = history.remove("a")!!
        assertEquals(listOf("b"), history.entries().map { it.text })
        clock = 20; assertTrue(history.undoRemove(removed))
        assertEquals(listOf("b", "a"), history.entries().map { it.text })
        clock = ClipboardLogic.TTL_MS; assertEquals(listOf("b"), history.entries().map { it.text })
    }
    @Test fun undoPinnedRestoresPinAndPosition() {
        history.restorePins(listOf("a", "b")); val removed = history.remove("a")!!
        clock = ClipboardLogic.TTL_MS * 2; assertTrue(history.undoRemove(removed))
        assertEquals(listOf("a", "b"), history.pins())
    }
    @Test fun undoRejectsExpiredDuplicateOrFull() {
        history.record("a"); val expired = history.remove("a")!!
        clock = ClipboardLogic.TTL_MS; assertFalse(history.undoRemove(expired))
        history.record("b"); val duplicate = history.remove("b")!!; history.record("b")
        assertFalse(history.undoRemove(duplicate))
        history.record("c"); val full = history.remove("c")!!
        repeat(ClipboardLogic.MAX_RECENT) { history.record("item $it") }
        assertFalse(history.undoRemove(full)); assertEquals(ClipboardLogic.MAX_RECENT, history.entries().size)
    }
    @Test fun undoDoesNotExceedPinLimit() {
        history.restorePins(listOf("a")); val removed = history.remove("a")!!
        history.restorePins((1..ClipboardLogic.MAX_PINNED).map { "pin $it" })
        assertFalse(history.undoRemove(removed)); assertEquals(ClipboardLogic.MAX_PINNED, history.pins().size)
    }
    @Test fun filtersPreserveOrderAndDoNotChangeHistory() {
        history.restorePins(listOf("fixado")); history.record("antigo"); history.record("novo")
        val entries = history.entries()
        assertEquals(entries, ClipboardLogic.filtered(entries, ClipboardLogic.Filter.ALL))
        assertEquals(listOf("fixado"), ClipboardLogic.filtered(entries, ClipboardLogic.Filter.PINNED).map { it.text })
        assertEquals(listOf("novo", "antigo"), ClipboardLogic.filtered(entries, ClipboardLogic.Filter.RECENT).map { it.text })
        clock = ClipboardLogic.TTL_MS
        assertTrue(ClipboardLogic.filtered(history.entries(), ClipboardLogic.Filter.RECENT).isEmpty())
        assertEquals(listOf("fixado"), history.pins())
    }
    @Test fun clearInvalidatesPendingUndoForRecentAndPinned() {
        history.restorePins(listOf("fixado")); history.record("recente")
        val pin = history.remove("fixado")!!
        val recent = history.remove("recente")!!
        history.clear()
        assertFalse(history.undoRemove(pin)); assertFalse(history.undoRemove(recent))
        assertTrue(history.entries().isEmpty())
        history.record("novo"); assertTrue(history.undoRemove(history.remove("novo")!!))
    }
    @Test fun forgettingCredentialInvalidatesUndoAndPreservesOtherEntries() {
        history.restorePins(listOf("chave", "outro fixado"))
        history.record(" chave "); history.record("outro recente")
        val old = history.remove("chave")!!
        assertFalse(history.forgetCredential(" chave "))
        assertFalse(history.undoRemove(old))
        assertEquals(listOf("outro fixado", "outro recente"), history.entries().map { it.text })
        assertTrue(history.undoRemove(history.remove("outro recente")!!))
        history.restorePins(listOf("chave", "outro fixado"))
        assertTrue(history.forgetCredential(" chave "))
        assertEquals(listOf("outro fixado"), history.pins())
    }
}
