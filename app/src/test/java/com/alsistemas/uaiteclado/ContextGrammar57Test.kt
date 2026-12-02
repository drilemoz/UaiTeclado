package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class ContextGrammar57Test : LexiconTestBase() {
    private val defaults = AutoCorrection.Options()
    private fun fix(before: String, separator: String = " ", after: String = "", options: AutoCorrection.Options = defaults, limit: Int = 96) =
        AutoCorrection.decide(before, after, options, requestedLength = limit, separator = separator)?.replacement

    @Test fun explicitSingularPhrase() {
        for ((raw, expected) in mapOf("vamos" to "vai", "precisamos" to "precisa", "podemos" to "pode", "queremos" to "quer", "temos" to "tem", "fazemos" to "faz", "estamos" to "está", "trabalhamos" to "trabalha")) {
            assertEquals(expected, fix("A gente $raw"))
        }
        assertEquals("vai", fix("A gente não vamos"))
        assertEquals("pode", fix("Tudo bem. A gente podemos"))
        assertEquals("VAI", fix("A GENTE VAMOS"))
        assertEquals("vai", fix("Antes\nA gente vamos"))
    }
    @Test fun protectsUncertainSubjectsAndValidExpressions() {
        for (s in listOf("A gente vai", "A gente precisa", "com a gente vamos", "eu e a gente vamos", "vi a gente vamos", "@a gente vamos", "site.a gente vamos", "o agente vamos", "nós precisamos", "a gente e eles vamos")) assertNull(s, fix(s))
        assertNull(fix("a gente vamos", limit = 13))
        assertNull(fix("A gente vamos", after = "x"))
        assertNull(fix("A gente vamos", options = defaults.copy(protectedWord = { it == "vamos" })))
    }
    @Test fun singularSubjectWithPluralVerb() {
        assertEquals("precisa", fix("Você precisamos"))
        assertEquals("trabalha", fix("ela trabalhamos"))
        assertEquals("pode", fix("ele já podemos"))
        assertEquals("estou", fix("Eu estao"))
        assertEquals("está", fix("Ela estao"))
        assertEquals("estamos", fix("Nós estao"))
        assertEquals("estão", fix("Eles estao"))
        assertNull(fix("eu e ela precisamos"))
        assertNull(fix("para ele precisamos"))
    }
    @Test fun finalInterrogativeAccent() {
        assertEquals("quê", fix("Por que", "?"))
        assertEquals("quê", fix("Para que", "?"))
        assertEquals("quê", fix("Você disse o que", "?"))
        assertEquals("QUÊ", fix("POR QUE", "?"))
        assertNull(fix("Por que"))
        assertNull(fix("Por que", "?", " isso"))
        assertNull(fix("Por que", "?", limit = 7))
        assertNull(fix("@por que", "?"))
        assertNull(fix("Eu sei que", "?"))
    }
    @Test fun modeAndAccentSettings() {
        assertNull(fix("A gente vamos", options = defaults.copy(level = "safe")))
        assertNull(fix("A gente vamos", options = defaults.copy(spelling = false)))
        assertNull(fix("A gente vamos", options = defaults.copy(enabled = false)))
        assertNull(fix("A gente estamos", options = defaults.copy(accents = false)))
        assertEquals("vai", fix("A gente vamos", options = defaults.copy(accents = false)))
        assertNull(fix("Por que", "?", options = defaults.copy(accents = false)))
        assertEquals("quê", fix("Por que", "?", options = defaults.copy(level = "safe", spelling = false)))
    }
    @Test fun undoAndSequentialTyping() {
        var typed = ""
        for (word in "A gente precisamos de ajuda".split(' ')) {
            typed += word
            val change = AutoCorrection.decide(typed, "", defaults, separator = " ")
            if (change != null) typed = typed.dropLast(change.original.length) + change.replacement
            typed += " "
        }
        assertEquals("A gente precisa de ajuda ", typed)
        val undo = AutoCorrection.decide("Por que", "", defaults, separator = "?")!!.undo("?")
        assertEquals("que", undo.original)
        assertTrue(undo.matches("Por quê?", "", false))
        assertFalse(undo.matches("Por quê?", "x", false))
    }
}
