package com.alsistemas.uaiteclados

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
        assertFalse(history.record(" ")); assertFalse(history.record("x".repeat(4097)))
        assertTrue(history.record("x".repeat(4096))); assertTrue(history.record("linha 1\nlinha 2"))
    }
    @Test fun restoreFiltersDuplicatesAndInvalidItems() {
        history.restorePins(listOf("a", "a", "", "x".repeat(4097), "b")); assertEquals(listOf("a", "b"), history.pins())
        assertFalse(history.record("a")); history.remove("a"); assertEquals(listOf("b"), history.pins())
        history.record("c"); history.clear(); assertTrue(history.entries().isEmpty()); assertTrue(history.pins().isEmpty())
    }
    @Test fun rejectsExpiredPinAndHandlesClockRollback() {
        clock = 100; history.record("texto"); clock = 99; assertFalse(history.togglePin("texto")); assertTrue(history.entries().isEmpty())
        history.record("outro"); clock += ClipboardLogic.TTL_MS; assertFalse(history.togglePin("outro"))
    }
}
