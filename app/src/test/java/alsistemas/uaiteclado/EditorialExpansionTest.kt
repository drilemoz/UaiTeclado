package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EditorialExpansionTest : LexiconTestBase() {
    @Test fun everydayVocabularyAndInflectionsAreKnown() {
        assertTrue(LexiconIndex.editorialWords.size >= 5000)
        for (word in listOf("necessidade", "disponibilidade", "microfone", "fotografias", "portões",
            "corrigindo", "conseguimos", "atualizei", "precisamos", "gostaríamos", "diminuíram",
            "trabalharam", "organizando", "receberia", "permitiram", "pães", "quilômetros")) {
            assertTrue(word, KeyboardLogic.isKnownWord(word))
            assertNull(word, AutoCorrection.decide(word, "", AutoCorrection.Options()))
        }
    }
    @Test fun newWordsAreAvailableForCompletionAndGlide() {
        for ((prefix, expected) in listOf("disponibilida" to "disponibilidade", "fotografi" to "fotografia",
            "microfon" to "microfone", "conseguim" to "conseguimos")) {
            assertTrue(prefix, expected in KeyboardLogic.suggestions(prefix))
        }
        assertEquals("microfone", GlideWords.decode(GlideWords.signature("microfone")))
        assertEquals("disponibilidade", GlideWords.decode(GlideWords.signature("disponibilidade")))
    }
    @Test fun accentAlternativesDoNotForceValidHomographs() {
        for (word in listOf("diagnostico", "analise", "calculo", "deposito", "calca", "media")) {
            assertTrue(word, KeyboardLogic.isKnownWord(word))
            assertNull(word, KeyboardLogic.uniqueAutomaticAccent(word))
            assertNull(word, AutoCorrection.decide(word, "", AutoCorrection.Options()))
        }
        assertEquals("quilômetros", KeyboardLogic.uniqueAutomaticAccent("quilometros"))
        assertEquals("não", AutoCorrection.decide("nao", "", AutoCorrection.Options())?.replacement)
    }
}
