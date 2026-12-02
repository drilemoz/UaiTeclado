package com.alsistemas.uaiteclado

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View

/** One short sample per owner, loaded asynchronously; no audio loading on each key. */
internal class KeyboardFeedback(private val context: Context, private val prefs: Prefs) {
    private val audio = context.getSystemService(AudioManager::class.java)
    private var pool: SoundPool? = null
    private var sample = 0
    @Volatile private var ready = false
    private var attempted = false
    @Suppress("DEPRECATION")
    private val vibrator by lazy {
        if (Build.VERSION.SDK_INT >= 31) context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        else context.getSystemService(Vibrator::class.java)
    }
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()

    fun prepare() {
        if (!prefs.bool("sound", false) || attempted) return
        attempted = true
        runCatching {
            val created = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(attributes).build()
            pool = created
            created.setOnLoadCompleteListener { _, _, status -> ready = status == 0 }
            sample = created.load(context, R.raw.key_click, 1)
        }.onFailure { releasePool() }
    }
    private fun releasePool() {
        pool?.release(); pool = null; ready = false; sample = 0
    }
    fun release() { releasePool() }

    fun sound(): Boolean {
        val volume = FeedbackRules.volume(prefs.store.getInt("sound_volume", FeedbackRules.DEFAULT_VOLUME))
        if (!prefs.bool("sound", false) || volume == 0f || audio?.ringerMode != AudioManager.RINGER_MODE_NORMAL) return false
        prepare()
        return runCatching {
            if (ready && sample != 0) (pool?.play(sample, volume, volume, 1, 0, 1f) ?: 0) != 0
            else false
        }.getOrDefault(false)
    }
    @Suppress("DEPRECATION")
    fun haptic(view: View): Boolean {
        val strength = prefs.vibrationStrength()
        if (!prefs.bool("vibration") || strength == 0 || !view.isHapticFeedbackEnabled ||
            Settings.System.getInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 0) == 0) return false
        return runCatching {
            val motor = vibrator ?: return false
            if (!motor.hasVibrator()) return false
            val amplitude = if (motor.hasAmplitudeControl()) FeedbackRules.amplitude(strength) else VibrationEffect.DEFAULT_AMPLITUDE
            motor.vibrate(VibrationEffect.createOneShot(FeedbackRules.duration(strength), amplitude), attributes)
            true
        }.getOrElse { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    }
    fun perform(view: View) { haptic(view); sound() }
}
