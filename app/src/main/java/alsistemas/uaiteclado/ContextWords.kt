package alsistemas.uaiteclado

import java.io.IOException

/** Editorial Brazilian Portuguese combinations, loaded once by the lexicon worker. */
internal object ContextWords {
    internal class Snapshot(val count: Int, val model: EditorialBigramIndex)
    @Volatile private var snapshot = Snapshot(0, EditorialBigramIndex(emptyMap()))
    private val context = Regex("[\\p{L}\\p{M}]+(?: [\\p{L}\\p{M}]+){0,2}")
    private val word = Regex("[\\p{L}\\p{M}]{1,32}")

    private val continuation = Regex("[\\p{L}\\p{M}]{1,32}(?: [\\p{L}\\p{M}]{1,32}){1,2}")

    /** Build and validate before publication; preserve the original row and candidate order. */
    internal fun prepare(lines: List<String>): Snapshot {
        if (lines.isEmpty() || lines.size > 20000) throw IOException("Tabela de contextos inválida")
        val rules = linkedMapOf<String, List<String>>()
        val phrases = linkedMapOf<String, List<String>>()
        // Reuse equal candidate strings across rules; the temporary pool is released
        // after preparation and never includes typed or learned user text.
        val pool = HashMap<String, String>()
        fun shared(value: String): String = pool.getOrPut(value) { value }
        for (line in lines) {
            val fields = line.split('\t')
            val key = fields.first()
            if (fields.size !in 2..9 || key.length > 96 || !context.matches(key) ||
                key != key.lowercase(WordForms.locale) || fields.drop(1).any { if (it.startsWith('+')) !continuation.matches(it.drop(1)) else !word.matches(it) } ||
                rules.containsKey(key)) throw IOException("Linha de contexto inválida ou duplicada")
            val candidates = fields.drop(1)
            val singles = candidates.filterNot { it.startsWith('+') }
            if (singles.isEmpty()) throw IOException("Contexto sem candidato individual")
            rules[key] = singles.map(::shared)
            val tails = candidates.filter { it.startsWith('+') }.map { it.drop(1) }
            if (tails.isNotEmpty()) {
                if (tails.size != tails.distinct().size) throw IOException("Continuação duplicada")
                phrases[key] = tails.map(::shared)
            }
        }
        return Snapshot(rules.size, EditorialBigramIndex(rules, phrases))
    }
    internal fun install(value: Snapshot) { snapshot = value }
    internal val count: Int get() = snapshot.count
    internal val inferredCount: Int get() = snapshot.model.inferredCount
    fun predictPhrases(previous: List<String>, prefix: String): List<String> = snapshot.model.predictPhrases(previous, prefix)
    fun expandedNext(previous: List<String>): List<String> = snapshot.model.expandedNext(previous)
    fun predict(previous: List<String>, prefix: String): List<String> = snapshot.model.predict(previous, prefix)
}
