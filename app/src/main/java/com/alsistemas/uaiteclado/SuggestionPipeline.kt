package com.alsistemas.uaiteclado

/** Immutable inputs from the IME; no editor or Android access on the worker. */
internal data class SuggestionRequest(val context: KeyboardLogic.SuggestionContext, val cacheEpoch: Long,
    val personal: PersonalDictionaryLogic.SuggestionIndex?, val frequency: PersonalFrequency.Index?,
    val learned: String?, val contextual: PersonalContext.Index?, val phrases: PhraseMemory.Index? = null)
internal data class SuggestionResult(val words: List<String>, val linguistic: List<String>)

internal object SuggestionPipeline {
    fun compute(request: SuggestionRequest): SuggestionResult {
        val context = request.context
        val phrases = context.phrase?.let { request.phrases?.suggest(it) }.orEmpty()
        if (context.phraseOnly) return SuggestionResult((listOf(context.prefix) + phrases).distinct().take(3), emptyList())
        val personal = request.personal?.suggest(context.prefix, context.personalOnly).orEmpty()
        val linguistic = if (context.personalOnly) emptyList() else KeyboardLogic.suggestions(context, request.cacheEpoch)
        val words = if (context.personalOnly) personal
            else if (personal.isEmpty()) linguistic
            else (listOf(context.prefix) + personal + linguistic.drop(1)).distinct().take(3)
        val ranked = request.frequency?.rank(context, words, personal) ?: words
        val contextual = request.contextual?.rank(context, ranked, personal, KeyboardLogic::isKnownWord) ?: ranked
        val base = LearnedCorrections.prioritize(context.prefix, contextual, personal, request.learned)
        val display = if (phrases.isEmpty() || context.personalOnly || personal.isNotEmpty()) base
            else if (context.prefix.isEmpty()) (phrases + base).distinct().take(3)
            else (listOf(context.prefix) + base.drop(1).take(1) + phrases + base.drop(1)).distinct().take(3)
        // Places are explicit suggestions only, never inputs for autocorrection.
        val cityEligible = !context.personalOnly && personal.isEmpty() && request.learned == null && context.prefix.length in 3..32
        val knownPrefix = cityEligible && KeyboardLogic.isKnownWord(context.prefix)
        val cities = if (cityEligible) CityLexicon.suggest(context.prefix, knownPrefix) else emptyList()
        val withCities = if (cities.isEmpty()) display else {
            val exactOrUnknown = !knownPrefix ||
                cities.any { WordForms.fold(it) == WordForms.fold(context.prefix) }
            val alternatives = display.filter { it != context.prefix && cities.none { city -> city.equals(it, ignoreCase = true) } }
            (listOf(context.prefix) + (if (exactOrUnknown) cities + alternatives else alternatives.take(1) + cities + alternatives.drop(1))).distinct().take(3)
        }
        return SuggestionResult(withCities,
            // Keep the exact non-frequency suggestion path for automatic correction.
            words.filterNot { it in personal })
    }
}
