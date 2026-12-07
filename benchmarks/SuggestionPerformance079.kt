package alsistemas.uaiteclado

import java.io.File

/** JVM benchmark, same assets and query sequence for both releases; no device claims. */
fun main() {
    val assets = File("app/src/main/assets")
    check(BundledLexicons.ensure { File(assets, it).reader(Charsets.UTF_8) } > 0)
    val dictionary = LexiconIndex.fallbackDictionary
    val prefixes = listOf("a", "c", "e", "p", "r", "s", "t", "ca", "co", "re", "pro", "ação", "avó", "é", "m", "bi")
    val queries = listOf("c", "co", "com", "comp", "comput", "computdaor", "bicicelta", "xqzptk", "tecnolgoia", "reconhec", "nao", "ação", "bom", "b", "bi", "bicic")
    fun measure(label: String, repetitions: Int, reset: () -> Unit = {}, op: (Int) -> Int) {
        val samples = LongArray(7)
        var hash = 0
        repeat(11) { round ->
            reset()
            var checksum = 0
            val start = System.nanoTime()
            repeat(repetitions) { checksum = checksum * 31 + op(it) }
            val time = System.nanoTime() - start
            if (round >= 4) samples[round - 4] = time
            hash = checksum
        }
        println("$label: ${samples.sorted()[3] / repetitions.toDouble()} ns/op; checksum=$hash")
    }
    measure("prefix", 16000) {
        val raw = prefixes[it % prefixes.size]
        SuggestionRanking.prefixes(dictionary, raw, WordForms.fold(raw)).hashCode()
    }
    fun query(i: Int): Int {
        val context = KeyboardLogic.SuggestionContext(queries[i % queries.size], listOf("eu", "vou"))
        return SuggestionPipeline.compute(SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null)).hashCode()
    }
    measure("pipeline cache quente", 16000, { queries.indices.forEach { query(it) } }) { query(it) }
    measure("pipeline cache frio", 320, {}) { KeyboardLogic.clearSuggestionCache(); query(it) }
}
