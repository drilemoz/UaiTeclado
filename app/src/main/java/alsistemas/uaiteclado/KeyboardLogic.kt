package alsistemas.uaiteclado

import alsistemas.uaiteclado.LexiconIndex.Entry
import alsistemas.uaiteclado.LexiconIndex.lowerBound
import alsistemas.uaiteclado.WordForms.fold
import alsistemas.uaiteclado.WordForms.canonical
import alsistemas.uaiteclado.WordForms.locale
import alsistemas.uaiteclado.WordForms.allUppercase
import alsistemas.uaiteclado.SpellingSearch.MAX_EDIT_LENGTH
import alsistemas.uaiteclado.SpellingSearch.nearbyWords
import alsistemas.uaiteclado.SpellingSearch.oneCloseEdit

object KeyboardLogic {
    val letters = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
    val accents = mapOf('a' to "áàâãä", 'e' to "éèêë", 'i' to "íìîï", 'o' to "óòôõö", 'u' to "úùûü", 'c' to "ç", 'n' to "ñ", 's' to "ß", 'y' to "ýÿ")
    private val editorialWords get() = LexiconIndex.editorialWords
    private var dictionary = LexiconIndex.fallbackDictionary
    private var hybridSearch = HybridSpellingSearch(null)

    internal fun preservesTypedAccents(word: String, typed: String, foldedTyped: String): Boolean =
        WordForms.preservesTypedAccents(word, typed, foldedTyped)

    internal fun substitutionPenalty(typed: Char, expected: Char): Int =
        SpellingSearch.substitutionPenalty(typed, expected)

    private val lexiconLoadGate = LexiconLoadGate()
    internal fun ensureFrequencyDictionary(
        factory: ((List<Entry>) -> ((String) -> List<String>)?)? = null,
        open: () -> java.io.Reader): Int =
        lexiconLoadGate.ensure { open().use { installFrequencyDictionary(it, factory = factory) } }

    internal fun installFrequencyDictionary(reader: java.io.Reader, minimumEntries: Int = 30000,
        factory: ((List<Entry>) -> ((String) -> List<String>)?)? = null): Int {
        val index = LexiconIndex.load(reader, minimumEntries) ?: return 0
        val search = HybridSpellingSearch.build(index, factory)
        synchronized(cacheLock) { dictionary = index; hybridSearch = search; cache.clear(); cacheEpoch++ }
        return index.size
    }

    internal fun installEditorialDictionary(index: List<Entry>) = synchronized(cacheLock) {
        dictionary = index
        hybridSearch = HybridSpellingSearch(null)
        cache.clear()
        cacheEpoch++
    }

    internal fun resetFrequencyDictionaryForTest() = synchronized(cacheLock) {
        dictionary = LexiconIndex.fallbackDictionary
        hybridSearch = HybridSpellingSearch(null)
        cache.clear()
        cacheEpoch++
    }
    private val cacheLock = Any()
    @Volatile private var cacheEpoch = 0L
    private const val CACHE_LIMIT = 128
    private val MID_SENTENCE = listOf("que", "de", "e")
    private val cache = object : LinkedHashMap<String, List<String>>(CACHE_LIMIT, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<String>>?): Boolean = size > CACHE_LIMIT
    }

    fun clearSuggestionCache() { synchronized(cacheLock) { cache.clear(); cacheEpoch++ } }
    internal fun suggestionCacheEpoch(): Long = cacheEpoch

    // Editorial expansions are optional suggestions, including multi-word expressions.
    // Never use these to silently replace text, even if the spelling exists in the corpus.
    private val commonCorrections get() = CorrectionLexicon.commonCorrections
    // Offer the same curated corrections that can run at a word boundary.
    // Keep existing explicit suggestions first; never use these lookups as new auto rules.
    private fun legacyEditorialSuggestion(p: String, normalized: String): String? =
        commonCorrections[p] ?: commonCorrections[normalized] ?: CorrectionLexicon.typos[p]
        ?: CorrectionLexicon.accents[p] ?: CorrectionLexicon.abbreviations[p]

    // New variants are exact-token alternatives. Keep any known or protected
    // spelling, and do not prefer one accent over another known accent variant.
    private fun expandedEditorialSuggestion(prefix: String, p: String, index: List<Entry>): String? {
        val target = CorrectionLexicon.reviewedTypos[p] ?: CorrectionLexicon.variants[p] ?: return null
        if (allUppercase(prefix) || prefix.drop(1).any(Char::isUpperCase) || p in AutoCorrection.ambiguous ||
            CityLexicon.contains(p) || VocabularyLexicon.recognizes(p)) return null
        val key = fold(p)
        var i = lowerBound(index, key)
        while (i < index.size && index[i].folded == key) {
            if (index[i++].word != target) return null
        }
        return target
    }

    internal fun reviewedAutomaticTypo(raw: String): String? {
        val target = CorrectionLexicon.reviewedTypos[raw] ?: return null
        if (raw in AutoCorrection.ambiguous || CityLexicon.contains(raw) || VocabularyLexicon.recognizes(raw) ||
            hasKnownFoldedWord(raw) || !isKnownWord(target)) return null
        return target
    }

    // Exact-token lookups only: these are safe to use at the space key, without a fuzzy scan.
    internal fun uniqueAutomaticAccent(raw: String): String? {
        if (raw != fold(raw) || raw.length !in 3..32) return null
        val index = synchronized(cacheLock) { dictionary }
        var i = lowerBound(index, raw)
        var candidate: String? = null
        while (i < index.size && index[i].folded == raw) {
            val entry = index[i++]
            if (entry.word == raw) return null // do not change an independently valid spelling
            if (candidate != null && candidate != entry.word) return null
            // Require a trusted editorial word or measured corpus evidence.
            if (entry.word in editorialWords || (entry.frequency ?: 0) >= 1000) candidate = entry.word
            else return null
        }
        return candidate
    }
    internal fun isKnownWord(word: String): Boolean {
        val raw = canonical(word.lowercase(locale))
        val key = fold(raw)
        val index = synchronized(cacheLock) { dictionary }
        var i = lowerBound(index, key)
        while (i < index.size && index[i].folded == key) if (index[i++].word == raw) return true
        return false
    }
    internal fun hasKnownFoldedWord(word: String): Boolean {
        val key = fold(word)
        val index = synchronized(cacheLock) { dictionary }
        return index.getOrNull(lowerBound(index, key))?.folded == key
    }
    internal fun hasAccentChange(raw: String, replacement: String): Boolean =
        replacement != fold(replacement) && replacement != raw

    private const val BALANCED_MIN_COUNT = 10_000L
    private const val BALANCED_RATIO = 12
    private const val STRONG_MIN_COUNT = 2000L
    private const val STRONG_RATIO = 8
    /** A different ending is usually another inflection ("venhas", "amore"), not a slip. */
    private fun onlyEndingDiffers(raw: String, word: String): Boolean =
        raw.startsWith(word) || word.startsWith(raw) || (raw.length == word.length && raw.dropLast(1) == word.dropLast(1))
    /**
     * Worker only: the clearly dominant one-edit neighbour of an unknown word, searched in the whole
     * dictionary so it can be shown in the bar even when completions would fill every slot.
     */
    internal fun dominantCorrection(raw: String): String? {
        if (raw.length !in 5..20 || raw != fold(raw) || raw != canonical(raw.lowercase(locale)) || raw in editorialWords ||
            raw in CorrectionLexicon.variants || CityLexicon.contains(raw) || VocabularyLexicon.recognizes(raw)) return null
        val index = synchronized(cacheLock) { dictionary }
        if (index.getOrNull(lowerBound(index, raw))?.folded == raw) return null
        var best: Entry? = null
        nearbyWords(index, raw, 1) { entry, penalty ->
            if (penalty <= 1 && !entry.shadowed && entry.frequency != null && oneCloseEdit(raw, entry.folded) &&
                !onlyEndingDiffers(raw, entry.folded) && (entry.frequency ?: 0L) > (best?.frequency ?: 0L)) best = entry
            false
        }
        val word = best?.word ?: return null
        return word.takeIf { confidentAutomaticTypo(raw, listOf(word), false) == word }
    }
    // Balanced and strong modes use only already computed candidates, not a new fuzzy scan on the UI thread.
    internal fun confidentAutomaticTypo(raw: String, ready: List<String>, strong: Boolean): String? {
        if (raw != fold(raw) || raw.length !in 5..20 || raw in editorialWords || CityLexicon.contains(raw) || VocabularyLexicon.recognizes(raw)) return null
        val index = synchronized(cacheLock) { dictionary }
        fun exact(word: String): Entry? {
            val key = fold(word); var i = lowerBound(index, key)
            while (i < index.size && index[i].folded == key) {
                val entry = index[i++]; if (entry.word == word) return entry
            }
            return null
        }
        // Corpus frequency alone cannot distinguish a rare valid word from a typo.
        // Preserve exact spellings in both modes; alternatives remain manual.
        // An existing accent variant is evidence of a valid intended word, not a typo.
        val position = lowerBound(index, raw)
        if (index.getOrNull(position)?.folded == raw) return null
        val candidates = ready.map { canonical(it.lowercase(locale)) }.distinct().filter { word ->
            word != raw && !fold(word).startsWith(raw) && oneCloseEdit(raw, fold(word)) && !onlyEndingDiffers(raw, fold(word))
        }.mapNotNull { exact(it) }.sortedByDescending { it.frequency ?: 0L }
        val best = candidates.firstOrNull() ?: return null
        val count = best.frequency ?: return null
        val second = candidates.getOrNull(1)?.frequency ?: 0L
        val minCount = if (strong) STRONG_MIN_COUNT else BALANCED_MIN_COUNT
        val ratio = if (strong) STRONG_RATIO else BALANCED_RATIO
        if (count < minCount || count / ratio < second) return null
        // The bar deduplicates folded forms. A hidden spelling/accent variant
        // of the leading candidate must not be auto-selected.
        val folded = fold(best.word)
        var i = lowerBound(index, folded)
        while (i < index.size && index[i].folded == folded) {
            val other = index[i++]
            if (other.word != best.word && !other.shadowed) return null
        }
        return best.word
    }
    /** Worker-only verification: visible slots are not a complete set of competitors.
     * Reuse the one-edit enumerator only when a visible candidate is already eligible.
     * Keep at most two distinct measured candidates; do not do fuzzy I/O at the space key.
     */
    internal fun verifiedAutomaticEvidence(prefix: String, visible: List<String>, displayed: List<String>? = null): List<String> {
        if (prefix != canonical(prefix.lowercase(locale)) || prefix in CorrectionLexicon.variants) return emptyList()
        val visibleBest = confidentAutomaticTypo(prefix, visible, true) ?: return emptyList()
        // A hidden leading candidate cannot be applied; skip the competitor search.
        if (displayed != null && visibleBest !in displayed) return emptyList()
        val index = synchronized(cacheLock) { dictionary }
        var first: Entry? = null
        var second: Entry? = null
        fun better(entry: Entry, other: Entry?): Boolean = other == null ||
            (entry.frequency ?: 0L) > (other.frequency ?: 0L) ||
            (entry.frequency == other.frequency && entry.rank < other.rank)
        nearbyWords(index, prefix, 1) { entry, penalty ->
            if (penalty <= 1 && !entry.shadowed && entry.frequency != null && !entry.folded.startsWith(prefix) &&
                !onlyEndingDiffers(prefix, entry.folded) &&
                oneCloseEdit(prefix, entry.folded) && entry.word != first?.word && entry.word != second?.word) {
                if (better(entry, first)) { second = first; first = entry }
                else if (better(entry, second)) second = entry
            }
            false // no display ranking/allocation in the enumerator
        }
        // A hidden stronger candidate should block the guess rather than silently
        // substitute something the user has not seen.
        if (first?.word != visibleBest) return emptyList()
        return listOfNotNull(first?.word, second?.word)
    }
    fun suggestions(prefix: String): List<String> = suggestions(prefix, suggestionCacheEpoch())

    private fun suggestions(prefix: String, requestEpoch: Long): List<String> =
        candidates(prefix, requestEpoch).take(3)

    private fun candidates(prefix: String, requestEpoch: Long): List<String> {
        if (prefix.isBlank()) return listOf("Eu", "Olá", "Tudo")
        if (prefix.length > 32) return listOf(prefix)
        // Capture an immutable dictionary snapshot. The expensive search never holds the cache lock.
        val (dictionary, search) = synchronized(cacheLock) {
            if (requestEpoch == cacheEpoch) cache[prefix]?.let { return it }
            dictionary to hybridSearch
        }
        val p = canonical(prefix.lowercase(locale))
        val normalized = fold(p)
        if (normalized.isEmpty()) return listOf(prefix)
        SuggestionCancellation.checkpoint()
        val matches = SuggestionRanking.prefixes(dictionary, p, normalized)
        val options = LinkedHashSet<String>(SuggestionRanking.CANDIDATE_LIMIT)
        val limit = SuggestionRanking.CANDIDATE_LIMIT
        val editorial = legacyEditorialSuggestion(p, normalized) ?: expandedEditorialSuggestion(prefix, p, dictionary)
        fun offer(word: String) {
            if (options.size < limit && word != p &&
                (word !in CorrectionLexicon.typos || word == editorial)) options.add(word)
        }
        if (editorial != null) offer(editorial)
        // A noisy subtitle spelling or rare completion should not hide a much
        // more frequent close correction. Require measured evidence; never
        // override the original text or the trusted editorial vocabulary.
        if (editorial == null && p == normalized && normalized.length in 5..MAX_EDIT_LENGTH &&
            matches.measuredMatch && !matches.trustedMatch && matches.highestFrequency in 1..999) {
            val strong = nearbyWords(dictionary, normalized, 1) { entry, penalty ->
                val count = entry.frequency ?: 0L
                entry.word !in CorrectionLexicon.typos && penalty <= 1 && count >= 1000 && count / 20 >= matches.highestFrequency
            }
            strong.forEach(::offer)
        }
        matches.candidates.forEach { offer(it.word) }
        // Keep ordinary completions and accent corrections ahead of fuzzy guesses.
        if (!matches.knownWord && options.size < 2) {
            nearbyWords(dictionary, normalized, limit) { entry, _ ->
                entry.word !in CorrectionLexicon.typos && entry.word !in options
            }.forEach(::offer)
            if (options.size < 2) {
                search.twoEdits(dictionary, p, normalized, limit - options.size, options).forEach(::offer)
            }
        }
        val uppercase = allUppercase(prefix)
        val canonicalPrefix = canonical(prefix)
        val result = listOf(prefix) + options.filterNot { CorrectionLexicon.typos.containsKey(it) && it != editorial }.map { word ->
            when {
                uppercase -> word.uppercase(locale)
                prefix.first().isUpperCase() -> word.replaceFirstChar(Char::uppercaseChar)
                else -> word
            }
        }.filter { canonical(it) != canonicalPrefix }.distinct()
        SuggestionCancellation.checkpoint()
        synchronized(cacheLock) {
            if (requestEpoch == cacheEpoch) cache[prefix] = result
        }
        return result
    }

    // Personal vocabulary is merged outside this shared linguistic cache.
    data class SuggestionContext(val prefix: String, val previous: List<String>,
        val clause: EditorTextRules.Clause? = null, val personalOnly: Boolean = false,
        val phrase: PhraseMemory.Query? = null, val phraseOnly: Boolean = false,
        val spacing: SpacingCorrection.Span? = null, val punctuation: ContextualPunctuation.Span? = null, val phoneOnly: Boolean = false)

    fun suggestionContext(before: String, requestedLength: Int = 96): SuggestionContext? {
        val prefix = editablePrefix(before, requestedLength) ?: return null
        return EditorTextRules.context(before, prefix, requestedLength)
    }

    fun suggestions(context: SuggestionContext): List<String> = suggestions(context, suggestionCacheEpoch())

    internal fun suggestions(context: SuggestionContext, requestEpoch: Long): List<String> =
        expandedSuggestions(context, requestEpoch).take(3)

    internal fun expandedSuggestions(context: SuggestionContext, requestEpoch: Long): List<String> {
        val prefix = context.prefix
        val previous = context.previous.takeLast(3)
        val predictions = context.clause?.let { EditorTextRules.predictClause(it, prefix) }
            ?: ContextWords.predict(previous, prefix)
        // "Eu / Olá / Tudo" opens a text; in the middle of a sentence offer connectors instead.
        if (prefix.isEmpty()) return if (predictions.isEmpty()) {
            if (context.clause == null && previous.isNotEmpty()) MID_SENTENCE else suggestions(prefix, requestEpoch)
        } else predictions.take(SuggestionRanking.CANDIDATE_LIMIT + 1)
        val base = candidates(prefix, requestEpoch)
        if (predictions.isEmpty() || prefix.length > 32) return base
        val normalized = fold(prefix)
        val lower = canonical(prefix.lowercase(locale))
        val editorial = legacyEditorialSuggestion(lower, normalized) ?:
            expandedEditorialSuggestion(prefix, lower, synchronized(cacheLock) { dictionary })
        val options = LinkedHashSet<String>()
        // Keep explicit spelling and accent corrections ahead of contextual completions.
        base.drop(1).filter { fold(it) == normalized || (editorial != null && it.equals(editorial, ignoreCase = true)) }.forEach { options.add(it) }
        val uppercase = allUppercase(prefix)
        val canonicalPrefix = canonical(prefix)
        for (word in predictions) {
            if (!preservesTypedAccents(word, lower, normalized)) continue
            val cased = when {
                uppercase -> word.uppercase(locale)
                prefix.first().isUpperCase() -> word.replaceFirstChar(Char::uppercaseChar)
                else -> word
            }
            if (canonical(cased) != canonicalPrefix) options.add(cased)
        }
        options.addAll(base.drop(1))
        return listOf(prefix) + options.take(SuggestionRanking.CANDIDATE_LIMIT)
    }

    // null: contexto indisponível ou palavra possivelmente truncada; não substituir.
    fun editablePrefix(before: String, requestedLength: Int = 48): String? {
        val prefix = before.takeLastWhile { it.isLetter() || Character.getType(it) == Character.NON_SPACING_MARK.toInt() }
        if (prefix.length > 32 || (before.length >= requestedLength && prefix.length == before.length)) return null
        return prefix
    }

    fun isInsideWord(after: String): Boolean = after.firstOrNull()?.let {
        it.isLetter() || Character.getType(it) == Character.NON_SPACING_MARK.toInt()
    } ?: false

    fun canReplaceSuggestion(expected: String, actual: String?, hasSelection: Boolean): Boolean =
        !hasSelection && actual != null && expected == actual

    fun isNewer(candidate: String, current: String): Boolean =
        alsistemas.core.ReleaseVersion.isNewer(candidate.removePrefix("v"), current.removePrefix("v"))
}
