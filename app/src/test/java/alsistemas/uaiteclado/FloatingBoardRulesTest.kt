package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class FloatingBoardRulesTest {
    @Test fun boundsAndFallback() {
        assertFalse(FloatingBoardRules.available(349, 800))
        assertFalse(FloatingBoardRules.available(400, 579))
        assertTrue(FloatingBoardRules.available(350, 580))
        assertEquals(75, FloatingBoardRules.width(0))
        assertEquals(95, FloatingBoardRules.width(100))
        assertEquals(340, FloatingBoardRules.pixels(400, 85))
        assertEquals(0, FloatingBoardRules.offset(60, -1))
        assertEquals(60, FloatingBoardRules.offset(60, 110))
        assertEquals(50, FloatingBoardRules.percent(30f, 60, 0))
        assertEquals(100, FloatingBoardRules.percent(100f, 60, 0))
        assertEquals(40, FloatingBoardRules.percent(0f, 0, 40))
        assertFalse(OneHandMode.FLOATING.compact(500))
    }
}
