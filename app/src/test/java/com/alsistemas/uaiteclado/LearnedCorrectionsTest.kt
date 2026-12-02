package com.alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
class LearnedCorrectionsTest : LexiconTestBase() {
    private val known: (String) -> Boolean = { it in setOf("teclado", "teclido", "código", "casa", "caso", "melhorias") }
    @Test fun singleChoiceOffersManualSuggestionWithoutAutomaticReplacement() {
        val l = LearnedCorrections(); l.observe("tecldo", "teclado", known)
        assertEquals("teclado", l.suggestion("tecldo", known))
        assertNull(l.replacement("tecldo", known))
        assertNull(l.suggestion("tecldo") { true })
        l.reject("tecldo"); assertNull(l.suggestion("tecldo", known))
    }
    @Test fun learnedSuggestionPrioritizesAlternativeWithoutRemovingOriginal() {
        val base = listOf("tecldo", "teclido", "teclado")
        assertEquals(listOf("tecldo", "teclado", "teclido"), LearnedCorrections.prioritize("tecldo", base, emptyList(), "teclado"))
        assertEquals(base, LearnedCorrections.prioritize("tecldo", base, listOf("teclido"), "teclado"))
        assertEquals(base, LearnedCorrections.prioritize("tecldo", base, emptyList(), null))
    }
    @Test fun requiresThreeChoices() {
        val l = LearnedCorrections()
        repeat(2) { assertTrue(l.observe("tecldo", "teclado", known)) }
        assertNull(l.replacement("tecldo", known)); assertEquals(0,l.size)
        assertTrue(l.observe("tecldo", "teclado", known))
        assertEquals("teclado", l.replacement("tecldo", known)); assertEquals(1,l.size)
        assertFalse(l.observe("tecldo", "teclado", known))
    }
    @Test fun rejectsValidWordsCompletionsAndStructuredText() {
        val l = LearnedCorrections()
        for ((a,b) in listOf("casa" to "caso", "teclad" to "teclado", "1234" to "código", "tecl.do" to "teclado", "TECLDO" to "teclado", "codigo" to "código", "tecldo" to "melhorias", "tecldo" to "tecldoo", "tecldo" to "duas palavras")) assertFalse("$a -> $b",l.observe(a,b,known))
        assertEquals("",l.encode())
    }
    @Test fun conflictingChoiceRestartsEvidence() {
        val l = LearnedCorrections()
        repeat(3) { l.observe("tecldo", "teclado", known) }
        assertTrue(l.observe("tecldo", "teclido", known)); assertNull(l.replacement("tecldo", known))
        repeat(2) { l.observe("tecldo", "teclido", known) }
        assertEquals("teclido",l.replacement("tecldo", known))
    }
    @Test fun persistenceRevalidationAndUndo() {
        val l = LearnedCorrections(); repeat(3) { l.observe("tecldo", "teclado",known) }
        val r = LearnedCorrections().apply { restore(l.encode() + "\nwrong1\tteclado\t3\nteclod\tteclado\t99") }
        assertEquals(l.encode(),r.encode())
        assertNull(r.replacement("tecldo") { true }); assertNull(r.replacement("tecldo") { false })
        assertTrue(r.reject("tecldo")); assertNull(r.replacement("tecldo", known)); assertFalse(r.reject("tecldo"))
        r.restore(l.encode()); r.clear(); assertEquals("",r.encode())
    }
    @Test fun integrationRespectsCorrectionModeAndProtectedText() {
        val l = LearnedCorrections(); repeat(3) { l.observe("tecldo", "teclado", known) }
        val options = AutoCorrection.Options(learnedWord = { l.replacement(it, known) })
        fun fix(before: String, after: String = "", opts: AutoCorrection.Options = options) = AutoCorrection.decide(before, after, opts)?.replacement
        assertEquals("teclado",fix("Meu tecldo"))
        assertNull(fix("tecldo", opts = options.copy(level = "safe")))
        assertNull(fix("tecldo", opts = options.copy(spelling = false)))
        assertNull(fix("tecldo", opts = options.copy(protectedWord = { true })))
        assertNull(fix("#tecldo")); assertNull(fix("tecldo", ".com")); assertNull(fix("TECLDO"))
        assertEquals("não",fix("nao"))
    }
    @Test fun newCuratedTyposWithoutReadySuggestions() {
        for ((a,b) in listOf("mehorias" to "melhorias", "implrmente" to "implemente", "melhrar" to "melhorar", "corecao" to "correção", "aprendziado" to "aprendizado", "inteligetne" to "inteligente")) assertEquals(b,AutoCorrection.decide(a,"",AutoCorrection.Options())?.replacement)
    }
}
