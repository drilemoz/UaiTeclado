package alsistemas.uaiteclado

/** Bounded local counts of adjacent known words, independent of autocorrection. */
internal class PersonalContext(private val capacity: Int = LIMIT) {
    private val counts = LinkedHashMap<Pair<String, String>, Int>()
    private var cached: Index? = null
    val size get() = counts.size

    fun observe(previous: String, next: String, known: (String) -> Boolean): Boolean {
        val a = normalize(previous) ?: return false
        val b = normalize(next) ?: return false
        if (!known(a) || !known(b)) return false
        return observeVerified(a, b)
    }
    private fun observeVerified(a: String, b: String): Boolean {
        val key = a to b
        val old = counts[key] ?: 0
        if (old == MAX_COUNT && counts.keys.lastOrNull() == key) return false
        counts.remove(key)
        val evicted = if (counts.size >= capacity) AdaptiveRetention.evictOldestWeakest(counts) { it } else null
        val next = (old + 1).coerceAtMost(MAX_COUNT)
        counts[key] = next
        // Ranking ignores unconfirmed pairs; confirmed last-use order resolves ties.
        if (next >= MIN_COUNT || (evicted ?: 0) >= MIN_COUNT) cached = null
        return true
    }
    /** Explicit choice: reinforce the accepted pair, reduce only offered competing learned pairs. */
    fun observeChoice(previous: String, next: String, offered: List<String>, known: (String) -> Boolean): Boolean {
        val a = normalize(previous) ?: return false
        val b = normalize(next) ?: return false
        if (!known(a) || !known(b)) return false
        var changed = observeVerified(a, b)
        offered.take(13).mapNotNull(::normalize).distinct().filter { it != b }.forEach { other ->
            val key = a to other
            val count = counts[key] ?: return@forEach
            // Only an established alternative can have influenced the displayed prediction.
            if (count >= MIN_COUNT) {
                counts[key] = count - 1
                cached = null
                changed = true
            }
        }
        return changed
    }
    fun clear() { counts.clear(); cached = null }
    fun encode() = buildString {
        for ((pair, count) in counts) {
            if (isNotEmpty()) append('\n')
            append(pair.first).append('\t').append(pair.second).append('\t').append(count)
        }
    }
    fun restore(data: String) {
        clear()
        if (data.length > capacity * 70) return
        data.lineSequence().take(capacity).forEach { line ->
            val p = line.split('\t')
            if (p.size == 3 && normalize(p[0]) == p[0] && normalize(p[1]) == p[1]) {
                val count = p[2].toIntOrNull()
                if (count != null && count in 1..MAX_COUNT) counts[p[0] to p[1]] = count
            }
        }
    }
    fun index(): Index = cached ?: Index(counts).also { cached = it }

    class Index(counts: Map<Pair<String, String>, Int>) {
        private val snapshot = counts.filterValues { it >= MIN_COUNT }
        // Sort each immutable bucket once; the query can stop after three valid matches.
        private val byPrevious by lazy {
            snapshot.entries.toList().asReversed().groupBy { it.key.first }
                .mapValues { (_, entries) -> entries.sortedWith(compareByDescending<Map.Entry<Pair<String, String>, Int>> { it.value }) }
        }
        fun rank(context: KeyboardLogic.SuggestionContext, base: List<String>, personal: List<String>, known: (String) -> Boolean): List<String> {
            if (context.personalOnly || context.clause != null || personal.isNotEmpty()) return base
            val previous = context.previous.lastOrNull()?.let(::normalize) ?: return base
            val prefix = context.prefix
            if (prefix.length > 32 || WordForms.allUppercase(prefix) || !known(previous)) return base
            val lower = WordForms.canonical(prefix.lowercase(WordForms.locale))
            val folded = WordForms.fold(lower)
            val matches = byPrevious[previous].orEmpty().asSequence()
                .filter { entry -> val word = entry.key.second
                    SuggestionCancellation.checkpoint()
                    word != lower && WordForms.fold(word).startsWith(folded) &&
                        WordForms.preservesTypedAccents(word, lower, folded) && known(word) }
                .take(3).toList()
            val candidates = matches.map { it.key.second }
            if (candidates.isEmpty()) return base
            if (prefix.isEmpty()) {
                // Weak local counts may promote one word; reserve a linguistic alternative
                // even when multiple strong personal candidates are available.
                val limit = if (matches.take(2).count { it.value >= STRONG_COUNT } >= 2) 2 else 1
                return if (base.isEmpty()) candidates.take(3)
                    else (candidates.take(limit) + base + candidates).distinct().take(3)
            }
            // Keep both slots if they are spelling/accents rather than completions.
            val protected = base.drop(1).filter { !WordForms.fold(it).startsWith(folded) || WordForms.fold(it) == folded }
            val cased = candidates.map { if (prefix.first().isUpperCase()) it.replaceFirstChar(Char::uppercaseChar) else it }
            // Strong local evidence may outrank ordinary completions, but never spelling corrections.
            val strong = matches.first().value >= STRONG_COUNT && lower !in CorrectionLexicon.typos
            val alternatives = if (strong) cased + base.drop(1) else base.drop(1).take(1) + cased + base.drop(1)
            return (listOf(prefix) + protected + alternatives).distinct().take(3)
        }
    }
    companion object {
        const val LIMIT = 1000
        const val MIN_COUNT = 3
        const val STRONG_COUNT = 5
        const val MAX_COUNT = 30
        private val shape = Regex("[\\p{L}]{1,32}")
        private fun normalize(text: String): String? {
            if (text.length !in 1..32 || WordForms.allUppercase(text)) return null
            return WordForms.canonical(text.lowercase(WordForms.locale)).takeIf { shape.matches(it) }
        }
    }
}
