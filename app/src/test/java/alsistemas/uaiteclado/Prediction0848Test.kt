package alsistemas.uaiteclado

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Prediction0848Test : LexiconTestBase() {
    private val corpus = "música\t1000\nmusical\t500\nmusicais\t300\nmusica\t20\nsecretária\t1000\nsecretaria\t200\n"

    @Test fun missingAccentDoesNotDemoteCompletion() = withCorpus {
        assertEquals(listOf("musi", "música", "musical"), KeyboardLogic.suggestions("musi"))
    }
    @Test fun rareUnaccentedCorpusSpellingIsHidden() = withCorpus {
        assertFalse("musica" in KeyboardLogic.suggestions("musi"))
        assertTrue("secretaria" in KeyboardLogic.suggestions("secret"))
    }
    @Test fun middleOfSentenceDoesNotRestartWithGreetings() {
        val inside = KeyboardLogic.SuggestionContext("", listOf("xilofone"))
        assertEquals(listOf("que", "de", "e"), KeyboardLogic.suggestions(inside))
        assertEquals(listOf("Eu", "Olá", "Tudo"), KeyboardLogic.suggestions(KeyboardLogic.SuggestionContext("", emptyList())))
    }
    private fun withCorpus(block: () -> Unit) {
        KeyboardLogic.installFrequencyDictionary(corpus.reader(), minimumEntries = 1)
        try { block() } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
}
