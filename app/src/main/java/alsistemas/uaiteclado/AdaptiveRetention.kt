package alsistemas.uaiteclado

/** Insertion order is last-use order, persisted without dates or identifiers. */
internal object AdaptiveRetention {
    /** Consider the oldest half, evict its least-used record (oldest on ties).
     * Recent newcomers have time to accumulate evidence; old frequent records
     * survive occasional words but can be displaced as the vocabulary changes.
     * At capacity the scan is bounded, allocation-free and stops at count one.
     */
    fun <K, V> evictOldestWeakest(records: LinkedHashMap<K, V>, count: (V) -> Int): V? {
        if (records.isEmpty()) return null
        val iterator = records.entries.iterator()
        val window = (records.size + 1) / 2
        val first = iterator.next()
        var victim = first.key
        var weakest = count(first.value)
        var visited = 1
        while (weakest > 1 && visited < window && iterator.hasNext()) {
            val entry = iterator.next()
            val strength = count(entry.value)
            if (strength < weakest) { victim = entry.key; weakest = strength }
            visited++
        }
        return records.remove(victim)
    }
}
