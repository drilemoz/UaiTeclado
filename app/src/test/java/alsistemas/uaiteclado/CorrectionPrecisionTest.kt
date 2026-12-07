package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class CorrectionPrecisionTest : LexiconTestBase() {
    private fun fix(before: String, after: String = "", limit: Int = 96, separator: String = " ", options: AutoCorrection.Options = AutoCorrection.Options()) =
        AutoCorrection.decide(before, after, options, requestedLength = limit, separator = separator)?.replacement

    @Test fun grammaticalCuesAreWholeWords() {
        for (before in listOf("@eles tem", "#eles vem", "site.eles tem", "id_eles vem", "12eles tem", "x/ele esta", "@eu precisa", "@as palavra", "@eu preciso ajuda")) assertNull(fix(before))
        assertEquals("têm", fix("Aviso: eles tem"))
        assertEquals("preciso", fix("Hoje, eu precisa"))
    }
    @Test fun subjectMayBeObjectOfPreposition() {
        for (before in listOf("para eles tem", "com eles vem", "para você esta", "até eles tem", "pra nós vai", "após eles vai", "eu ou ele vamos")) assertNull(fix(before))
        assertEquals("têm", fix("Hoje eles tem"))
        assertEquals("vamos", fix("Agora nós vai"))
    }
    @Test fun objectPronounsWithAdverbs() {
        for (before in listOf("ela não a fabrica", "eu já o publico", "ele nunca a critica", "eu ainda os arquivo", "eu também não as mensagem")) assertNull(fix(before))
        assertEquals("fábrica", fix("a fabrica"))
        assertEquals("público", fix("o publico"))
        assertEquals("arquivos", fix("os arquivo"))
    }
    @Test fun punctuationVersusStructuredSuffix() {
        assertEquals("não", fix("nao", "."))
        assertEquals("também", fix("tambem", ". Depois"))
        assertEquals("você", fix("voce", "..."))
        for (after in listOf(".com", ".br", ".txt", ".42", "_id", "@email", "/teste", "x")) assertNull(fix("nao", after))
    }
    @Test fun truncatedAndSentenceBoundaries() {
        assertNull(fix("eles tem", limit = 8))
        assertNull(fix("eles\ntem"))
        assertNull(fix("eles. tem"))
        assertNull(fix("site.preciso ajuda"))
        assertEquals("de ajuda", fix("Antes. Preciso ajuda"))
        assertEquals("está", fix("Como voce esta", separator = "?"))
    }
    @Test fun correctionSettingsAndUndoRemainIntact() {
        assertNull(fix("nao", ".", options = AutoCorrection.Options(accents = false)))
        assertNull(fix("eu precisa", options = AutoCorrection.Options(level = "safe")))
        val change = AutoCorrection.decide("Eu nao", ".", AutoCorrection.Options(), separator = " ")!!
        assertTrue(change.undo(" ").matches("Eu não ", ".", false))
        assertFalse(change.undo(" ").matches("Eu não ", ".com", false))
    }
    @Test fun correctionAndSuggestionsAgreeOnClosingQuotesAndEllipsis() {
        for (suffix in listOf("\"", "'", "…", ": ", "\".")) {
            assertEquals(suffix, "não", fix("nao", suffix))
            assertTrue(EditorTextRules.safeSuggestionRight(suffix))
        }
        for (suffix in listOf(":8080", "'s", "\"id", "…abc")) assertNull(suffix, fix("nao", suffix))
    }
    @Test fun additionalExplicitTyposRespectOptionsAndCapitalization() {
        for ((raw, expected) in mapOf("correçao" to "correção", "sugestaoes" to "sugestões", "tecllado" to "teclado", "desenvolvimetno" to "desenvolvimento", "aplicaitvo" to "aplicativo", "autocoreção" to "autocorreção", "comfiguração" to "configuração")) {
            assertEquals(raw, expected, fix(raw))
            assertNull(raw, fix(raw, options = AutoCorrection.Options(spelling = false, accents = false)))
            assertNull(raw, fix("#" + raw))
        }
        assertEquals("Teclado", fix("Tecllado"))
    }
    @Test fun adverbsBetweenSubjectAndVerb() {
        assertEquals("têm", fix("Eles ainda tem"))
        assertEquals("vêm", fix("Vocês já vem"))
        assertEquals("está", fix("Ela não esta"))
        assertEquals("vamos", fix("Nós ainda não vai"))
        assertEquals("preciso", fix("Eu também precisa"))
        for (text in listOf("para eles ainda tem", "eu ou ele já vamos", "eles. ainda tem", "não a fabrica", "já o publico")) assertNull(text, fix(text))
        assertNull(fix("Nós ainda vai", options = AutoCorrection.Options(level = "safe")))
        assertNull(fix("Eles ainda tem", options = AutoCorrection.Options(accents = false)))
        assertNull(fix("Ela ainda esta", " semana"))
    }
    @Test fun newExplicitTyposAndCoordinatedSubjects() {
        for ((raw, expected) in mapOf("nescesidade" to "necessidade", "microfoen" to "microfone", "reconhecimetno" to "reconhecimento", "deslizmaento" to "deslizamento")) {
            assertEquals(expected, fix(raw))
            assertNull(fix("#" + raw))
            assertNull(fix(raw, options = AutoCorrection.Options(enabled = false)))
        }
        assertNull(fix("eu nem ele vamos"))
        assertNull(fix("eu nem eles tem"))
        assertEquals("vamos", fix("nós vai"))
    }
    @Test fun longGrammarContextPreservesCoordinatedSubjectsAndObjectPronouns() {
        for (text in listOf("eu e ele ainda sempre não vamos", "para eles ainda sempre não tem",
            "eu ainda sempre não a fabrica", "ela ainda sempre não o publico")) assertNull(text, fix(text))
        assertEquals("têm", fix("Eles ainda sempre não tem"))
        assertEquals("vamos", fix("Nós ainda sempre não vai"))
        assertNull(fix("e ele vamos", limit = 11))
        assertNull(fix("eu não a fabrica", limit = 16))
    }
    @Test fun additionalTypingErrors() {
        for ((raw, expected) in mapOf("nescsssidade" to "necessidade", "necsssidade" to "necessidade", "emotcions" to "emoticons", "configuracoa" to "configuração", "apliacativo" to "aplicativo", "reconheciemnto" to "reconhecimento", "correçõse" to "correções", "melhoira" to "melhoria", "captuarr" to "capturar", "digtiacao" to "digitação")) {
            assertEquals(raw, expected, fix(raw))
            assertNull(raw, fix("#" + raw))
            assertNull(raw, fix(raw, options = AutoCorrection.Options(enabled = false)))
        }
    }
    @Test fun structuredTokensAreNotPredictionCues() {
        for (text in listOf("@bom ", "#bom ", "site.bom ", "id_bom ", "x/bom "))
            assertTrue(text, KeyboardLogic.suggestionContext(text)!!.previous.isEmpty())
        assertEquals("", KeyboardLogic.suggestionContext("@ola, ")!!.clause!!.cue)
        assertEquals("ola", KeyboardLogic.suggestionContext("Olá, ")!!.clause!!.cue)
    }
}
