package alsistemas.uaiteclado

/** Independent keyboard theme; colors are opaque ARGB. */
internal data class KeyboardPalette(
    val board: Int, val key: Int, val special: Int, val toolbar: Int, val panel: Int,
    val ink: Int, val accent: Int, val border: Int, val divider: Int,
    val onAccent: Int, val pressed: Int, val dark: Boolean
)

internal object KeyboardPaletteDefaults {
    const val PREF = "keyboard_theme"
    val options = listOf("auto" to "Automático (Android)", "light" to "Claro moderno",
        "dark" to "Escuro grafite", "amoled" to "AMOLED", "blue" to "Azul AL Sistemas")
    private fun palette(board: Long, key: Long, special: Long, ink: Long, accent: Long,
        border: Long, divider: Long, pressed: Long, dark: Boolean, onAccent: Long = 0xFFFFFFFF) =
        KeyboardPalette(board.toInt(), key.toInt(), special.toInt(), board.toInt(), key.toInt(),
            ink.toInt(), accent.toInt(), border.toInt(), divider.toInt(), onAccent.toInt(), pressed.toInt(), dark)
    fun light() = palette(0xFFE4E7EC, 0xFFFFFFFF, 0xFFCBD5E1, 0xFF202124, 0xFF1D4ED8,
        0xFFCBD5E1, 0xFFBCC5D1, 0xFFB6C6DA, false)
    fun graphite() = palette(0xFF17181C, 0xFF303238, 0xFF42464E, 0xFFF1F3F4, 0xFFA9C7FF,
        0xFF51545B, 0xFF51545B, 0xFF505966, true, 0xFF101B35)
    fun amoled() = palette(0xFF000000, 0xFF191919, 0xFF292929, 0xFFFFFFFF, 0xFF9CC3FF,
        0xFF363636, 0xFF363636, 0xFF414141, true, 0xFF101B35)
    fun blue() = palette(0xFFE6EDF7, 0xFFFFFFFF, 0xFFCDDDF3, 0xFF182C46, 0xFF1D4ED8,
        0xFFCAD7EA, 0xFFB5C6DD, 0xFFB4CBEA, false)
    fun resolve(mode: String, systemDark: Boolean, dynamic: KeyboardPalette? = null): KeyboardPalette = when (mode) {
        "light" -> light(); "dark" -> graphite(); "amoled" -> amoled(); "blue" -> blue()
        else -> dynamic ?: if (systemDark) graphite() else light()
    }
}
