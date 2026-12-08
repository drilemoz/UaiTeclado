package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class ContactTextImport0832Test : LexiconTestBase() {
    @Test fun normalizeExplicitBrazilianMobileOnly() {
        assertEquals("11912345678", ContactCompletion.normalizePhone("+55 (11) 91234-5678"))
        assertEquals("11912345678", ContactCompletion.normalizePhone("(11) 91234-5678"))
        assertNull(ContactCompletion.normalizePhone("123456"))
        assertNull(ContactCompletion.normalizePhone("+1 555 123 4567"))
        assertNull(ContactCompletion.normalizePhone("+11 91234-5678"))
        assertNull(ContactCompletion.normalizePhone("11912345678 ext 4"))
        assertEquals("contato@example.com", ContactCompletion.normalizeEmail(" contato@example.com "))
        assertNull(ContactCompletion.normalizeEmail("contato@"))
    }
    @Test fun contactRankingChangesOnlyAfterExplicitChoice() {
        val d = PersonalDictionaryLogic()
        d.add("contato1@example.com"); d.add("contato2@example.com")
        assertEquals("contato2@example.com", d.suggestionIndex().suggest("contato", true).first())
        assertFalse(d.reinforce("contato1@example.com"))
        assertTrue(d.reinforceContact("contato1@example.com"))
        assertEquals("contato1@example.com", d.suggestionIndex().suggest("contato", true).first())
        assertFalse(d.reinforceContact("unregistered@example.com"))
        val restored = PersonalDictionaryLogic().apply { restore(d.entries()) }
        assertEquals("contato1@example.com", restored.suggestionIndex().suggest("contato", true).first())
    }
    @Test fun phonePriorityNeverLeaksIntoNormalWordSuggestions() {
        val d = PersonalDictionaryLogic(); d.add("11912345678"); d.add("11912345679")
        assertTrue(d.reinforceContact("11912345678"))
        assertEquals("11912345678", d.suggestionIndex().suggest("11912", true, true).first())
        assertTrue(d.suggestionIndex().suggest("11912", false).isEmpty())
        assertTrue(d.suggestionIndex().suggest("1191", true, true).isEmpty())
    }
    @Test fun importCountsAndSkipsStructuredOrSensitiveLines() {
        val terms = VocabularyTextImport.extract("Cicloviagem cicloviagem firmware\nSenha segredoqualquer\ncontato@example.com nomeprivado\n11912345678 nometelefone\nhttps://example.com palavraprivada\nexample.com dominioisolado\nnao corrige")!!
        assertEquals(2, terms.first { it.word == "Cicloviagem" }.count)
        assertTrue(terms.any { it.word == "firmware" })
        assertFalse(terms.any { it.word in listOf("segredoqualquer", "nomeprivado", "nometelefone", "palavraprivada", "dominioisolado", "nao") })
    }
    @Test fun importMergesAndDoesNotOverwriteOrStoreContacts() {
        val d=PersonalDictionaryLogic(); d.add("firmware"); d.add("11912345678")
        val imported = d.importVocabulary(listOf(VocabularyTextImport.Candidate("firmware", 20), VocabularyTextImport.Candidate("cicloviagem", 7), VocabularyTextImport.Candidate("abc@example.com", 10), VocabularyTextImport.Candidate("senha", 5)))
        assertEquals(1, imported)
        assertEquals(1, d.entries().first { it.text == "firmware" }.uses)
        assertEquals(7, d.entries().first { it.text == "cicloviagem" }.uses)
        assertFalse(d.entries().first { it.text == "cicloviagem" }.manual)
        assertTrue(d.removeAutomatic()); assertEquals(2, d.entries().size)
    }
    @Test fun boundedAndStrictUtf8Import() {
        assertNull(VocabularyTextImport.read(byteArrayOf(0xc3.toByte(), 0x28).inputStream()))
        assertNull(VocabularyTextImport.extract("a".repeat(VocabularyTextImport.MAX_BYTES + 1)))
        assertNull(VocabularyTextImport.extract("abc\u0000def"))
        val words=(0 until 200).map { "zzimport"+('a'+it/26)+('a'+it%26) }.joinToString(" ")
        assertEquals(100,VocabularyTextImport.extract(words)!!.size)
    }
}
