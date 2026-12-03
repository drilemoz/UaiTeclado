package alsistemas.uaiteclado

/** A system clip is a single current item, not an Android-managed history. */
internal class ClipboardCaptureRules {
    private var lastTimestamp = 0L
    fun ageIfNew(timestamp: Long, now: Long): Long? {
        if (timestamp <= 0 || timestamp == lastTimestamp || timestamp > now) return null
        lastTimestamp = timestamp
        return (now - timestamp).takeIf { it in 0 until ClipboardLogic.TTL_MS }
    }
    /** Consume metadata only; never import a clip observed in a blocked editor. */
    fun skip(timestamp: Long, now: Long) {
        if (timestamp > 0 && timestamp <= now) lastTimestamp = timestamp
    }
    enum class Decision { IGNORE, SKIP_METADATA, CAPTURE }
    companion object {
        fun decision(historyEnabled: Boolean, shortcutEnabled: Boolean, defaultIme: Boolean,
                     privateEditor: Boolean?, destroyed: Boolean): Decision = when {
            !historyEnabled || !shortcutEnabled || !defaultIme || destroyed -> Decision.IGNORE
            privateEditor != false -> Decision.SKIP_METADATA
            else -> Decision.CAPTURE
        }
        fun allowed(historyEnabled: Boolean, shortcutEnabled: Boolean, defaultIme: Boolean,
                    privateEditor: Boolean?, destroyed: Boolean): Boolean =
            decision(historyEnabled, shortcutEnabled, defaultIme, privateEditor, destroyed) == Decision.CAPTURE
    }
}
