package alsistemas.uaiteclado

import android.content.Context
import android.content.res.Configuration
import android.os.Build

/** Resolves system colors once per render, not at each keystroke. */
internal object AndroidKeyboardTheme {
    fun resolve(context: Context, mode: String): KeyboardPalette {
        val dark = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val dynamic = if (mode == "android" && Build.VERSION.SDK_INT >= 31) systemPalette(context, dark) else null
        return KeyboardPaletteDefaults.resolve(mode, dark, dynamic)
    }
    private fun systemPalette(context: Context, dark: Boolean): KeyboardPalette? {
        val fallback = if (dark) KeyboardPaletteDefaults.graphite() else KeyboardPaletteDefaults.light()
        fun color(name: String): Int? {
            val id = context.resources.getIdentifier(name, "color", "android")
            return if (id == 0) null else context.getColor(id)
        }
        return try {
            val board = color(if (dark) "system_neutral1_900" else "system_neutral1_100") ?: return null
            val key = color(if (dark) "system_neutral1_800" else "system_neutral1_10") ?: return null
            val special = color(if (dark) "system_accent2_700" else "system_accent2_100") ?: return null
            val accent = color(if (dark) "system_accent1_200" else "system_accent1_700") ?: return null
            val pressed = color(if (dark) "system_neutral1_700" else "system_neutral1_200") ?: return null
            fallback.copy(board = board, key = key, special = special, toolbar = board, panel = key,
                accent = accent, pressed = pressed)
        } catch (_: android.content.res.Resources.NotFoundException) { null }
    }
}
