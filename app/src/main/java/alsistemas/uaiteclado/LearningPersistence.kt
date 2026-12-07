package alsistemas.uaiteclado

import android.content.Context
import android.os.Handler
import android.os.Looper

/** Shared within the IME and settings process. Only verified learned data enters the batch. */
internal class LearningPersistence private constructor(context: Context) {
    private val prefs = Prefs(context.applicationContext)
    private val handler = Handler(Looper.getMainLooper())
    private val batch = LearningWriteBatch(
        schedule = { task, delay -> handler.postDelayed(task, delay) },
        cancel = { task -> handler.removeCallbacks(task) },
        publish = { values ->
            KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.LEARNING_PUBLISH) {
                val editor = prefs.store.edit()
                values.forEach { (key, value) -> editor.putString(key, value) }
                editor.apply()
            }
        }
    )
    fun mark(key: String, encode: () -> String) = batch.mark(key, encode)
    fun discard(vararg keys: String) = batch.discard(*keys)
    fun flush() = batch.flush()
    fun flushKey(key: String) = batch.flushKey(key)
    companion object {
        private var instance: LearningPersistence? = null
        @Synchronized fun get(context: Context) = instance ?: LearningPersistence(context).also { instance = it }
        // SharedPreferences listeners run synchronously when apply() is called on the main thread.
        fun isAutomaticNotification(key: String?) = instance?.batch?.isPublishing(key) == true
        fun flushPending() { instance?.flush() }
    }
}
