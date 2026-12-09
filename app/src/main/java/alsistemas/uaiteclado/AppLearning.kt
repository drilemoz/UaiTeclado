package alsistemas.uaiteclado

/** Independent, bounded profiles. Read-only snapshots never create a profile or change retention. */
internal class AppLearning {
    private class Profile {
        val words = PersonalFrequency(WORDS)
        val context = PersonalContext(PAIRS)
        val phrases = PhraseMemory(PHRASES)
        fun empty() = words.size == 0 && context.size == 0 && phrases.size == 0
    }
    data class Index(val words: PersonalFrequency.Index?, val context: PersonalContext.Index?, val phrases: PhraseMemory.Index?)
    private val profiles = linkedMapOf<String, Profile>()
    val size get() = profiles.size
    val recordCount get() = profiles.values.sumOf { it.words.size + it.context.size + it.phrases.size }
    fun index(app: String?, words: Boolean, pairs: Boolean, phrases: Boolean): Index? {
        val p = profiles[app] ?: return null
        return Index(if (words) p.words.index() else null, if (pairs) p.context.index() else null, if (phrases) p.phrases.index() else null)
    }
    private fun mutate(app: String?, change: (Profile) -> Boolean): Boolean {
        if (app == null || !validApp(app)) return false
        val p = profiles[app] ?: Profile()
        if (!change(p)) return false
        profiles.remove(app)
        if (profiles.size >= APPS) profiles.remove(profiles.keys.first())
        profiles[app] = p
        return true
    }
    fun observeWord(app: String?, word: String, known: (String) -> Boolean) = mutate(app) { it.words.observe(word, known) }
    fun wordChoice(app: String?, prefix: String, word: String, offered: List<String>, known: (String) -> Boolean) =
        mutate(app) { it.words.observeChoice(prefix, word, offered, known) }
    fun pairChoice(app: String?, previous: String, word: String, offered: List<String>, known: (String) -> Boolean) =
        mutate(app) { it.context.observeChoice(previous, word, offered, known) }
    fun phraseChoice(app: String?, query: PhraseMemory.Query, word: String, offered: List<String>, known: (String) -> Boolean) =
        mutate(app) { it.phrases.feedback(query, word, offered, known) }
    fun observePair(app: String?, previous: String, next: String, known: (String) -> Boolean) = mutate(app) { it.context.observe(previous, next, known) }
    fun observePhrase(app: String?, sequence: List<String>, known: (String) -> Boolean) =
        sequence.size in 2..PhraseMemory.MAX_WORDS && sequence.all(known) && mutate(app) { it.phrases.observe(sequence) }
    fun clearWords() { profiles.values.forEach { it.words.clear(); it.context.clear() }; prune() }
    fun clearPhrases() { profiles.values.forEach { it.phrases.clear() }; prune() }
    fun removePhrase(text: String) { profiles.values.forEach { it.phrases.remove(text) }; prune() }
    fun clear() = profiles.clear()
    private fun prune() { profiles.entries.removeAll { it.value.empty() } }
    fun encode() = buildString {
        for ((app, p) in profiles) {
            for ((kind, data) in listOf("w" to p.words.encode(), "c" to p.context.encode(), "p" to p.phrases.encode())) {
                if (data.isEmpty()) continue
                for (line in data.lineSequence()) {
                    if (isNotEmpty()) append('\n')
                    append(app).append('\t').append(kind).append('\t').append(line)
                }
            }
        }
    }
    fun restore(data: String) {
        clear()
        if (data.length > MAX_DATA) return
        val rows = linkedMapOf<String, MutableMap<String, MutableList<String>>>()
        for (line in data.lineSequence()) {
            val parts = line.split('\t', limit = 3)
            if (parts.size != 3 || !validApp(parts[0]) || parts[1] !in setOf("w", "c", "p")) continue
            if (parts[0] !in rows && rows.size >= APPS) continue
            val kinds = rows.getOrPut(parts[0]) { linkedMapOf() }
            val records = kinds.getOrPut(parts[1]) { mutableListOf() }
            val limit = when (parts[1]) { "w" -> WORDS; "c" -> PAIRS; else -> PHRASES }
            if (records.size < limit) records.add(parts[2])
        }
        for ((app, kinds) in rows) {
            val p = Profile()
            p.words.restore(kinds["w"].orEmpty().joinToString("\n"))
            p.context.restore(kinds["c"].orEmpty().joinToString("\n"))
            p.phrases.restore(kinds["p"].orEmpty().joinToString("\n"))
            if (!p.empty()) profiles[app] = p
        }
    }
    companion object {
        const val ENABLED = "app_learning_enabled"
        const val DATA = "app_learning_data"
        const val APPS = 8
        const val WORDS = 300
        const val PAIRS = 100
        const val PHRASES = 200
        private const val MAX_DATA = 2_000_000
        private val packageShape = Regex("[A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z][A-Za-z0-9_]*)+")
        private fun validApp(app: String) = app.length <= 180 && packageShape.matches(app)
    }
}
