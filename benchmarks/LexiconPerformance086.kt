package alsistemas.uaiteclado

import java.io.File
import java.util.IdentityHashMap

/** Same corpus and query order for baseline and candidate; JVM only. */
fun main() {
    val assets = File("app/src/main/assets/lexicon")
    val lines = File(assets, "contextos.tsv").readLines().map(String::trim).filter { it.isNotEmpty() && !it.startsWith('#') }
    val model = ContextWords.prepare(lines).model
    fun field(name: String): Any = model.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(model)
    val identity = IdentityHashMap<String, Boolean>()
    var references = 0
    for (name in listOf("rules", "phrases")) {
        @Suppress("UNCHECKED_CAST") val table = field(name) as Map<String, List<String>>
        for (list in table.values) for (word in list) { references++; identity[word] = true }
    }
    println("aliases=${(field("aliases") as Map<*, *>).size}; references=$references; distinctStringObjects=${identity.size}")
    val synthetic = EditorialBigramIndex(linkedMapOf("avó" to listOf("boa"), "avô" to listOf("bom"),
        "ação" to listOf("rápida"), "sabia" to listOf("disso"), "sábia" to listOf("mulher"), "está" to listOf("bem")),
        mapOf("sábia" to listOf("mulher inteligente"), "ação" to listOf("muito rápida")))
    check(synthetic.predict(listOf("avo"), "").isEmpty())
    check(synthetic.predict(listOf("acao"), "") == listOf("rápida"))
    check(synthetic.predict(listOf("esta"), "").isEmpty())
    check(synthetic.predict(listOf("sabia"), "") == listOf("disso"))
    check(synthetic.predictPhrases(listOf("sabia"), "").isEmpty())
    check(synthetic.predictPhrases(listOf("acao"), "m") == listOf("muito rápida"))
    check(BundledLexicons.ensure { File(assets.parentFile, it).reader() } > 0)
    var hash = 1
    for (line in lines) {
        val fields = line.split('\t'); val key = fields[0]
        for (form in listOf(key, WordForms.fold(key))) {
            val previous = form.split(' ')
            for (prefix in listOf("", "a", "á", "de", "p", "c")) {
                hash = 31 * hash + model.predict(previous, prefix).hashCode()
                hash = 31 * hash + model.predictPhrases(previous, prefix).hashCode()
            }
            hash = 31 * hash + model.expandedNext(previous).hashCode()
        }
    }
    val prefixes = listOf("a", "ca", "sa", "sã", "SÃO", "São", "gith", "git", "ÁG", "uber", "Igua", "te", "TEC", "co", "Cor", "energia", "pão", "bicic")
    for (prefix in prefixes) for (known in listOf(false, true)) {
        hash = 31 * hash + CityLexicon.suggest(prefix, known).hashCode()
        hash = 31 * hash + VocabularyLexicon.suggest(prefix, known).hashCode()
    }
    val auxPrefixes = linkedSetOf<String>()
    for (name in listOf("municipios-iniciais.txt", "tecnologia.txt", "futebol.txt", "nomes.txt", "siglas.txt", "complementar.txt", "energia-ciclismo.txt", "cotidiano.txt", "regionalismos.txt", "uso-geral.txt")) {
        for (line in File(assets, name).readLines().filter { it.isNotBlank() && !it.startsWith('#') }) {
            val word = line.substringBefore(' ')
            for (n in 2..minOf(6, word.length)) {
                val p = word.take(n)
                auxPrefixes.add(p); auxPrefixes.add(WordForms.fold(p)); auxPrefixes.add(p.uppercase(WordForms.locale))
            }
        }
    }
    for (prefix in auxPrefixes) for (known in listOf(false, true)) {
        hash = 31 * hash + CityLexicon.suggest(prefix, known).hashCode()
        hash = 31 * hash + VocabularyLexicon.suggest(prefix, known).hashCode()
    }
    val oversized = buildString {
        repeat(50001) { n ->
            var value = n
            repeat(4) { append('a' + value % 26); value /= 26 }
            append("\t1\n")
        }
    }
    check(LexiconIndex.load(oversized.reader(), 1) == null)
    val frequency = LexiconIndex.load("banana\t2\nabacate\t3\nbanana\t5\nágua\t3\n".reader(), 3)!!
    hash = 31 * hash + frequency.hashCode()
    check(frequency.first { it.word == "banana" }.rank == 0)
    check(frequency.first { it.word == "abacate" }.rank == 1)
    println("equivalenceChecksum=$hash; contexts=${lines.size}; auxiliaryPrefixes=${auxPrefixes.size}")
    fun measure(label: String, repetitions: Int, action: (Int) -> Int) {
        val samples = LongArray(5); var checksum = 0
        repeat(8) { round ->
            val start = System.nanoTime(); var sum = 0
            repeat(repetitions) { sum = 31 * sum + action(it) }
            val elapsed = System.nanoTime() - start
            if (round >= 3) samples[round - 3] = elapsed
            checksum = sum
        }
        println("$label: ${samples.sorted()[2] / repetitions.toDouble()} ns/op; checksum=$checksum")
    }
    measure("context prepare", 12) { ContextWords.prepare(lines).count }
    measure("auxiliary suggestions", 18000) {
        val prefix = prefixes[it % prefixes.size]
        CityLexicon.suggest(prefix, false).hashCode() * 31 + VocabularyLexicon.suggest(prefix, false).hashCode()
    }
}
