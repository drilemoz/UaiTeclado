package com.alsistemas.uaiteclados

import android.content.ClipboardManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import org.json.JSONArray

/** Main-thread-only. Recent text stays in RAM; only explicitly pinned text is persisted. */
internal class ClipboardHistory private constructor(context: Context) {
    private val prefs = Prefs(context)
    private val disk = context.getSharedPreferences("clipboard_pins", Context.MODE_PRIVATE)
    private val logic = ClipboardLogic { SystemClock.elapsedRealtime() }
    private val captureRules = ClipboardCaptureRules()
    private val handler = Handler(Looper.getMainLooper())
    private val expire = Runnable { logic.prune(); scheduleExpiry() }
    init {
        if (enabled()) {
            val saved = runCatching { JSONArray(disk.getString("pins", "[]") ?: "[]") }.getOrNull()
            if (saved != null) logic.restorePins((0 until minOf(saved.length(), ClipboardLogic.MAX_PINNED)).map { saved.optString(it) })
        } else disk.edit().clear().apply()
    }
    fun enabled() = prefs.bool("clipboard_history", false)
    fun entries(): List<ClipboardLogic.Entry> = if (enabled()) logic.entries() else emptyList()
    fun nextExpiry(): Long? = if (enabled()) logic.nextExpiry() else null
    fun record(text: String): Boolean {
        if (!enabled()) return false
        val recorded = logic.record(text); scheduleExpiry(); return recorded
    }
    fun captureCurrent(manager: ClipboardManager): Boolean {
        if (!enabled()) return false
        val clip = readSafeClip(manager) ?: return false
        val age = captureRules.ageIfNew(clip.timestamp, System.currentTimeMillis()) ?: return false
        val recorded = logic.record(clip.text, age); scheduleExpiry(); return recorded
    }
    fun togglePin(text: String): Boolean {
        if (!enabled() || !logic.togglePin(text)) return false
        savePins(); scheduleExpiry(); return true
    }
    fun remove(text: String): ClipboardLogic.Removed? {
        if (!enabled()) return null
        val removed = logic.remove(text) ?: return null
        if (removed.entry.pinned) savePins()
        scheduleExpiry(); return removed
    }
    fun undoRemove(removed: ClipboardLogic.Removed): Boolean {
        if (!enabled() || !logic.undoRemove(removed)) return false
        if (removed.entry.pinned) savePins()
        scheduleExpiry(); return true
    }
    fun clear() { logic.clear(); disk.edit().clear().apply(); handler.removeCallbacks(expire) }
    private fun savePins() { disk.edit().putString("pins", JSONArray(logic.pins()).toString()).apply() }
    private fun scheduleExpiry() { handler.removeCallbacks(expire); logic.nextExpiry()?.let { handler.postDelayed(expire, it) } }
    companion object {
        private var instance: ClipboardHistory? = null
        fun get(context: Context): ClipboardHistory = instance ?: ClipboardHistory(context.applicationContext).also { instance = it }
        // The literal is also supported before API 33. Never coerce a URI or Intent into text.
        private const val SENSITIVE = "android.content.extra.IS_SENSITIVE"
        private data class SafeClip(val text: String, val timestamp: Long)
        fun readSafeText(manager: ClipboardManager): String? = readSafeClip(manager)?.text
        private fun readSafeClip(manager: ClipboardManager): SafeClip? = try {
            val description = manager.primaryClipDescription
            if (description == null || description.extras?.getBoolean(SENSITIVE, false) == true) null
            else {
                val clip = manager.primaryClip
                if (clip == null || clip.itemCount != 1 || clip.description.extras?.getBoolean(SENSITIVE, false) == true) null
                else clip.getItemAt(0).let { item ->
                    val text = item.text
                    if (item.uri != null || item.intent != null || text == null || text.length > ClipboardLogic.MAX_TEXT) null
                    else text.toString().takeIf { ClipboardLogic.acceptable(it) }?.let { SafeClip(it, clip.description.timestamp) }
                }
            }
        } catch (_: RuntimeException) { null }
    }
}
