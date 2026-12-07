package alsistemas.uaiteclado

import java.io.IOException
import java.io.Reader

/** Asset I/O and index construction occur once on the lexicon worker, never at a keystroke. */
internal object BundledLexicons {
    private val protectedFiles = listOf("tecnologia.txt", "futebol.txt", "nomes.txt", "siglas.txt")
    private val ordinaryFiles = listOf("complementar.txt", "energia-ciclismo.txt", "cotidiano.txt", "regionalismos.txt", "uso-geral.txt")
    private val gate = LexiconLoadGate()
    private val nationalGate = LexiconLoadGate()
    @Volatile var ready = false
        private set

    private val term = Regex("[\\p{L}][\\p{L}\\p{M} ]{1,79}")
    private val baseWord = Regex("[a-záàâãéêíóôõúüç]{1,32}")
    private fun readLines(name: String, open: (String) -> Reader): List<String> =
        open("lexicon/$name").buffered().useLines { lines ->
            val result = lines.take(20001).map(String::trim).filter { it.isNotEmpty() && !it.startsWith('#') }.toList()
            if (result.isEmpty() || result.size > 20000 || result.any { it.length > 256 }) throw IOException("Arquivo inválido: $name")
            result
        }
    private fun requireData(ok: Boolean, name: String) { if (!ok) throw IOException("Dados inválidos: $name") }

    fun ensure(open: (String) -> Reader): Int = gate.ensure {
        val base = readLines("portugues-base.txt", open).distinct()
        requireData(base.size >= 500 && base.all(baseWord::matches), "portugues-base.txt")
        val names = protectedFiles.flatMap { readLines(it, open) }
        val words = ordinaryFiles.flatMap { readLines(it, open) }
        requireData((names + words).all(term::matches), "vocabulário complementar")
        val vocabulary = VocabularyLexicon.Index(names, words)
        requireData(vocabulary.size >= 600, "vocabulário complementar")
        val cities = readLines("municipios-iniciais.txt", open).distinct()
        requireData(cities.size >= 200 && cities.all { it.length in 2..80 && it.all { c -> c.isLetter() || c in " -'’" } }, "municipios-iniciais.txt")
        val cityIndex = CityLexicon.Index(cities)
        val corrections = CorrectionLexicon.parse(readLines("correcoes.tsv", open))
        val contexts = ContextWords.prepare(readLines("contextos.tsv", open))
        requireData(contexts.count >= 444, "contextos.tsv")
        val baseIndex = LexiconIndex.prepareBase(base)
        val glideIndex = GlideWords.Index(base + words)
        // All mandatory files parsed and indexes built before publishing anything.
        LexiconIndex.installBase(base, baseIndex)
        KeyboardLogic.installEditorialDictionary(baseIndex)
        VocabularyLexicon.install(vocabulary)
        GlideWords.install(glideIndex)
        CityLexicon.installSeed(cities, cityIndex)
        CorrectionLexicon.install(corrections)
        ContextWords.install(contexts)
        ready = true
        KeyboardLogic.clearSuggestionCache()
        base.size + vocabulary.size + cities.size
    }

    fun ensureNational(open: () -> Reader): Int = nationalGate.ensure { open().use(CityLexicon::install) }
}

/** Independent lexical tables; grammatical rules remain in the correction engine. */
internal object CorrectionLexicon {
    internal data class Tables(val commonCorrections: Map<String, String>, val accents: Map<String, String>,
        val typos: Map<String, String>, val abbreviations: Map<String, String>)
    @Volatile private var tables = Tables(emptyMap(), emptyMap(), emptyMap(), emptyMap())
    val commonCorrections get() = tables.commonCorrections
    val accents get() = tables.accents
    val typos get() = tables.typos
    val abbreviations get() = tables.abbreviations
    fun parse(lines: List<String>): Tables {
        val groups = listOf("sugestao", "acento", "ortografia", "abreviacao").associateWith { linkedMapOf<String, String>() }
        val word = Regex("[\\p{L}\\p{M}]{1,32}")
        val replacement = Regex("[\\p{L}\\p{M}]+(?: [\\p{L}\\p{M}]+)*")
        for (line in lines) {
            val fields = line.split('\t')
            if (fields.size != 3 || !word.matches(fields[1]) || fields[2].length > 80 || !replacement.matches(fields[2]))
                throw IOException("Linha de correção inválida")
            val group = groups[fields[0]] ?: throw IOException("Categoria de correção inválida")
            group[fields[1]] = fields[2]
        }
        if (groups.values.any { it.isEmpty() }) throw IOException("Tabela de correções incompleta")
        return Tables(groups.getValue("sugestao").toMap(), groups.getValue("acento").toMap(),
            groups.getValue("ortografia").toMap(), groups.getValue("abreviacao").toMap())
    }
    fun install(value: Tables) { tables = value }
}
