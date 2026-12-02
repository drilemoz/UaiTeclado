package com.alsistemas.uaiteclados

import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

/** Softer key feedback than the default keyboard tap. */
internal class KeyboardFeedback(private val context: Context, private val prefs: Prefs) {
    private fun vibrator(): Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else @Suppress("DEPRECATION") {
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }.getOrNull()

    fun perform(view: View) {
        if (prefs.bool("vibration")) {
            val handled = runCatching {
                val vibrator = vibrator() ?: return@runCatching false
                if (!vibrator.hasVibrator()) return@runCatching false
                val effect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK)
                } else {
                    VibrationEffect.createOneShot(8L, 35)
                }
                vibrator.vibrate(effect)
                true
            }.getOrDefault(false)
            if (!handled) view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
        if (prefs.bool("sound", false)) {
            (context.getSystemService(Context.AUDIO_SERVICE) as AudioManager).playSoundEffect(AudioManager.FX_KEY_CLICK, 0.24f)
        }
    }
}
