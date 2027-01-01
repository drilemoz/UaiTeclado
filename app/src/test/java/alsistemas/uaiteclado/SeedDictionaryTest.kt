package alsistemas.uaiteclado

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class SeedDictionaryTest {
    private val bundled = File("src/main/assets/alsistemas/dicionario-inicial.txt").readText()

    @Test fun bundledListLoadsCompletelyAndOnlyOnce() {
        val logic = PersonalDictionaryLogic()
        val first = logic.importList(bundled)
        assertTrue(first.rejected.isEmpty())
        assertTrue(first.added > 500)
        assertEquals(0, logic.importList(bundled).added)
        assertTrue(logic.entries().any { it.text == "Lagoa da Prata" })
    }
    @Test fun personalTermsDoNotHideALearnedPhrase() {
        val logic = PersonalDictionaryLogic().apply { importList("legenda") }
        val memory = PhraseMemory()
        repeat(3) { memory.observe(listOf("uma", "legendinha", "bem", "curta")) }
        val context = KeyboardLogic.SuggestionContext("leg", listOf("uma"), phrase = PhraseMemory.query("uma leg"))
        val words = SuggestionPipeline.compute(SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(),
            logic.suggestionIndex(), null, null, null, memory.index())).words
        assertTrue(words.toString(), "legenda" in words)
        assertTrue(words.toString(), words.any { it.startsWith("legendinha") })
    }
}
