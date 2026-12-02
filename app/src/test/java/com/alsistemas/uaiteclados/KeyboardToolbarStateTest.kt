package com.alsistemas.uaiteclados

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
}
