package com.alsistemas.uaiteclado

import org.junit.Test
import org.junit.Assert.*

class ContextualCorrectionTest : LexiconTestBase() {
    private fun fix(before: String, after: String = "", separator: String = " ", options: AutoCorrection.Options = AutoCorrection.Options(), requestedLength: Int = 96) =
        AutoCorrection.decide(before, after, options, requestedLength = requestedLength, separator = separator)?.replacement
    @Test fun verbEstar() {
        assertEquals("está", fix("Como voce esta", separator = "?"))
        assertEquals("está", fix("Você esta")); assertEquals("está", fix("ele esta", " bem"))
        assertEquals("estão", fix("eles estao")); assertEquals("ESTÃO", fix("ESTAO"))
        assertNull(fix("esta")); assertNull(fix("ele esta", " semana")); assertNull(fix("eu esta")); assertNull(fix("vou esta"))
    }
    @Test fun pluralVerbs() {
        assertEquals("têm", fix("Eles tem")); assertEquals("vêm", fix("Voces vem"))
        assertEquals("TÊM", fix("ELAS TEM")); assertNull(fix("ele tem")); assertNull(fix("ela vem"))
        assertNull(fix("eles. tem")); assertNull(fix("eles\ntem"))
    }
    @Test fun copulaWithKnownContext() {
        assertEquals("é", fix("o que e", separator = "?")); assertEquals("é", fix("Como e", separator = "?"))
        assertEquals("é", fix("isso e", " verdade")); assertEquals("É", fix("ISSO E", " FACIL"))
        assertNull(fix("isso e")); assertNull(fix("isso e", " aquilo")); assertNull(fix("o que e", separator = " "))
        assertNull(fix("eu e")); assertNull(fix("e")); assertNull(fix("E")); assertNull(fix("a")); assertNull(fix("o"))
    }
    @Test fun contextualNouns() {
        assertEquals("país", fix("nosso pais")); assertNull(fix("meus pais")); assertNull(fix("os pais"))
        assertEquals("avó", fix("minha avo")); assertEquals("avô", fix("meu avo")); assertNull(fix("avo"))
        assertEquals("médico", fix("ao medico")); assertEquals("prática", fix("na pratica")); assertEquals("público", fix("o publico"))
        assertNull(fix("eu o publico")); assertNull(fix("ela a fabrica")); assertNull(fix("eu publico")); assertNull(fix("eu medico")); assertNull(fix("ela fabrica")); assertNull(fix("ontem eu sabia")); assertNull(fix("a secretaria"))
    }
    @Test fun settingsAndEditorGuards() {
        assertEquals("têm", fix("eles tem", options = AutoCorrection.Options(level = "safe")))
        assertNull(fix("eles tem", options = AutoCorrection.Options(accents = false)))
        assertNull(fix("eles tem", options = AutoCorrection.Options(enabled = false)))
        assertEquals("têm", fix("eles tem", options = AutoCorrection.Options(spelling = false)))
        assertNull(fix("eles tem", "a")); assertNull(fix("eles/tem")); assertNull(fix("eles tem", requestedLength = 8))
        assertNull(fix("eles, tem")); assertNull(fix("eles\n tem")); assertNull(fix("Eles tEm"))
    }
    @Test fun normalizedContextAndUndo() {
        assertEquals("vêm", fix("Voce\u0302s vem")); assertEquals("está", fix("Você\t\testa"))
        val change = AutoCorrection.decide("O que e", "", AutoCorrection.Options(), separator = "?")!!
        val undo = change.undo("?"); assertEquals("e", undo.original); assertEquals(2, undo.deleteLength)
        assertTrue(undo.matches("O que é?", "", false)); assertFalse(undo.matches("O que é?", "x", false))
    }
}
