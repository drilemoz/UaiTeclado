package alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test

class EditorialBigramIndexTest : LexiconTestBase() {
    private val model = EditorialBigramIndex(linkedMapOf(
        "vou testar" to listOf("isso", "agora", "hoje"),
        "posso testar" to listOf("agora", "isso", "amanhã"),
        "quero testar" to listOf("agora", "novamente", "isso"),
        "está" to listOf("bem", "certo", "pronto"),
        "não sei" to listOf("se", "como", "onde"),
        "sei" to listOf("disso", "que", "como")))
    @Test fun inferredEvidenceAndRank() {
        assertEquals(listOf("agora", "isso"), model.predict(listOf("testar"), ""))
        assertEquals(listOf("agora"), model.predict(listOf("preciso", "testar"), "ag"))
        assertTrue(model.predict(listOf("testar"), "ho").isEmpty())
    }
    @Test fun accentCompatibleFallback() {
        val accentModel = EditorialBigramIndex(linkedMapOf(
            "um teste" to listOf("maça"),
            "outro teste" to listOf("máquina"),
            "novo teste" to listOf("máquina")))
        assertEquals(listOf("maça"), accentModel.predict(listOf("um", "teste"), "ma"))
        assertEquals(listOf("máquina"), accentModel.predict(listOf("um", "teste"), "má"))
        assertEquals(listOf("máquina"), accentModel.predict(listOf("um", "teste"), "MÁ"))
        assertTrue(accentModel.predict(listOf("um", "teste"), "mã").isEmpty())
    }
    @Test fun exactContextWins() {
        assertEquals(listOf("isso", "agora", "hoje"), model.predict(listOf("vou", "testar"), ""))
        assertEquals(listOf("se", "como", "onde"), model.predict(listOf("nao", "sei"), ""))
        assertEquals(listOf("disso", "que", "como"), model.predict(listOf("sei"), ""))
    }
    @Test fun ambiguousAliasDoesNotInventContext() {
        assertTrue(model.predict(listOf("esta"), "").isEmpty())
        assertEquals(listOf("bem", "certo", "pronto"), model.predict(listOf("está"), ""))
        assertTrue(model.predict(emptyList(), "").isEmpty())
    }
    @Test fun realContextExpansionAndOriginalWord() {
        assertTrue(ContextWords.inferredCount > 0)
        fun suggest(text: String) = KeyboardLogic.suggestions(KeyboardLogic.suggestionContext(text)!!)
        assertEquals(listOf("transferência", "trabalho", "edição"), suggest("Área de "))
        assertEquals(listOf("chegou", "informou", "responsável"), suggest("o agente "))
        assertEquals("vou", suggest("eu vo")[1])
        assertEquals("vo", suggest("eu vo").first())
        assertEquals(listOf("Eu", "Olá", "Tudo"), suggest("área de! "))
    }
    @Test fun narrowVoCorrectionRespectsOptions() {
        fun fix(before: String, after: String = "", options: AutoCorrection.Options = AutoCorrection.Options(), separator: String = " ") =
            AutoCorrection.decide(before, after, options, separator = separator)?.replacement
        assertEquals("vou", fix("eu vo"))
        assertNull(fix("vo")); assertNull(fix("meu vo")); assertNull(fix("eu vô"))
        assertNull(fix("eu vo", " amanhã")); assertNull(fix("eu vo", separator = ","))
        assertNull(fix("eu vo", options = AutoCorrection.Options(level = "safe")))
        assertNull(fix("eu vo", options = AutoCorrection.Options(spelling = false)))
        assertNull(fix("eu vo", options = AutoCorrection.Options(protectedWord = { true })))
        assertNull(fix("o agente")); assertNull(fix("agente"))
    }
}
