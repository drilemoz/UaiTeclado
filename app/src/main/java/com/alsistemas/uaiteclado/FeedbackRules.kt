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
    enum class HapticResult { APP_DISABLED, ZERO, SYSTEM_DISABLED, NO_MOTOR, SYSTEM_REQUESTED, CUSTOM_REQUESTED, UNAVAILABLE }
    const val SYSTEM_MODE = "system"
    const val CUSTOM_MODE = "custom"
    fun hapticMode(value: String?, previousStrength: Int = DEFAULT_STRENGTH) = when (value) {
        CUSTOM_MODE -> CUSTOM_MODE
        SYSTEM_MODE -> SYSTEM_MODE
        else -> if (percent(previousStrength) == 0) CUSTOM_MODE else SYSTEM_MODE
    }
    // Unknown system settings must not be treated as an explicit opt-out.
    fun blocked(enabled: Boolean, strength: Int, systemSetting: Int): HapticResult? = when {
        !enabled -> HapticResult.APP_DISABLED
        percent(strength) == 0 -> HapticResult.ZERO
        systemSetting == 0 -> HapticResult.SYSTEM_DISABLED
        else -> null
    }
    // Longer minimum for motors without amplitude control, bounded for rapid typing.
    fun duration(value: Int, amplitudeControl: Boolean = true) =
        if (amplitudeControl) 10L + percent(value) * 14L / 100L else 15L + percent(value) * 15L / 100L
    fun amplitude(value: Int) = 60 + percent(value) * 160 / 100
    fun resultMessage(result: HapticResult) = when (result) {
        HapticResult.APP_DISABLED -> "Vibração do teclado desativada."
        HapticResult.ZERO -> "A intensidade está em zero."
        HapticResult.SYSTEM_DISABLED -> "O retorno tátil está desativado no Android. Ative-o nos ajustes do sistema."
        HapticResult.NO_MOTOR -> "O Android não informou um motor vibratório disponível."
        HapticResult.SYSTEM_REQUESTED -> "Toque solicitado ao Android. Se não sentir, experimente o modo Ajustável."
        HapticResult.CUSTOM_REQUESTED -> "Pulso solicitado. Se não sentir, aumente a intensidade ou experimente o modo Sistema."
        HapticResult.UNAVAILABLE -> "Não foi possível solicitar a vibração. Confira os ajustes do Android."
    }
}
