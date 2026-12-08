package alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
class AppLearning0828Test : LexiconTestBase() {
    private val chat = "com.example.chat"
    private val shop = "com.example.shop"
    private val memory = AppLearning()
    private val query = PhraseMemory.query("vou comprar ")!!
    private fun train(app: String, text: String) { repeat(3) { memory.observePhrase(app, text.split(' ')) { true } } }
    @Test fun differentAppsPreferDifferentPhrases() {
        train(chat, "vou comprar bicicleta"); train(shop, "vou comprar bateria")
        assertEquals(listOf("bicicleta"), memory.index(chat, true, true, true)!!.phrases!!.suggest(query))
        assertEquals(listOf("bateria"), memory.index(shop, true, true, true)!!.phrases!!.suggest(query))
        assertNull(memory.index("com.example.other", true, true, true)); assertEquals(2, memory.size)
    }
    @Test fun localPhrasePrecedesGeneralWithFallbackAndNoAutomaticEvidence() {
        train(chat, "vou comprar bicicleta")
        val general = PhraseMemory().apply { repeat(10) { observe(listOf("vou", "comprar", "bateria")) } }
        val context = KeyboardLogic.suggestionContext("vou comprar ")!!.copy(phrase = query)
        val request = SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null, general.index(), app = memory.index(chat, true, true, true))
        val result = SuggestionPipeline.compute(request)
        assertEquals("bicicleta", result.words.first()); assertTrue("bateria" in result.words || "bateria" in result.extra)
        assertFalse("bicicleta" in result.automatic)
        assertEquals("bateria", SuggestionPipeline.compute(request.copy(app = null)).words.first())
    }
    @Test fun wordAndPairCountsStaySeparateAndCanBeDisabled() {
        repeat(5) {
            memory.observeWord(chat, "bicarbonato") { true }; memory.observeWord(shop, "bicicleta") { true }
            memory.observePair(chat, "vou", "pedalar") { true }; memory.observePair(shop, "vou", "comprar") { true }
        }
        val prefix = KeyboardLogic.suggestionContext("bic")!!; val base = listOf("bic", "bicudo")
        val chatIndex = memory.index(chat, true, true, false)!!
        assertTrue("bicarbonato" in chatIndex.words!!.rank(prefix, base, emptyList()))
        assertFalse("bicicleta" in chatIndex.words.rank(prefix, base, emptyList()))
        val next = KeyboardLogic.suggestionContext("vou ")!!
        assertEquals("pedalar", chatIndex.context!!.rank(next, emptyList(), emptyList()) { true }.first())
        val disabled = memory.index(chat, false, false, false)!!
        assertNull(disabled.words); assertNull(disabled.context); assertNull(disabled.phrases)
    }
    @Test fun invalidAndUnconfirmedInputsDoNotBecomeSuggestions() {
        assertFalse(memory.observeWord(null, "bicicleta") { true })
        assertFalse(memory.observeWord("invalid app", "bicicleta") { true })
        assertFalse(memory.observePhrase(chat, listOf("minha", "senha", "secreta")) { true })
        assertFalse(memory.observeWord(chat, "desconhecida") { false }); assertEquals(0, memory.size)
        train(chat, "vou comprar bicicleta")
        assertTrue(memory.index(chat, true, true, true)!!.phrases!!.suggest(query) { false }.isEmpty())
    }
    @Test fun restoreKeepsOrderAndClearsCategoriesIndependently() {
        train(chat, "vou comprar bicicleta")
        repeat(3) { memory.observeWord(chat, "bicicleta") { true }; memory.observePair(shop, "vou", "pedalar") { true } }
        val restored = AppLearning().apply { restore(memory.encode()) }
        assertEquals(memory.encode(), restored.encode()); restored.clearWords(); assertEquals(1, restored.size)
        assertEquals(listOf("bicicleta"), restored.index(chat, false, false, true)!!.phrases!!.suggest(query))
        restored.removePhrase("vou comprar bicicleta"); assertEquals(0, restored.size)
        restored.restore(memory.encode()); restored.clearPhrases(); assertEquals(2, restored.size)
        restored.clear(); assertEquals("", restored.encode())
    }
    @Test fun profilesAndRecordsAreBoundedAndReadDoesNotEvict() {
        for (i in 0 until AppLearning.APPS) memory.observeWord("com.example.app$i", "bicicleta") { true }
        assertNull(memory.index("com.example.new", true, true, true)); assertEquals(AppLearning.APPS, memory.size)
        memory.observeWord("com.example.app0", "bicicleta") { true }; memory.observeWord("com.example.new", "bicicleta") { true }
        assertNull(memory.index("com.example.app1", true, true, true)); assertNotNull(memory.index("com.example.app0", true, true, true))
        val p = AppLearning()
        repeat(AppLearning.WORDS + 40) { i -> p.observeWord(chat, "termo" + ('a' + i / 26) + ('a' + i % 26)) { true } }
        assertEquals(AppLearning.WORDS, p.encode().lineSequence().count())
        assertEquals(p.encode(), AppLearning().apply { restore(p.encode()) }.encode())
    }
}
