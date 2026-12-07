package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class LearningArchiveTest : LexiconTestBase() {
    @Test fun strictPortableRoundTripAndManualCorrectionImport() {
        val data = LearningArchive.Data("bicicleta\t7", "andar\tbicicleta\t5", "bicicelta\tbicicleta\t3")
        val encoded = LearningArchive.encode(data)
        assertEquals(data, LearningArchive.decode(encoded))
        assertEquals(data, LearningArchive.read(encoded.byteInputStream()))
        val empty = LearningArchive.Data("", "", "")
        assertEquals(empty, LearningArchive.decode(LearningArchive.encode(empty)))
        val corrections = LearnedCorrections().apply { restore(LearningArchive.manualCorrections(data.corrections)) }
        val known: (String) -> Boolean = { it == "bicicleta" }
        assertEquals("bicicleta", corrections.suggestion("bicicelta", known))
        assertNull(corrections.replacement("bicicelta", known))
        repeat(2) { corrections.observe("bicicelta", "bicicleta", known) }
        assertEquals("bicicleta", corrections.replacement("bicicelta", known))
    }
    @Test fun rejectsMalformedDuplicateOversizedAndSensitiveRecords() {
        val empty = LearningArchive.Data("", "", "")
        val encoded = LearningArchive.encode(empty)
        assertNull(LearningArchive.decode(encoded.replace("\t1", "\t2")))
        assertNull(LearningArchive.decode(encoded.dropLast(2)))
        assertNull(LearningArchive.decode(encoded + "\n"))
        assertNull(LearningArchive.decode(LearningArchive.encode(empty.copy(frequency = "bicicleta\t3\nbicicleta\t4"))))
        assertNull(LearningArchive.decode(LearningArchive.encode(empty.copy(frequency = "bicicleta\t101"))))
        assertNull(LearningArchive.decode(LearningArchive.encode(empty.copy(context = "andar\t123\t2"))))
        assertNull(LearningArchive.decode(LearningArchive.encode(empty.copy(corrections = "bicicelta\tbicicleta\t0"))))
        assertNull(LearningArchive.decode(LearningArchive.encode(empty.copy(frequency = "senha\t3"))))
        assertNull(LearningArchive.read(ByteArray(LearningArchive.MAX_BYTES + 1).inputStream()))
        assertNull(LearningArchive.read(byteArrayOf(0xC3.toByte(), 0x28).inputStream()))
        assertNull(LearningArchive.decode(encoded.replace("[contexto]", "[contexto]\n[contexto]")))
        val sensitive = empty.copy(frequency = "senha\t3\nbicicleta\t4", context = "meu\ttoken\t3")
        assertEquals(empty.copy(frequency = "bicicleta\t4"), LearningArchive.withoutSensitive(sensitive))
    }
    @Test fun importedUnknownWordsNeverInjectedByFrequencyIndex() {
        val f = PersonalFrequency().apply { restore("biciclazz\t100\nbicicleta\t5") }
        val ctx = KeyboardLogic.SuggestionContext("bic", emptyList())
        val base = listOf("bic", "bico")
        assertEquals(listOf("bic", "bico", "bicicleta"), f.index().rank(ctx, base, emptyList()) { it == "bicicleta" })
        assertEquals(base, f.index().rank(ctx, base, emptyList()) { false })
    }
    @Test fun acceptedContextReinforcesAndOnlyOfferedEstablishedAlternativeLosesEvidence() {
        val model = PersonalContext(); val known: (String) -> Boolean = { it in listOf("energia", "solar", "limpa", "verde") }
        repeat(3) { model.observe("energia", "solar", known); model.observe("energia", "verde", known) }
        val old = model.index()
        assertTrue(model.observeChoice("energia", "limpa", listOf("solar", "incorreta", "limpa"), known))
        assertTrue(model.encode().contains("energia\tsolar\t2"))
        assertTrue(model.encode().contains("energia\tverde\t3"))
        assertTrue(model.encode().contains("energia\tlimpa\t1"))
        assertFalse(model.observeChoice("energia", "incorreta", listOf("verde"), known))
        val ctx = KeyboardLogic.SuggestionContext("", listOf("energia"))
        assertTrue("solar" in old.rank(ctx, emptyList(), emptyList(), known))
        assertFalse("solar" in model.index().rank(ctx, emptyList(), emptyList(), known))
    }
}
