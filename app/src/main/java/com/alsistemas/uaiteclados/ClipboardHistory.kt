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
            if (disk.contains(ClipboardPinSlots.LEGACY_KEY)) {
                val saved = runCatching { JSONArray(disk.getString(ClipboardPinSlots.LEGACY_KEY, "[]") ?: "[]") }.getOrNull()
                if (saved != null) {
                    logic.restorePins((0 until minOf(saved.length(), ClipboardLogic.MAX_PINNED)).map { saved.optString(it) })
                    savePins()
                } else logic.restorePins(ClipboardPinSlots.read(::readSlot))
            } else logic.restorePins(ClipboardPinSlots.read(::readSlot))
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
        val clip = readCurrent(manager) as? CurrentText.Text ?: return false
        val age = captureRules.ageIfNew(clip.timestamp, System.currentTimeMillis()) ?: return false
        val recorded = logic.record(clip.text, age); scheduleExpiry(); return recorded
    }
    /** Observe only the timestamp in a blocked editor, not the clipboard payload. */
    fun skipCurrent(manager: ClipboardManager) {
        if (!enabled()) return
        val timestamp = runCatching { manager.primaryClipDescription?.timestamp }.getOrNull() ?: return
        captureRules.skip(timestamp, System.currentTimeMillis())
    }
    // Explicit paste into the Gemini credential field: remove matching local history
    // and mark this clipboard version as consumed without clearing Android clipboard.
    fun forgetCredential(text: String, timestamp: Long) {
        if (!enabled()) return
        remove(text)
        if (text.trim() != text) remove(text.trim())
        captureRules.ageIfNew(timestamp, System.currentTimeMillis())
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
    private fun readSlot(key: String): String? = runCatching { disk.getString(key, null) }.getOrNull()
    private fun savePins() {
        val changes = ClipboardPinSlots.changes(::readSlot, logic.pins())
        val migrate = disk.contains(ClipboardPinSlots.LEGACY_KEY)
        if (changes.isEmpty() && !migrate) return
        val edit = disk.edit()
        changes.forEach { (key, value) -> if (value == null) edit.remove(key) else edit.putString(key, value) }
        // Both formats change together in one preference edit.
        if (migrate) edit.remove(ClipboardPinSlots.LEGACY_KEY)
        edit.apply()
    }
    private fun scheduleExpiry() { handler.removeCallbacks(expire); logic.nextExpiry()?.let { handler.postDelayed(expire, it) } }
    sealed interface CurrentText {
        data class Text(val text: String, val timestamp: Long) : CurrentText
        object TooLong : CurrentText
        object Unavailable : CurrentText
    }
    companion object {
        private var instance: ClipboardHistory? = null
        fun get(context: Context): ClipboardHistory = instance ?: ClipboardHistory(context.applicationContext).also { instance = it }
        // The literal is also supported before API 33. Never coerce a URI or Intent into text.
        private const val SENSITIVE = "android.content.extra.IS_SENSITIVE"
        fun readCurrent(manager: ClipboardManager): CurrentText = try {
            val description = manager.primaryClipDescription
            if (description == null || description.extras?.getBoolean(SENSITIVE, false) == true) CurrentText.Unavailable
            else {
                val clip = manager.primaryClip
                if (clip == null || clip.itemCount != 1 || clip.description.extras?.getBoolean(SENSITIVE, false) == true) CurrentText.Unavailable
                else clip.getItemAt(0).let { item ->
                    val text = item.text
                    when {
                        item.uri != null || item.intent != null || text == null -> CurrentText.Unavailable
                        text.length > ClipboardLogic.MAX_TEXT -> CurrentText.TooLong
                        text.isBlank() -> CurrentText.Unavailable
                        else -> CurrentText.Text(text.toString(), clip.description.timestamp)
                    }
                }
            }
        } catch (_: RuntimeException) { CurrentText.Unavailable }
    }
}
