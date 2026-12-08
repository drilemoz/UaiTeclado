package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class SmartLearning0824Test : LexiconTestBase() {
    @Test fun publicTechnicalWordsAndModelSuggestions() {
        assertTrue(KeyboardLogic.isKnownWord("cicloviagem"))
        assertTrue(VocabularyLexicon.recognizesExact("firmware"))
        val ctx = KeyboardLogic.SuggestionContext("Moto", emptyList())
        val result = SuggestionPipeline.compute(SuggestionRequest(ctx, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null))
        assertTrue(result.words.contains("Moto G60")); assertTrue(result.words.contains("Moto G30"))
        assertFalse(result.automatic.contains("Moto G60"))
    }
    @Test fun repeatedModelRanksAbovePublicDefaultsAndPersists() {
        val memory = PhraseMemory()
        repeat(5) { memory.observe(listOf("Moto", "G40")) }
        repeat(3) { memory.observe(listOf("Moto", "G60")) }
        val restored = PhraseMemory().apply { restore(memory.encode()) }
        assertEquals("Moto G40", restored.index().suggest(PhraseMemory.query("Moto")!!).first())
        assertEquals("G40", restored.index().suggest(PhraseMemory.query("Moto G4")!!).first())
        assertFalse(memory.observe(listOf("meu", "telefone", "123456")))
    }
    @Test fun repeatedPhraseCanBeSuggestedFromFirstWord() {
        val memory = PhraseMemory()
        val phrase = "Agora uma descrição de 100 caracteres e hashtags".split(' ')
        repeat(3) { phrase.indices.forEach { i -> memory.observe(phrase.take(i+1)) } }
        assertEquals(phrase.joinToString(" "), memory.index().suggest(PhraseMemory.query("Ago")!!).first())
        assertTrue(memory.index().suggest(PhraseMemory.query("Agora ")!!).isNotEmpty())
    }
    @Test fun manualPhoneRequiresFiveDigitsAndDedicatedField() {
        val dictionary = PersonalDictionaryLogic()
        val example = "11912345678"
        repeat(4) { assertFalse(dictionary.observe(example, true, false)) }
        assertTrue(dictionary.add(example))
        val index = dictionary.suggestionIndex()
        assertTrue(index.suggest("1191", true, true).isEmpty())
        assertTrue(index.suggest("11912", false).isEmpty())
        assertEquals(listOf(example), index.suggest("11912", true, true))
        assertTrue(index.suggest("11912", true).isEmpty())
    }
    @Test fun domainsCompleteOnlyTypedLocalPart() {
        assertEquals(listOf("teste@gmail.com"), DeviceCompletions.emailDomains("teste@gm"))
        assertTrue(DeviceCompletions.emailDomains("teste@").contains("teste@outlook.com"))
        assertTrue(DeviceCompletions.emailDomains("teste").isEmpty())
    }
}
