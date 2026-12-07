package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test
import alsistemas.uaiteclado.KeyboardToolbarState.Tool

class ToolbarMenuTest {
    private val full = KeyboardToolbarState(true, true, true, true, true, false, false, false, voice = true, history = true)
    private val defaults = ToolPins.decodeMenu(null)

    @Test fun defaultMenuPreservesPreviousOrder() {
        assertEquals(full.visibleTools(), defaults)
        assertEquals(defaults, full.menuTools(defaults, ToolPins.decode(null), false))
    }
    @Test fun partialAndCorruptPreferencesKeepAllTools() {
        val order = ToolPins.decodeMenu("REDO,INVALID,VOICE,REDO")
        assertEquals(listOf(Tool.REDO, Tool.VOICE), order.take(2))
        assertEquals(Tool.values().toSet(), order.toSet())
        assertEquals(Tool.values().size, order.size)
        assertEquals(order, ToolPins.decodeMenu(ToolPins.encodeMenu(order)))
        assertEquals(defaults, ToolPins.decodeMenu(""))
    }
    @Test fun menuDoesNotRevealUnavailableTools() {
        val restricted = full.copy(ai = false, voice = false, emoji = false, history = false, paste = false)
        assertEquals(listOf(Tool.SETTINGS, Tool.CLIPBOARD), restricted.menuTools(defaults, emptyList(), false))
        assertEquals(listOf(Tool.CLIPBOARD, Tool.SETTINGS), restricted.menuTools(listOf(Tool.CLIPBOARD), listOf(Tool.SETTINGS), true))
        assertEquals(emptyList<Tool>(), restricted.copy(settings = false, clipboard = false).menuTools(defaults, emptyList(), true))
    }
    @Test fun prioritizeUnpinnedWithoutLosingToolsOrChangingPins() {
        val pins = ToolPins.decode(null)
        val ordered = full.menuTools(defaults, pins, true)
        assertEquals(defaults.filterNot { it in pins } + defaults.filter { it in pins }, ordered)
        assertEquals(defaults.toSet(), ordered.toSet())
        assertEquals(pins, full.pinnedTools(pins))
        assertEquals(defaults, full.menuTools(defaults, emptyList(), true))
    }
    @Test fun moveAndRestoreAreIndependent() {
        val pins = ToolPins.decode(null)
        val moved = ToolPins.move(defaults, 0, 1)
        assertEquals(listOf(Tool.EMOJI, Tool.SETTINGS), moved.take(2))
        assertEquals(defaults, ToolPins.move(moved, 1, -1))
        assertEquals(defaults, ToolPins.move(defaults, 0, -1))
        assertEquals(defaults, ToolPins.move(defaults, defaults.lastIndex, 1))
        assertEquals(defaults, ToolPins.move(defaults, -1, 1))
        assertEquals(defaults, ToolPins.move(defaults, 0, 2))
        assertEquals(pins, ToolPins.decode(null))
    }
    @Test fun newPreferencesRefreshOnlyToolbar() {
        listOf(ToolPins.MENU_PREF, ToolPins.MENU_UNPINNED_FIRST_PREF).forEach { pref ->
            assertTrue(ImePreferencePolicy.affectsToolbar(pref))
            assertFalse(ImePreferencePolicy.affectsGeometry(pref))
            assertEquals(ImePreferencePolicy.LearningChange.NONE, ImePreferencePolicy.learningChange(pref))
        }
    }
}
