package alsistemas.uaiteclado

import android.content.Context

internal class PhraseMemoryStore private constructor(context: Context) {
    private val prefs = Prefs(context.applicationContext)
    private val persistence = LearningPersistence.get(context)
    private val memory = PhraseMemory().apply { restore(prefs.store.getString(DATA, "").orEmpty()) }
    fun enabled() = prefs.bool(ENABLED, false)
    fun entries() = memory.entries()
    fun index() = if (enabled()) memory.index() else null
    fun observe(sequence: List<String>) { if (enabled() && memory.observe(sequence)) persistence.mark(DATA, memory::encode) }
    fun remove(text: String) { if (memory.remove(text)) save() }
    fun clear() { persistence.discard(DATA); memory.clear(); prefs.store.edit().remove(DATA).apply() }
    private fun save() { persistence.discard(DATA); prefs.put(DATA, memory.encode()) }
    companion object {
        const val ENABLED = ImePreferencePolicy.PHRASE_ENABLED
        const val DATA = ImePreferencePolicy.PHRASE_DATA
        private var instance: PhraseMemoryStore? = null
        @Synchronized fun get(context: Context) = instance ?: PhraseMemoryStore(context).also { instance = it }
    }
}
