package alsistemas.uaiteclado

import android.content.Context

internal class PhraseMemoryStore private constructor(context: Context) {
    private val appLearning by lazy { AppLearningStore.get(context) }
    private val prefs = Prefs(context.applicationContext)
    private val persistence = LearningPersistence.get(context)
    private val memory = PhraseMemory().apply { restore(prefs.store.getString(DATA, "").orEmpty()) }
    fun enabled() = prefs.bool(ENABLED, false)
    val size get() = memory.size
    fun entries() = memory.entries()
    fun exportData() = memory.encode()
    fun index() = if (enabled()) memory.index() else null
    fun observe(sequence: List<String>) { if (sequence.size >= 2 && enabled() && sequence.all(SuggestionPipeline::knownForPhrasePrediction) && memory.observe(sequence)) persistence.mark(DATA, memory::encode) }
    fun feedback(query: PhraseMemory.Query, selected: String, offered: List<String>) {
        if (enabled() && memory.feedback(query, selected, offered, SuggestionPipeline::knownForPhrasePrediction)) persistence.mark(DATA, memory::encode)
    }
    fun exportArchive() = PhraseArchive.encode(memory.encode())
    fun importArchive(data: String): Boolean {
        if (PhraseArchive.decode(PhraseArchive.encode(data)) != data) return false
        persistence.discard(DATA)
        memory.restore(data)
        appLearning.clearPhrases()
        save()
        return true
    }
    fun remove(text: String) { appLearning.removePhrase(text); if (memory.remove(text)) save() }
    fun clear() { persistence.discard(DATA); memory.clear(); appLearning.clearPhrases(); prefs.store.edit().remove(DATA).apply() }
    private fun save() { persistence.discard(DATA); prefs.put(DATA, memory.encode()) }
    companion object {
        const val ENABLED = ImePreferencePolicy.PHRASE_ENABLED
        const val DATA = ImePreferencePolicy.PHRASE_DATA
        private var instance: PhraseMemoryStore? = null
        @Synchronized fun get(context: Context) = instance ?: PhraseMemoryStore(context).also { instance = it }
    }
}
