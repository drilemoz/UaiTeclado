package alsistemas.uaiteclado

/** Independent keyboard theme; colors are opaque ARGB. */
internal data class KeyboardPalette(
    val board: Int, val key: Int, val special: Int, val toolbar: Int, val panel: Int,
    val ink: Int, val accent: Int, val border: Int, val divider: Int,
    val onAccent: Int, val pressed: Int, val dark: Boolean
)

internal object KeyboardPaletteDefaults {
    const val PREF = "keyboard_theme"
    val options = listOf("auto" to "Automático (claro/escuro)", "android" to "Cores do Android", "light" to "Claro moderno",
        "dark" to "Escuro grafite", "amoled" to "AMOLED", "blue" to "Azul AL Sistemas")
    private fun palette(board: Long, key: Long, special: Long, ink: Long, accent: Long,
        border: Long, divider: Long, pressed: Long, dark: Boolean, onAccent: Long = 0xFFFFFFFF) =
        KeyboardPalette(board.toInt(), key.toInt(), special.toInt(), board.toInt(), key.toInt(),
            ink.toInt(), accent.toInt(), border.toInt(), divider.toInt(), onAccent.toInt(), pressed.toInt(), dark)
    fun light() = palette(0xFFD1D4DB, 0xFFFFFFFF, 0xFFABB0BC, 0xFF000000, 0xFF0055B3,
        0xFFB6BAC3, 0xFFAEB2BB, 0xFFBFC3CB, false)
    fun graphite() = palette(0xFF2B2B2D, 0xFF6B6B6F, 0xFF47474A, 0xFFFFFFFF, 0xFF7CC0FF,
        0xFF5A5A5E, 0xFF5A5A5E, 0xFF55555A, true, 0xFF001A33)
    fun amoled() = palette(0xFF000000, 0xFF191919, 0xFF292929, 0xFFFFFFFF, 0xFF9CC3FF,
        0xFF363636, 0xFF363636, 0xFF414141, true, 0xFF101B35)
    fun blue() = palette(0xFFE6EDF7, 0xFFFFFFFF, 0xFFCDDDF3, 0xFF182C46, 0xFF1D4ED8,
        0xFFCAD7EA, 0xFFB5C6DD, 0xFFB4CBEA, false)
    fun resolve(mode: String, systemDark: Boolean, dynamic: KeyboardPalette? = null): KeyboardPalette = when (mode) {
        "light" -> light(); "dark" -> graphite(); "amoled" -> amoled(); "blue" -> blue()
        else -> dynamic ?: if (systemDark) graphite() else light()
    }
}
