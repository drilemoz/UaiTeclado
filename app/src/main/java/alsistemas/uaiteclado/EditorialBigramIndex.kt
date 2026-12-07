package alsistemas.uaiteclado

/** Immutable editorial backoff. Weights are rule ranks, not measured corpus frequencies. */
internal class EditorialBigramIndex(private val rules: Map<String, List<String>>) {
    private val aliases = rules.keys.groupBy(WordForms::fold).filterValues { it.size == 1 }
        .mapValues { (_, keys) -> rules.getValue(keys.single()) }
    // A valid unaccented spelling must not be treated as an accented word without context.
    private val ambiguousAliases = setOf("esta", "e", "tem", "vem", "pais", "nos", "avo", "avos", "da", "por", "pode", "la", "as", "a", "o", "so", "sai")
    private fun lookup(key: String): List<String> = rules[key]
        ?: if (key == WordForms.fold(key) && key !in ambiguousAliases) aliases[key].orEmpty() else emptyList()

    private data class Evidence(var contexts: Int = 0, var weight: Int = 0)
    private val inferred: Map<String, List<String>> = buildMap {
        val votes = linkedMapOf<String, MutableMap<String, Evidence>>()
        for ((context, words) in rules) {
            val parts = context.split(' ')
            if (parts.size != 2) continue
            val byWord = votes.getOrPut(parts.last()) { linkedMapOf() }
            words.distinct().forEachIndexed { rank, word ->
                val evidence = byWord.getOrPut(word) { Evidence() }
                evidence.contexts++
                evidence.weight += (3 - rank).coerceAtLeast(1)
            }
        }
        for ((last, byWord) in votes) {
            // Require agreement from at least two distinct editorial contexts.
            val ranked = byWord.entries.filter { it.value.contexts >= 2 }
                .sortedWith(compareByDescending<Map.Entry<String, Evidence>> { it.value.weight }
                    .thenByDescending { it.value.contexts }.thenBy { it.key })
                .map { it.key }.take(8)
            if (ranked.isNotEmpty()) put(last, ranked)
        }
    }
    internal val inferredCount get() = inferred.size

    fun predict(previous: List<String>, prefix: String): List<String> {
        val last = previous.lastOrNull() ?: return emptyList()
        val specific = if (previous.size >= 3) lookup(previous.takeLast(3).joinToString(" ")) else emptyList()
        val pair = if (previous.size >= 2) lookup(previous.takeLast(2).joinToString(" ")) else emptyList()
        val general = lookup(last)
        val fallback = inferred[last].orEmpty()
        // Preserve explicit editorial ordering. Inferred words fill only unserved cases.
        if (prefix.isEmpty()) return specific.ifEmpty { pair.ifEmpty { general.ifEmpty { fallback } } }.take(3)
        val lower = WordForms.canonical(prefix.lowercase(WordForms.locale))
        val normalized = WordForms.fold(lower)
        fun matches(word: String): Boolean = WordForms.fold(word).startsWith(normalized) &&
            WordForms.preservesTypedAccents(WordForms.canonical(word.lowercase(WordForms.locale)), lower, normalized)
        // Reject incompatible accents before deciding whether inferred fallback is needed.
        val explicit = (specific + pair + general).distinct().filter(::matches)
        return explicit.ifEmpty { fallback.filter(::matches) }
    }
}
