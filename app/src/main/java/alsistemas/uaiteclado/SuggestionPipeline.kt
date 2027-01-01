package alsistemas.uaiteclado

/** Immutable inputs from the IME; no editor or Android access on the worker. */
internal data class SuggestionRequest(val context: KeyboardLogic.SuggestionContext, val cacheEpoch: Long,
    val personal: PersonalDictionaryLogic.SuggestionIndex?, val frequency: PersonalFrequency.Index?,
    val learned: String?, val contextual: PersonalContext.Index?, val phrases: PhraseMemory.Index? = null, val allowAddWord: Boolean = false,
    val touch: AdaptiveTouch.Evidence? = null, val app: AppLearning.Index? = null)
internal data class SuggestionResult(val words: List<String>, val linguistic: List<String>, val addWord: String? = null, val automatic: List<String> = emptyList(), val extra: List<String> = emptyList(), val spacingChoice: String? = null, val punctuationChoice: String? = null)

internal object SuggestionPipeline {
    internal fun knownForPersonalLearning(word: String) = (KeyboardLogic.isKnownWord(word) || VocabularyLexicon.recognizesExact(word)) &&
        !PersonalDictionaryLogic.isEditorialError(word) && !PhraseMemory.sensitive(word)
    internal fun knownForPhrasePrediction(word: String) = word.all(Char::isDigit) || DeviceCompletions.modelToken(word) ||
        (PhraseArchive.eligible(word) && (KeyboardLogic.isKnownWord(word) || VocabularyLexicon.recognizesExact(word)) && !PersonalDictionaryLogic.isEditorialError(word))
    /** Phrases repeated by the user may hold words the dictionaries lack ("hashtags"). */
    internal fun learnableInPhrase(word: String) = knownForPhrasePrediction(word) ||
        (word.length >= 3 && PhraseArchive.eligible(word) && !PersonalDictionaryLogic.isEditorialError(word))
    fun compute(request: SuggestionRequest): SuggestionResult {
        val context = request.context
        val phrases = context.phrase?.let {
            (request.app?.phrases?.suggest(it, ::learnableInPhrase).orEmpty() +
                request.phrases?.suggest(it, ::learnableInPhrase).orEmpty()).distinct().take(3)
        }.orEmpty()
        if (context.phraseOnly) return SuggestionResult((listOf(context.prefix) + phrases).distinct().take(3), emptyList())
        SuggestionCancellation.checkpoint()
        val personal = request.personal?.suggest(context.prefix, context.personalOnly, context.phoneOnly).orEmpty()
        if (context.phoneOnly) return SuggestionResult(personal, emptyList())
        if (context.personalOnly) return SuggestionResult((personal + DeviceCompletions.emailDomains(context.prefix)).distinct().take(3), emptyList())
        val shortlist = if (context.personalOnly) emptyList() else KeyboardLogic.expandedSuggestions(context, request.cacheEpoch)
        SuggestionCancellation.checkpoint()
        val linguistic = shortlist.take(3)
        val words = if (context.personalOnly) personal
            else if (personal.isEmpty()) linguistic
            else (listOf(context.prefix) + personal + linguistic.drop(1)).distinct().take(3)
        val ranked = request.frequency?.rank(context, words, personal, ::knownForPersonalLearning) ?: words
        SuggestionCancellation.checkpoint()
        val contextual = request.contextual?.rank(context, ranked, personal, ::knownForPersonalLearning) ?: ranked
        val localWords = request.app?.words?.rank(context, contextual, personal, ::knownForPersonalLearning) ?: contextual
        val localContext = request.app?.context?.rank(context, localWords, personal, ::knownForPersonalLearning) ?: localWords
        val base = LearnedCorrections.prioritize(context.prefix, localContext, personal, request.learned)
        val display = if (phrases.isEmpty() || context.personalOnly) base
            else if (context.prefix.isEmpty()) (phrases.take(1) + base.take(1) + phrases.drop(1) + base).distinct().take(3)
            else (listOf(context.prefix) + base.drop(1).take(1) + phrases + base.drop(1)).distinct().take(3)
        // Places are explicit suggestions only, never inputs for autocorrection.
        SuggestionCancellation.checkpoint()
        // Reuse the exact lookup for cities, vocabulary and dictionary eligibility.
        val knownPrefix by lazy(LazyThreadSafetyMode.NONE) { KeyboardLogic.isKnownWord(context.prefix) }
        val cityEligible = !context.personalOnly && personal.isEmpty() && request.learned == null && context.prefix.length in 3..32
        val cities = if (cityEligible) CityLexicon.suggest(context.prefix, knownPrefix) else emptyList()
        val withCities = if (cities.isEmpty()) display else {
            val exactOrUnknown = !knownPrefix ||
                cities.any { WordForms.fold(it) == WordForms.fold(context.prefix) }
            val alternatives = display.filter { it != context.prefix && cities.none { city -> city.equals(it, ignoreCase = true) } }
            (listOf(context.prefix) + (if (exactOrUnknown) cities + alternatives else alternatives.take(1) + cities + alternatives.drop(1))).distinct().take(3)
        }
        // Curated names remain manual alternatives; do not alter linguistic evidence.
        val vocabulary = if (!context.personalOnly && personal.isEmpty() && request.learned == null && cities.isEmpty() && context.prefix.length in 2..32)
            VocabularyLexicon.suggest(context.prefix, knownPrefix) else emptyList()
        val withVocabulary = if (vocabulary.isEmpty()) withCities else {
            val exact = vocabulary.firstOrNull { WordForms.fold(it) == WordForms.fold(context.prefix) }
            val alternatives = withCities.filter { it != context.prefix && it !in vocabulary }
            val preferred = if (exact != null || !knownPrefix) vocabulary + alternatives
                else alternatives.take(1) + vocabulary + alternatives.drop(1)
            (listOf(context.prefix) + preferred).distinct().take(3)
        }
        // Manual spacing is separate from linguistic/automatic evidence and personal learning.
        val spacing = context.spacing?.takeIf { !context.personalOnly && personal.isEmpty() &&
            request.learned == null && SpacingCorrection.eligible(it, request.personal) }?.replacement
        val punctuation = context.punctuation?.takeIf { !context.personalOnly && personal.isEmpty() &&
            request.learned == null && ContextualPunctuation.eligible(it, request.personal) }?.replacement
            ?.takeUnless { it == spacing }
        val manual = spacing ?: punctuation
        val touch = if (manual == null && !context.personalOnly && personal.isEmpty() && request.learned == null &&
            cities.isEmpty() && vocabulary.isEmpty() && request.touch != null)
            AdaptiveTouch.candidates(context.prefix, request.touch, KeyboardLogic::isKnownWord) {
                KeyboardLogic.hasKnownFoldedWord(it) || request.personal?.containsWord(it) == true ||
                    VocabularyLexicon.recognizes(it) || CityLexicon.contains(it)
            } else emptyList()
        // Retain the original and best existing alternative. Touch evidence is manual only.
        val touchDisplay = if (touch.isEmpty()) withVocabulary else
            (listOf(context.prefix) + withVocabulary.filterNot { it == context.prefix }.take(1) + touch + withVocabulary).distinct().take(3)
        val devices = DeviceCompletions.suggest(context.prefix)
        val explicit = if (personal.isEmpty() && manual == null && (devices.isNotEmpty() || phrases.isNotEmpty()) && !context.personalOnly)
            (listOf(context.prefix).filter(String::isNotEmpty) + phrases + devices + touchDisplay).distinct().take(3) else touchDisplay
        val dominant = if (context.personalOnly || personal.isNotEmpty() || manual != null || phrases.isNotEmpty() || devices.isNotEmpty() ||
            request.personal?.containsWord(context.prefix) == true) null else KeyboardLogic.dominantCorrection(context.prefix)
        val visible = if (dominant != null) (listOf(context.prefix, dominant) + explicit).distinct().take(3) else if (manual == null) explicit else
            (listOf(context.prefix).filter(String::isNotEmpty) + manual + withVocabulary).filter(String::isNotEmpty).distinct().take(3)
        val addWord = context.prefix.takeIf { raw ->
            request.allowAddWord && !context.personalOnly && request.personal != null &&
                visible.contains(raw) && PersonalDictionaryLogic.kind(raw) == PersonalDictionaryLogic.Kind.WORD &&
                !request.personal.containsWord(raw) && !PersonalDictionaryLogic.isEditorialError(raw) && !knownPrefix &&
                !VocabularyLexicon.recognizes(raw) && !CityLexicon.contains(raw)
        }
        // Editorial phrase completions are extra choices only, never evidence or learned spellings.
        val editorialPhrases = if (!context.personalOnly && context.clause == null && personal.isEmpty() &&
            request.learned == null && manual == null)
            ContextWords.predictPhrases(context.previous, context.prefix) else emptyList()
        // More editorial continuations are manual only. Do not fill the visible strip
        // with less-specific contexts or alter the linguistic evidence used for Space.
        val moreNext = if (!context.personalOnly && context.prefix.isEmpty() && context.clause == null && manual == null && personal.isEmpty())
            ContextWords.expandedNext(context.previous).filterNot { it in visible || it in shortlist || PersonalDictionaryLogic.isEditorialError(it) }.take(4)
            else emptyList()
        val phraseExtras = if (personal.isEmpty() && manual == null) phrases else emptyList()
        // Never drop a competing automatic candidate: it may block an ambiguous correction.
        // But if the leading verified correction is no longer visible, disable fuzzy evidence.
        SuggestionCancellation.checkpoint()
        val automatic = if (context.personalOnly) emptyList() else
            KeyboardLogic.verifiedAutomaticEvidence(context.prefix, linguistic, visible)
        SuggestionCancellation.checkpoint()
        return SuggestionResult(visible,
            // Keep unpersonalized linguistic results separate from verified automatic evidence.
            words.filterNot { it in personal }, addWord,
            automatic,
            // Extra candidates are manual only; they do not affect the existing three slots or automatic evidence.
            if (context.personalOnly) emptyList() else (listOfNotNull(punctuation) + touch + phraseExtras + devices + editorialPhrases + moreNext + withVocabulary + shortlist + personal).filterNot { it in visible }
                .distinct().take((SuggestionRanking.CANDIDATE_LIMIT + 1 - visible.size).coerceAtLeast(0)), spacing, punctuation)
    }
}
