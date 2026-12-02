package com.alsistemas.uaiteclados

import android.content.Context
import android.media.AudioManager
import android.view.HapticFeedbackConstants
import android.view.View

/** Use a light system haptic; never bypass global or per-view feedback settings. */
internal class KeyboardFeedback(private val context: Context, private val prefs: Prefs) {
    fun perform(view: View) {
        if (prefs.bool("vibration")) {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        }
        if (prefs.bool("sound", false)) {
            runCatching {
                (context.getSystemService(Context.AUDIO_SERVICE) as AudioManager)
                    .playSoundEffect(AudioManager.FX_KEY_CLICK, 0.24f)
            }
        }
    }
}
