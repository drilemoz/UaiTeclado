package alsistemas.uaiteclado

/** Language assistance is independent of keyboard layout and editor privacy. */
internal object EditorLanguagePolicy {
    enum class Mode { BLOCKED, LANGUAGE, SEARCH, ADDRESS, BROWSER_ADDRESS, LOCAL_LANGUAGE, LOCAL_SEARCH, LOCAL_BROWSER_ADDRESS }
    enum class Variation { LANGUAGE, FILTER, ADDRESS, OTHER }

    private val chromePackages = setOf("com.android.chrome", "com.chrome.beta", "com.chrome.dev", "com.chrome.canary")
    private val geminiPackages = setOf("com.google.android.apps.bard", "com.google.android.googlequicksearchbox")
    fun isBrowser(packageName: String?) = packageName in chromePackages
    fun supportsCompatibility(packageName: String?) = isBrowser(packageName) || packageName in geminiPackages

    fun mode(privateEditor: Boolean, text: Boolean, noSuggestions: Boolean, appCompletes: Boolean,
        variation: Variation, searchAction: Boolean, compatible: Boolean = false,
        browserUri: Boolean = false, noPersonalizedLearning: Boolean = false): Mode {
        // Passwords, non-text and unknown variations never get a compatibility override.
        if (privateEditor || !text || variation == Variation.OTHER) return Mode.BLOCKED
        if ((noSuggestions || appCompletes) && !compatible) return Mode.BLOCKED
        val normal = when (variation) {
            Variation.ADDRESS -> if (browserUri && compatible) Mode.BROWSER_ADDRESS else Mode.ADDRESS
            Variation.FILTER -> Mode.SEARCH
            Variation.LANGUAGE -> if (searchAction) Mode.SEARCH else Mode.LANGUAGE
            Variation.OTHER -> Mode.BLOCKED
        }
        // Incognito/no-learning fields may show only public, local dictionary results.
        if (!noPersonalizedLearning) return normal
        return when (normal) {
            Mode.LANGUAGE -> Mode.LOCAL_LANGUAGE
            Mode.SEARCH -> Mode.LOCAL_SEARCH
            Mode.BROWSER_ADDRESS -> Mode.LOCAL_BROWSER_ADDRESS
            else -> Mode.BLOCKED
        }
    }
    fun localOnly(mode: Mode) = mode == Mode.LOCAL_LANGUAGE || mode == Mode.LOCAL_SEARCH || mode == Mode.LOCAL_BROWSER_ADDRESS
    fun addressField(mode: Mode) = mode == Mode.ADDRESS || mode == Mode.BROWSER_ADDRESS || mode == Mode.LOCAL_BROWSER_ADDRESS
    fun searchField(mode: Mode) = mode == Mode.SEARCH || mode == Mode.LOCAL_SEARCH || mode == Mode.BROWSER_ADDRESS || mode == Mode.LOCAL_BROWSER_ADDRESS
    fun allowsSuggestions(mode: Mode, personal: Boolean) = when (mode) {
        Mode.BLOCKED -> false
        Mode.ADDRESS -> personal
        else -> true
    }
    fun allowsPersonalSuggestions(mode: Mode) = mode == Mode.LANGUAGE || mode == Mode.ADDRESS || mode == Mode.BROWSER_ADDRESS
    fun searchContext(context: KeyboardLogic.SuggestionContext): KeyboardLogic.SuggestionContext? =
        context.takeIf { it.prefix.isNotEmpty() && !it.personalOnly }
            ?.copy(previous = emptyList(), clause = null, spacing = null, punctuation = null)
}
