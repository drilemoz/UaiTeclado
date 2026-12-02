package com.alsistemas.uaiteclados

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
        assertEquals(48, KeyboardGeometry.TOOL_HEIGHT + 2 * KeyboardGeometry.TOOL_PADDING_Y)
    }
}
