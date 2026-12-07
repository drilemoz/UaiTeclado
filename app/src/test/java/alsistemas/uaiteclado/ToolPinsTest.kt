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
    @Test fun bottomKeysKeepPunctuationAdjacentAndTotalWeight() {
        for (page in 0..2) for (emoji in listOf(false,true)) for (settings in listOf(false,true)) {
            val keys = KeyboardLayoutRules.bottomKeys(page,"↵",emoji,settings)
            assertEquals(listOf(",","espaço",".","↵"), keys.takeLast(4).map { it.label })
            assertEquals(10f, keys.sumOf { it.weight.toDouble() }.toFloat(), .001f)
            assertEquals(emoji, keys.any { it.label == "☺" })
            assertEquals(settings && page != 0, keys.any { it.label == "⚙" })
        }
    }
}
