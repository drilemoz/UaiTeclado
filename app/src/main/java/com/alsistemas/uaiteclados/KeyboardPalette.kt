package com.alsistemas.uaiteclados

/** Fixed white palette for the keyboard chrome and key surfaces. */
internal data class KeyboardPalette(
    val board: Int,
    val key: Int,
    val special: Int,
    val ink: Int,
    val accent: Int,
    val border: Int
)

internal object KeyboardPaletteDefaults {
    fun white() = KeyboardPalette(
        board = 0xFFFFFFFF.toInt(),
        key = 0xFFFFFFFF.toInt(),
        special = 0xFFFFFFFF.toInt(),
        ink = 0xFF17181C.toInt(),
        accent = 0xFF3578E5.toInt(),
        border = 0xFFD9DDE5.toInt()
    )
}
