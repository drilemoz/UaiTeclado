package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class OneHandModeTest {
    @Test fun preferenceDefaultsToFull() {
        assertEquals(OneHandMode.FULL, OneHandMode.parse(null))
        assertEquals(OneHandMode.FULL, OneHandMode.parse("unknown"))
        OneHandMode.values().forEach { assertEquals(it, OneHandMode.parse(it.name)) }
    }
    @Test fun physicalSideAndMinimumWidth() {
        assertEquals(OneHandMode.RIGHT, OneHandMode.LEFT.opposite())
        assertEquals(OneHandMode.LEFT, OneHandMode.RIGHT.opposite())
        assertFalse(OneHandMode.FULL.compact(500))
        assertFalse(OneHandMode.LEFT.compact(349))
        assertTrue(OneHandMode.LEFT.compact(350))
        assertTrue(OneHandMode.RIGHT.compact(350))
        assertEquals(1f, OneHandMode.KEYBOARD_WEIGHT + OneHandMode.CONTROL_WEIGHT, 0.0001f)
    }
}
