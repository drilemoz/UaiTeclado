package alsistemas.uaiteclado

import java.io.IOException

/** Editorial Brazilian Portuguese combinations, loaded once by the lexicon worker. */
internal object ContextWords {
    internal class Snapshot(val count: Int, val model: EditorialBigramIndex)
    @Volatile private var snapshot = Snapshot(0, EditorialBigramIndex(emptyMap()))
    private val context = Regex("[\\p{L}\\p{M}]+(?: [\\p{L}\\p{M}]+){0,2}")
    private val word = Regex("[\\p{L}\\p{M}]{1,32}")

    /** Build and validate before publication; preserve the original row and candidate order. */
    internal fun prepare(lines: List<String>): Snapshot {
        if (lines.isEmpty() || lines.size > 20000) throw IOException("Tabela de contextos inválida")
        val rules = linkedMapOf<String, List<String>>()
        for (line in lines) {
            val fields = line.split('\t')
            val key = fields.first()
            if (fields.size !in 2..9 || key.length > 96 || !context.matches(key) ||
                key != key.lowercase(WordForms.locale) || fields.drop(1).any { !word.matches(it) } ||
                rules.containsKey(key)) throw IOException("Linha de contexto inválida ou duplicada")
            rules[key] = fields.drop(1)
        }
        return Snapshot(rules.size, EditorialBigramIndex(rules))
    }
    internal fun install(value: Snapshot) { snapshot = value }
    internal val count: Int get() = snapshot.count
    internal val inferredCount: Int get() = snapshot.model.inferredCount
    fun predict(previous: List<String>, prefix: String): List<String> = snapshot.model.predict(previous, prefix)
}
