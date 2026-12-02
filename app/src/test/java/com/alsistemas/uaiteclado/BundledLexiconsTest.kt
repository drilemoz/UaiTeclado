package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class BundledLexiconsTest : LexiconTestBase() {
    @Test fun assetsAreLoadedOnceAndRemainAvailable() {
        assertTrue(BundledLexicons.ready)
        val count = BundledLexicons.ensure { error("Não deve reler os arquivos") }
        assertTrue(count >= 1800)
        assertTrue(KeyboardLogic.isKnownWord("português"))
        assertTrue(VocabularyLexicon.size >= 915)
        assertTrue(VocabularyLexicon.suggest("gith", false).contains("GitHub"))
        assertTrue(VocabularyLexicon.protects("corinthians"))
        assertTrue(CityLexicon.suggest("uberl", false).contains("Uberlândia"))
        assertTrue(VocabularyLexicon.suggest("cadi", false).contains("cadim"))
    }
    @Test fun externalCorrectionTablesPreservePolicy() {
        assertEquals("não", AutoCorrection.decide("nao", "", AutoCorrection.Options())?.replacement)
        assertEquals("teclado", AutoCorrection.decide("tecaldo", "", AutoCorrection.Options())?.replacement)
        assertTrue(KeyboardLogic.suggestions("pfv").contains("por favor"))
        assertNull(AutoCorrection.decide("github", "", AutoCorrection.Options(learnedWord = { "guitarra" })))
    }
    @Test fun invalidCorrectionTableIsRejected() {
        try {
            CorrectionLexicon.parse(listOf("desconhecido\tnao\tnão"))
            throw AssertionError("Tabela inválida aceita")
        } catch (_: java.io.IOException) { }
        assertEquals("não", CorrectionLexicon.accents["nao"])
    }
}
