package com.alsistemas.uaiteclado

internal object FeedbackRules {
    const val DEFAULT_VOLUME = 55
    const val DEFAULT_STRENGTH = 25
    fun percent(value: Int) = value.coerceIn(0, 100)
    fun volume(value: Int) = percent(value) / 100f
    fun legacyStrength(mode: String?) = when (mode) {
        "normal" -> 50
        "firm" -> 75
        else -> DEFAULT_STRENGTH
    }
    // Short, bounded pulses, even at maximum. Devices without amplitude control
    // still get a duration adjustment (the hardware may round short pulses).
    fun duration(value: Int) = 5L + percent(value) * 13L / 100L
    fun amplitude(value: Int) = 25 + percent(value) * 125 / 100
}
