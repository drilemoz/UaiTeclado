package alsistemas.uaiteclado

import alsistemas.uaiteclado.WordForms.fold

internal object LexiconIndex {
    // Ordem editorial aproximada de uso; nenhuma palavra vem do histórico do usuário.
    @Volatile private var words: List<String> = emptyList()


    data class Entry(val word: String, val folded: String, val rank: Int, val frequency: Long? = null,
        /** Corpus spelling without accents that is far rarer than its accented form ("numero"). */
        val shadowed: Boolean = false)
    // Built once; matching prefixes occupy a contiguous range in this index.
    @Volatile var editorialWords: Set<String> = emptySet()
        private set
    @Volatile var fallbackDictionary: List<Entry> = emptyList()
        private set
    internal fun prepareBase(words: List<String>): List<Entry> = words.mapIndexed { rank, word -> Entry(word, fold(word), rank) }.sortedBy { it.folded }
    internal fun installBase(newWords: List<String>, prepared: List<Entry>) {
        words = newWords
        editorialWords = newWords.toHashSet()
        fallbackDictionary = prepared
    }
    private const val SHADOW_RATIO = 20L
    private val validWord = Regex("[a-záàâãéêíóôõúüç]{1,32}")

    // Parse and sort outside the monitor so typing can continue on the fallback.
    // Entries with corpus counts rank ahead of unmeasured editorial words.
    fun load(reader: java.io.Reader, minimumEntries: Int): List<Entry>? {
        val frequencies = HashMap<String, Long>()
        reader.buffered().useLines { lines ->
            lines.forEach { line ->
                val fields = line.split('\t', limit = 2)
                if (fields.size == 2 && validWord.matches(fields[0])) {
                    val count = fields[1].toLongOrNull() ?: 0L
                    if (count > 0) {
                        frequencies[fields[0]] = maxOf(count, frequencies[fields[0]] ?: 0L)
                        // Distinct keys only grow; reject immediately instead of
                        // building an unbounded map for an invalid corpus.
                        if (frequencies.size > 50000) return null
                    }
                }
            }
        }
        if (frequencies.size < minimumEntries) return null
        val ranked = frequencies.entries.sortedWith(compareByDescending<Map.Entry<String, Long>> { it.value }.thenBy { it.key })
        val index = ArrayList<Entry>(ranked.size + words.size)
        val accented = HashMap<String, Long>()
        for ((word, count) in ranked) {
            val folded = fold(word)
            if (folded != word) accented[folded] = maxOf(count, accented[folded] ?: 0L)
        }
        for ((word, count) in ranked) {
            val folded = fold(word)
            // Reviewed words ("fabrica", "secretaria") are never hidden.
            val shadowed = folded == word && word !in editorialWords && (accented[folded] ?: 0L) / SHADOW_RATIO >= count
            index.add(Entry(word, folded, index.size, count, shadowed))
        }
        for (word in words) if (word !in frequencies) index.add(Entry(word, fold(word), index.size))
        index.sortBy { it.folded }
        return index
    }

    fun lowerBound(dictionary: List<Entry>, prefix: String): Int {
        var low = 0
        var high = dictionary.size
        while (low < high) {
            val mid = (low + high) ushr 1
            if (dictionary[mid].folded < prefix) low = mid + 1 else high = mid
        }
        return low
    }
}
