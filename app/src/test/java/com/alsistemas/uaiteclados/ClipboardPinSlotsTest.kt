package com.alsistemas.uaiteclados

import org.junit.Assert.*
import org.junit.Test

class ClipboardPinSlotsTest {
    @Test fun preservesOrderAndLongText() {
        val long = "😀".repeat(49_999) + "\n!"
        val values = listOf(long, "line\n<xml>&\"", "third")
        val disk = mutableMapOf<String, String>()
        ClipboardPinSlots.changes(disk::get, values).forEach { (k, v) -> if (v != null) disk[k] = v }
        assertEquals(values, ClipboardPinSlots.read(disk::get))
        assertTrue(ClipboardPinSlots.changes(disk::get, values).isEmpty())
    }
    @Test fun exceptionalXmlTextRoundTripsExactly() {
        val values = listOf("a\u0000b\r\n\t", "a\uD800b", "~uai-utf16~literal")
        val disk = mutableMapOf<String, String>()
        ClipboardPinSlots.changes(disk::get, values).forEach { (k,v) -> if (v != null) disk[k] = v }
        assertEquals(values, ClipboardPinSlots.read(disk::get))
        assertTrue(ClipboardPinSlots.changes(disk::get, values).isEmpty())
        assertTrue(disk.values.all { it.startsWith("~uai-utf16~") && '\u0000' !in it })
    }
    @Test fun removesStaleSlotsAndKeepsOrder() {
        val disk = mutableMapOf(ClipboardPinSlots.key(0) to "first", ClipboardPinSlots.key(1) to "second")
        val changes = ClipboardPinSlots.changes(disk::get, listOf("first"))
        assertEquals(mapOf(ClipboardPinSlots.key(1) to null), changes)
        changes.forEach { (k,v) -> if (v == null) disk.remove(k) else disk[k] = v }
        assertEquals(listOf("first"), ClipboardPinSlots.read(disk::get))
    }
    @Test fun skipsInvalidAndDuplicateSlots() {
        val disk = mapOf(ClipboardPinSlots.key(0) to " ", ClipboardPinSlots.key(1) to "same",
            ClipboardPinSlots.key(2) to "same", ClipboardPinSlots.key(3) to "x".repeat(100_001),
            ClipboardPinSlots.key(4) to "valid", ClipboardPinSlots.key(10) to "outside")
        assertEquals(listOf("same", "valid"), ClipboardPinSlots.read(disk::get))
    }
}
