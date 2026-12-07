package alsistemas.uaiteclado

/** Public place names, separate from the corpus and automatic spelling evidence. */
internal object CityLexicon {
    private var seed: List<String> = emptyList()
    internal class Index(names: Collection<String>) {
        private data class Entry(val name: String, val folded: String, val rank: Int)
        private val entries = names.distinct().mapIndexed { i, name -> Entry(name, WordForms.fold(name), i) }
            .sortedBy { it.folded }
        private val exact = entries.asSequence().filter { !it.name.contains(' ') && !it.name.contains('-') }.map { it.folded }.toHashSet()
        fun contains(word: String) = WordForms.fold(word) in exact
        fun suggest(prefix: String, known: Boolean): List<String> {
            if (prefix.length !in 3..32 || !prefix.all { it.isLetter() || Character.getType(it) == Character.NON_SPACING_MARK.toInt() }) return emptyList()
            val typed = WordForms.canonical(prefix.lowercase(WordForms.locale))
            val folded = WordForms.fold(typed)
            if (folded.length < 3) return emptyList()
            // Common lowercase words keep their linguistic priority; a name can still occupy one alternative.
            if (known && folded.length < 4 && !prefix.first().isUpperCase()) return emptyList()
            var lo = 0; var hi = entries.size
            while (lo < hi) { val mid = (lo + hi) ushr 1; if (entries[mid].folded < folded) lo = mid + 1 else hi = mid }
            val uppercase = WordForms.allUppercase(prefix)
            var best: Entry? = null
            var i = lo
            while (i < entries.size && entries[i].folded.startsWith(folded)) {
                if ((i and 63) == 0) SuggestionCancellation.checkpoint()
                val e = entries[i++]
                val old = best
                // A candidate that cannot improve the shortlist needs no casing
                // or accent work. Rank and exact-match preference are unchanged.
                if (old != null && !(e.folded == folded && old.folded != folded) &&
                    !((e.folded == folded) == (old.folded == folded) && e.rank < old.rank)) continue
                if (typed != folded && !WordForms.preservesTypedAccents(e.name.lowercase(WordForms.locale), typed, folded)) continue
                val rendered = if (uppercase) e.name.uppercase(WordForms.locale) else e.name
                if (rendered == prefix) continue
                best = e
            }
            return best?.let { listOf(if (uppercase) it.name.uppercase(WordForms.locale) else it.name) }.orEmpty()
        }
    }
    @Volatile private var index = Index(emptyList())
    internal fun installSeed(names: List<String>, prepared: Index) {
        seed = names
        index = prepared
    }
    fun install(reader: java.io.Reader): Int {
        val names = reader.buffered().useLines { it.take(6001).map(String::trim).filter { name -> name.length in 2..80 && name.all { c -> c.isLetter() || c in " -'’" } }.toList() }
        if (names.size !in 5000..6000 || !names.containsAll(listOf("Uberlândia", "Uberaba", "Iguatama"))) return 0
        index = Index(seed + names)
        return names.size
    }
    fun contains(word: String) = index.contains(word)
    fun suggest(prefix: String, known: Boolean) = index.suggest(prefix, known)
}
