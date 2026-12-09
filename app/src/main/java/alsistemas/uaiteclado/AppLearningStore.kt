package alsistemas.uaiteclado

import android.content.Context

/** Shared only in the local process. Uses the same verified commit and batched persistence gates. */
internal class AppLearningStore private constructor(context: Context) {
    private val prefs = Prefs(context.applicationContext)
    private val persistence = LearningPersistence.get(context)
    private val memory = AppLearning().apply { restore(prefs.store.getString(AppLearning.DATA, "").orEmpty()) }
    val size get() = memory.size
    val recordCount get() = memory.recordCount
    fun exportProfiles() = memory.encode()
    /** Called only with a prevalidated integrated archive, after general stores are restored. */
    fun restoreProfiles(data: String) { memory.restore(data); save() }
    fun enabled() = prefs.bool(AppLearning.ENABLED, false)
    fun index(app: String?, words: Boolean, pairs: Boolean, phrases: Boolean) =
        if (enabled()) memory.index(app, words, pairs, phrases) else null
    fun word(app: String?, word: String) {
        if (enabled() && memory.observeWord(app, word, SuggestionPipeline::knownForPersonalLearning)) mark()
    }
    fun wordChoice(app: String?, prefix: String, word: String, offered: List<String>) {
        if (enabled() && memory.wordChoice(app, prefix, word, offered, SuggestionPipeline::knownForPersonalLearning)) mark()
    }
    fun pairChoice(app: String?, previous: String, word: String, offered: List<String>) {
        if (enabled() && memory.pairChoice(app, previous, word, offered, SuggestionPipeline::knownForPersonalLearning)) mark()
    }
    fun phraseChoice(app: String?, query: PhraseMemory.Query, word: String, offered: List<String>) {
        if (enabled() && memory.phraseChoice(app, query, word, offered, SuggestionPipeline::knownForPhrasePrediction)) mark()
    }
    fun pair(app: String?, previous: String, next: String) {
        if (enabled() && memory.observePair(app, previous, next, SuggestionPipeline::knownForPersonalLearning)) mark()
    }
    fun phrase(app: String?, sequence: List<String>) {
        if (enabled() && memory.observePhrase(app, sequence, SuggestionPipeline::knownForPhrasePrediction)) mark()
    }
    private fun mark() = persistence.mark(AppLearning.DATA, memory::encode)
    private fun save() { persistence.discard(AppLearning.DATA); prefs.put(AppLearning.DATA, memory.encode()) }
    fun clearWords() { memory.clearWords(); save() }
    fun clearPhrases() { memory.clearPhrases(); save() }
    fun removePhrase(text: String) { memory.removePhrase(text); save() }
    fun clear() { memory.clear(); save() }
    companion object {
        private var instance: AppLearningStore? = null
        @Synchronized fun get(context: Context) = instance ?: AppLearningStore(context).also { instance = it }
    }
}
