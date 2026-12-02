package com.alsistemas.uaiteclado

/** Curated public vocabulary, not a log of the user's messages or a frequency corpus. */
internal object VocabularyLexicon {
    // Only words/phrases supported by the existing editor token rules. No numeric identifiers or URLs.
    private val valid = Regex("[\\p{L}][\\p{L}\\p{M} ]{1,79}")
    internal class Index(names: List<String>, words: List<String>) {
        private data class Entry(val text: String, val folded: String, val rank: Int)
        private val entries = (names + words).filter { valid.matches(it) }.distinctBy { WordForms.canonical(it.lowercase(WordForms.locale)) }
            .mapIndexed { rank, text -> Entry(text, WordForms.fold(text), rank) }.sortedBy { it.folded }
        private val exact = entries.filterNot { it.text.contains(' ') }.map { it.folded }.toHashSet()
        private val protected = names.filter { valid.matches(it) && !it.contains(' ') }.map(WordForms::fold).toHashSet()
        val size get() = entries.size
        fun recognizes(word: String) = WordForms.fold(word) in exact
        fun protects(word: String) = WordForms.fold(word) in protected
        fun suggest(prefix: String, known: Boolean): List<String> {
            if (prefix.length !in 2..32 || PersonalDictionaryLogic.kind(prefix) != PersonalDictionaryLogic.Kind.WORD) return emptyList()
            val typed = WordForms.canonical(prefix.lowercase(WordForms.locale)); val folded = WordForms.fold(typed)
            if (known && folded.length < 3 && prefix.first().isLowerCase()) return emptyList()
            var lo = 0; var hi = entries.size
            while (lo < hi) { val mid = (lo + hi) ushr 1; if (entries[mid].folded < folded) lo = mid + 1 else hi = mid }
            val matches = ArrayList<Entry>(2)
            fun compare(a: Entry, b: Entry): Int = compareValuesBy(a, b, { it.folded != folded }, { it.rank })
            var i = lo
            while (i < entries.size && entries[i].folded.startsWith(folded)) {
                val e = entries[i++]
                if (!WordForms.preservesTypedAccents(e.text.lowercase(WordForms.locale), typed, folded)) continue
                if (render(e, prefix) == prefix) continue
                matches.add(e); matches.sortWith(::compare); if (matches.size > 2) matches.removeAt(2)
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
    fun suggest(prefix: String, known: Boolean) = index.suggest(prefix, known)
}
