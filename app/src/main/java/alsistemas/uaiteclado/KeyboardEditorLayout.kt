package alsistemas.uaiteclado

import android.text.InputType
import android.view.inputmethod.EditorInfo

/** Converts Android editor flags to the testable keyboard layout policy. */
internal object KeyboardEditorLayout {
    fun languageMode(info: EditorInfo?): EditorLanguagePolicy.Mode {
        val type = info?.inputType ?: 0
        if (type and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_PHONE && !isSensitive(info) && !noPersonalizedLearning(info)) return EditorLanguagePolicy.Mode.PHONE
        val variation = when (type and InputType.TYPE_MASK_VARIATION) {
            InputType.TYPE_TEXT_VARIATION_NORMAL, InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE,
            InputType.TYPE_TEXT_VARIATION_LONG_MESSAGE, InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT,
            InputType.TYPE_TEXT_VARIATION_EMAIL_SUBJECT -> EditorLanguagePolicy.Variation.LANGUAGE
            InputType.TYPE_TEXT_VARIATION_FILTER -> EditorLanguagePolicy.Variation.FILTER
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS,
            InputType.TYPE_TEXT_VARIATION_URI -> EditorLanguagePolicy.Variation.ADDRESS
            else -> EditorLanguagePolicy.Variation.OTHER
        }
        return EditorLanguagePolicy.mode(isSensitive(info),
            type and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_TEXT,
            type and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS != 0,
            type and InputType.TYPE_TEXT_FLAG_AUTO_COMPLETE != 0, variation,
            (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION == EditorInfo.IME_ACTION_SEARCH,
            compatible = EditorLanguagePolicy.supportsCompatibility(info?.packageName),
            browserUri = EditorLanguagePolicy.isBrowser(info?.packageName) &&
                type and InputType.TYPE_MASK_VARIATION == InputType.TYPE_TEXT_VARIATION_URI,
            noPersonalizedLearning = noPersonalizedLearning(info))
    }
    fun writingTools(info: EditorInfo?) = EditorLanguagePolicy.allowsWritingTools(
        (info?.inputType ?: 0) and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_TEXT,
        isSensitive(info), noPersonalizedLearning(info))
    fun noPersonalizedLearning(info: EditorInfo?) =
        (info?.imeOptions ?: 0) and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING != 0

    fun isSensitive(info: EditorInfo?): Boolean {
        if (info == null) return true
        val type = info.inputType
        val variation = type and InputType.TYPE_MASK_VARIATION
        return when (type and InputType.TYPE_MASK_CLASS) {
            InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }
    fun field(info: EditorInfo?): KeyboardLayoutRules.Field {
        val type = info?.inputType ?: 0
        return when (type and InputType.TYPE_MASK_CLASS) {
            InputType.TYPE_CLASS_NUMBER -> KeyboardLayoutRules.Field.NUMBER
            InputType.TYPE_CLASS_PHONE -> KeyboardLayoutRules.Field.PHONE
            InputType.TYPE_CLASS_DATETIME -> when (type and InputType.TYPE_MASK_VARIATION) {
                InputType.TYPE_DATETIME_VARIATION_DATE -> KeyboardLayoutRules.Field.DATE
                InputType.TYPE_DATETIME_VARIATION_TIME -> KeyboardLayoutRules.Field.TIME
                else -> KeyboardLayoutRules.Field.DATETIME
            }
            else -> KeyboardLayoutRules.Field.TEXT
        }
    }
    fun restrictedRows(info: EditorInfo?): List<String> {
        val type = info?.inputType ?: 0
        val password = type and InputType.TYPE_MASK_VARIATION == InputType.TYPE_NUMBER_VARIATION_PASSWORD
        return KeyboardLayoutRules.restrictedRows(field(info), !password && type and InputType.TYPE_NUMBER_FLAG_SIGNED != 0,
            !password && type and InputType.TYPE_NUMBER_FLAG_DECIMAL != 0)
    }
    fun multiline(info: EditorInfo?): Boolean {
        val type = info?.inputType ?: 0
        return type and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_TEXT && type and InputType.TYPE_TEXT_FLAG_MULTI_LINE != 0
    }
    fun enter(info: EditorInfo?): KeyboardLayoutRules.Enter {
        val options = info?.imeOptions ?: 0
        val type = info?.inputType ?: 0
        val multiline = type and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_TEXT && type and InputType.TYPE_TEXT_FLAG_MULTI_LINE != 0
        return KeyboardLayoutRules.enter(options and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0, multiline,
            options and EditorInfo.IME_MASK_ACTION, info?.actionLabel?.toString(), info?.actionId ?: 0)
    }
}
