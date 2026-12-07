package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test
import alsistemas.uaiteclado.ImePreferencePolicy.LearningChange

class ImePreferencePolicyTest {
    @Test fun storedKeysRemainCompatible() {
        val expected = listOf(
            ImePreferencePolicy.FREQUENCY_KEY to "personal_frequency_counts",
            ImePreferencePolicy.FREQUENCY_CORRECTIONS to "personal_frequency_corrections",
            ImePreferencePolicy.FREQUENCY_CONTEXT_COUNTS to "personal_frequency_context_counts",
            ImePreferencePolicy.FREQUENCY_ENABLED to "personal_frequency_enabled",
            ImePreferencePolicy.FREQUENCY_LEARN_CORRECTIONS to "personal_frequency_learn_corrections",
            ImePreferencePolicy.FREQUENCY_LEARN_CONTEXT to "personal_frequency_learn_context",
            ImePreferencePolicy.PHRASE_ENABLED to "phrase_learning_enabled",
            ImePreferencePolicy.PHRASE_DATA to "phrase_learning_data",
            ImePreferencePolicy.DICTIONARY_KEY to "personal_dictionary_entries")
        expected.forEach { (actual, value) -> assertEquals(value, actual) }
        assertEquals(9, expected.map { it.first }.distinct().size)
    }
    @Test fun frequencyDataOnlyResetsWordLearning() {
        listOf("personal_frequency_counts", "personal_frequency_corrections", "personal_frequency_context_counts", "personal_frequency_replaced").forEach {
            assertEquals(LearningChange.FREQUENCY_DATA, ImePreferencePolicy.learningChange(it))
        }
    }
    @Test fun frequencyOptionsAreNotGenericPersonalOptions() {
        listOf("personal_frequency_enabled", "personal_frequency_learn_corrections", "personal_frequency_learn_context").forEach {
            assertEquals(LearningChange.FREQUENCY_OPTION, ImePreferencePolicy.learningChange(it))
        }
    }
    @Test fun phraseAndDictionaryChangesRemainDistinct() {
        listOf("phrase_learning_enabled", "phrase_learning_data").forEach {
            assertEquals(LearningChange.PHRASE, ImePreferencePolicy.learningChange(it))
        }
        assertEquals(LearningChange.DICTIONARY_DATA, ImePreferencePolicy.learningChange("personal_dictionary_entries"))
        listOf("personal_dictionary", "personal_learning", "personal_addresses", "personal_future").forEach {
            assertEquals(LearningChange.PERSONAL_OPTION, ImePreferencePolicy.learningChange(it))
        }
    }
    @Test fun toolbarRoutingMatchesExistingSettings() {
        listOf("toolbar_ai", "toolbar_emoji", "toolbar_clipboard", "toolbar_settings", "clipboard_history", "suggestions", "emoji_quick", "emoji_context", "emoji_history").forEach {
            assertTrue(ImePreferencePolicy.affectsToolbar(it))
            assertEquals(LearningChange.NONE, ImePreferencePolicy.learningChange(it))
            assertFalse(ImePreferencePolicy.affectsGeometry(it))
        }
    }
    @Test fun geometryRoutingIsIndependent() {
        listOf("height", "key_text_size", KeyboardGeometry.KEY_RADIUS_PREF, KeyboardGeometry.KEY_INSET_X_PREF, KeyboardGeometry.KEY_INSET_Y_PREF, OneHandMode.PREF).forEach {
            assertTrue(ImePreferencePolicy.affectsGeometry(it))
            assertFalse(ImePreferencePolicy.affectsToolbar(it))
            assertEquals(LearningChange.NONE, ImePreferencePolicy.learningChange(it))
        }
    }
    @Test fun unknownAndNullKeysAreSafe() {
        listOf(null, "", "theme", "capitalization", "autocorrect", "toolbar_future", "personal", "phrase_learning_future").forEach {
            assertFalse(ImePreferencePolicy.affectsToolbar(it))
            assertFalse(ImePreferencePolicy.affectsGeometry(it))
            assertEquals(LearningChange.NONE, ImePreferencePolicy.learningChange(it))
        }
    }
}
