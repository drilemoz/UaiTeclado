package com.alsistemas.uaiteclados

/** Optional local feedback from explicit choices, never from automatic replacements. */
internal class LearnedCorrections {
    private data class Evidence(val target: String, val count: Int)
    private val entries = LinkedHashMap<String, Evidence>()
    val size get() = entries.values.count { it.count >= THRESHOLD }

    fun observe(raw: String, target: String, known: (String) -> Boolean): Boolean {
        if (!eligible(raw, target, known)) return false
        val old = entries[raw]
        val next = Evidence(target, if (old?.target == target) (old.count + 1).coerceAtMost(THRESHOLD) else 1)
        if (old == next && entries.keys.lastOrNull() == raw) return false
        entries.remove(raw)
        if (entries.size >= LIMIT) entries.remove(entries.keys.first())
        entries[raw] = next
        return true
    }
    fun replacement(raw: String, known: (String) -> Boolean): String? = entries[raw]?.let {
        it.target.takeIf { target -> it.count >= THRESHOLD && eligible(raw, target, known) }
    }
    // One verified explicit choice is enough to offer a manual alternative, not to auto-correct.
    fun suggestion(raw: String, known: (String) -> Boolean): String? = entries[raw]?.target?.takeIf { eligible(raw, it, known) }
    fun reject(raw: String): Boolean = entries.remove(raw.lowercase(WordForms.locale)) != null
    fun clear() = entries.clear()
    fun encode() = entries.entries.joinToString("\n") { (raw, e) -> "$raw\t${e.target}\t${e.count}" }
    fun restore(data: String) {
        clear()
        if (data.length > LIMIT * 70) return
        data.lineSequence().take(LIMIT).forEach { line ->
            val p = line.split('\t')
            if (p.size == 3) {
                val count = p[2].toIntOrNull()
                if (count != null && count in 1..THRESHOLD && shape(p[0], p[1])) entries[p[0]] = Evidence(p[1], count)
            }
        }
    }
    companion object {
        fun prioritize(prefix: String, words: List<String>, personal: List<String>, learned: String?): List<String> {
            if (prefix.isEmpty() || personal.isNotEmpty() || learned == null || learned == prefix) return words
            return (listOf(prefix, learned) + words.filter { it != prefix && it != learned }).take(3)
        }
        const val LIMIT = 100
        const val THRESHOLD = 3
        private val originalShape = Regex("[a-z]{4,20}")
        private val targetShape = Regex("[\\p{L}]{4,21}")
        private fun shape(raw: String, target: String): Boolean {
            if (!originalShape.matches(raw) || !targetShape.matches(target) || target != target.lowercase(WordForms.locale) ||
                target != WordForms.canonical(target) || raw in AutoCorrection.ambiguous) return false
            val folded = WordForms.fold(target)
            // Never learn a prefix completion, accent-only change, or unrelated substitution.
            return !folded.startsWith(raw) && SpellingSearch.oneCloseEdit(raw, folded)
        }
        private fun eligible(raw: String, target: String, known: (String) -> Boolean): Boolean =
            shape(raw, target) && !known(raw) && known(target)
    }
}
