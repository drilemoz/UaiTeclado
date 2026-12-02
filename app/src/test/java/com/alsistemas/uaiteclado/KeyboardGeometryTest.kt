package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class KeyboardGeometryTest {
    @Test fun panelMatchesFourRowsWithoutSuggestions() {
        assertEquals(208, KeyboardGeometry.panelHeight(46, 3, 0))
    }
    @Test fun panelIncludesSuggestionsAndPixelRounding() {
        assertEquals(349, KeyboardGeometry.panelHeight(69, 5, 33))
    }
    @Test fun compactSpacingLeavesRoomForKeys() {
        assertEquals(4, KeyboardGeometry.KEY_MARGIN_X * 2)
        assertEquals(6, KeyboardGeometry.KEY_MARGIN_Y * 2)
        assertEquals(30, KeyboardGeometry.TOOL_HEIGHT + 2 * KeyboardGeometry.TOOL_PADDING_Y)
    }
    @Test fun largerDefaultKeysWithoutIncreasingNormalKeyboardHeight() {
        val g = KeyboardGeometry
        assertEquals(50, g.DEFAULT_KEY_HEIGHT)
        assertEquals(24, g.DEFAULT_KEY_TEXT)
        val previous = 44 + g.panelHeight(46, 3, 37)
        val now = g.TOOL_HEIGHT + 2 * g.TOOL_PADDING_Y + g.panelHeight(g.DEFAULT_KEY_HEIGHT, 3, g.SUGGESTION_HEIGHT)
        assertEquals(289, now)
        assertEquals(previous, now)
    }
    @Test fun heightAndFontHaveIndependentBounds() {
        val g = KeyboardGeometry
        assertEquals(38, g.keyHeight(0)); assertEquals(60, g.keyHeight(90)); assertEquals(46, g.keyHeight(46))
        assertEquals(18, g.keyText(0)); assertEquals(28, g.keyText(99)); assertEquals(24, g.keyText(24))
    }
    @Test fun widerLabelsReceiveMoreSpace() {
        val g = KeyboardGeometry
        assertTrue(g.toolWeight("AJUSTES") > g.toolWeight("EMOJI"))
        assertTrue(g.toolWeight("EMOJI") > g.toolWeight("IA"))
        assertEquals(14, g.TOOL_ICON_SIZE)
        assertEquals(10, g.TOOL_TEXT_SIZE)
    }
}
