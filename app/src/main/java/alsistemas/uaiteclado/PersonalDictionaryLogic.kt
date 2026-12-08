package alsistemas.uaiteclado

import java.util.Locale

/** Bounded local vocabulary. Never stores sentences, paths, query strings or numeric codes. */
internal class PersonalDictionaryLogic {
    enum class Kind { WORD, EMAIL, SITE, PHONE }
    data class Entry(val text: String, val manual: Boolean)
    private val items = LinkedHashMap<String, Entry>()
    private val pending = LinkedHashMap<String, Int>()
    private var cachedSnapshot: SuggestionIndex? = null
    fun suggestionIndex(): SuggestionIndex = cachedSnapshot ?: SuggestionIndex(entries()).also { cachedSnapshot = it }

    fun entries(): List<Entry> = items.values.toList()
    fun protects(token: String): Boolean = items[key(token)]?.let { kind(it.text) == Kind.WORD } == true
    fun restore(values: List<Entry>) { items.clear(); pending.clear(); cachedSnapshot = null; values.forEach { insert(it) } }
    fun add(text: String): Boolean = insert(Entry(text.trim(), true))
    private fun insert(entry: Entry): Boolean {
        val type = kind(entry.text) ?: return false
        if (type == Kind.PHONE && !entry.manual) return false
        val key = key(entry.text)
        val old = items[key]
        if (old == entry || (old?.manual == true && !entry.manual)) return false
        if (!entry.manual && old == null && items.values.count { !it.manual } >= MAX_AUTO) return false
        if (old == null && items.size >= MAX_ENTRIES) return false
        items[key] = entry; pending.remove(key); cachedSnapshot = null; return true
    }
    fun remove(text: String): Boolean { pending.remove(key(text)); return (items.remove(key(text)) != null).also { if (it) cachedSnapshot = null } }
    fun clear() { items.clear(); pending.clear(); cachedSnapshot = null }
    fun clearPending() { pending.clear() }
    fun removeAutomatic(): Boolean {
        pending.clear()
        val changed = items.entries.removeAll { !it.value.manual }
        if (changed) cachedSnapshot = null
        return changed
    }
    fun removeAutomaticErrors(): Boolean {
        val changed = items.entries.removeAll { !it.value.manual && isEditorialError(it.value.text) }
        if (changed) cachedSnapshot = null
        return changed
    }
    fun observe(text: String, allowAddresses: Boolean, knownWord: Boolean, wordObservations: Int = WORD_OBSERVATIONS, renewAutomatic: Boolean = false): Boolean {
        val kind = kind(text) ?: return false
        if (kind == Kind.PHONE) return false
        if ((kind == Kind.WORD && (knownWord || text.length < 3 || isEditorialError(text))) ||
            (kind != Kind.WORD && !allowAddresses)) {
            pending.remove(key(text)); return false
        }
        val key = key(text)
        if (key in items) return false
        // Bounded RAM-only evidence; addresses have separate consent.
        val count = (pending.remove(key) ?: 0) + 1
        val threshold = if (kind == Kind.WORD) normalizeThreshold(wordObservations) else ADDRESS_OBSERVATIONS
        if (count >= threshold) {
            // Only a verified new word can replace an old automatic word; never remove addresses or manual terms.
            if (renewAutomatic && kind == Kind.WORD &&
                (items.size >= MAX_ENTRIES || items.values.count { !it.manual } >= MAX_AUTO)) {
                val oldest = items.entries.firstOrNull { !it.value.manual && kind(it.value.text) == Kind.WORD }
                if (oldest != null) { items.remove(oldest.key); cachedSnapshot = null }
            }
            return insert(Entry(text, false))
        }
        if (pending.size >= MAX_PENDING) pending.remove(pending.keys.first())
        pending[key] = count
        return false
    }
    /** Immutable snapshot; safe to reuse in the suggestion worker after a mutation. */
    class SuggestionIndex(values: List<Entry>) {
        private data class Indexed(val text: String, val type: Kind, val key: String, val folded: String)
        private val snapshot = values.toList()
        private val ranked by lazy {
            val newest = snapshot.asReversed()
            (newest.filter { it.manual } + newest.filterNot { it.manual }).mapNotNull { entry ->
                kind(entry.text)?.let { type ->
                    Indexed(entry.text, type, key(entry.text), if (type == Kind.WORD) WordForms.fold(entry.text) else "")
                }
            }
        }
        fun containsWord(text: String): Boolean {
            val lower = key(text)
            return ranked.any { it.type == Kind.WORD && it.key == lower }
        }
        fun suggest(prefix: String, addressesOnly: Boolean, phoneOnly: Boolean = false): List<String> {
            if (prefix.length < 2 || ranked.isEmpty() || (phoneOnly && (prefix.length < 5 || !prefix.all(Char::isDigit)))) return emptyList()
            val lower = key(prefix)
            val folded = WordForms.fold(lower)
            return ranked.asSequence().filter { entry ->
                SuggestionCancellation.checkpoint()
                (if (phoneOnly) entry.type == Kind.PHONE else entry.type != Kind.PHONE && (!addressesOnly || entry.type != Kind.WORD)) && entry.key != lower &&
                    (entry.key.startsWith(lower) || (entry.type == Kind.WORD && lower == folded && entry.folded.startsWith(folded)))
            }.map { it.text }.distinct().take(2).toList()
        }
    }
    companion object {
        const val MAX_ENTRIES = 500
        const val MAX_AUTO = 300
        const val MAX_PENDING = 100
        const val MAX_TOKEN = 80
        const val WORD_OBSERVATIONS = 3
        const val THRESHOLD_PREF = "personal_learning_threshold"
        const val RENEW_PREF = "personal_learning_renew"
        val THRESHOLDS = listOf(2, 3, 5)
        fun normalizeThreshold(value: Int): Int = value.takeIf { it in THRESHOLDS } ?: WORD_OBSERVATIONS
        const val ADDRESS_OBSERVATIONS = 2
        /** Only curated corrections, never fuzzy guesses or grammatical ambiguity. */
        fun isEditorialError(text: String): Boolean {
            if (kind(text) != Kind.WORD || VocabularyLexicon.protects(text) || CityLexicon.contains(text)) return false
            val raw = key(text)
            if (raw in AutoCorrection.ambiguous) return false
            return CorrectionLexicon.typos[raw]?.let { it != raw } == true ||
                CorrectionLexicon.accents[raw]?.let { it != raw } == true ||
                (CorrectionLexicon.abbreviations.containsKey(raw) && !WordForms.allUppercase(text))
        }
        private val mobile = Regex("[1-9][0-9]9[0-9]{8}")
        private val word = Regex("[\\p{L}][\\p{L}\\p{M}]{1,31}")
        private val domain = "(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,24}"
        private val email = Regex("[A-Za-z0-9](?:[A-Za-z0-9._+%-]{0,62}[A-Za-z0-9])?@$domain")
        private val site = Regex("(?:https?://)?$domain", RegexOption.IGNORE_CASE)
        private val partial = Regex("[\\p{L}\\p{M}\\p{N}@._+%:/-]{1,80}")
        fun kind(text: String): Kind? = when {
            text.length > MAX_TOKEN -> null
            mobile.matches(text) -> Kind.PHONE
            email.matches(text) && !text.substringBefore('@').contains("..") -> Kind.EMAIL
            site.matches(text) -> Kind.SITE
            word.matches(text) -> Kind.WORD
            else -> null
        }
        private fun key(text: String) = WordForms.canonical(text.lowercase(Locale.ROOT))
        fun context(before: String, after: String, addressField: Boolean, limit: Int = 96): KeyboardLogic.SuggestionContext? {
            if (after.isNotEmpty() && !after.first().isWhitespace()) return null
            val token = before.takeLastWhile { !it.isWhitespace() && it !in "([{«“\"" }
            if (!partial.matches(token) || (before.length >= limit && before.length == token.length)) return null
            val structured = token.any { it in "@._+%:/-" || it.isDigit() }
            if (!addressField && !structured) return null
            return KeyboardLogic.SuggestionContext(token, emptyList(), personalOnly = true)
        }
        fun suggest(values: List<Entry>, prefix: String, addressesOnly: Boolean): List<String> =
            SuggestionIndex(values).suggest(prefix, addressesOnly)
        fun protects(values: List<Entry>, token: String): Boolean = values.any { kind(it.text) == Kind.WORD && key(it.text) == key(token) }
    }
}

/** Only characters committed by this keyboard; verify the complete token at the delimiter. */
internal class PersonalLearningSession {
    private var token = ""
    private var blocked = false
    fun reset() { token = ""; blocked = false }
    fun append(text: String) {
        if (text.length != 1 || text[0].isWhitespace() || token.length >= PersonalDictionaryLogic.MAX_TOKEN) {
            token = ""; blocked = true
        } else if (!blocked) token += text
    }
    fun hasCandidate(): Boolean = !blocked && token.isNotEmpty() && PersonalDictionaryLogic.kind(token) != null
    fun candidate(before: String?, after: String?, limit: Int = 96): String? {
        if (blocked || token.isEmpty() || before == null || after == null || !before.endsWith(token) ||
            (after.isNotEmpty() && !after.first().isWhitespace())) return null
        val left = before.dropLast(token.length)
        if (left.isEmpty() && before.length >= limit) return null
        if (left.isNotEmpty() && !left.last().isWhitespace()) return null
        return token.takeIf { PersonalDictionaryLogic.kind(it) != null }
    }
}
