package alsistemas.uaiteclado

/** Immutable editorial backoff. Weights are rule ranks, not measured corpus frequencies. */
internal class EditorialBigramIndex(private val rules: Map<String, List<String>>,
    private val phrases: Map<String, List<String>> = emptyMap()) {
    // Only unique nontrivial folded aliases can ever be consulted. Direct
    // keys win even if they have no phrase; collisions must remain blocked.
    private val aliases: Map<String, String> = buildMap {
        val ambiguous = setOf("esta", "e", "tem", "vem", "pais", "nos", "avo", "avos", "da", "por", "pode", "la", "as", "a", "o", "so", "sai")
        val collisions = HashSet<String>()
        for (key in rules.keys) {
            val folded = WordForms.fold(key)
            if (folded == key || folded in rules || folded in ambiguous || folded in collisions) continue
            if (put(folded, key) != null) {
                remove(folded)
                collisions.add(folded)
            }
        }
    }
    private fun lookup(key: String, source: Map<String, List<String>> = rules): List<String> =
        source[key] ?: aliases[key]?.let(source::get).orEmpty()

    /** Phrase completions are explicit, bounded and never feed inferred word votes. */
    fun predictPhrases(previous: List<String>, prefix: String): List<String> {
        val lower = WordForms.canonical(prefix.lowercase(WordForms.locale))
        val folded = WordForms.fold(lower)
        for (n in minOf(3, previous.size) downTo 1) {
            val candidates = lookup(previous.takeLast(n).joinToString(" "), phrases)
                .asSequence().filter { tail ->
                    val first = WordForms.canonical(tail.substringBefore(' ').lowercase(WordForms.locale))
                    WordForms.fold(first).startsWith(folded) && WordForms.preservesTypedAccents(first, lower, folded)
                }.map { tail ->
                    when {
                        WordForms.allUppercase(prefix) -> tail.uppercase(WordForms.locale)
                        prefix.firstOrNull()?.isUpperCase() == true -> tail.replaceFirstChar(Char::uppercaseChar)
                        else -> tail
                    }
                }.distinct().take(3).toList()
            if (candidates.isNotEmpty()) return candidates
        }
        return emptyList()
    }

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

    /** Additional explicit words for the expanded menu only, in specificity order.
     * Inference remains a fallback when no explicit context exists. */
    fun expandedNext(previous: List<String>): List<String> {
        val last = previous.lastOrNull() ?: return emptyList()
        val explicit = (minOf(previous.size, 3) downTo 1).flatMap { n ->
            lookup(previous.takeLast(n).joinToString(" "))
        }.distinct()
        return explicit.ifEmpty { inferred[last].orEmpty() }.take(SuggestionRanking.CANDIDATE_LIMIT)
    }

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
