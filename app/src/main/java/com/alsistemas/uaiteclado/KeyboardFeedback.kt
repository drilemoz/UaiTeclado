package com.alsistemas.uaiteclado

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View

/** Use a light system haptic; never bypass global or per-view feedback settings. */
internal class KeyboardFeedback(private val context: Context, private val prefs: Prefs) {
    fun perform(view: View) {
        if (prefs.bool("vibration")) {
            val mode = prefs.store.getString("vibration_mode", "light") ?: "light"
            val constant = when (mode) {
                "firm" -> HapticFeedbackConstants.LONG_PRESS
                "normal" -> HapticFeedbackConstants.VIRTUAL_KEY
                else -> if (Build.VERSION.SDK_INT >= 27) HapticFeedbackConstants.KEYBOARD_TAP else HapticFeedbackConstants.CLOCK_TICK
            }
            view.performHapticFeedback(constant)
        }
        if (prefs.bool("sound", false)) {
            val volume = (prefs.store.getInt("sound_volume", 55).coerceIn(0, 100) / 100f)
            if (volume > 0f) {
                runCatching {
                    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
                    audioManager.loadSoundEffects()
                    audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, volume)
                }
            }
        }
    }
}
