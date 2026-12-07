package alsistemas.uaiteclado
import java.io.IOException
import org.junit.Assert.*
import org.junit.Test
class EditorialPhrases076Test : LexiconTestBase() {
    private fun request(text: String) = SuggestionRequest(KeyboardLogic.suggestionContext(text)!!, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null)
    @Test fun newFramesAndManualCompletions() {
        assertEquals(2850, ContextWords.count)
        assertEquals(listOf("uma", "um", "pão"), ContextWords.predict(listOf("eu", "pretendo", "comprar"), ""))
        assertEquals(listOf("uma bicicleta", "um celular", "pão fresco"), ContextWords.predictPhrases(listOf("eu", "pretendo", "comprar"), ""))
        assertEquals(listOf("de bicicleta", "de ônibus", "com calma"), ContextWords.predictPhrases(listOf("nós", "podemos", "viajar"), ""))
        assertEquals(listOf("o texto", "a mensagem", "uma frase"), ContextWords.predictPhrases(listOf("você", "consegue", "traduzir"), ""))
        assertEquals(listOf("café agora", "banho rápido", "suco natural"), ContextWords.predictPhrases(listOf("vou", "tomar", "um"), ""))
    }
    @Test fun phrasePrefixAccentsAndCase() {
        val previous = listOf("vou", "tomar", "um")
        assertEquals(listOf("café agora"), ContextWords.predictPhrases(previous, "cafe"))
        assertEquals(listOf("Café agora"), ContextWords.predictPhrases(previous, "Ca"))
        assertEquals(listOf("CAFÉ AGORA"), ContextWords.predictPhrases(previous, "CAF"))
        assertTrue(ContextWords.predictPhrases(previous, "cá").isEmpty())
        assertEquals(ContextWords.predictPhrases(listOf("você", "pode", "viajar"), ""), ContextWords.predictPhrases(listOf("voce", "pode", "viajar"), ""))
        assertTrue(ContextWords.predictPhrases(previous, "zzz").isEmpty())
    }
    @Test fun parserAndInferenceRemainSeparate() {
        val model = ContextWords.prepare(listOf("bom\tdia\t+dia para você", "boa noite\tpara\t+para você", "bom noite\tpara\t+para todos")).model
        assertEquals(listOf("dia"), model.predict(listOf("bom"), ""))
        assertEquals(listOf("dia para você"), model.predictPhrases(listOf("bom"), ""))
        assertEquals(listOf("para"), model.predict(listOf("noite"), ""))
        assertTrue(model.predictPhrases(listOf("noite"), "").isEmpty())
        for (line in listOf("bom\tdia\t+dia", "bom\tdia\t+um dois três quatro", "bom\t+dia bom", "bom\tdia\t+dia bom\t+dia bom", "bom\tdia\t+dia 123", "bom\tdia\t+dia  bom")) {
            try { ContextWords.prepare(listOf(line)); throw AssertionError("Aceitou $line") } catch (_: IOException) { }
        }
    }
    @Test fun expandedMenuKeepsAutomaticEvidenceAndProtectsFields() {
        val req = request("eu pretendo comprar "); val result = SuggestionPipeline.compute(req)
        assertEquals(listOf("uma", "um", "pão"), result.words)
        assertEquals(listOf("uma bicicleta", "um celular", "pão fresco"), result.extra.take(3))
        assertTrue(result.automatic.isEmpty()); assertTrue(result.linguistic.none { ' ' in it })
        assertTrue((result.words + result.extra).size <= 13)
        assertEquals((result.words + result.extra).distinct(), result.words + result.extra)
        val prefix = request("vou tomar um cafe"); val r = SuggestionPipeline.compute(prefix)
        assertTrue("café agora" in r.extra); assertEquals("cafe", r.words.first()); assertTrue("café agora" !in r.automatic)
        assertTrue(SuggestionPipeline.compute(prefix.copy(context = prefix.context.copy(personalOnly = true))).extra.isEmpty())
        val search = EditorLanguagePolicy.searchContext(prefix.context)!!
        assertFalse("café agora" in SuggestionPipeline.compute(prefix.copy(context = search)).extra)
        for (text in listOf("vou tomar um! ", "vou tomar um\n", "vou tomar um, ca")) {
            assertFalse("café agora" in SuggestionPipeline.compute(request(text)).extra)
        }
    }
}
