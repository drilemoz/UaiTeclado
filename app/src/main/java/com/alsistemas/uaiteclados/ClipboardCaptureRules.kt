package com.alsistemas.uaiteclados

/** A system clip is a single current item, not an Android-managed history. */
internal class ClipboardCaptureRules {
    private var lastTimestamp = 0L
    fun ageIfNew(timestamp: Long, now: Long): Long? {
        if (timestamp <= 0 || timestamp == lastTimestamp || timestamp > now) return null
        lastTimestamp = timestamp
        return (now - timestamp).takeIf { it in 0 until ClipboardLogic.TTL_MS }
    }
    companion object {
        fun allowed(historyEnabled: Boolean, shortcutEnabled: Boolean, defaultIme: Boolean,
                    privateEditor: Boolean, destroyed: Boolean): Boolean =
            historyEnabled && shortcutEnabled && defaultIme && !privateEditor && !destroyed
    }
}
