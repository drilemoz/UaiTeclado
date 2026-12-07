package alsistemas.uaiteclado

/** Curated public vocabulary, not a log of the user's messages or a frequency corpus. */
internal object VocabularyLexicon {
    // Only words/phrases supported by the existing editor token rules. No numeric identifiers or URLs.
    private val valid = Regex("[\\p{L}][\\p{L}\\p{M} ]{1,79}")
    internal class Index(names: List<String>, words: List<String>) {
        private data class Entry(val text: String, val folded: String, val rank: Int)
        private val entries = (names + words).filter { valid.matches(it) }.distinctBy { WordForms.canonical(it.lowercase(WordForms.locale)) }
            .mapIndexed { rank, text -> Entry(text, WordForms.fold(text), rank) }.sortedBy { it.folded }
        private val exact = entries.asSequence().filterNot { it.text.contains(' ') }.map { it.folded }.toHashSet()
        private val protected = names.asSequence().filter { valid.matches(it) && !it.contains(' ') }.map(WordForms::fold).toHashSet()
        val size get() = entries.size
        fun recognizes(word: String) = WordForms.fold(word) in exact
        fun protects(word: String) = WordForms.fold(word) in protected
        // Exact canonical spelling, not merely the accent-folded protection key.
        fun recognizesExact(word: String): Boolean {
            val raw = WordForms.canonical(word.lowercase(WordForms.locale))
            val folded = WordForms.fold(raw)
            var i = entries.binarySearchBy(folded) { it.folded }
            if (i < 0) return false
            while (i > 0 && entries[i - 1].folded == folded) i--
            while (i < entries.size && entries[i].folded == folded) {
                if (WordForms.canonical(entries[i++].text.lowercase(WordForms.locale)) == raw) return true
            }
            return false
        }
        fun suggest(prefix: String, known: Boolean): List<String> {
            if (prefix.length !in 2..32 || PersonalDictionaryLogic.kind(prefix) != PersonalDictionaryLogic.Kind.WORD) return emptyList()
            val typed = WordForms.canonical(prefix.lowercase(WordForms.locale)); val folded = WordForms.fold(typed)
            if (known && folded.length < 3 && prefix.first().isLowerCase()) return emptyList()
            var lo = 0; var hi = entries.size
            while (lo < hi) { val mid = (lo + hi) ushr 1; if (entries[mid].folded < folded) lo = mid + 1 else hi = mid }
            val matches = ArrayList<Entry>(2)
            fun compare(a: Entry, b: Entry): Int {
                val aExact = a.folded == folded; val bExact = b.folded == folded
                return if (aExact != bExact) { if (aExact) -1 else 1 } else a.rank.compareTo(b.rank)
            }
            var i = lo
            while (i < entries.size && entries[i].folded.startsWith(folded)) {
                if ((i and 63) == 0) SuggestionCancellation.checkpoint()
                val e = entries[i++]
                if (matches.size == 2 && compare(e, matches.last()) >= 0) continue
                if (typed != folded && !WordForms.preservesTypedAccents(e.text.lowercase(WordForms.locale), typed, folded)) continue
                if (render(e, prefix) == prefix) continue
                val at = if (matches.isNotEmpty() && compare(e, matches.first()) < 0) 0 else matches.size.coerceAtMost(1)
                matches.add(at, e)
                if (matches.size > 2) matches.removeAt(2)
            }
            return matches.map { render(it, prefix) }
        }
        private fun render(entry: Entry, prefix: String): String = when {
            entry.text.any(Char::isUpperCase) -> entry.text // preserve GitHub, ChatGPT, APK, Corinthians
            WordForms.allUppercase(prefix) -> entry.text.uppercase(WordForms.locale)
            prefix.first().isUpperCase() -> entry.text.replaceFirstChar(Char::uppercaseChar)
            else -> entry.text
        }
    }
    @Volatile private var index = Index(emptyList(), emptyList())
    internal fun install(value: Index) { index = value }
    val size get() = index.size
    fun recognizes(word: String) = index.recognizes(word)
    fun protects(word: String) = index.protects(word)
    fun recognizesExact(word: String) = index.recognizesExact(word)
    fun suggest(prefix: String, known: Boolean) = index.suggest(prefix, known)
}
