package com.alsistemas.uaiteclado

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardToolbarStateTest {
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
        assertEquals(listOf(KeyboardToolbarState.Tool.TRANSLATE, KeyboardToolbarState.Tool.SETTINGS, KeyboardToolbarState.Tool.EMOJI, KeyboardToolbarState.Tool.CLIPBOARD, KeyboardToolbarState.Tool.PASTE, KeyboardToolbarState.Tool.AI), state.visibleTools())
    }
    @Test fun translationShortcutFollowsAiPermission() {
        val state = KeyboardToolbarState(true, false, false, false, false, false, false, false)
        assertEquals(listOf(KeyboardToolbarState.Tool.TRANSLATE, KeyboardToolbarState.Tool.AI),state.visibleTools())
        assertFalse(state.copy(ai = false).hasVisibleTools())
    }
    @Test fun busyAndQuickModesKeepIaAtRightEdge() {
        val state = KeyboardToolbarState(true, true, true, true, true, false, false, false)
        assertEquals(state.visibleTools(), state.copy(aiBusy = true, quickCorrection = true).visibleTools())
        assertEquals(KeyboardToolbarState.Tool.AI, state.visibleTools().last())
        assertEquals(KeyboardToolbarState.Tool.PASTE, state.visibleTools()[state.visibleTools().lastIndex - 1])
        assertEquals(KeyboardGeometry.toolWeight("IA"), KeyboardGeometry.toolWeight("IA…"))
    }
    @Test fun numericShortcutsKeepPasteLast() {
        val state = KeyboardToolbarState(false, true, false, true, true, false, false, false)
        assertEquals(listOf(KeyboardToolbarState.Tool.SETTINGS, KeyboardToolbarState.Tool.CLIPBOARD, KeyboardToolbarState.Tool.PASTE), state.visibleTools())
        assertEquals(listOf(KeyboardToolbarState.Tool.SETTINGS, KeyboardToolbarState.Tool.CLIPBOARD), state.copy(paste = false).visibleTools())
    }
}
