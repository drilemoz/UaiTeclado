package alsistemas.uaiteclado

/** Immutable inputs from the IME; no editor or Android access on the worker. */
internal data class SuggestionRequest(val context: KeyboardLogic.SuggestionContext, val cacheEpoch: Long,
    val personal: PersonalDictionaryLogic.SuggestionIndex?, val frequency: PersonalFrequency.Index?,
    val learned: String?, val contextual: PersonalContext.Index?, val phrases: PhraseMemory.Index? = null, val allowAddWord: Boolean = false)
internal data class SuggestionResult(val words: List<String>, val linguistic: List<String>, val addWord: String? = null, val automatic: List<String> = emptyList(), val extra: List<String> = emptyList())

internal object SuggestionPipeline {
    fun compute(request: SuggestionRequest): SuggestionResult {
        val context = request.context
        val phrases = context.phrase?.let { request.phrases?.suggest(it) }.orEmpty()
        if (context.phraseOnly) return SuggestionResult((listOf(context.prefix) + phrases).distinct().take(3), emptyList())
        val personal = request.personal?.suggest(context.prefix, context.personalOnly).orEmpty()
        val shortlist = if (context.personalOnly) emptyList() else KeyboardLogic.expandedSuggestions(context, request.cacheEpoch)
        val linguistic = shortlist.take(3)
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
        // Curated names remain manual alternatives; do not alter linguistic evidence.
        val vocabulary = if (!context.personalOnly && personal.isEmpty() && request.learned == null && cities.isEmpty() && context.prefix.length in 2..32)
            VocabularyLexicon.suggest(context.prefix, KeyboardLogic.isKnownWord(context.prefix)) else emptyList()
        val withVocabulary = if (vocabulary.isEmpty()) withCities else {
            val exact = vocabulary.firstOrNull { WordForms.fold(it) == WordForms.fold(context.prefix) }
            val alternatives = withCities.filter { it != context.prefix && it !in vocabulary }
            val preferred = if (exact != null || !KeyboardLogic.isKnownWord(context.prefix)) vocabulary + alternatives
                else alternatives.take(1) + vocabulary + alternatives.drop(1)
            (listOf(context.prefix) + preferred).distinct().take(3)
        }
        val addWord = context.prefix.takeIf { raw ->
            request.allowAddWord && !context.personalOnly && request.personal != null &&
                withVocabulary.contains(raw) && PersonalDictionaryLogic.kind(raw) == PersonalDictionaryLogic.Kind.WORD &&
                !request.personal.containsWord(raw) && !PersonalDictionaryLogic.isEditorialError(raw) && !KeyboardLogic.isKnownWord(raw) &&
                !VocabularyLexicon.recognizes(raw) && !CityLexicon.contains(raw)
        }
        return SuggestionResult(withVocabulary,
            // Keep unpersonalized linguistic results separate from verified automatic evidence.
            words.filterNot { it in personal }, addWord,
            if (context.personalOnly) emptyList() else KeyboardLogic.verifiedAutomaticEvidence(context.prefix, linguistic),
            // Extra candidates are manual only; they do not affect the existing three slots or automatic evidence.
            if (context.personalOnly) emptyList() else (shortlist + personal).filterNot { it in withVocabulary }
                .distinct().take((SuggestionRanking.CANDIDATE_LIMIT + 1 - withVocabulary.size).coerceAtLeast(0)))
    }
}
