package alsistemas.uaiteclado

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
    @Test fun learningRequiresThreeWordObservationsAndTwoForAddresses() {
        val d = PersonalDictionaryLogic()
        repeat(2) { assertFalse(d.observe("Iguatama", false, false)) }; assertTrue(d.observe("Iguatama", false, false))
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
        repeat(3) { d.observe("iguana", false, false) }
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
        repeat(3) { d.observe("cafezal", false, false) }
        val index = d.suggestionIndex()
        assertEquals(listOf("cafeteira", "cafeteria.example"), index.suggest("cafe", false))
        assertEquals(listOf("cafeteria.example"), index.suggest("cafe", true))
        assertTrue(index.suggest("café", false).isEmpty())
        d.remove("cafeteira"); d.remove("cafeteria.example")
        assertEquals(listOf("café", "cafezal"), d.suggestionIndex().suggest("cafe", false))
    }
    @Test fun boundedEntries() {
        val d = PersonalDictionaryLogic()
        repeat(PersonalDictionaryLogic.MAX_ENTRIES + 50) { d.add("user$it@example.com") }
        assertEquals(PersonalDictionaryLogic.MAX_ENTRIES,d.entries().size)
    }
    @Test fun editorialErrorsDoNotBecomeProtectedWords() {
        val d = PersonalDictionaryLogic()
        for (word in listOf("corrije", "nao", "vc", "adiciinar", "zz")) {
            repeat(6) { assertFalse(word, d.observe(word, false, false)) }
            assertFalse(d.protects(word))
        }
        assertTrue(d.add("corrije")); assertTrue(d.protects("corrije"))
    }
    @Test fun manualPromotionSurvivesSelectiveClear() {
        val d = PersonalDictionaryLogic()
        repeat(3) { d.observe("testezz", false, false); d.observe("testezy", false, false) }
        assertTrue(d.add("testezz")); assertTrue(d.entries().first { it.text == "testezz" }.manual)
        assertTrue(d.removeAutomatic()); assertEquals(listOf("testezz"), d.entries().map { it.text })
        assertFalse(d.removeAutomatic())
    }
    @Test fun oldAutomaticErrorsAreRemovedButManualTermsArePreserved() {
        val d = PersonalDictionaryLogic()
        d.restore(listOf(PersonalDictionaryLogic.Entry("corrije", false), PersonalDictionaryLogic.Entry("nao", true),
            PersonalDictionaryLogic.Entry("testezz", false), PersonalDictionaryLogic.Entry("example.com", false)))
        val before = d.suggestionIndex()
        assertTrue(d.removeAutomaticErrors()); assertFalse(d.protects("corrije")); assertTrue(d.protects("nao"))
        assertTrue(d.protects("testezz")); assertEquals(3, d.entries().size)
        assertFalse(before === d.suggestionIndex()); assertFalse(d.removeAutomaticErrors())
    }
    @Test fun pendingEvidenceIsBoundedAndCanBeReset() {
        val d = PersonalDictionaryLogic()
        repeat(2) { d.observe("testezz", false, false) }; d.clearPending()
        assertFalse(d.observe("testezz", false, false)); assertFalse(d.observe("testezz", false, false))
        assertTrue(d.observe("testezz", false, false))
        val e = PersonalDictionaryLogic()
        repeat(2) { e.observe("testezz", false, false) }
        repeat(101) { e.observe("user$it@example.com", true, false) }
        assertFalse(e.observe("testezz", false, false)); assertFalse(e.observe("testezz", false, false))
        assertTrue(e.observe("testezz", false, false))
    }
    @Test fun ambiguityIsNotAnEditorialError() {
        assertFalse(PersonalDictionaryLogic.isEditorialError("publico"))
        assertFalse(PersonalDictionaryLogic.isEditorialError("duvida"))
        assertFalse(PersonalDictionaryLogic.isEditorialError("GitHub"))
        assertFalse(PersonalDictionaryLogic.isEditorialError("example.com"))
    }
    @Test fun configurableLearningThreshold() {
        for (count in listOf(2, 3, 5, 99)) {
            val d = PersonalDictionaryLogic()
            val expected = if (count == 99) 3 else count
            repeat(expected - 1) { assertFalse(d.observe("xyzpalavra", false, false, count)) }
            assertTrue(d.observe("xyzpalavra", false, false, count))
        }
        val d = PersonalDictionaryLogic()
        assertFalse(d.observe("example.com", true, false, 5))
        assertTrue(d.observe("example.com", true, false, 5))
    }
    @Test fun optionalRenewalPreservesManualAndAddresses() {
        val d = PersonalDictionaryLogic()
        val words = (0 until 299).map { "zz" + ('a' + it / 26) + ('a' + it % 26) }
        d.restore(listOf(PersonalDictionaryLogic.Entry("fixado", true),
            PersonalDictionaryLogic.Entry("example.com", false)) + words.map { PersonalDictionaryLogic.Entry(it, false) })
        repeat(3) { assertFalse(d.observe("xyzpalavra", false, false)) }
        assertFalse(d.observe("xyzpalavra", false, false, 2, true))
        assertTrue(d.observe("xyzpalavra", false, false, 2, true))
        assertFalse(d.protects(words.first()))
        assertTrue(d.protects("fixado")); assertTrue(d.protects("xyzpalavra"))
        assertTrue(d.entries().any { it.text == "example.com" })
        assertEquals(301, d.entries().size)
    }
    @Test fun renewalCannotRemoveManualEntriesOrAddresses() {
        val d = PersonalDictionaryLogic()
        repeat(PersonalDictionaryLogic.MAX_ENTRIES) { d.add("user$it@example.com") }
        repeat(3) { assertFalse(d.observe("xyzpalavra", false, false, 2, true)) }
        assertEquals(PersonalDictionaryLogic.MAX_ENTRIES, d.entries().size)
        assertTrue(d.entries().all { it.manual })
    }
}
