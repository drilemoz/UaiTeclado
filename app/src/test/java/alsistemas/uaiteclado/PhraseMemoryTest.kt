package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class PhraseMemoryTest : LexiconTestBase() {
    private val example = "Uma descrição de 300 caracteres pro GitHub sem falar tecnologia"
    private fun train(memory: PhraseMemory, times: Int = 3, text: String = example) {
        repeat(times) {
            val words = text.split(' ')
            words.indices.forEach { i -> memory.observe(words.take(i + 1).takeLast(PhraseMemory.MAX_WORDS)) }
        }
    }
    private fun suggest(memory: PhraseMemory, before: String) = memory.index().suggest(PhraseMemory.query(before)!!)
    @Test fun learnsRealExampleWithNumbersAndUnknownTerms() {
        val memory = PhraseMemory(); train(memory, 2)
        assertTrue(suggest(memory,"Uma descrição de ").isEmpty())
        train(memory,1)
        assertEquals("300 caracteres pro GitHub sem falar tecnologia", suggest(memory,"Uma descrição de ").first())
        assertTrue(suggest(memory,"Uma descrição de 300 ").any { it.startsWith("caracteres") })
        assertEquals("sem falar tecnologia", suggest(memory,"Uma descrição de 300 caracteres pro GitHub ").first())
        assertEquals("GitHub sem falar tecnologia", suggest(memory,"300 caracteres pro Git").first())
    }
    @Test fun longestContextWinsAndTypedAccentsArePreserved() {
        val memory = PhraseMemory()
        train(memory,10,"quero uma descrição curta")
        train(memory,3,"preciso de uma descrição longa")
        assertEquals("descrição longa", suggest(memory,"preciso de uma ").first())
        assertTrue(suggest(memory,"preciso de uma dés").isEmpty())
    }
    @Test fun persistedAndDeleted() {
        val memory = PhraseMemory(); train(memory)
        val restored = PhraseMemory().apply { restore(memory.encode()) }
        assertEquals(memory.entries(), restored.entries())
        assertEquals("sem falar tecnologia", suggest(restored,"caracteres pro GitHub ").first())
        assertTrue(restored.remove("GitHub sem falar tecnologia"))
        assertFalse(suggest(restored,"caracteres pro GitHub ").contains("sem falar tecnologia"))
        restored.clear(); assertTrue(restored.entries().isEmpty())
    }
    @Test fun boundsAndInvalidRecords() {
        val memory = PhraseMemory()
        assertFalse(memory.observe(listOf("minha", "senha", "abc")))
        assertFalse(memory.observe(listOf("meu", "numero", "123456")))
        assertFalse(memory.observe(listOf("envie", "para", "a@b.com")))
        assertNull(PhraseMemory.query("minha senha "))
        assertNull(PhraseMemory.query("meu numero 123456"))
        assertNull(PhraseMemory.query("acesse meu site.com"))
        repeat(PhraseMemory.LIMIT + 100) { memory.observe(listOf("uma", "termo" + ('a' + it / 1000), (it % 1000).toString())) }
        assertEquals(PhraseMemory.LIMIT, memory.entries().size)
        val restored = PhraseMemory().apply { restore("uma senha teste\t3\ntexto inválido 9999\t5\ntexto válido aqui\t3") }
        assertEquals(1,restored.entries().size)
    }
    @Test fun numericPrefix() {
        val memory = PhraseMemory(); train(memory)
        val q = PhraseMemory.query("Uma descrição de 30")!!
        val context = KeyboardLogic.SuggestionContext(q.prefix, emptyList(), phrase = q, phraseOnly = true)
        val result = SuggestionPipeline.compute(SuggestionRequest(context,KeyboardLogic.suggestionCacheEpoch(),null,null,null,null,memory.index()))
        assertTrue(result.words.contains("300 caracteres pro GitHub sem falar tecnologia")); assertTrue(result.linguistic.isEmpty())
    }

    @Test fun cachedIndexPreservesRankingAndSnapshotIsolation() {
        val memory = PhraseMemory()
        train(memory, 4, "quero uma descrição curta")
        train(memory, 4, "quero uma descrição longa")
        val index = memory.index()
        val query = PhraseMemory.query("quero uma ")!!
        val before = index.suggest(query)
        assertEquals("descrição longa", before.first { it.contains(' ') })
        train(memory, 5, "quero uma descrição curta")
        assertEquals(before, index.suggest(query))
        assertEquals("descrição curta", memory.index().suggest(query).first { it.contains(' ') })
    }
    @Test fun feedbackUsesFilteredPredictionsAndExplicitExpandedChoice() {
        val memory = PhraseMemory().apply { restore("vou comprar bateria\t4\nvou comprar bicicleta\t4\nvou comprar desconhecida\t30\nvou comprar carro\t4\nvou comprar roupa\t4") }
        val q = PhraseMemory.Query(listOf("vou", "comprar"), "")
        val known: (String) -> Boolean = { it != "desconhecida" }
        val shown = memory.index().suggest(q, known)
        assertEquals(listOf("roupa", "carro", "bicicleta"), shown)
        // The selected expansion is explicit evidence; other unshown completions are not.
        assertTrue(memory.feedback(q, "bicicleta", listOf("roupa"), known))
        val counts = memory.entries().associate { it.text to it.count }
        assertEquals(5, counts["vou comprar bicicleta"])
        assertEquals(3, counts["vou comprar roupa"])
        assertEquals(4, counts["vou comprar carro"])
        assertEquals(4, counts["vou comprar bateria"])
        assertEquals(30, counts["vou comprar desconhecida"])
        assertFalse(memory.feedback(q, "desconhecida", listOf("desconhecida"), known))
    }
    @Test fun phraseEligibilityIncludesExactComplementaryTermsButNotUnknownOrMisspelledWords() {
        for (word in listOf("caracteres", "pro", "GitHub", "sem", "300"))
            assertTrue(word, SuggestionPipeline.knownForPhrasePrediction(word))
        for (word in listOf("Zorvexina", "refatoracao", "senha", "nao"))
            assertFalse(word, SuggestionPipeline.knownForPhrasePrediction(word))
    }
}
