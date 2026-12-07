package alsistemas.uaiteclado

import java.io.File
import java.text.Normalizer
import org.junit.Assert.*
import org.junit.Test

class EditorialPhrases081Test : LexiconTestBase() {
    @Test fun expandedModalAndNegativeContexts() {
        assertEquals(5135, ContextWords.count)
        assertEquals(listOf("uma bicicleta", "um celular", "pão fresco"), ContextWords.predictPhrases(listOf("eu", "deveria", "comprar"), ""))
        assertEquals(listOf("de bicicleta", "de ônibus", "com calma"), ContextWords.predictPhrases(listOf("não", "consigo", "viajar"), ""))
        assertEquals(listOf("de bicicleta", "de ônibus", "com calma"), ContextWords.predictPhrases(listOf("nao", "consigo", "viajar"), ""))
        assertEquals(listOf("de", "com"), ContextWords.predict(listOf("não", "consigo", "viajar"), ""))
    }
    @Test fun newVerbsAndComplementPrefixes() {
        val previous = listOf("você", "precisa", "sincronizar")
        assertEquals(listOf("os arquivos", "os contatos", "os dados"), ContextWords.predictPhrases(previous, ""))
        assertEquals(listOf("Os arquivos", "Os contatos", "Os dados"), ContextWords.predictPhrases(previous, "O"))
        assertTrue(ContextWords.predictPhrases(previous, "ós").isEmpty())
        assertTrue(ContextWords.predictPhrases(previous, "zz").isEmpty())
        assertEquals(listOf("o pneu", "a bola", "o colchão"), ContextWords.predictPhrases(listOf("nós", "podemos", "inflar"), ""))
    }
    @Test fun manualPhrasesRemainSeparateFromAutomaticCorrection() {
        val context = KeyboardLogic.suggestionContext("você precisa sincronizar ")!!
        val req = SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null)
        val result = SuggestionPipeline.compute(req)
        assertTrue("os arquivos" in result.extra)
        assertTrue(result.words.all { ' ' !in it })
        assertTrue(result.automatic.none { ' ' in it })
        assertTrue((result.words + result.extra).size <= 13)
        assertEquals((result.words + result.extra).distinct(), result.words + result.extra)
        assertTrue(SuggestionPipeline.compute(req.copy(context = context.copy(personalOnly = true))).extra.isEmpty())
    }
    @Test fun allNewRowsAreReachableAndPreserveOrdering() {
        val root = generateSequence(File(System.getProperty("user.dir")).absoluteFile) { it.parentFile }
            .flatMap { sequenceOf(File(it, "app/src/main/assets"), File(it, "src/main/assets")) }
            .first { File(it, "lexicon/contextos.tsv").isFile }
        val lines = File(root, "lexicon/contextos.tsv").readLines()
        val marker = lines.indexOfFirst { it.startsWith("# 0.8.1:") }
        assertTrue(marker > 0)
        val earlier = lines.take(marker).filter { it.isNotBlank() && !it.startsWith('#') }
        val added = lines.drop(marker + 1).filter { it.isNotBlank() && !it.startsWith('#') }
        assertEquals(2850, earlier.size)
        assertEquals(2285, added.size)
        val keys = earlier.map { WordForms.fold(it.substringBefore('\t')) }.toMutableSet()
        for (line in added) {
            val fields = line.split('\t'); val key = fields.first(); val previous = key.split(' ')
            assertEquals(3, previous.size)
            assertTrue(keys.add(WordForms.fold(key)))
            assertEquals(line, Normalizer.normalize(line, Normalizer.Form.NFC))
            val singles = fields.drop(1).filterNot { it.startsWith('+') }
            val tails = fields.drop(1).filter { it.startsWith('+') }.map { it.drop(1) }
            assertEquals(singles, tails.map { it.substringBefore(' ') }.distinct())
            assertEquals(singles.take(3), ContextWords.predict(previous, ""))
            assertEquals(tails.take(3), ContextWords.predictPhrases(previous, ""))
        }
        assertEquals(ContextWords.prepare(earlier).model.inferredCount, ContextWords.inferredCount)
    }
}
