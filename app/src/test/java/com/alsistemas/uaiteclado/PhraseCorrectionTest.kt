package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class PhraseCorrectionTest : LexiconTestBase() {
    private val defaults = AutoCorrection.Options()
    private fun fix(before: String, separator: String = " ", after: String = "", options: AutoCorrection.Options = defaults, limit: Int = 96) =
        AutoCorrection.decide(before, after, options, requestedLength = limit, separator = separator)?.replacement

    @Test fun missingPrepositions() {
        assertEquals("de ajuda", fix("Eu preciso ajuda"))
        assertEquals("de dinheiro", fix("Preciso dinheiro"))
        assertEquals("de tempo", fix("Nós precisamos tempo"))
        assertEquals("de atenção", fix("Eu preciso atencao"))
        assertEquals("de música", fix("Eu gosto musica"))
        assertEquals("de você", fix("Eu gosto voce"))
        assertEquals("de que", fix("Tenho certeza que"))
        assertEquals("a isso", fix("Em relação isso"))
        assertEquals("com aquilo", fix("De acordo aquilo"))
    }
    @Test fun sentenceEndCopula() {
        assertEquals("é importante", fix("Isso importante", "."))
        assertEquals("é possível", fix("Isto possivel", "?"))
        assertNull(fix("Isso importante"))
        assertNull(fix("Tudo isso importante", "."))
        assertNull(fix("Isso importante", ".", " para todos"))
    }
    @Test fun correctPhrasesAreNotRewritten() {
        for (s in listOf("Eu preciso de ajuda", "Eu preciso fazer", "Eu gosto de você", "Tenho certeza de que", "Em relação a isso", "De acordo com isso", "Isso é importante", "Relógio preciso tempo", "Eu gosto Maria", "Eu gosto Cinema")) assertNull(fix(s))
    }
    @Test fun settingsAndAccents() {
        assertNull(fix("Eu preciso ajuda", options = defaults.copy(enabled = false)))
        assertNull(fix("Eu preciso ajuda", options = defaults.copy(spelling = false)))
        assertNull(fix("Eu preciso ajuda", options = defaults.copy(level = "safe")))
        assertEquals("de voce", fix("Eu gosto voce", options = defaults.copy(accents = false)))
        assertEquals("de você", fix("Eu gosto você", options = defaults.copy(accents = false)))
        assertNull(fix("Isso importante", ".", options = defaults.copy(accents = false)))
    }
    @Test fun editorGuardsAndTruncatedContext() {
        assertNull(fix("Eu preciso ajuda", after = "nte"))
        assertNull(fix("Eu preciso ajuda", limit = 15))
        assertNull(fix("Preciso ajuda", limit = 12))
        assertNull(fix("@eu preciso ajuda"))
        assertNull(fix("Eu preciso #ajuda"))
        assertEquals("de ajuda", fix("Antes. Preciso ajuda", limit = 20))
    }
    @Test fun undoMultiwordInsertion() {
        val undo = AutoCorrection.decide("Eu preciso ajuda", "", defaults, separator = " ")!!.undo(" ")
        assertEquals("ajuda", undo.original)
        assertEquals("de ajuda ".length, undo.deleteLength)
        assertTrue(undo.matches("Eu preciso de ajuda ", "", false))
        assertFalse(undo.matches("Eu preciso de ajuda ", "x", false))
    }
    @Test fun fullSentenceSequentialTyping() {
        var typed = ""
        for (word in "Eu preciso ajuda e tenho certeza que voce pode".split(' ')) {
            typed += word
            val change = AutoCorrection.decide(typed, "", defaults, separator = " ")
            if (change != null) typed = typed.dropLast(change.original.length) + change.replacement
            typed += " "
        }
        assertEquals("Eu preciso de ajuda e tenho certeza de que você pode", typed.trim())
    }
}
