package com.alsistemas.uaiteclados

/** Language assistance is independent of keyboard layout and editor privacy. */
internal object EditorLanguagePolicy {
    enum class Mode { BLOCKED, LANGUAGE, SEARCH, ADDRESS }
    enum class Variation { LANGUAGE, FILTER, ADDRESS, OTHER }
    fun mode(privateEditor: Boolean, text: Boolean, noSuggestions: Boolean, appCompletes: Boolean,
        variation: Variation, searchAction: Boolean): Mode {
        if (privateEditor || !text || noSuggestions || appCompletes) return Mode.BLOCKED
        return when (variation) {
            Variation.ADDRESS -> Mode.ADDRESS
            Variation.FILTER -> Mode.SEARCH
            Variation.LANGUAGE -> if (searchAction) Mode.SEARCH else Mode.LANGUAGE
            Variation.OTHER -> Mode.BLOCKED
        }
    }
    fun searchContext(context: KeyboardLogic.SuggestionContext): KeyboardLogic.SuggestionContext? =
        context.takeIf { it.prefix.isNotEmpty() && !it.personalOnly }
            ?.copy(previous = emptyList(), clause = null)
}
