package alsistemas.uaiteclado

import android.content.Context

class Prefs(private val context: Context) {
    val store = context.getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE)
    init {
        if (!store.getBoolean(ToolPins.MIGRATED, false)) {
            val old = store.getString(ToolPins.PREF, null)
            val next = ToolPins.migrateLegacy(old)
            store.edit().apply {
                if (next != old && next != null) putString(ToolPins.PREF, next)
                putBoolean(ToolPins.MIGRATED, true)
            }.apply()
        }
    }
    fun bool(key: String, default: Boolean = true) = store.getBoolean(key, default)
    internal fun vibrationStrength() = FeedbackRules.percent(store.getInt("vibration_strength", FeedbackRules.legacyStrength(store.getString("vibration_mode", null))))
    internal fun hapticMode(strength: Int = vibrationStrength()) = FeedbackRules.hapticMode(store.getString("haptic_mode", null), strength)
    fun theme() = store.getString("theme", "auto") ?: "auto"
    internal fun keyboardTheme() = store.getString(KeyboardPaletteDefaults.PREF, "auto") ?: "auto"
    internal fun touchSensitivity() = TypingTouchPolicy.sensitivity(store.getInt(TypingTouchPolicy.SENSITIVITY, TypingTouchPolicy.DEFAULT))
    fun height() = KeyboardGeometry.keyHeight(store.getInt("height", KeyboardGeometry.DEFAULT_KEY_HEIGHT))
    fun keyTextSize() = KeyboardGeometry.keyText(store.getInt("key_text_size", KeyboardGeometry.DEFAULT_KEY_TEXT))
    internal fun oneHandMode() = OneHandMode.parse(store.getString(OneHandMode.PREF, null))
    fun keyRadius() = KeyboardGeometry.keyRadius(store.getInt(KeyboardGeometry.KEY_RADIUS_PREF, KeyboardGeometry.KEY_RADIUS))
    fun keyInsetX() = KeyboardGeometry.keyInsetX(store.getInt(KeyboardGeometry.KEY_INSET_X_PREF, KeyboardGeometry.KEY_MARGIN_X))
    fun keyInsetY() = KeyboardGeometry.keyInsetY(store.getInt(KeyboardGeometry.KEY_INSET_Y_PREF, KeyboardGeometry.KEY_MARGIN_Y))
    fun resetKeyDimensions() { store.edit().remove("height").remove("key_text_size").remove(KeyboardGeometry.KEY_RADIUS_PREF)
        .remove(KeyboardGeometry.KEY_INSET_X_PREF).remove(KeyboardGeometry.KEY_INSET_Y_PREF).apply() }
    fun put(key: String, value: Boolean) { store.edit().putBoolean(key, value).apply() }
    fun put(key: String, value: String) { store.edit().putString(key, value).apply() }
    fun put(key: String, value: Int) { store.edit().putInt(key, value).apply() }
}
