package alsistemas.uaiteclado

/** Classifies external settings notifications without Android, editor data or side effects. */
internal object ImePreferencePolicy {
    const val FREQUENCY_LEARN_CONTEXT = "personal_frequency_learn_context"
    const val FREQUENCY_CONTEXT_COUNTS = "personal_frequency_context_counts"
    const val FREQUENCY_ENABLED = "personal_frequency_enabled"
    const val FREQUENCY_REPLACED = "personal_frequency_replaced"
    const val FREQUENCY_KEY = "personal_frequency_counts"
    const val FREQUENCY_LEARN_CORRECTIONS = "personal_frequency_learn_corrections"
    const val FREQUENCY_CORRECTIONS = "personal_frequency_corrections"
    const val PHRASE_ENABLED = "phrase_learning_enabled"
    const val PHRASE_DATA = "phrase_learning_data"
    const val DICTIONARY_KEY = "personal_dictionary_entries"

    enum class LearningChange { NONE, PHRASE, FREQUENCY_DATA, FREQUENCY_OPTION, DICTIONARY_DATA, PERSONAL_OPTION }

    fun learningChange(key: String?): LearningChange = when (key) {
        PHRASE_ENABLED, PHRASE_DATA -> LearningChange.PHRASE
        FREQUENCY_KEY, FREQUENCY_CORRECTIONS, FREQUENCY_CONTEXT_COUNTS, FREQUENCY_REPLACED -> LearningChange.FREQUENCY_DATA
        FREQUENCY_ENABLED, FREQUENCY_LEARN_CORRECTIONS, FREQUENCY_LEARN_CONTEXT -> LearningChange.FREQUENCY_OPTION
        DICTIONARY_KEY -> LearningChange.DICTIONARY_DATA
        else -> if (key?.startsWith("personal_") == true) LearningChange.PERSONAL_OPTION else LearningChange.NONE
    }

    private val toolbarKeys = setOf(ToolPins.PREF, ToolPins.MENU_PREF, ToolPins.MENU_UNPINNED_FIRST_PREF, KeyboardGeometry.TOOL_LABELS_PREF, "toolbar_voice", "toolbar_ai", "toolbar_emoji", "toolbar_clipboard", "toolbar_settings",
        "clipboard_history", "suggestions", "emoji_quick", "emoji_context", "emoji_history")
    fun affectsToolbar(key: String?): Boolean = key != null && key in toolbarKeys
    fun affectsGeometry(key: String?): Boolean = key == "height" || key == "key_text_size" || key == KeyboardGeometry.KEY_RADIUS_PREF || key == KeyboardGeometry.KEY_INSET_X_PREF || key == KeyboardGeometry.KEY_INSET_Y_PREF || key == OneHandMode.PREF
}
