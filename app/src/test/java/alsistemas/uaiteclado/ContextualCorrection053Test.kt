package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class ContextualCorrection053Test : LexiconTestBase() {
    private fun fix(before: String, options: AutoCorrection.Options = AutoCorrection.Options(), limit: Int = 96) =
        AutoCorrection.decide(before, "", options, requestedLength = limit, separator = " ")?.replacement

    @Test fun protectsPossibleCliticsAfterNominalAndIndefiniteSubjects() {
        for (text in listOf("a empresa a fabrica", "o professor a critica", "o médico não a medica",
            "quem a critica", "ninguém a fabrica", "alguém a critica", 
            "a empresa ainda realmente a fabrica")) assertNull(text, fix(text))
        assertEquals("fábrica", fix("a fabrica"))
        assertEquals("fábrica", fix("visitei a fabrica"))
        assertEquals("público", fix("ao publico"))
        assertEquals("arquivos", fix("os arquivo"))
        assertEquals("arquivos", fix("enviei os arquivo"))
    }

    @Test fun additionalModifiersAndExplicitPluralSubjects() {
        assertEquals("preciso", fix("Eu realmente precisa"))
        assertEquals("vamos", fix("Nós só vai"))
        assertEquals("têm", fix("Eles apenas tem"))
        assertEquals("vai", fix("A gente realmente vamos"))
        assertEquals("vão", fix("Ambos vai"))
        assertEquals("querem", fix("Ambas quer"))
        assertEquals("vêm", fix("Ambas só vem"))
        for (text in listOf("eu e ele realmente vamos", "para eles apenas tem", "entre ambos vai", "com a gente realmente vamos", "nós realmente vamos")) assertNull(text, fix(text))
        assertNull(fix("Eu realmente precisa", options = AutoCorrection.Options(level = "safe")))
        assertNull(fix("Ambos vai", options = AutoCorrection.Options(enabled = false)))
        assertNull(fix("Eles apenas tem", options = AutoCorrection.Options(accents = false)))
        assertNull(fix("Ambos vai", limit = 9))
    }
}
