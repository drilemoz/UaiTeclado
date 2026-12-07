package alsistemas.uaiteclado

internal object ToolPins {
    const val PREF = "toolbar_pins"
    const val MAX = 5
    private val defaults = listOf(KeyboardToolbarState.Tool.CLIPBOARD, KeyboardToolbarState.Tool.TRANSLATE,
        KeyboardToolbarState.Tool.IMPROVE, KeyboardToolbarState.Tool.CORRECT, KeyboardToolbarState.Tool.VOICE)
    fun decode(value: String?): List<KeyboardToolbarState.Tool> = if (value == null) defaults else
        value.split(',').mapNotNull { name -> KeyboardToolbarState.Tool.values().firstOrNull { it.name == name } }.distinct().take(MAX)
    fun encode(items: List<KeyboardToolbarState.Tool>) = items.distinct().take(MAX).joinToString(",") { it.name }
}
