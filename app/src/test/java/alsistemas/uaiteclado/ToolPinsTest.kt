package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class ToolPinsTest {
    @Test fun defaultsAndSavedOrder() {
        val t = KeyboardToolbarState.Tool.values()
        assertEquals("CLIPBOARD,TRANSLATE,PASTE,VOICE,CORRECT", ToolPins.encode(ToolPins.decode(null)))
        assertEquals(ToolPins.encode(ToolPins.decode(null)), ToolPins.migrateLegacy("CLIPBOARD,TRANSLATE,IMPROVE,CORRECT,VOICE"))
        assertEquals("IMPROVE,VOICE", ToolPins.migrateLegacy("IMPROVE,VOICE"))
        assertEquals("", ToolPins.migrateLegacy(""))
        assertNull(ToolPins.migrateLegacy(null))
        assertEquals(listOf(t[4], t[3]), ToolPins.decode("EMOJI,SETTINGS,EMOJI,INVALID"))
        assertEquals(emptyList<KeyboardToolbarState.Tool>(), ToolPins.decode(""))
        assertEquals(t.take(5), ToolPins.decode(ToolPins.encode(t.toList())))
    }
    @Test fun pinsRespectEnabledTools() {
        val state = KeyboardToolbarState(false, false, false, true, true, false, false, false)
        assertEquals(listOf(KeyboardToolbarState.Tool.CLIPBOARD), state.pinnedTools(ToolPins.decode(null)))
        assertTrue(KeyboardToolbarState.Tool.SETTINGS in state.visibleTools())
    }
    @Test fun bottomKeysKeepLettersCleanAndNumbersWithQuickPunctuation() {
        val letters = KeyboardLayoutRules.bottomKeys(KeyboardLayoutRules.LETTERS, "↵", true, true)
        assertEquals(listOf("123", "espaço", ".", "↵"), letters.map { it.label })
        assertEquals(10f, letters.sumOf { it.weight.toDouble() }.toFloat(), .001f)
        assertFalse(letters.any { it.label == "☺" || it.label == "," || it.label == "⚙" })

        val numbers = KeyboardLayoutRules.bottomKeys(KeyboardLayoutRules.NUMBERS, "↵", true, true)
        assertEquals(listOf("ABC", "☺", ",", "espaço", ".", "↵"), numbers.map { it.label })
        assertEquals(10f, numbers.sumOf { it.weight.toDouble() }.toFloat(), .001f)
        assertFalse(numbers.any { it.label == "⚙" })

        val symbols = KeyboardLayoutRules.bottomKeys(KeyboardLayoutRules.SYMBOLS, "↵", false, false)
        assertEquals(listOf("ABC", ",", "espaço", ".", "↵"), symbols.map { it.label })
        assertEquals(10f, symbols.sumOf { it.weight.toDouble() }.toFloat(), .001f)
    }
}
