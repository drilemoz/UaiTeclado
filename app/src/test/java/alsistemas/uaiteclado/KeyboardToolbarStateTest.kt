package alsistemas.uaiteclado

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardToolbarStateTest {
    @Test fun historyToolsAreOptionalAndPinnable() {
        val state = KeyboardToolbarState(false, false, false, false, false, false, false, false)
        val tools = listOf(KeyboardToolbarState.Tool.UNDO, KeyboardToolbarState.Tool.REDO)
        assertTrue(state.visibleTools().isEmpty())
        assertEquals(tools, state.copy(history = true).visibleTools())
        assertEquals(tools, state.copy(history = true).pinnedTools(tools))
        assertEquals(tools, ToolPins.decode(ToolPins.encode(tools)))
        assertTrue(state.pinnedTools(tools).isEmpty())
    }

    @Test fun voiceIsOptionalAndLast() {
        val state = KeyboardToolbarState(false, false, false, false, false, false, false, false)
        assertEquals(listOf(KeyboardToolbarState.Tool.VOICE), state.copy(voice = true).visibleTools())
        assertFalse(state.hasVisibleTools())
        assertEquals(KeyboardToolbarState.Tool.VOICE, state.copy(ai = true, voice = true).visibleTools().last())
    }
    @Test fun hidden_when_all_tools_disabled() {
        val state = KeyboardToolbarState(false, false, false, false, false, false, false, false)
        assertFalse(state.hasVisibleTools())
    }

    @Test fun visible_when_any_tool_enabled() {
        val state = KeyboardToolbarState(ai = true, paste = false, emoji = false, clipboard = false, settings = false,
            clipboardOpen = false, emojiOpen = false, aiOpen = false)
        assertTrue(state.hasVisibleTools())
    }
    @Test fun shortcutsFollowRequestedOrder() {
        val state = KeyboardToolbarState(true, true, true, true, true, false, false, false)
        assertEquals(listOf(KeyboardToolbarState.Tool.SETTINGS, KeyboardToolbarState.Tool.EMOJI, KeyboardToolbarState.Tool.CLIPBOARD, KeyboardToolbarState.Tool.PASTE, KeyboardToolbarState.Tool.TRANSLATE, KeyboardToolbarState.Tool.IMPROVE, KeyboardToolbarState.Tool.CORRECT), state.visibleTools())
    }
    @Test fun translationShortcutFollowsAiPermission() {
        val state = KeyboardToolbarState(true, false, false, false, false, false, false, false)
        assertEquals(listOf(KeyboardToolbarState.Tool.TRANSLATE, KeyboardToolbarState.Tool.IMPROVE, KeyboardToolbarState.Tool.CORRECT),state.visibleTools())
        assertFalse(state.copy(ai = false).hasVisibleTools())
    }
    @Test fun busyAndQuickModesKeepIaAtRightEdge() {
        val state = KeyboardToolbarState(true, true, true, true, true, false, false, false)
        assertEquals(state.visibleTools(), state.copy(aiBusy = true, quickCorrection = true).visibleTools())
        assertEquals(KeyboardToolbarState.Tool.CORRECT, state.visibleTools().last())
        assertEquals(KeyboardToolbarState.Tool.PASTE, state.visibleTools()[state.visibleTools().lastIndex - 3])
        assertEquals(1f, KeyboardGeometry.TOOL_WEIGHT)
    }
    @Test fun labelsCanBeHiddenWithoutChangingActions() {
        val state = KeyboardToolbarState(true, true, true, true, true, false, false, false)
        assertEquals(state.visibleTools(), state.copy(showLabels = false).visibleTools())
        assertEquals(7, state.visibleTools().size)
        assertEquals(listOf("Traduzir", "Melhorar", "Corrigir"), state.visibleTools().takeLast(3).map { it.title })
    }
    @Test fun numericShortcutsKeepPasteLast() {
        val state = KeyboardToolbarState(false, true, false, true, true, false, false, false)
        assertEquals(listOf(KeyboardToolbarState.Tool.SETTINGS, KeyboardToolbarState.Tool.CLIPBOARD, KeyboardToolbarState.Tool.PASTE), state.visibleTools())
        assertEquals(listOf(KeyboardToolbarState.Tool.SETTINGS, KeyboardToolbarState.Tool.CLIPBOARD), state.copy(paste = false).visibleTools())
    }
}
