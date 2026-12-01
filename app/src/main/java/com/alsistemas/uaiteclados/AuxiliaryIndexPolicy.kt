package com.alsistemas.uaiteclados

/** Bounded auxiliary vocabulary; the full Uai lexicon is never reduced. */
internal object AuxiliaryIndexPolicy {
    const val MAX_TERMS = 12000
    fun termLimit(lowRam: Boolean, memoryClassMb: Int): Int = when {
        lowRam || memoryClassMb <= 64 -> 0
        memoryClassMb <= 128 -> 6000
        else -> MAX_TERMS
    }

    fun selectTerms(dictionary: List<LexiconIndex.Entry>, maxTerms: Int): Map<String, Long> {
        val limit = maxTerms.coerceIn(0, MAX_TERMS)
        if (limit == 0) return emptyMap()
        // Rank only eligible corpus entries. Editorial-only terms stay in the Uai engine.
        val ranked = dictionary.filter { entry ->
            (entry.frequency ?: 0) > 0 && entry.folded.length in 4..18 && entry.folded.all { it in 'a'..'z' }
        }.sortedBy { it.rank }
        val terms = LinkedHashMap<String, Long>(limit)
        for (entry in ranked) {
            val frequency = entry.frequency ?: continue
            val old = terms[entry.folded]
            if (old != null) {
                if (frequency > old) terms[entry.folded] = frequency
            } else if (terms.size < limit) {
                terms[entry.folded] = frequency
            }
            // Lexicon ranks follow decreasing corpus frequency, so subsequent forms
            // cannot improve the selected terms in production.
            if (terms.size == limit) break
        }
        return terms
    }
}
