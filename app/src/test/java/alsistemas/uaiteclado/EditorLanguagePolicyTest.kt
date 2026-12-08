package alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
import alsistemas.uaiteclado.EditorLanguagePolicy.Mode
import alsistemas.uaiteclado.EditorLanguagePolicy.Variation
class EditorLanguagePolicyTest : LexiconTestBase() {
    private fun mode(v: Variation = Variation.LANGUAGE, search: Boolean = false, privateEditor: Boolean = false, text: Boolean = true, noSuggestions: Boolean = false, completes: Boolean = false) = EditorLanguagePolicy.mode(privateEditor, text, noSuggestions, completes, v, search)
    @Test fun separatesSearchAndLanguage() {
        assertEquals(Mode.LANGUAGE, mode())
        assertEquals(Mode.SEARCH, mode(search = true))
        assertEquals(Mode.SEARCH, mode(Variation.FILTER))
        assertEquals(Mode.ADDRESS, mode(Variation.ADDRESS, true))
        assertEquals(Mode.BLOCKED, mode(Variation.OTHER, true))
    }
    @Test fun restrictionsAlwaysWin() {
        for (v in Variation.values()) {
            assertEquals(Mode.BLOCKED, mode(v, true, privateEditor = true))
            assertEquals(Mode.BLOCKED, mode(v, true, text = false))
            assertEquals(if (v == Variation.LANGUAGE || v == Variation.FILTER) Mode.LOCAL_SEARCH else Mode.BLOCKED, mode(v, true, noSuggestions = true))
            assertEquals(Mode.BLOCKED, mode(v, true, completes = true))
        }
    }
    @Test fun compatibilityRestoresProseWithoutChangingOtherApps() {
        for (pkg in listOf("com.google.android.apps.bard", "com.google.android.googlequicksearchbox", "com.android.chrome", "com.chrome.beta", "com.chrome.dev", "com.chrome.canary")) {
            val compatible = EditorLanguagePolicy.supportsCompatibility(pkg)
            assertTrue(compatible)
            assertEquals(Mode.LANGUAGE, EditorLanguagePolicy.mode(false, true, true, false, Variation.LANGUAGE, false, compatible))
            assertEquals(Mode.LANGUAGE, EditorLanguagePolicy.mode(false, true, false, true, Variation.LANGUAGE, false, compatible))
            for (v in Variation.values()) {
                assertEquals(Mode.BLOCKED, EditorLanguagePolicy.mode(true, true, true, true, v, false, compatible))
                assertEquals(Mode.BLOCKED, EditorLanguagePolicy.mode(false, false, true, true, v, false, compatible))
            }
            assertEquals(Mode.BLOCKED, EditorLanguagePolicy.mode(false, true, true, true, Variation.OTHER, false, compatible))
        }
        assertFalse(EditorLanguagePolicy.supportsCompatibility("com.android.chrome.fake"))
        assertFalse(EditorLanguagePolicy.supportsCompatibility(null))
    }
    @Test fun browserAddressHasSuggestionsEvenWithoutPersonalDictionary() {
        val mode = EditorLanguagePolicy.mode(false, true, true, true, Variation.ADDRESS, false, compatible = true, browserUri = true)
        assertEquals(Mode.BROWSER_ADDRESS, mode)
        assertTrue(EditorLanguagePolicy.allowsSuggestions(mode, false))
        assertTrue(EditorLanguagePolicy.addressField(mode))
        assertTrue(EditorLanguagePolicy.searchField(mode))
        assertTrue(EditorLanguagePolicy.allowsPersonalSuggestions(mode))
    }
    @Test fun noLearningUsesPublicLocalSuggestionsOnly() {
        val prose = EditorLanguagePolicy.mode(false, true, true, false, Variation.LANGUAGE, false, compatible = true, noPersonalizedLearning = true)
        val search = EditorLanguagePolicy.mode(false, true, false, false, Variation.FILTER, true, noPersonalizedLearning = true)
        val uri = EditorLanguagePolicy.mode(false, true, true, false, Variation.ADDRESS, false, compatible = true, browserUri = true, noPersonalizedLearning = true)
        assertEquals(Mode.LOCAL_LANGUAGE, prose)
        assertEquals(Mode.LOCAL_SEARCH, search)
        assertEquals(Mode.LOCAL_BROWSER_ADDRESS, uri)
        for (mode in listOf(prose, search, uri)) {
            assertTrue(EditorLanguagePolicy.localOnly(mode))
            assertTrue(EditorLanguagePolicy.allowsSuggestions(mode, false))
            assertFalse(EditorLanguagePolicy.allowsPersonalSuggestions(mode))
        }
        assertTrue(EditorLanguagePolicy.addressField(uri))
        assertTrue(EditorLanguagePolicy.searchField(uri))
    }
    @Test fun searchOnlyUsesNonemptyPrefix() {
        val c = KeyboardLogic.SuggestionContext("redmi", listOf("meu"), EditorTextRules.Clause(',', "oi"))
        assertEquals(KeyboardLogic.SuggestionContext("redmi", emptyList()), EditorLanguagePolicy.searchContext(c))
        assertNull(EditorLanguagePolicy.searchContext(c.copy(prefix = "")))
        assertNull(EditorLanguagePolicy.searchContext(c.copy(personalOnly = true)))
    }
}
