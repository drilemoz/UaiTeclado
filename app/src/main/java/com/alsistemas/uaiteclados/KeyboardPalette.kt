package com.alsistemas.uaiteclados

/** Light visual profile inspired by compact mobile keyboards with soft special keys. */
internal data class KeyboardPalette(
    val board: Int,
    val key: Int,
    val special: Int,
    val toolbar: Int,
    val panel: Int,
    val ink: Int,
    val accent: Int,
    val border: Int,
    val divider: Int
)

internal object KeyboardPaletteDefaults {
    fun iosLike() = KeyboardPalette(
        board = 0xFFEFF4F5.toInt(),
        key = 0xFFFFFFFF.toInt(),
        special = 0xFFDCECEF.toInt(),
        toolbar = 0xFFE3EAEC.toInt(),
        panel = 0xFFFFFFFF.toInt(),
        ink = 0xFF172126.toInt(),
        accent = 0xFF2E6DD8.toInt(),
        border = 0xFFE6ECEE.toInt(),
        divider = 0xFFC9D4D8.toInt()
    )
}
