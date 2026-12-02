package com.alsistemas.uaiteclado

import android.content.Context

internal class PhraseMemoryStore private constructor(context: Context) {
    private val prefs = Prefs(context.applicationContext)
    private val memory = PhraseMemory().apply { restore(prefs.store.getString(DATA, "").orEmpty()) }
    fun enabled() = prefs.bool(ENABLED, false)
    fun entries() = memory.entries()
    fun index() = if (enabled()) memory.index() else null
    fun observe(sequence: List<String>) { if (enabled() && memory.observe(sequence)) save() }
    fun remove(text: String) { if (memory.remove(text)) save() }
    fun clear() { memory.clear(); prefs.store.edit().remove(DATA).apply() }
    private fun save() = prefs.put(DATA, memory.encode())
    companion object {
        const val ENABLED = "phrase_learning_enabled"
        const val DATA = "phrase_learning_data"
        private var instance: PhraseMemoryStore? = null
        @Synchronized fun get(context: Context) = instance ?: PhraseMemoryStore(context).also { instance = it }
    }
}
