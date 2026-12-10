package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EditorialCorrections074Test : LexiconTestBase() {
    private fun fix(raw: String, options: AutoCorrection.Options = AutoCorrection.Options(), after: String = "") =
        AutoCorrection.decide(raw, after, options)?.replacement

    @Test fun expansionHasDistinctNewKeysAndKnownTargets() {
        val manual = CorrectionLexicon.variants
        val reviewed = CorrectionLexicon.reviewedTypos
        assertEquals(2964, manual.size)
        assertEquals(132, reviewed.size)
        val old = CorrectionLexicon.commonCorrections.keys + CorrectionLexicon.accents.keys +
            CorrectionLexicon.typos.keys + CorrectionLexicon.abbreviations.keys
        for ((key, target) in manual + reviewed) {
            assertFalse(key, key in old || key in LexiconIndex.editorialWords)
            assertTrue(target, target in LexiconIndex.editorialWords)
            assertFalse(key, key == target)
        }
        assertTrue(manual.keys.intersect(reviewed.keys).isEmpty())
    }

    @Test fun suggestionsCoverMissingAccentsAndThreeEditTypes() {
        for ((raw, target) in mapOf("alimentacão" to "alimentação", "ocmputador" to "computador",
            "cmputador" to "computador", "ccomputador" to "computador", "bibioteca" to "biblioteca")) {
            assertEquals(raw, target, CorrectionLexicon.variants[raw])
            assertTrue(raw, KeyboardLogic.suggestions(raw).contains(target))
            assertEquals(raw, raw, KeyboardLogic.suggestions(raw).first())
            assertTrue(KeyboardLogic.verifiedAutomaticEvidence(raw, listOf(raw, target)).isEmpty())
        }
        assertEquals("Computador", KeyboardLogic.suggestions("Ocmputador")[1])
        assertNull(fix("ocmputador", AutoCorrection.Options(level = "strong")))
        assertNull(fix("cmputador"))
        assertNull(fix("ccomputador"))
    }

    @Test fun reviewedTyposRespectSettingsAndExistingUndo() {
        for ((raw, target) in CorrectionLexicon.reviewedTypos) {
            assertEquals(raw, target, fix(raw))
            assertNull(raw, fix(raw, AutoCorrection.Options(level = "safe")))
            assertNull(raw, fix(raw, AutoCorrection.Options(spelling = false)))
            assertNull(raw, fix(raw, AutoCorrection.Options(enabled = false)))
            assertNull(raw, fix(raw, AutoCorrection.Options(protectedWord = { true })))
            assertNull(raw, fix("#" + raw))
            assertNull(raw, fix(raw, after = ".com"))
            assertNull(raw, fix(raw.uppercase(WordForms.locale)))
        }
        assertEquals("Computador", fix("Computdaor"))
        assertNull(fix("eletrôinca", AutoCorrection.Options(accents = false)))
        val edit = AutoCorrection.decide("Meu computdaor", "", AutoCorrection.Options())!!
        assertTrue(edit.undo(" ").matches("Meu computador ", "", false))
        assertFalse(edit.undo(" ").matches("Meu computador ", ".com", false))
    }

    @Test fun frequencyDictionaryProtectsKnownSpellingsAndAccentCompetitors() {
        try {
            val fixture = "computdaor\t15\ncmputador\t20\nalimentacao\t30\ncomputador\t50000\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 4) > 10000)
            assertNull(KeyboardLogic.reviewedAutomaticTypo("computdaor"))
            assertNull(fix("computdaor"))
            assertEquals("computdaor", KeyboardLogic.suggestions("computdaor").first())
            assertNull(fix("cmputador", AutoCorrection.Options(level = "strong")))
            assertNull(fix("alimentacao"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }

    @Test fun tableRejectsNewDuplicateOrMalformedKeys() {
        val old = listOf("sugestao\tvc\tvocê", "acento\tnao\tnão", "ortografia\tpresiso\tpreciso", "abreviacao\ttbm\ttambém")
        for (line in listOf("variante\tnao\tnão", "variante\txxx\txxx", "variante\tXXX\tpalavra", "ortografia_revisada\txxx\tduas palavras")) {
            try { CorrectionLexicon.parse(old + line); throw AssertionError("Aceitou: $line") }
            catch (_: java.io.IOException) { }
        }
        assertEquals("computador", CorrectionLexicon.parse(old + "variante\tocmputador\tcomputador").variants["ocmputador"])
    }
}
