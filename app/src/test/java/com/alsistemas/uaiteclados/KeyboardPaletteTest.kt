package com.alsistemas.uaiteclados

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyboardPaletteTest {
    @Test fun keyboard_palette_is_light_and_compact() {
        val palette = KeyboardPaletteDefaults.iosLike()
        assertEquals(0xFFFFFFFF.toInt(), palette.key)
        assertTrue(palette.board != palette.key)
        assertTrue(palette.toolbar != palette.key)
    }

    @Test fun special_keys_keep_soft_tint() {
        val palette = KeyboardPaletteDefaults.iosLike()
        assertTrue(palette.special != palette.key)
        assertTrue(palette.divider != palette.board)
    }
}
