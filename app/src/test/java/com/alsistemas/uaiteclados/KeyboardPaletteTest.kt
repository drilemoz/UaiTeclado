package com.alsistemas.uaiteclados

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardPaletteTest {
    @Test fun keyboard_palette_is_white() {
        val palette = KeyboardPaletteDefaults.white()
        assertEquals(0xFFFFFFFF.toInt(), palette.board)
        assertEquals(0xFFFFFFFF.toInt(), palette.key)
        assertEquals(0xFFFFFFFF.toInt(), palette.special)
    }

    @Test fun keyboard_palette_keeps_visible_border() {
        val palette = KeyboardPaletteDefaults.white()
        assertTrue(palette.border != palette.board)
    }
}
