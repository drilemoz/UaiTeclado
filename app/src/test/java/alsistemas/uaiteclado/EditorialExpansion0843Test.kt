package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EditorialExpansion0843Test : LexiconTestBase() {
    @Test fun newVocabularyAndManualCorrections() {
        assertEquals(13146, LexiconIndex.editorialWords.size)
        assertEquals(1919, VocabularyLexicon.size)
        for ((raw, target) in mapOf("tamanbi" to "tamanho", "tecladoa" to "teclado",
            "configurcao" to "configuração", "porquie" to "porque", "aliexprss" to "AliExpress", "gbaord" to "Gboard")) {
            assertTrue(raw, target in KeyboardLogic.suggestions(raw))
            assertNull(raw, AutoCorrection.decide(raw, "", AutoCorrection.Options()))
        }
        for (term in listOf("EcoFlow", "LiitoKala", "Rockbros", "Cainiao", "OpenTofu", "Higgsfield")) {
            assertTrue(term, VocabularyLexicon.protects(term))
            assertTrue(term, term in VocabularyLexicon.suggest(term.lowercase(WordForms.locale), false))
        }
    }
}
