package com.alsistemas.uaiteclado

import org.junit.Test
import org.junit.Assert.*

class AutoCorrectionTest : LexiconTestBase() {
    private val defaults = AutoCorrection.Options()
    private fun fix(before: String, after: String = "", options: AutoCorrection.Options = defaults, ready: List<String> = emptyList()) = AutoCorrection.decide(before, after, options, ready)?.replacement
    @Test fun commonAccentsAndCase() {
        for ((raw, expected) in mapOf("nao" to "não", "tambem" to "também", "voce" to "você", "cafe" to "café", "coracao" to "coração", "informacao" to "informação", "amanha" to "amanhã", "NAO" to "NÃO", "Voce" to "Você")) assertEquals(expected, fix(raw))
        assertNull(fix("não")); assertNull(fix("nAo"))
    }
    @Test fun explicitTyposAndPhrase() {
        assertEquals("própria",fix("essa propra")); assertEquals("trabalhe",fix("travalhe")); assertEquals("preciso",fix("presiso")); assertEquals("com certeza",fix("concerteza")); assertEquals("corrigir",fix("ele poderia atuar e corrigi")); assertNull(fix("ontem eu corrigi"))
    }
    @Test fun ambiguousWordsArePreserved() {
        for (word in listOf("esta", "sabia", "secretaria", "pais", "publico", "duvida", "numero", "noticia", "e", "por", "pode")) assertNull(fix(word))
        assertEquals("dúvida",fix("uma duvida")); assertEquals("música",fix("a musica"))
    }
    @Test fun noCorrectionInStructuredTokensOrMiddleOfWord() {
        for (word in listOf("www.nao", "x/nao", "#nao", "@nao", "123nao", "abc_nao", "teste@nao")) assertNull(fix(word))
        assertNull(fix("nao","x")); assertNull(fix("nao",".com")); assertEquals("não",fix("nao",","))
        assertNull(AutoCorrection.decide("nao", "", defaults, requestedLength = 3))
    }
    @Test fun optionsAndLevels() {
        assertNull(fix("nao",options=defaults.copy(enabled=false))); assertNull(fix("nao",options=defaults.copy(accents=false)))
        assertNull(fix("presiso",options=defaults.copy(spelling=false))); assertEquals("preciso",fix("presiso",options=defaults.copy(accents=false)))
        assertNull(fix("propra",options=defaults.copy(accents=false))); assertNull(fix("tbm",options=defaults.copy(level="safe"))); assertEquals("também",fix("tbm"))
    }
    @Test fun undoRequiresMatchingEditorText() {
        val change=AutoCorrection.decide("Eu nao", "", defaults)!!; val undo=change.undo(" ")
        assertEquals("nao",undo.original); assertEquals(4,undo.deleteLength); assertTrue(undo.matches("Eu não ", "", false))
        assertFalse(undo.matches("Ele não ", "", false)); assertFalse(undo.matches("Eu não ", "x", false)); assertFalse(undo.matches("Eu não ", "", true)); assertFalse(undo.matches(null,"",false))
        val multi=AutoCorrection.decide("concerteza", "", defaults)!!.undo("."); assertEquals("com certeza.".length,multi.deleteLength)
    }
    @Test fun delimiterRules() {
        for (x in listOf(" ",".",",","!","?","\n")) assertTrue(AutoCorrection.isBoundary(x))
        for (x in listOf("@","/","_","abc","")) assertFalse(AutoCorrection.isBoundary(x))
    }
    @Test fun typedSentenceAtEachBoundary() {
        val raw = "Sim porque importante tipo essa propra frase ele poderia atuar e corrigi travalhe em cima disso"
        var typed = ""
        for (word in raw.split(' ')) {
            typed += word
            val correction = AutoCorrection.decide(typed, "", defaults, requestedLength = 1000)
            if (correction != null) typed = typed.dropLast(correction.original.length) + correction.replacement
            typed += " "
        }
        assertEquals("Sim porque importante tipo essa própria frase ele poderia atuar e corrigir trabalhe em cima disso", typed.trim())
    }
    @Test fun dictionaryAndStrongMode() {
        try {
            KeyboardLogic.installFrequencyDictionary("""árido	9000
árida	8000
arida	1
lâmina	9000
lamina	5000
amável	9000
amavel	9000
teclado	9000
abacate	9000
abacaxi	9000
trabalho	50000
""".replace("\\t","\t").reader(),1)
            assertEquals("árido",fix("arido")); assertNull(fix("arido",options=defaults.copy(level="safe"))); assertNull(fix("arida")); assertNull(fix("lamina")); assertNull(fix("amavel"))
            assertNull(fix("abacat" ,options=defaults.copy(level="strong"),ready=listOf("abacat","abacate")))
            assertEquals("abacate",fix("abacste",options=defaults.copy(level="strong"),ready=listOf("abacste","abacate")))
            assertNull(fix("abacste",options=defaults.copy(level="strong"),ready=emptyList()))
            assertNull(fix("abacste",ready=listOf("abacste","abacate")))
            assertEquals("trabalho",fix("trabslho",ready=listOf("trabslho","trabalho")))
            assertNull(fix("Trabslho",ready=listOf("Trabslho","Trabalho")))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun newCuratedTyposAndQuotedWords() {
        assertEquals("digitar", fix("digtiar")); assertEquals("aplicativo", fix("aplicatvio"))
        assertEquals("desenvolvimento", fix("desenvolvimneto")); assertEquals("não", fix("\"nao"))
        assertNull(fix("digtiar", options = defaults.copy(spelling = false)))
        assertNull(fix("configuracão", options = defaults.copy(accents = false)))
        assertNull(fix("id_aplicatvio")); assertNull(fix("aplicatvio", ".apk"))
    }
    @Test fun technicalAccentsAndTypos() {
        for ((raw, expected) in mapOf("transferencia" to "transferência", "frequencia" to "frequência", "preferencia" to "preferência", "dicionario" to "dicionário", "dicionarios" to "dicionários", "ortografico" to "ortográfico", "ortografica" to "ortográfica", "latencia" to "latência", "disponiveis" to "disponíveis")) {
            assertEquals(expected, fix(raw)); assertNull(fix(raw, options=defaults.copy(accents=false)))
            assertEquals(expected.uppercase(), fix(raw.uppercase()))
        }
        for ((raw, expected) in mapOf("aplicatvo" to "aplicativo", "autocorrecaoo" to "autocorreção", "tranferencia" to "transferência", "establidade" to "estabilidade", "desempenhp" to "desempenho")) {
            assertEquals(expected, fix(raw)); assertNull(fix(raw, options=defaults.copy(spelling=false)))
            assertNull(fix("#$raw")); assertNull(fix(raw, ".apk"))
        }
    }
    @Test fun infinitiveRequiresCompleteUnstructuredContext() {
        assertEquals("corrigir", fix("ele poderia atuar e corrigi"))
        assertEquals("corrigir", fix("vamos revisar e corrigi"))
        assertNull(fix("url/poderia atuar e corrigi"))
        assertNull(fix("#poderia atuar e corrigi"))
        assertNull(AutoCorrection.decide("poderia atuar e corrigi", "", defaults, requestedLength = "poderia atuar e corrigi".length))
        assertNull(fix("ele poderia atuar. e corrigi"))
        assertNull(fix("ontem eu corrigi"))
    }
}
