package alsistemas.uaiteclado

import android.content.Context

/** Main-thread mutations; immutable indexes may be used by the suggestion worker. */
internal class PersonalFrequencyStore private constructor(context: Context) {
    private val appLearning by lazy { AppLearningStore.get(context) }
    private val prefs = Prefs(context.applicationContext)
    private val persistence = LearningPersistence.get(context)
    private val logic = PersonalFrequency().apply { restore(prefs.store.getString(KEY, "").orEmpty()) }
    private val corrections = LearnedCorrections().apply { restore(prefs.store.getString(CORRECTIONS, "").orEmpty()) }
    private val contextCounts = PersonalContext().apply { restore(prefs.store.getString(CONTEXT_COUNTS, "").orEmpty()) }
    private fun knownForLearning(word: String) = SuggestionPipeline.knownForPersonalLearning(word)
    val contextSize get() = contextCounts.size
    fun contextEnabled() = enabled() && prefs.bool(LEARN_CONTEXT, false)
    fun contextIndex() = if (contextEnabled()) contextCounts.index() else null
    fun observeContext(previous: String, next: String) {
        if (contextEnabled() && contextCounts.observe(previous, next, ::knownForLearning)) persistence.mark(CONTEXT_COUNTS, contextCounts::encode)
    }
    val size get() = logic.size
    val correctionSize get() = corrections.size
    fun enabled() = prefs.bool(ENABLED, false)
    fun correctionsEnabled() = enabled() && prefs.bool(LEARN_CORRECTIONS, false)
    fun index() = if (enabled()) logic.index() else null
    fun observe(text: String) {
        if (enabled() && logic.observe(text, ::knownForLearning)) persistence.mark(KEY, logic::encode)
    }
    fun observeChoice(raw: String, target: String, offered: List<String> = emptyList()) {
        if (!enabled()) return
        if (logic.observeChoice(raw, target, offered, ::knownForLearning)) persistence.mark(KEY, logic::encode)
        if (correctionsEnabled() && !PhraseMemory.sensitive(raw) && !PhraseMemory.sensitive(target) && corrections.observe(raw, target, KeyboardLogic::isKnownWord)) {
            persistence.mark(CORRECTIONS, corrections::encode)
            // Keeping the original is an explicit rejection, just like undo.
            if (raw.equals(target, ignoreCase = true)) persistence.flushKey(CORRECTIONS)
        }
    }
    fun observeContextChoice(previous: String, next: String, offered: List<String>) {
        if (contextEnabled() && contextCounts.observeChoice(previous, next, offered, ::knownForLearning))
            persistence.mark(CONTEXT_COUNTS, contextCounts::encode)
    }
    fun exportLearning(): LearningArchive.Data = LearningArchive.withoutSensitive(LearningArchive.Data(logic.encode(), contextCounts.encode(), corrections.encode()))
    fun importLearning(data: LearningArchive.Data): Boolean {
        // Revalidate before touching live state; pending writes must not resurrect replaced data.
        val validated = LearningArchive.decode(LearningArchive.encode(data)) ?: return false
        val manualCorrections = LearningArchive.manualCorrections(validated.corrections)
        persistence.discard(KEY, CORRECTIONS, CONTEXT_COUNTS)
        appLearning.clearWords()
        logic.restore(validated.frequency); contextCounts.restore(validated.context); corrections.restore(manualCorrections)
        prefs.store.edit().putString(KEY, logic.encode()).putString(CONTEXT_COUNTS, contextCounts.encode())
            .putString(CORRECTIONS, corrections.encode()).putBoolean(ImePreferencePolicy.FREQUENCY_REPLACED, !prefs.bool(ImePreferencePolicy.FREQUENCY_REPLACED, false)).apply()
        return true
    }
    fun replacement(raw: String) = if (correctionsEnabled() && !PhraseMemory.sensitive(raw)) corrections.replacement(raw, KeyboardLogic::isKnownWord)?.takeUnless { PhraseMemory.sensitive(it) } else null
    fun suggestion(raw: String) = if (correctionsEnabled() && !PhraseMemory.sensitive(raw)) corrections.suggestion(raw, KeyboardLogic::isKnownWord)?.takeUnless { PhraseMemory.sensitive(it) } else null
    fun reject(raw: String) {
        if (correctionsEnabled() && corrections.reject(raw)) {
            persistence.mark(CORRECTIONS, corrections::encode)
            persistence.flushKey(CORRECTIONS)
        }
    }
    fun clear() {
        persistence.discard(KEY, CORRECTIONS, CONTEXT_COUNTS)
        logic.clear(); corrections.clear(); contextCounts.clear()
        appLearning.clearWords()
        prefs.store.edit().remove(KEY).remove(CORRECTIONS).remove(CONTEXT_COUNTS)
            .putBoolean(ImePreferencePolicy.FREQUENCY_REPLACED, !prefs.bool(ImePreferencePolicy.FREQUENCY_REPLACED, false)).apply()
    }
    companion object {
        const val LEARN_CONTEXT = ImePreferencePolicy.FREQUENCY_LEARN_CONTEXT
        const val CONTEXT_COUNTS = ImePreferencePolicy.FREQUENCY_CONTEXT_COUNTS
        const val ENABLED = ImePreferencePolicy.FREQUENCY_ENABLED
        const val KEY = ImePreferencePolicy.FREQUENCY_KEY
        const val LEARN_CORRECTIONS = ImePreferencePolicy.FREQUENCY_LEARN_CORRECTIONS
        const val CORRECTIONS = ImePreferencePolicy.FREQUENCY_CORRECTIONS
        private var instance: PersonalFrequencyStore? = null
        @Synchronized fun get(context: Context): PersonalFrequencyStore = instance ?: PersonalFrequencyStore(context).also { instance = it }
    }
}
