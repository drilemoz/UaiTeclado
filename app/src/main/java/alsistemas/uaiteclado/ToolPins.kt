package alsistemas.uaiteclado

internal object ToolPins {
    const val PREF = "toolbar_pins"
    const val MAX = 5
    const val MENU_PREF = "toolbar_menu_order"
    const val MENU_UNPINNED_FIRST_PREF = "toolbar_menu_unpinned_first"
    private val menuDefaults = listOf(
        KeyboardToolbarState.Tool.SETTINGS, KeyboardToolbarState.Tool.EMOJI, KeyboardToolbarState.Tool.CLIPBOARD,
        KeyboardToolbarState.Tool.PASTE, KeyboardToolbarState.Tool.TRANSLATE, KeyboardToolbarState.Tool.IMPROVE,
        KeyboardToolbarState.Tool.CORRECT, KeyboardToolbarState.Tool.VOICE, KeyboardToolbarState.Tool.UNDO, KeyboardToolbarState.Tool.REDO
    )
    private val defaults = listOf(KeyboardToolbarState.Tool.CLIPBOARD, KeyboardToolbarState.Tool.TRANSLATE,
        KeyboardToolbarState.Tool.PASTE, KeyboardToolbarState.Tool.VOICE, KeyboardToolbarState.Tool.CORRECT)
    const val MIGRATED = "toolbar_pins_v026_migrated"
    fun migrateLegacy(value: String?): String? = if (value == "CLIPBOARD,TRANSLATE,IMPROVE,CORRECT,VOICE") encode(defaults) else value
    fun decode(value: String?): List<KeyboardToolbarState.Tool> = if (value == null) defaults else
        value.split(',').mapNotNull { name -> KeyboardToolbarState.Tool.values().firstOrNull { it.name == name } }.distinct().take(MAX)
    // Append missing/new tools rather than losing them when upgrading or restoring old preferences.
    fun decodeMenu(value: String?): List<KeyboardToolbarState.Tool> = normalizeMenu(
        value.orEmpty().split(',').mapNotNull { name -> KeyboardToolbarState.Tool.values().firstOrNull { it.name == name } })
    fun normalizeMenu(items: List<KeyboardToolbarState.Tool>) = (items + menuDefaults + KeyboardToolbarState.Tool.values().toList()).distinct()
    fun encodeMenu(items: List<KeyboardToolbarState.Tool>) = normalizeMenu(items).joinToString(",") { it.name }
    fun move(items: List<KeyboardToolbarState.Tool>, index: Int, delta: Int): List<KeyboardToolbarState.Tool> {
        val target = index + delta
        if (index !in items.indices || target !in items.indices || delta !in listOf(-1, 1)) return items
        return items.toMutableList().apply { add(target, removeAt(index)) }
    }
    fun encode(items: List<KeyboardToolbarState.Tool>) = items.distinct().take(MAX).joinToString(",") { it.name }
}
