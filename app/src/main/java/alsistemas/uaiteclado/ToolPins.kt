package alsistemas.uaiteclado

internal object ToolPins {
    const val PREF = "toolbar_pins"
    const val MAX = 5
    private val defaults = listOf(KeyboardToolbarState.Tool.CLIPBOARD, KeyboardToolbarState.Tool.TRANSLATE,
        KeyboardToolbarState.Tool.PASTE, KeyboardToolbarState.Tool.VOICE, KeyboardToolbarState.Tool.CORRECT)
    const val MIGRATED = "toolbar_pins_v026_migrated"
    fun migrateLegacy(value: String?): String? = if (value == "CLIPBOARD,TRANSLATE,IMPROVE,CORRECT,VOICE") encode(defaults) else value
    fun decode(value: String?): List<KeyboardToolbarState.Tool> = if (value == null) defaults else
        value.split(',').mapNotNull { name -> KeyboardToolbarState.Tool.values().firstOrNull { it.name == name } }.distinct().take(MAX)
    fun encode(items: List<KeyboardToolbarState.Tool>) = items.distinct().take(MAX).joinToString(",") { it.name }
}
