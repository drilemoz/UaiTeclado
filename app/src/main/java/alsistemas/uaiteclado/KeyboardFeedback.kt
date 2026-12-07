package alsistemas.uaiteclado

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.os.Build
import android.os.VibrationAttributes
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View

/** One short sample per owner, loaded asynchronously; no audio loading on each key. */
internal class KeyboardFeedback(private val context: Context, private val prefs: Prefs) {
    private val audio by lazy { context.getSystemService(AudioManager::class.java) }
    private var pool: SoundPool? = null
    private var sample = 0
    @Volatile private var ready = false
    private var attempted = false
    @Suppress("DEPRECATION")
    private val vibrator by lazy {
        if (Build.VERSION.SDK_INT >= 31) context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        else context.getSystemService(Vibrator::class.java)
    }
    private val attributes by lazy { AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build() }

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
        if (!prefs.bool("sound", false)) return false
        val volume = FeedbackRules.volume(prefs.store.getInt("sound_volume", FeedbackRules.DEFAULT_VOLUME))
        if (volume == 0f || audio?.ringerMode != AudioManager.RINGER_MODE_NORMAL) return false
        prepare()
        return runCatching {
            if (ready && sample != 0) (pool?.play(sample, volume, volume, 1, 0, 1f) ?: 0) != 0
            else false
        }.getOrDefault(false)
    }
    private var systemSetting = -1
    private var settingReadAt = -1000L
    private fun systemHaptics(force: Boolean): Int {
        val now = SystemClock.elapsedRealtime()
        if (force || now - settingReadAt >= 1000L) {
            systemSetting = runCatching {
                Settings.System.getInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, -1)
            }.getOrDefault(-1)
            settingReadAt = now
        }
        return systemSetting
    }
    // Isolate the API-33 call (including its lazy initializer) from API 26–32.
    @androidx.annotation.RequiresApi(33)
    private object TouchVibrationApi33 {
        private val attributes by lazy { VibrationAttributes.createForUsage(VibrationAttributes.USAGE_TOUCH) }
        fun vibrate(motor: Vibrator, effect: VibrationEffect) = motor.vibrate(effect, attributes)
    }
    private var lastEffect: VibrationEffect? = null
    private var lastLevel = -1
    private fun effectFor(level: Int): VibrationEffect {
        if (lastLevel == level) lastEffect?.let { return it }
        val amplitude = if (amplitudeControl) FeedbackRules.amplitude(level) else VibrationEffect.DEFAULT_AMPLITUDE
        return VibrationEffect.createOneShot(FeedbackRules.duration(level, amplitudeControl), amplitude).also {
            lastLevel = level; lastEffect = it
        }
    }
    private val motorAvailable by lazy { runCatching { vibrator?.hasVibrator() == true }.getOrDefault(false) }
    private val amplitudeControl by lazy { runCatching { vibrator?.hasAmplitudeControl() == true }.getOrDefault(false) }
    private fun nativeHaptic(view: View): Boolean = runCatching {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }.getOrDefault(false)

    @Suppress("DEPRECATION")
    fun haptic(view: View, diagnostic: Boolean = false): FeedbackRules.HapticResult {
        val enabled = prefs.bool("vibration")
        if (view.isHapticFeedbackEnabled != enabled) view.isHapticFeedbackEnabled = enabled
        if (!enabled) return FeedbackRules.HapticResult.APP_DISABLED
        val configuredStrength = prefs.vibrationStrength()
        val mode = prefs.hapticMode(configuredStrength)
        val strength = if (mode == FeedbackRules.SYSTEM_MODE) 100 else configuredStrength
        // A zero-strength request is blocked regardless of the system setting.
        if (!diagnostic && FeedbackRules.percent(strength) == 0) return FeedbackRules.HapticResult.ZERO
        FeedbackRules.blocked(enabled, strength, systemHaptics(diagnostic))?.let { return it }
        // A key may have been created while vibration was off; use the current preference.
        if (!view.isAttachedToWindow) return FeedbackRules.HapticResult.UNAVAILABLE
        if (mode == FeedbackRules.SYSTEM_MODE && nativeHaptic(view)) return FeedbackRules.HapticResult.SYSTEM_REQUESTED
        if (!motorAvailable) return if (mode == FeedbackRules.CUSTOM_MODE && nativeHaptic(view))
            FeedbackRules.HapticResult.SYSTEM_REQUESTED else FeedbackRules.HapticResult.NO_MOTOR
        val requested = runCatching {
            val motor = vibrator ?: return@runCatching false
            val level = if (mode == FeedbackRules.SYSTEM_MODE) FeedbackRules.DEFAULT_STRENGTH else strength
            val effect = effectFor(level)
            if (Build.VERSION.SDK_INT >= 33) TouchVibrationApi33.vibrate(motor, effect)
            else motor.vibrate(effect, attributes)
            true
        }.getOrDefault(false)
        if (requested) return FeedbackRules.HapticResult.CUSTOM_REQUESTED
        return if (mode == FeedbackRules.CUSTOM_MODE && nativeHaptic(view)) FeedbackRules.HapticResult.SYSTEM_REQUESTED
            else FeedbackRules.HapticResult.UNAVAILABLE
    }
    fun perform(view: View) { haptic(view); sound() }
}
