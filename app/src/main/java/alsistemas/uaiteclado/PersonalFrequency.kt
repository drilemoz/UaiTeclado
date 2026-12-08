package alsistemas.uaiteclado

/** Local, bounded counts of single known words. Last-use order, without timestamps or identifiers. */
internal class PersonalFrequency(private val capacity: Int = LIMIT) {
    private val counts = LinkedHashMap<String, Int>()
    private var cached: Index? = null
    private var lastObserved: String? = null
    val size get() = counts.size

    fun observe(text: String, known: (String) -> Boolean): Boolean {
        val word = normalize(text) ?: return false
        if (!known(word)) return false
        val previous = counts[word] ?: 0
        if (previous == MAX_COUNT && lastObserved == word) return false
        counts.remove(word)
        val evicted = if (counts.size >= capacity) AdaptiveRetention.evictOldestWeakest(counts) { it } else null
        val next = (previous + 1).coerceAtMost(MAX_COUNT)
        counts[word] = next
        lastObserved = word
        // Unconfirmed counts cannot influence ranking; a confirmed eviction can.
        if (next >= MIN_COUNT || (evicted ?: 0) >= MIN_COUNT) cached = null
        return true
    }
    fun observeChoice(prefix: String, chosen: String, offered: List<String>, known: (String) -> Boolean): Boolean {
        val target = normalize(chosen) ?: return false
        if (!known(target)) return false
        var changed = observe(target, known)
        val raw = normalize(prefix) ?: return changed
        val folded = WordForms.fold(raw)
        if (!WordForms.fold(target).startsWith(folded)) return changed
        for (other in offered.take(13).mapNotNull(::normalize).distinct()) {
            if (other == target || other == raw || !known(other) ||
                WordForms.fold(other) == folded || !WordForms.fold(other).startsWith(folded)) continue
            val count = counts[other] ?: continue
            if (count < MIN_COUNT) continue
            counts[other] = count - 1
            cached = null
            changed = true
        }
        return changed
    }
    fun clear() { counts.clear(); cached = null; lastObserved = null }
    fun encode() = buildString {
        for ((word, count) in counts) {
            if (isNotEmpty()) append('\n')
            append(word).append('\t').append(count)
        }
    }
    fun restore(data: String) {
        clear()
        if (data.length > capacity * 40) return
        data.lineSequence().take(capacity).forEach { line ->
            val parts = line.split('\t')
            if (parts.size == 2) {
                val word = normalize(parts[0])
                val count = parts[1].toIntOrNull()
                if (word != null && count != null && count in 1..MAX_COUNT && word == parts[0]) counts[word] = count
            }
        }
        lastObserved = counts.keys.lastOrNull()
    }
    fun index(): Index = cached ?: Index(counts.filterValues { it >= MIN_COUNT }).also { cached = it }

    class Index(private val counts: Map<String, Int>) {
        private data class Candidate(val word: String, val folded: String, val count: Int)
        private val recency by lazy { counts.keys.withIndex().associate { it.value to it.index } }
        // Lazy immutable index; built on the suggestion worker in production.
        private val buckets by lazy {
            counts.entries.asSequence().filter { it.value >= MIN_COUNT }.map {
                Candidate(it.key, WordForms.fold(it.key), it.value)
            }.groupBy { it.folded.take(2) }
        }
        /** Keep the typed token, first linguistic alternative and manual dictionary priority. */
        fun rank(context: KeyboardLogic.SuggestionContext, base: List<String>, personal: List<String>, known: (String) -> Boolean = { true }): List<String> {
            if (context.personalOnly || context.clause != null) return base
            val prefix = context.prefix
            if (prefix.isEmpty()) {
                // Only reorder existing contextual predictions, never inject an unrelated word.
                return if (context.previous.isEmpty()) base else base.sortedWith(compareByDescending<String> { if (known(it)) score(it) else 0 })
            }
            if (prefix.length !in 2..32 || personal.isNotEmpty() || WordForms.allUppercase(prefix)) return base
            val lower = WordForms.canonical(prefix.lowercase(WordForms.locale))
            val folded = WordForms.fold(lower)
            val first = base.getOrNull(1)
            val second = base.getOrNull(2)
            if (second != null) {
                val secondFolded = WordForms.fold(second)
                if (second.any { !it.isLetter() } || !secondFolded.startsWith(folded) || secondFolded == folded) return base
            }
            val existing = base.map { WordForms.canonical(it.lowercase(WordForms.locale)) }.toSet()
            // Unicode folding may yield fewer than two characters.
            val candidates = if (folded.length >= 2) buckets[folded.take(2)].orEmpty().asSequence()
                else buckets.values.asSequence().flatten()
            var winner: Candidate? = null
            for (entry in candidates) {
                SuggestionCancellation.checkpoint()
                if (entry.word in existing || !entry.folded.startsWith(folded) || entry.word == lower ||
                    !WordForms.preservesTypedAccents(entry.word, lower, folded) || !known(entry.word)) continue
                val old = winner
                if (old == null || entry.count > old.count || (entry.count == old.count && score(entry.word) > score(old.word))) winner = entry
            }
            val best = winner?.word
            val candidate = best?.let { if (prefix.first().isUpperCase()) it.replaceFirstChar(Char::uppercaseChar) else it }
            val selected = listOfNotNull(second, candidate).maxByOrNull { score(it) }
            if (selected == null || score(selected) == 0) return base
            return (listOf(prefix) + listOfNotNull(first, selected)).distinct().take(3)
        }
        // Frequency wins; last-use order resolves ties, even after restore.
        private fun score(word: String): Int {
            val key = WordForms.canonical(word.lowercase(WordForms.locale))
            val count = counts[key]?.takeIf { it >= MIN_COUNT } ?: return 0
            return count * (LIMIT + 1) + (recency[key] ?: 0)
        }
    }
    companion object {
        const val LIMIT = 3000
        const val MAX_COUNT = 100
        const val MIN_COUNT = 3
        private val shape = Regex("[\\p{L}]{2,32}")
        private fun normalize(text: String): String? {
            if (text.length !in 2..32 || WordForms.allUppercase(text)) return null
            val word = WordForms.canonical(text.lowercase(WordForms.locale))
            return word.takeIf { shape.matches(it) }
        }
    }
}
