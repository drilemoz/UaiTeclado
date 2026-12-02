package com.alsistemas.uaiteclados

import android.content.Context

/** Main-thread mutations; immutable indexes may be used by the suggestion worker. */
internal class PersonalFrequencyStore private constructor(context: Context) {
    private val prefs = Prefs(context.applicationContext)
    private val logic = PersonalFrequency().apply { restore(prefs.store.getString(KEY, "").orEmpty()) }
    val size get() = logic.size
    fun enabled() = prefs.bool(ENABLED, false)
    fun index() = if (enabled()) logic.index() else null
    fun observe(text: String) {
        if (enabled() && logic.observe(text, KeyboardLogic::isKnownWord)) prefs.put(KEY, logic.encode())
    }
    fun clear() { logic.clear(); prefs.store.edit().remove(KEY).apply() }
    companion object {
        const val ENABLED = "personal_frequency_enabled"
        const val KEY = "personal_frequency_counts"
        private var instance: PersonalFrequencyStore? = null
        @Synchronized fun get(context: Context): PersonalFrequencyStore = instance ?: PersonalFrequencyStore(context).also { instance = it }
    }
}
