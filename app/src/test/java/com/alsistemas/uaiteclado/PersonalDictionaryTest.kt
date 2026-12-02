package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class PersonalDictionaryTest : LexiconTestBase() {
    @Test fun manualEntriesAndPrefix() {
        val d = PersonalDictionaryLogic()
        assertTrue(d.add("Iguatama")); assertTrue(d.add("contato@example.com")); assertTrue(d.add("example.com"))
        assertEquals(listOf("Iguatama"), PersonalDictionaryLogic.suggest(d.entries(), "igu", false))
        assertEquals(listOf("contato@example.com"), PersonalDictionaryLogic.suggest(d.entries(), "contato@", true))
        assertEquals(listOf("example.com"), PersonalDictionaryLogic.suggest(d.entries(), "exa", true))
        assertTrue(d.remove("IGUATAMA")); assertFalse(d.remove("Iguatama"))
    }
    @Test fun rejectSensitiveShapes() {
        val d = PersonalDictionaryLogic()
        for (s in listOf("123456", "hello world", "https://example.com/token", "example.com?a=b", "abc123", "a..b@example.com")) assertFalse(d.add(s))
    }
    @Test fun learningRequiresTwoObservationsAndAddressConsent() {
        val d = PersonalDictionaryLogic()
        assertFalse(d.observe("Iguatama", false, false)); assertTrue(d.observe("Iguatama", false, false))
        repeat(2) { assertFalse(d.observe("example.com", false, false)); assertFalse(d.observe("teclado", true, true)) }
        assertFalse(d.observe("example.com", true, false)); assertTrue(d.observe("example.com", true, false))
        assertEquals(2,d.entries().size)
    }
    @Test fun restoreAndClear() {
        val d = PersonalDictionaryLogic(); d.add("Iguatama"); val saved = d.entries(); d.clear(); d.restore(saved)
        assertTrue(PersonalDictionaryLogic.protects(d.entries(), "iguatama")); d.clear(); assertTrue(d.entries().isEmpty())
    }
    @Test fun onlyCompleteTypedToken() {
        val s = PersonalLearningSession(); "example.com".forEach { s.append(it.toString()) }
        assertEquals("example.com",s.candidate("visite example.com", "")); assertNull(s.candidate("prefixexample.com", "")); assertNull(s.candidate("example.com", "/path"))
        s.reset(); assertNull(s.candidate("example.com", "")); s.append("pasted"); assertNull(s.candidate("pasted", ""))
    }
    @Test fun structuredContextAndProtection() {
        assertEquals("abc@ex", PersonalDictionaryLogic.context("abc@ex", "", false)?.prefix)
        assertNull(PersonalDictionaryLogic.context("abc@ex", "ample.com", false))
        assertNull(AutoCorrection.decide("nao", "", AutoCorrection.Options(protectedWord = { it == "nao" })))
    }
    @Test fun manualFirstAndDirectProtection() {
        val d = PersonalDictionaryLogic()
        d.add("Iguatama"); d.add("Iguaçu")
        repeat(2) { d.observe("iguana", false, false) }
        assertEquals(listOf("Iguaçu", "Iguatama"), PersonalDictionaryLogic.suggest(d.entries(), "igu", false))
        assertTrue(d.protects("IGUATAMA")); assertTrue(d.remove("Iguatama")); assertFalse(d.protects("Iguatama"))
        d.add("iguatama.online"); assertFalse(d.protects("iguatama.online"))
    }
    @Test fun immutableIndexReusedUntilMutation() {
        val d = PersonalDictionaryLogic()
        d.add("Iguaçu")
        val old = d.suggestionIndex()
        assertTrue(old === d.suggestionIndex())
        assertFalse(d.add("Iguaçu"))
        assertTrue(old === d.suggestionIndex())
        d.add("Iguatama")
        val updated = d.suggestionIndex()
        assertFalse(old === updated)
        assertEquals(listOf("Iguaçu"), old.suggest("igua", false))
        assertEquals(listOf("Iguatama", "Iguaçu"), updated.suggest("igua", false))
        d.remove("Iguatama")
        assertEquals(listOf("Iguaçu"), d.suggestionIndex().suggest("igua", false))
        d.clear()
        assertTrue(d.suggestionIndex().suggest("igua", false).isEmpty())
    }
    @Test fun indexPreservesPriorityAccentsAndAddressPolicy() {
        val d = PersonalDictionaryLogic()
        d.add("café"); d.add("cafeteria.example"); d.add("cafeteira")
        repeat(2) { d.observe("cafezal", false, false) }
        val index = d.suggestionIndex()
        assertEquals(listOf("cafeteira", "cafeteria.example"), index.suggest("cafe", false))
        assertEquals(listOf("cafeteria.example"), index.suggest("cafe", true))
        assertTrue(index.suggest("café", false).isEmpty())
        d.remove("cafeteira"); d.remove("cafeteria.example")
        assertEquals(listOf("café", "cafezal"), d.suggestionIndex().suggest("cafe", false))
    }
    @Test fun boundedEntries() {
        val d = PersonalDictionaryLogic()
        repeat(550) { d.add("user$it@example.com") }
        assertEquals(500,d.entries().size)
    }
}
