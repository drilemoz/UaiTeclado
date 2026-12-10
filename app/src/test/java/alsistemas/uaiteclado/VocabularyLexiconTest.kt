package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class VocabularyLexiconTest : LexiconTestBase() {
    private fun result(prefix: String, dictionary: PersonalDictionaryLogic = PersonalDictionaryLogic(), allow: Boolean = true, address: Boolean = false) = SuggestionPipeline.compute(
        SuggestionRequest(KeyboardLogic.SuggestionContext(prefix, emptyList(), personalOnly = address), KeyboardLogic.suggestionCacheEpoch(), dictionary.suggestionIndex(), null, null, null, allowAddWord = allow))
    @Test fun technologyAndClubNamesKeepOfficialCase() {
        for ((raw, term) in listOf("github" to "GitHub", "chatgpt" to "ChatGPT", "corinthians" to "Corinthians", "mongodb" to "MongoDB", "whatsapp" to "WhatsApp", "apk" to "APK")) {
            val r = result(raw)
            assertTrue("$term missing: ${r.words}", r.words.contains(term))
            assertEquals(raw, r.words.first())
            assertNull(r.addWord)
        }
    }
    @Test fun prefixesAndRegionalVocabulary() {
        for ((raw, term) in listOf("gith" to "GitHub", "corinth" to "Corinthians", "symspellk" to "SymSpellKt", "ciclotur" to "cicloturismo", "refatorac" to "refatoração", "iguat" to "Iguatama")) {
            val r = result(raw)
            assertTrue("$term missing: ${r.words}", r.words.contains(term))
        }
        assertTrue(VocabularyLexicon.size >= 600)
    }
    @Test fun expandedShoppingAndTechnicalTerms() {
        for ((raw, term) in listOf("aliex" to "AliExpress", "aliexpress" to "AliExpress", "shein" to "Shein", "accub" to "AccuBattery", "gboard" to "Gboard", "perplex" to "Perplexity", "cloudinary" to "Cloudinary")) {
            val r = result(raw)
            assertTrue("$term missing: ${r.words}", term in r.words)
        }
        assertTrue(VocabularyLexicon.protects("aliexpress"))
        assertNull(AutoCorrection.decide("aliexpress", "", AutoCorrection.Options(learnedWord = { "expressão" })))
        for (raw in listOf("aliexpres", "aliexprees", "aliexress")) {
            assertTrue(raw, "AliExpress" in KeyboardLogic.suggestions(raw))
            assertNull(raw, AutoCorrection.decide(raw, "", AutoCorrection.Options()))
        }
        for ((raw, target) in mapOf("alcace" to "alcance", "atualmete" to "atualmente", "meljoria" to "melhoria", "tecladp" to "teclado")) {
            assertTrue(raw, target in KeyboardLogic.suggestions(raw))
            assertEquals(raw, target, AutoCorrection.decide(raw, "", AutoCorrection.Options())?.replacement)
            assertNull(raw, AutoCorrection.decide(raw, "", AutoCorrection.Options(level = "safe")))
        }
        for ((raw, target) in mapOf("difito" to "digito", "rapidss" to "rápidas", "nso" to "não", "porqie" to "porque", "prompr" to "prompt")) {
            assertTrue(raw, target in KeyboardLogic.suggestions(raw))
            assertNull(raw, AutoCorrection.decide(raw, "", AutoCorrection.Options()))
        }
    }
    @Test fun dictionarySaveIsImmediateAndPreventsRepeatedOffer() {
        val dictionary = PersonalDictionaryLogic()
        val term = "Zorvexina"
        assertEquals(term, result(term, dictionary).addWord)
        assertTrue(dictionary.add(term))
        assertTrue(dictionary.protects(term))
        assertTrue(dictionary.entries().single().manual)
        assertTrue(result("zorvex", dictionary).words.contains(term))
        assertNull(result(term, dictionary).addWord)
        assertTrue(dictionary.remove(term))
        assertEquals(term, result(term, dictionary).addWord)
    }
    @Test fun manualActionNeverOfferedForStructuredOrDisabledInput() {
        assertNull(result("zorvexina", allow = false).addWord)
        assertNull(result("zorvexina", address = true).addWord)
        assertNull(result("123").addWord)
        assertNull(result("teste@example.org").addWord)
        assertNull(result("Iguatama").addWord)
        assertNull(result("Corinthians").addWord)
    }
    @Test fun personalVocabularyAndCorrectionsRemainSeparate() {
        val r = result("github")
        assertEquals(KeyboardLogic.suggestions("github"), r.linguistic)
        val d = PersonalDictionaryLogic().apply { add("Githubzinho") }
        assertTrue(result("github", d).words.contains("Githubzinho"))
        assertNull(AutoCorrection.decide("github", "", AutoCorrection.Options(learnedWord = { "guitarra" })))
        assertEquals("não", AutoCorrection.decide("nao", "", AutoCorrection.Options())?.replacement)
    }
    @Test fun accentsAlreadyTypedArePreserved() {
        assertFalse(VocabularyLexicon.suggest("corínth", false).contains("Corinthians"))
        assertTrue(VocabularyLexicon.suggest("refatoracao", false).contains("refatoração"))
    }
}
