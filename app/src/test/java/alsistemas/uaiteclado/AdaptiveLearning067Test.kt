package alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
class AdaptiveLearning067Test : LexiconTestBase() {
    private val known: (String) -> Boolean = { it == "teclado" }
    @Test fun initialCapitalSharesEvidenceWithoutLearningAcronyms() {
        val model = LearnedCorrections()
        assertTrue(model.observe("Tecldo", "Teclado", known))
        assertEquals("Teclado", model.suggestion("Tecldo", known))
        assertEquals("teclado", model.suggestion("tecldo", known))
        assertFalse(model.observe("TECLDO", "TECLADO", known))
        assertFalse(model.observe("teclDo", "teclado", known))
        assertNull(model.suggestion("TECLDO", known))
        assertTrue(model.observe("tecldo", "teclado", known))
        assertTrue(model.observe("Tecldo", "Teclado", known))
        assertEquals("teclado", model.replacement("tecldo", known))
        assertNull(model.replacement("Tecldo", known))
    }
    @Test fun keepingOriginalClearsEvidenceAndSurvivesRestore() {
        val model = LearnedCorrections()
        repeat(3) { model.observe("tecldo", "teclado", known) }
        assertTrue(model.observe("Tecldo", "Tecldo", known))
        assertNull(model.replacement("tecldo", known))
        assertFalse(model.observe("tecldo", "tecldo", known))
        val restored = LearnedCorrections().apply { restore(model.encode()) }
        assertNull(restored.suggestion("tecldo", known))
        assertTrue(restored.observe("tecldo", "teclado", known))
        assertNull(restored.replacement("tecldo", known))
    }
    @Test fun frequencyDoesNotOverrideClausePredictions() {
        val model = PersonalFrequency()
        repeat(5) { model.observe("como") { true } }
        val base = listOf("tudo", "como", "bom")
        val context = KeyboardLogic.SuggestionContext("", listOf("oi"), EditorTextRules.Clause(',', "oi"))
        assertEquals(base, model.index().rank(context, base, emptyList()))
    }
}
