package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

/** Synthetic editorial fixtures, not real user messages or a representative corpus. */
class PortugueseRegressionTest : LexiconTestBase() {
    data class Case(val before: String, val expected: String?, val after: String = "",
        val separator: String = " ", val options: AutoCorrection.Options = AutoCorrection.Options(), val limit: Int = 96)

    companion object {
        val corrections = listOf(
            Case("Eu nao", "não"), Case("Voce", "Você"), Case("NAO", "NÃO"),
            Case("ate logo", null), // final token already correct
            Case("vou ate", "até"), Case("cheguei ate", "até"), Case("beber agua", "água"),
            Case("a agua", "água"), Case("minha experiencia", "experiência"),
            Case("uma experiencia", "experiência"), Case("cafe", "café"),
            Case("amanha", "amanhã"), Case("informacao", "informação"),
            Case("coracoa", "coração"), Case("presiso", "preciso"), Case("concerteza", "com certeza"),
            Case("derrepente", "de repente"), Case("porisso", "por isso"), Case("mensgaem", "mensagem"),
            Case("tecldao", "teclado"), Case("excessão", "exceção"), Case("enchergar", "enxergar"),
            Case("vc", "você"), Case("tbm", "também"), Case("pfv", "por favor"),
            Case("Eles ainda tem", "têm"), Case("Vocês já vem", "vêm"), Case("eu vo", "vou"),
            Case("ela esta", "está", " bem"), Case("Como e", "é", separator = "?"),
            Case("nosso pais", "país"), Case("minha avo", "avó"), Case("os arquivo", "arquivos"),
            Case("Eu preciso ajuda", "de ajuda"), Case("Isso importante", "é importante", separator = "."),
            Case("ele poderia atuar e corrigi", "corrigir"), Case("não sei", null)
        )
        val preservation = listOf(
            Case("ate", null, " o cadarço"), Case("Ate", null), Case("por favor ate", null),
            Case("ela agua", null, " as plantas"), Case("ele agua", null),
            Case("ela experiencia", null, " uma mudança"), Case("ele experiencia", null),
            Case("VC", null), Case("VCS", null), Case("TBM", null), Case("TMB", null), Case("PFV", null),
            Case("eu o publico", null), Case("ela a fabrica", null), Case("ela esta", null, " semana"),
            Case("eu corrigi", null), Case("o agente", null), Case("a gente", null), Case("meu vô", null),
            Case("meus pais", null), Case("ele tem", null), Case("ela vem", null), Case("eu e", null),
            Case("pra", null), Case("tô", null), Case("kkk", null), Case("CPF", null), Case("Iguatama", null),
            Case("nAo", null), Case("Bom dia", null), Case("eu gosto de você", null), Case("eu vou", null)
        )
        val guards = listOf(
            Case("#nao", null), Case("@voce", null), Case("site.nao", null), Case("foo/nao", null),
            Case("123nao", null), Case("id_nao", null), Case("nao", null, ".com"), Case("nao", null, "x"),
            Case("nao", "não", ". Depois"), Case("nao", null, options = AutoCorrection.Options(accents = false)),
            Case("presiso", null, options = AutoCorrection.Options(spelling = false)),
            Case("nao", null, options = AutoCorrection.Options(enabled = false)),
            Case("vc", null, options = AutoCorrection.Options(level = "safe")),
            Case("nao", null, options = AutoCorrection.Options(protectedWord = { it == "nao" })),
            Case("eles tem", null, limit = 8), Case("@eles tem", null), Case("para eles tem", null),
            Case("eu vo", null, separator = ","), Case("ele agua", null, options = AutoCorrection.Options(level = "strong")),
            Case("beber agua", null, options = AutoCorrection.Options(accents = false))
        )
        val predictions = listOf(
            "nao" to "não", "voce" to "você", "vc" to "você", "presiso" to "preciso",
            "concerteza" to "com certeza", "ate" to "até", "agua" to "água", "experiencia" to "experiência",
            "eu vo" to "vou", "Área de " to "transferência", "o agente " to "chegou", "Eu vou " to "fazer"
        )
        fun actual(c: Case) = AutoCorrection.decide(c.before, c.after, c.options, requestedLength = c.limit, separator = c.separator)?.replacement
        fun suggest(text: String) = KeyboardLogic.suggestions(KeyboardLogic.suggestionContext(text)!!)
    }
    private fun verify(cases: List<Case>) {
        for (c in cases) assertEquals("${c.before} | ${c.after}", c.expected, actual(c))
    }
    @Test fun curatedRapidTypingErrors() = verify(listOf(
        Case("ortogarfia", "ortografia"), Case("dicionairo", "dicionário"),
        Case("trasnferencia", "transferência"), Case("apredizado", "aprendizado"),
        Case("sugestoess", "sugestões"), Case("confgiuração", "configuração"),
        Case("Dicionairo", "Dicionário"), Case("dicionairo", null, options = AutoCorrection.Options(spelling = false)),
        Case("@dicionairo", null), Case("ortografia", null), Case("aprendizado", null)
    ))
    @Test fun beta40Precision() = verify(listOf(
        Case("corrije", "corrige"), Case("corrijir", "corrigir"), Case("adiciinar", "adicionar"),
        Case("pontuacão", "pontuação"), Case("digtiar", "digitar"), Case("proxmio", "próximo"),
        Case("Corrije", "Corrige"), Case("CORRIJE", "CORRIGE"),
        Case("sem duvida", "dúvida"), Case("em publico", "público"), Case("vou la", "lá"),
        Case("ela duvida", null), Case("eu publico", null), Case("la", null),
        Case("@corrije", null), Case("corrije", null, ".com"),
        Case("corrije", null, options = AutoCorrection.Options(spelling = false)),
        Case("sem duvida", null, options = AutoCorrection.Options(accents = false)),
        Case("adiciinar", null, options = AutoCorrection.Options(protectedWord = { true }))
    ))
    @Test fun expectedCorrections() = verify(corrections)
    @Test fun validWordsArePreserved() = verify(preservation)
    @Test fun editorAndOptionGuards() = verify(guards)
    @Test fun expectedSuggestionInTopThree() {
        for ((text, expected) in predictions) {
            val result = suggest(text)
            assertTrue("$text: $result", expected in result.take(3))
            if (!text.endsWith(' ')) assertEquals(text, text.substringAfterLast(' '), result.first())
        }
    }
}
