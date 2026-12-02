package com.alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
import com.alsistemas.uaiteclado.EditorLanguagePolicy.Mode
import com.alsistemas.uaiteclado.EditorLanguagePolicy.Variation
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
            assertEquals(Mode.BLOCKED, mode(v, true, noSuggestions = true))
            assertEquals(Mode.BLOCKED, mode(v, true, completes = true))
        }
    }
    @Test fun searchOnlyUsesNonemptyPrefix() {
        val c = KeyboardLogic.SuggestionContext("redmi", listOf("meu"), EditorTextRules.Clause(',', "oi"))
        assertEquals(KeyboardLogic.SuggestionContext("redmi", emptyList()), EditorLanguagePolicy.searchContext(c))
        assertNull(EditorLanguagePolicy.searchContext(c.copy(prefix = "")))
        assertNull(EditorLanguagePolicy.searchContext(c.copy(personalOnly = true)))
    }
}
