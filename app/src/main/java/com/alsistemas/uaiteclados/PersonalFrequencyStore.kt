package com.alsistemas.uaiteclados

import android.content.Context

/** Main-thread mutations; immutable indexes may be used by the suggestion worker. */
internal class PersonalFrequencyStore private constructor(context: Context) {
    private val prefs = Prefs(context.applicationContext)
    private val logic = PersonalFrequency().apply { restore(prefs.store.getString(KEY, "").orEmpty()) }
    private val corrections = LearnedCorrections().apply { restore(prefs.store.getString(CORRECTIONS, "").orEmpty()) }
    val size get() = logic.size
    val correctionSize get() = corrections.size
    fun enabled() = prefs.bool(ENABLED, false)
    fun correctionsEnabled() = enabled() && prefs.bool(LEARN_CORRECTIONS, false)
    fun index() = if (enabled()) logic.index() else null
    fun observe(text: String) {
        if (enabled() && logic.observe(text, KeyboardLogic::isKnownWord)) prefs.put(KEY, logic.encode())
    }
    fun observeChoice(raw: String, target: String) {
        if (!enabled()) return
        observe(target)
        if (correctionsEnabled() && corrections.observe(raw, target, KeyboardLogic::isKnownWord)) prefs.put(CORRECTIONS, corrections.encode())
    }
    fun replacement(raw: String) = if (correctionsEnabled()) corrections.replacement(raw, KeyboardLogic::isKnownWord) else null
    fun suggestion(raw: String) = if (correctionsEnabled()) corrections.suggestion(raw, KeyboardLogic::isKnownWord) else null
    fun reject(raw: String) {
        if (correctionsEnabled() && corrections.reject(raw)) prefs.put(CORRECTIONS, corrections.encode())
    }
    fun clear() {
        logic.clear(); corrections.clear()
        prefs.store.edit().remove(KEY).remove(CORRECTIONS).apply()
    }
    companion object {
        const val ENABLED = "personal_frequency_enabled"
        const val KEY = "personal_frequency_counts"
        const val LEARN_CORRECTIONS = "personal_frequency_learn_corrections"
        const val CORRECTIONS = "personal_frequency_corrections"
        private var instance: PersonalFrequencyStore? = null
        @Synchronized fun get(context: Context): PersonalFrequencyStore = instance ?: PersonalFrequencyStore(context).also { instance = it }
    }
}
