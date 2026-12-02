package com.alsistemas.uaiteclado

/** Optional bounded memory of repeated, locally typed sequences; never used by autocorrection. */
class PhraseMemory {
    data class Entry(val text: String, val count: Int)
    data class Query(val previous: List<String>, val prefix: String)
    private val entries = LinkedHashMap<String, Entry>()
    private var cached: Index? = null
    fun entries() = entries.values.toList().asReversed()
    fun observe(sequence: List<String>): Boolean {
        if (sequence.any { !valid(it) } || sequence.any(::sensitive)) return false
        var changed = false
        for (length in 3..minOf(MAX_WORDS, sequence.size)) {
            val text = sequence.takeLast(length).joinToString(" ")
            val key = key(text)
            val old = entries[key]
            entries.remove(key)
            if (entries.size >= LIMIT) entries.remove(entries.keys.first())
            entries[key] = Entry(text, ((old?.count ?: 0) + 1).coerceAtMost(MAX_COUNT))
            changed = true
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
    fun encode() = entries.values.joinToString("\n") { "${it.text}\t${it.count}" }
    fun restore(data: String) {
        clear()
        if (data.length > LIMIT * 270) return
        data.lineSequence().take(LIMIT).forEach { line ->
            val parts = line.split('\t'); val text = parts.first(); val tokens = text.split(' ')
            val count = parts.getOrNull(1)?.toIntOrNull()
            if (parts.size == 2 && count != null && count in 1..MAX_COUNT && tokens.size in 3..MAX_WORDS && tokens.all(::valid) && tokens.none(::sensitive))
                entries[key(text)] = Entry(text, count)
        }
    }
    fun index(): Index = cached ?: Index(entries.values.toList()).also { cached = it }
    class Index(entries: List<Entry>) {
        private val repeated = entries.asReversed().filter { it.count >= MIN_COUNT }.map { it to it.text.split(' ') }
        fun suggest(query: Query): List<String> {
            val prefix = query.prefix
            val prior = query.previous.map(::key)
            val folded = WordForms.fold(prefix)
            for (n in minOf(MAX_CONTEXT, prior.size) downTo 2) {
                val context = prior.takeLast(n)
                val matches = repeated.mapNotNull { (entry, tokens) ->
                    if (tokens.size <= n || tokens.size > n + MAX_COMPLETION || tokens.take(n).map(::key) != context) return@mapNotNull null
                    val tail = tokens.drop(n)
                    val first = tail.first()
                    if (!WordForms.fold(first).startsWith(folded) || !WordForms.preservesTypedAccents(first.lowercase(WordForms.locale), prefix.lowercase(WordForms.locale), folded)) return@mapNotNull null
                    val completion = tail.joinToString(" ")
                    if (key(completion) == key(prefix)) null else entry to completion
                }.sortedWith(compareByDescending<Pair<Entry,String>> { it.first.count }.thenByDescending { it.second.count { c -> c == ' ' } })
                if (matches.isNotEmpty()) return matches.map { it.second }.distinctBy(::key).take(3)
            }
            return emptyList()
        }
    }
    companion object {
        const val LIMIT = 600
        const val MAX_CONTEXT = 5
        const val MAX_COMPLETION = 3
        const val MAX_WORDS = MAX_CONTEXT + MAX_COMPLETION
        const val MIN_COUNT = 3
        const val MAX_COUNT = 30
        const val READ_LIMIT = 256
        private val word = Regex("[\\p{L}][\\p{L}\\p{M}]{0,31}")
        private val number = Regex("[0-9]{1,3}")
        private val secrets = setOf("senha", "password", "pin", "cpf", "rg", "token", "codigo", "otp", "cartao", "cvv", "pix")
        fun valid(token: String) = word.matches(token) || number.matches(token)
        fun sensitive(token: String) = WordForms.fold(token) in secrets
        private fun key(text: String) = WordForms.canonical(text.lowercase(WordForms.locale))
        fun query(before: String): Query? {
            val parts = before.split(' ')
            val prefix = parts.last()
            if (prefix.isNotEmpty() && (!valid(prefix) || sensitive(prefix))) return null
            val previous = parts.dropLast(1).asReversed().takeWhile(::valid).take(MAX_CONTEXT).asReversed()
                .let { if (before.length >= READ_LIMIT && it.size == parts.size - 1) it.drop(1) else it }
            if (previous.size < 2 || previous.any(::sensitive)) return null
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
    fun append(text: String) {
        if (text.length != 1 || !(text[0].isLetterOrDigit() || Character.getType(text[0]) == Character.NON_SPACING_MARK.toInt()) || token.length >= 32) {
            token = ""; previous = emptyList(); blocked = true
        } else if (!blocked) token += text
    }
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
