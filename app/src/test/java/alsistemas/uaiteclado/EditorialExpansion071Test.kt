package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EditorialExpansion071Test : LexiconTestBase() {
    @Test fun expandedEditorialVocabularyIsKnownOffline() {
        assertTrue(LexiconIndex.editorialWords.size >= 10000)
        assertTrue(LexiconIndex.editorialWords.size <= 20000)
        for (word in listOf("jabuticabas", "almoxarifados", "fotodiodos", "acelerômetros",
            "bocadim", "embornais", "quitandeiras", "causos", "borocoxô", "caprichadas",
            "abafávamos", "abafassem", "rasparíamos")) {
            assertTrue(word, KeyboardLogic.isKnownWord(word))
            assertNull(word, AutoCorrection.decide(word, "", AutoCorrection.Options()))
        }
    }
    @Test fun mergedFrequencyRetainsMeasuredRanksAndUnmeasuredWords() {
        val fixture = "jabuticaba\t50\njabuticabas\t20\njabuticaba\t3\ninvalid!\t90\n"
        val merged = LexiconIndex.load(fixture.reader(), 2)!!
        assertEquals(merged.size, merged.map { it.word }.toSet().size)
        assertEquals(50L, merged.first { it.word == "jabuticaba" }.frequency)
        assertEquals(20L, merged.first { it.word == "jabuticabas" }.frequency)
        assertNull(merged.first { it.word == "fotodiodos" }.frequency)
        assertTrue(merged.first { it.word == "fotodiodos" }.rank >= 2)
        try {
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 2) >= 10000)
            assertTrue(KeyboardLogic.isKnownWord("fotodiodos"))
            assertTrue(KeyboardLogic.suggestions("jabuticab").contains("jabuticaba"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun expandedWordsReachCompletionAndGlide() {
        assertTrue(KeyboardLogic.suggestions("fotodiod").contains("fotodiodo"))
        assertEquals("fotodiodo", GlideWords.decode(GlideWords.signature("fotodiodo")))
        assertEquals("não", AutoCorrection.decide("nao", "", AutoCorrection.Options())?.replacement)
        assertTrue(KeyboardLogic.suggestions("fotodiod").size <= 3)
    }
}
