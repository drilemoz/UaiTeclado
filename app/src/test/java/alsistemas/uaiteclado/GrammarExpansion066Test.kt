package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class GrammarExpansion066Test : LexiconTestBase() {
    private val defaults = AutoCorrection.Options()
    private fun fix(s: String, options: AutoCorrection.Options = defaults, limit: Int = 96, after: String = "") =
        AutoCorrection.decide(s, after, options, requestedLength = limit, separator = " ")?.replacement

    @Test fun newVerbFamilies() {
        for ((s, expected) in mapOf("Eu fala" to "falo", "Ele compro" to "compra",
            "Nós recebe" to "recebemos", "Eles consegue" to "conseguem", "Vocês sabe" to "sabem",
            "Ela escrevo" to "escreve", "A gente dormimos" to "dorme", "Eu não gostam" to "gosto",
            "Antes. Nós entende" to "entendemos", "Eu usa" to "uso", "EU MORA" to "MORO",
            "Nós é" to "somos", "Ele trabalho" to "trabalha", "Eles temos" to "têm")) assertEquals(s, expected, fix(s))
    }
    @Test fun avoidsAmbiguousContexts() {
        for (s in listOf("Eu falo", "Nós recebemos", "Eles conseguem", "A gente dorme",
            "Espero que eu receba", "Quero que ele compre", "Se eu fala", "Eu e ela fala",
            "para eles escreve", "@eu fala", "antes eu fala", "Eu falar", "Eu falava")) assertNull(s, fix(s))
        assertNull(fix("Eu fala", limit = 7)); assertNull(fix("Eu fala", after = "m"))
    }
    @Test fun nounAndAdjectiveAgreement() {
        for ((s, expected) in mapOf("Os cliente" to "clientes", "Meus relatório" to "relatórios",
            "As imagem" to "imagens", "Muitas informação" to "informações", "As tarefa" to "tarefas",
            "Os arquivos novo" to "novos", "As imagens antiga" to "antigas", "Os produtos disponível" to "disponíveis",
            "Minhas mensagens importante" to "importantes")) assertEquals(s, expected, fix(s))
        for (s in listOf("O arquivo novo", "As imagens antigas", "Os produtos disponíveis", "Eu as imagem",
            "As imagens novo", "Os arquivos nova", "Nós os produtos novo")) assertNull(s, fix(s))
    }
    @Test fun settingsAndUndo() {
        assertNull(fix("Eu fala", defaults.copy(level = "safe")))
        assertNull(fix("Eu fala", defaults.copy(spelling = false)))
        assertNull(fix("Eu fala", defaults.copy(enabled = false)))
        assertNull(fix("Eu fala", defaults.copy(protectedWord = { it == "fala" })))
        assertNull(fix("Eles temos", defaults.copy(accents = false)))
        val undo = AutoCorrection.decide("Eu fala", "", defaults)!!.undo(" ")
        assertTrue(undo.matches("Eu falo ", "", false)); assertEquals("fala", undo.original)
    }
}
