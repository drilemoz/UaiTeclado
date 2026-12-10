package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class KeyboardGeometryTest {
    @Test fun compactMenuBalancesRowsAndRespectsAvailableWidth() {
        val g = KeyboardGeometry
        assertTrue(g.MENU_TOOL_ICON_SIZE < g.TOOL_ICON_SIZE)
        assertTrue(g.MENU_TOOL_HEIGHT < g.TOOL_HEIGHT)
        assertEquals(5, g.menuColumns(360, 13))
        assertEquals(5, g.menuColumns(280, 13))
        assertEquals(4, g.menuColumns(220, 13))
        for (width in listOf(160, 200, 240, 280, 320, 360, 432, 900)) {
            for (count in 1..13) {
                val columns = g.menuColumns(width, count)
                assertTrue(columns in 1..minOf(6, count))
                assertTrue(width / columns >= 48)
            }
        }
    }
    @Test fun panelMatchesFourRowsWithoutSuggestions() {
        assertEquals(208, KeyboardGeometry.panelHeight(46, 3, 0))
    }
    @Test fun panelIncludesSuggestionsAndPixelRounding() {
        assertEquals(349, KeyboardGeometry.panelHeight(69, 5, 33))
    }
    @Test fun compactSpacingLeavesRoomForKeys() {
        assertEquals(4, KeyboardGeometry.KEY_MARGIN_X * 2)
        assertEquals(6, KeyboardGeometry.KEY_MARGIN_Y * 2)
        assertEquals(50, KeyboardGeometry.TOOL_HEIGHT + 2 * KeyboardGeometry.TOOL_PADDING_Y)
    }
    @Test fun toolbarKeepsFortyEightDpTouchHeight() {
        val g = KeyboardGeometry
        assertEquals(50, g.DEFAULT_KEY_HEIGHT)
        assertEquals(24, g.DEFAULT_KEY_TEXT)
        val previous = 36 + g.panelHeight(g.DEFAULT_KEY_HEIGHT, 3, g.SUGGESTION_HEIGHT)
        val now = g.TOOL_HEIGHT + 2 * g.TOOL_PADDING_Y + g.panelHeight(g.DEFAULT_KEY_HEIGHT, 3, g.SUGGESTION_HEIGHT)
        assertEquals(309, now)
        assertEquals(previous + 14, now)
    }
    @Test fun hitCellIncludesFormerMarginsWithoutIncreasingRowHeight() {
        val g = KeyboardGeometry
        assertEquals(4, g.cellWidthBase(2))
        assertEquals(56, g.cellHeight(50, 3))
        assertEquals(224, g.panelHeight(50, 3, 0))
    }
    @Test fun numericActionCellsAlignWithDigitRowsAtAnyDensity() {
        val g = KeyboardGeometry
        for (height in listOf(38, 50, 75, 101)) for (margin in listOf(3, 5, 7)) {
            for (span in 1..4) {
                val face = g.spannedFaceHeight(span, height, margin)
                assertEquals(span * g.cellHeight(height, margin), g.cellHeight(face, margin))
            }
        }
    }
    @Test fun heightAndFontHaveIndependentBounds() {
        val g = KeyboardGeometry
        assertEquals(38, g.keyHeight(0)); assertEquals(60, g.keyHeight(90)); assertEquals(46, g.keyHeight(46))
        assertEquals(18, g.keyText(0)); assertEquals(28, g.keyText(99)); assertEquals(24, g.keyText(24))
    }
    @Test fun keyRadiusIsBoundedAndKeepsOriginalDefault() {
        val g = KeyboardGeometry
        assertEquals(6, g.KEY_RADIUS)
        assertEquals(0, g.keyRadius(-1))
        assertEquals(0, g.keyRadius(0))
        assertEquals(6, g.keyRadius(6))
        assertEquals(16, g.keyRadius(16))
        assertEquals(16, g.keyRadius(99))
    }
    @Test fun visualInsetsHaveIndependentBoundsAndLegacyDefaults() {
        val g = KeyboardGeometry
        assertEquals(2, g.KEY_MARGIN_X)
        assertEquals(3, g.KEY_MARGIN_Y)
        assertEquals(0, g.keyInsetX(-1)); assertEquals(4, g.keyInsetX(99))
        assertEquals(0, g.keyInsetY(-1)); assertEquals(5, g.keyInsetY(99))
        for (x in 0..g.MAX_KEY_INSET_X) assertEquals(x, g.keyInsetX(x))
        for (y in 0..g.MAX_KEY_INSET_Y) assertEquals(y, g.keyInsetY(y))
    }
    @Test fun visualSpacingLeavesUsableFaceAtMinimumHeight() {
        val g = KeyboardGeometry
        val cell = g.cellHeight(g.MIN_KEY_HEIGHT, g.KEY_MARGIN_Y)
        assertEquals(44, cell)
        assertEquals(34, cell - 2 * g.MAX_KEY_INSET_Y)
        assertEquals(176, g.panelHeight(g.MIN_KEY_HEIGHT, g.KEY_MARGIN_Y, 0))
    }
    @Test fun labelFitAlwaysHasValidRange() {
        val g = KeyboardGeometry
        assertEquals(10, g.keyFitMax(0))
        assertEquals(15, g.keyFitMax(15))
        assertEquals(28, g.keyFitMax(28))
    }
    @Test fun popupWidthIsBoundedByAvailableWindow() {
        val g = KeyboardGeometry
        assertEquals(252, g.popupWidth(252, 360))
        assertEquals(160, g.popupWidth(252, 160))
        assertEquals(1, g.popupWidth(252, 0))
        assertEquals(1, g.popupWidth(0, 360))
    }
    @Test fun verticalIconsUseEqualCells() {
        val g = KeyboardGeometry
        assertEquals(1f, g.TOOL_WEIGHT)
        assertEquals(22, g.TOOL_ICON_SIZE)
        assertEquals(10, g.TOOL_TEXT_SIZE)
    }
}
