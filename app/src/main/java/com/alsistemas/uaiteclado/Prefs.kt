package com.alsistemas.uaiteclado

import android.content.Context

class Prefs(private val context: Context) {
    val store = context.getSharedPreferences("keyboard_settings", Context.MODE_PRIVATE)
    fun bool(key: String, default: Boolean = true) = store.getBoolean(key, default)
    internal fun vibrationStrength() = FeedbackRules.percent(store.getInt("vibration_strength", FeedbackRules.legacyStrength(store.getString("vibration_mode", null))))
    internal fun hapticMode() = FeedbackRules.hapticMode(store.getString("haptic_mode", null), vibrationStrength())
    fun theme() = store.getString("theme", "auto") ?: "auto"
    fun height() = store.getInt("height", 46).coerceIn(38, 60)
    fun put(key: String, value: Boolean) { store.edit().putBoolean(key, value).apply() }
    fun put(key: String, value: String) { store.edit().putString(key, value).apply() }
    fun put(key: String, value: Int) { store.edit().putInt(key, value).apply() }
}
