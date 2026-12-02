package com.alsistemas.uaiteclado

import org.junit.Test
import org.junit.Assert.*

class AgreementCorrectionTest : LexiconTestBase() {
    private fun fix(before: String, options: AutoCorrection.Options = AutoCorrection.Options(), requestedLength: Int = 96, after: String = "") =
        AutoCorrection.decide(before, after, options, requestedLength = requestedLength, separator = " ")?.replacement
    @Test fun verbalAgreement() {
        assertEquals("vamos", fix("Nós vai")); assertEquals("estão", fix("Eles está"))
        assertEquals("preciso", fix("Eu precisa")); assertEquals("vou", fix("eu vai"))
        assertEquals("podemos", fix("nós pode")); assertEquals("vão", fix("vocês vai"))
        assertEquals("quer", fix("ela querem")); assertEquals("PRECISO", fix("EU PRECISA"))
        assertEquals("são", fix("Eles somos")); assertEquals("têm", fix("eles tem"))
    }
    @Test fun nominalAgreement() {
        assertEquals("palavras", fix("As palavra")); assertEquals("coisas", fix("Muitas coisa"))
        assertEquals("arquivos", fix("os arquivo")); assertEquals("mensagens", fix("minhas mensagem"))
        assertEquals("versões", fix("as versao")); assertEquals("opções", fix("muitas opção"))
        assertEquals("celulares", fix("meus celular")); assertNull(fix("a palavra")); assertNull(fix("as palavras"))
    }
    @Test fun noChangeToValidOrUncertainPhrases() {
        assertNull(fix("nós vamos")); assertNull(fix("eu preciso")); assertNull(fix("eles estão"))
        assertNull(fix("para nós vai")); assertNull(fix("eu e ele vamos")); assertNull(fix("nos vai"))
        assertNull(fix("ela está")); assertNull(fix("eu os arquivo")); assertNull(fix("eles. vai"))
        assertNull(fix("eles\nvai")); assertNull(fix("eu precisa", requestedLength = 10))
        assertNull(fix("eu esta")); assertNull(fix("eles esta"))
    }
    @Test fun respectsOptionsAndUndo() {
        assertNull(fix("Nós vai", AutoCorrection.Options(spelling = false)))
        assertNull(fix("Nós vai", AutoCorrection.Options(level = "safe")))
        assertNull(fix("Nós vai", AutoCorrection.Options(enabled = false)))
        assertNull(fix("Eles está", AutoCorrection.Options(accents = false)))
        assertNull(fix("Nós vai", after = "mos"))
        val undo = AutoCorrection.decide("Nós vai", "", AutoCorrection.Options())!!.undo(" ")
        assertEquals("vai", undo.original); assertTrue(undo.matches("Nós vamos ", "", false))
    }
}
