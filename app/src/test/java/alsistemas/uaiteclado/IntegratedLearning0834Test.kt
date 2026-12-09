package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class IntegratedLearning0834Test : LexiconTestBase() {
    private val general = LearningArchive.Data("bicicleta\t7", "andar\tbicicleta\t5", "bicicelta\tbicicleta\t3")
    private val sample = IntegratedLearningArchive.Data(general, "andar de bicicleta\t5", "app.one\tw\tbicicleta\t5\napp.one\tp\tandar de bicicleta\t4")
    @Test fun combinedRoundTripAndEmpty() {
        assertEquals(sample, IntegratedLearningArchive.read(IntegratedLearningArchive.encode(sample).byteInputStream()))
        val empty = IntegratedLearningArchive.Data(LearningArchive.Data("", "", ""), "", "")
        assertEquals(empty, IntegratedLearningArchive.decode(IntegratedLearningArchive.encode(empty)))
    }
    @Test fun sensitiveAndNumericPhrasesAreNotExported() {
        val input = sample.copy(phrases = sample.phrases + "\nquero 100 caracteres\t5", profiles = sample.profiles + "\napp.one\tw\tsenha\t5\napp.one\tp\tquero 100 caracteres\t5")
        assertEquals(sample, IntegratedLearningArchive.decode(IntegratedLearningArchive.encode(input)))
    }
    @Test fun rejectsMalformedAndDuplicateProfiles() {
        val text = IntegratedLearningArchive.encode(sample)
        assertNull(IntegratedLearningArchive.decode(text.dropLast(1)))
        assertNull(IntegratedLearningArchive.decode(text.replace("app.one\tw\tbicicleta\t5", "app.one\tw\tbicicleta\t500")))
        assertNull(IntegratedLearningArchive.decode(text.replace("app.one\tw\tbicicleta\t5", "app.one\tw\tbicicleta\t5\napp.one\tw\tbicicleta\t4")))
        assertNull(IntegratedLearningArchive.decode(text.replace("app.one\tw\tbicicleta\t5", "app.one\tw\tsenha\t5")))
    }
    @Test fun profileRecordCountsAndRestoration() {
        val m = AppLearning().apply { restore(sample.profiles) }
        assertEquals(1, m.size); assertEquals(2, m.recordCount)
        m.clearPhrases(); assertEquals(1, m.recordCount)
        m.clearWords(); assertEquals(0, m.size); assertEquals(0, m.recordCount)
    }
    @Test fun indexedFeedbackUpdatesMatchingContextsOnly() {
        val m = PhraseMemory().apply { restore("andar de bicicleta\t5\nandar de moto\t5\ngosto de bicicleta\t5\nquero andar de bicicleta\t5") }
        val q = PhraseMemory.Query(listOf("quero", "andar", "de"), "bic")
        assertTrue(m.feedback(q, "bicicleta", listOf("bicicleta", "moto")))
        assertEquals("andar de bicicleta\t6\nandar de moto\t5\ngosto de bicicleta\t5\nquero andar de bicicleta\t6", m.encode())
    }
}
