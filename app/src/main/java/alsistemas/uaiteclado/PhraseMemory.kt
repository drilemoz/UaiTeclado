package alsistemas.uaiteclado

/** Optional bounded memory of repeated, locally typed sequences; never used by autocorrection. */
class PhraseMemory(private val capacity: Int = LIMIT) {
    data class Entry(val text: String, val count: Int)
    data class Query(val previous: List<String>, val prefix: String)
    private val entries = LinkedHashMap<String, Entry>()
    private var cached: Index? = null
    val size get() = entries.size
    fun entries() = entries.values.toList().asReversed()
    fun observe(sequence: List<String>): Boolean {
        if (sequence.any { !valid(it) } || sequence.any(::sensitive)) return false
        var changed = false
        var rankingChanged = false
        val minimum = if (sequence.size >= 2 && DeviceCompletions.modelToken(sequence.last()) && DeviceCompletions.suggest(sequence[sequence.lastIndex - 1]).any { it.equals(sequence.takeLast(2).joinToString(" "), true) }) 2 else 3
        // Keep short n-grams plus the longest verified span, avoiding every overlapping long suffix.
        val longest = minOf(MAX_WORDS, sequence.size)
        val lengths = (minimum..minOf(8, longest)).toList() +
            (if (longest > 8) listOf(longest) else emptyList())
        for (length in lengths) {
            val text = sequence.takeLast(length).joinToString(" ")
            val key = key(text)
            val old = entries[key]
            entries.remove(key)
            val evicted = if (entries.size >= capacity) AdaptiveRetention.evictOldestWeakest(entries) { it.count } else null
            val next = ((old?.count ?: 0) + 1).coerceAtMost(MAX_COUNT)
            entries[key] = Entry(text, next)
            // Confirmed phrases can change rank through recency, even at saturation.
            if (next >= MIN_COUNT || (evicted?.count ?: 0) >= MIN_COUNT) rankingChanged = true
            changed = true
        }
        if (rankingChanged) cached = null
        return changed
    }
    /** Feedback only adjusts existing entries matching the displayed context. */
    fun feedback(query: Query, selected: String, offered: List<String>, known: (String) -> Boolean = { true }): Boolean {
        val prior = query.previous.map(::key)
        val chosen = key(selected)
        val visible = (offered + selected).map(::key).toSet().intersect(index().suggest(query, known).map(::key).toSet())
        var changed = false
        // Direct lookup of possible matching phrases instead of scanning up to 4,000 entries.
        val candidates = linkedSetOf<String>()
        if (prior.isEmpty()) candidates.addAll(visible)
        else for (tail in visible) {
            val words = tail.split(' ').size
            if (words > MAX_COMPLETION) continue
            for (n in 1..minOf(MAX_CONTEXT, prior.size, MAX_WORDS - words))
                candidates.add((prior.takeLast(n) + tail).joinToString(" "))
        }
        for (id in candidates) {
            val entry = entries[id] ?: continue
            val tokens = id.split(' ')
            val match = if (prior.isEmpty() && id in visible) 0 else (minOf(MAX_CONTEXT, prior.size, tokens.size - 1) downTo maxOf(1, tokens.size - MAX_COMPLETION)).firstOrNull { n -> tokens.take(n) == prior.takeLast(n) && tokens.drop(n).joinToString(" ") in visible } ?: continue
            val tail = tokens.drop(match).joinToString(" ")
            if (entry.count < MIN_COUNT) continue
            val count = (entry.count + if (tail == chosen) 1 else -1).coerceIn(1, MAX_COUNT)
            if (count != entry.count) { entries[id] = entry.copy(count = count); changed = true }
        }
        if (changed) cached = null
        return changed
    }
    fun remove(text: String): Boolean {
        // Remove overlapping subphrases too, so deleting a displayed expression does not leave its continuations.
        val target = key(text).split(' ')
        val changed = entries.keys.removeAll { candidate ->
            val tokens = candidate.split(' ')
            tokens.windowed(target.size).any { it == target } || target.windowed(tokens.size).any { it == tokens }
        }
        if (changed) cached = null
        return changed
    }
    fun clear() { entries.clear(); cached = null }
    fun encode() = buildString {
        for (entry in entries.values) {
            if (isNotEmpty()) append('\n')
            append(entry.text).append('\t').append(entry.count)
        }
    }
    fun restore(data: String) {
        clear()
        if (data.length > capacity * (MAX_WORDS * 33 + 4)) return
        data.lineSequence().take(capacity).forEach { line ->
            val parts = line.split('\t'); val text = parts.first(); val tokens = text.split(' ')
            val count = parts.getOrNull(1)?.toIntOrNull()
            if (parts.size == 2 && count != null && count in 1..MAX_COUNT && tokens.size in 2..MAX_WORDS && (tokens.size > 2 || DeviceCompletions.suggest(tokens.first()).any { it.equals(text, true) }) && tokens.all(::valid) && tokens.none(::sensitive))
                entries[key(text)] = Entry(text, count)
        }
    }
    fun index(): Index = cached ?: Index(entries.values.filter { it.count >= MIN_COUNT }).also { cached = it }
    class Index(private val entries: List<Entry>) {
        private data class Completion(val text: String, val key: String, val first: String, val folded: String, val count: Int, val words: Int)
        // Construct the lookup lazily on the suggestion worker, never while preparing a request on the IME thread.
        private val byContext by lazy {
            val result = HashMap<List<String>, MutableList<Completion>>()
            for (entry in entries.asReversed()) {
                SuggestionCancellation.checkpoint()
                if (entry.count < MIN_COUNT) continue
                val tokens = entry.text.split(' ')
                val keys = tokens.map(::key)
                for (n in maxOf(1, tokens.size - MAX_COMPLETION)..minOf(MAX_CONTEXT, tokens.size - 1)) {
                    val tail = tokens.drop(n)
                    val completion = tail.joinToString(" ")
                    val first = tail.first().lowercase(WordForms.locale)
                    result.getOrPut(keys.take(n)) { mutableListOf() }.add(
                        Completion(completion, key(completion), first, WordForms.fold(first), entry.count, tail.size))
                }
            }
            // Stable sort retains recency for equal counts and completion lengths.
            result.values.forEach { it.sortWith(compareByDescending<Completion> { it.count }.thenByDescending { it.words }) }
            result
        }
        private val byPrefix by lazy {
            entries.asReversed().filter { it.count >= MIN_COUNT }
                .groupBy { WordForms.fold(it.text).take(3) }
                .mapValues { (_, bucket) -> bucket.sortedWith(compareByDescending<Entry> { it.count }.thenByDescending { it.text.length }) }
        }
        fun suggest(query: Query, known: (String) -> Boolean = { true }): List<String> {
            val prefix = query.prefix.lowercase(WordForms.locale)
            val prior = query.previous.map(::key)
            val folded = WordForms.fold(prefix)
            val prefixKey = key(prefix)
            for (n in minOf(MAX_CONTEXT, prior.size) downTo 1) {
                val matches = byContext[prior.takeLast(n)].orEmpty().asSequence()
                    .filter {
                        SuggestionCancellation.checkpoint()
                        it.key != prefixKey && it.folded.startsWith(folded) && WordForms.preservesTypedAccents(it.first, prefix, folded)
                    }
                    .filter { it.text.split(' ').all(known) }
                    .distinctBy { it.key }.take(3).map { it.text }.toList()
                if (matches.isNotEmpty()) return matches
            }
            // Beginning of a phrase: replace the current prefix with a confirmed sequence.
            if (prior.isEmpty() && prefix.length >= 3) return (if (folded.length >= 3) byPrefix[folded.take(3)].orEmpty() else
                entries.asReversed().sortedWith(compareByDescending<Entry> { it.count }.thenByDescending { it.text.length })).asSequence()
                .filter { SuggestionCancellation.checkpoint(); it.count >= MIN_COUNT && WordForms.fold(it.text).startsWith(folded) && it.text.split(' ').all(known) &&
                    WordForms.preservesTypedAccents(it.text.substringBefore(' ').lowercase(WordForms.locale), prefix, folded) }
                .map { it.text }.distinct().take(3).toList()
            return emptyList()
        }
    }

    companion object {
        const val LIMIT = 4000
        const val MAX_CONTEXT = 8
        const val MAX_COMPLETION = 8
        const val MAX_WORDS = 14
        const val MIN_COUNT = 3
        const val MAX_COUNT = 30
        const val READ_LIMIT = 512
        private val word = Regex("[\\p{L}][\\p{L}\\p{M}]{0,31}")
        private val number = Regex("[0-9]{1,3}")
        private val secrets = setOf("senha", "password", "pin", "cpf", "rg", "token", "codigo", "otp", "cartao", "cvv", "pix", "telefone", "celular", "conta", "agencia")
        fun valid(token: String) = word.matches(token) || number.matches(token) || DeviceCompletions.modelToken(token)
        fun sensitive(token: String) = WordForms.fold(token) in secrets
        private fun key(text: String) = WordForms.canonical(text.lowercase(WordForms.locale))
        fun query(before: String): Query? {
            val parts = before.split(' ')
            val prefix = parts.last()
            if (prefix.isNotEmpty() && ((!valid(prefix) && !DeviceCompletions.modelPrefix(parts.dropLast(1).lastOrNull(), prefix)) || sensitive(prefix))) return null
            val previous = parts.dropLast(1).asReversed().takeWhile(::valid).take(MAX_CONTEXT).asReversed()
                .let { if (before.length >= READ_LIMIT && it.size == parts.size - 1) it.drop(1) else it }
            if (previous.any(::sensitive) || (previous.isEmpty() && prefix.length < 3)) return null
            return Query(previous, prefix)
        }
    }
}

/** Only successful single-character commits; verify both sides of the editor before learning. */
internal class PhraseLearningSession {
    private var token = ""
    private var blocked = false
    private var previous = emptyList<String>()
    fun reset() { token = ""; blocked = false; previous = emptyList() }
    fun copy() = PhraseLearningSession().also { it.restore(this) }
    fun restore(other: PhraseLearningSession) { token = other.token; blocked = other.blocked; previous = other.previous }
    fun append(text: String) {
        if (text.length != 1 || !(text[0].isLetterOrDigit() || Character.getType(text[0]) == Character.NON_SPACING_MARK.toInt()) || token.length >= 32) {
            token = ""; previous = emptyList(); blocked = true
        } else if (!blocked) token += text
    }
    /** A suggestion replaced the current token and added a space: the phrase goes on. */
    fun accept(prefix: String, words: String, afterCommit: String?): List<String>? {
        val added = words.split(' ')
        // Without a typed prefix match, earlier words cannot be proven to belong to this phrase.
        if (blocked || token != prefix || afterCommit == null || added.any { !PhraseMemory.valid(it) || PhraseMemory.sensitive(it) }) { reset(); return null }
        val sequence = previous + added
        if (!afterCommit.endsWith(sequence.joinToString(" ") + " ")) { reset(); return null }
        token = ""; previous = sequence.takeLast(PhraseMemory.MAX_WORDS - 1)
        return sequence.takeLast(PhraseMemory.MAX_WORDS)
    }
    fun hasCandidate(): Boolean = !blocked && PhraseMemory.valid(token)
    fun candidate(before: String?, after: String?): List<String>? {
        if (blocked || before == null || after == null || after.isNotEmpty() && !after.first().isWhitespace() || !PhraseMemory.valid(token)) return null
        val sequence = previous + token
        val suffix = sequence.joinToString(" ")
        if (!before.endsWith(suffix)) return null
        val left = before.dropLast(suffix.length)
        if (left.isNotEmpty() && !left.last().isWhitespace() || left.isEmpty() && before.length >= PhraseMemory.READ_LIMIT) return null
        return sequence
    }
    fun complete(sequence: List<String>?, replacement: String?, separator: String, afterCommit: String?): List<String>? {
        if (sequence == null || replacement == null || !PhraseMemory.valid(replacement)) { reset(); return null }
        val actual = sequence.dropLast(1) + replacement
        val suffix = actual.joinToString(" ") + separator
        if (afterCommit == null || !afterCommit.endsWith(suffix) || actual.any(PhraseMemory::sensitive)) { reset(); return null }
        reset()
        if (separator == " ") previous = actual.takeLast(PhraseMemory.MAX_WORDS - 1)
        return actual
    }
}
