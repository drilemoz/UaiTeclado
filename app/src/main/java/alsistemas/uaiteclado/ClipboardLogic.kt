package alsistemas.uaiteclado

/** Bounded, local history. The caller supplies a monotonic clock. */
internal class ClipboardLogic(private val now: () -> Long) {
    data class Entry(val text: String, val pinned: Boolean)
    enum class Filter { ALL, PINNED, RECENT }
    data class Removed(val entry: Entry, val index: Int, val time: Long?, val epoch: Long)
    private data class Recent(val text: String, val time: Long)
    private var epoch = 0L
    private val recent = mutableListOf<Recent>()
    private val pinned = mutableListOf<String>()
    companion object {
        const val TTL_MS = 3_600_000L
        const val MAX_RECENT = 20
        const val MAX_PINNED = 10
        // UTF-16 units; preserve full text while bounding individual IPC payloads.
        const val MAX_TEXT = 100_000
        const val MAX_RECENT_UNITS = 500_000
        const val MAX_PREVIEW = 320
        fun preview(text: String): String {
            if (text.length <= MAX_PREVIEW) return text
            val end = if (Character.isHighSurrogate(text[MAX_PREVIEW - 1])) MAX_PREVIEW - 1 else MAX_PREVIEW
            return text.substring(0, end) + "…"
        }
        fun filtered(entries: List<Entry>, filter: Filter): List<Entry> = when (filter) {
            Filter.ALL -> entries
            Filter.PINNED -> entries.filter { it.pinned }
            Filter.RECENT -> entries.filterNot { it.pinned }
        }
        fun acceptable(text: String) = text.length <= MAX_TEXT && text.isNotBlank()
    }
    fun prune() { val time = now(); recent.removeAll { time - it.time >= TTL_MS || time < it.time } }
    fun nextExpiry(): Long? { prune(); return recent.minOfOrNull { it.time + TTL_MS - now() }?.coerceAtLeast(1L) }
    fun entries(): List<Entry> { prune(); return pinned.map { Entry(it, true) } + recent.map { Entry(it.text, false) } }
    fun pins(): List<String> = pinned.toList()
    fun restorePins(values: List<String>) { pinned.clear(); pinned.addAll(values.filter(::acceptable).distinct().take(MAX_PINNED)); recent.removeAll { it.text in pinned } }
    fun record(text: String, ageMs: Long = 0): Boolean {
        prune()
        if (!acceptable(text) || text in pinned || ageMs !in 0 until TTL_MS) return false
        recent.removeAll { it.text == text }
        recent.add(0, Recent(text, now() - ageMs))
        while (recent.size > MAX_RECENT || recent.sumOf { it.text.length } > MAX_RECENT_UNITS) {
            recent.removeAt(recent.lastIndex)
        }
        return true
    }
    fun togglePin(text: String): Boolean {
        prune()
        if (pinned.remove(text)) { record(text); return true }
        if (pinned.size >= MAX_PINNED || recent.none { it.text == text }) return false
        recent.removeAll { it.text == text }; pinned.add(0, text); return true
    }
    fun remove(text: String): Removed? {
        prune()
        val pinIndex = pinned.indexOf(text)
        if (pinIndex >= 0) { pinned.removeAt(pinIndex); return Removed(Entry(text, true), pinIndex, null, epoch) }
        val recentIndex = recent.indexOfFirst { it.text == text }
        if (recentIndex < 0) return null
        val removed = recent.removeAt(recentIndex)
        return Removed(Entry(text, false), recentIndex, removed.time, epoch)
    }
    fun undoRemove(removed: Removed): Boolean {
        prune()
        if (removed.epoch != epoch) return false
        val (entry, index, time) = removed
        if (!acceptable(entry.text) || entry.text in pinned || recent.any { it.text == entry.text }) return false
        if (entry.pinned) {
            if (pinned.size >= MAX_PINNED) return false
            pinned.add(index.coerceIn(0, pinned.size), entry.text)
        } else {
            if (time == null || now() - time !in 0 until TTL_MS || recent.size >= MAX_RECENT ||
                recent.sumOf { it.text.length } + entry.text.length > MAX_RECENT_UNITS) return false
            // Keep original timestamp and approximate list position; never renew the privacy limit.
            recent.add(index.coerceIn(0, recent.size), Recent(entry.text, time))
        }
        return true
    }
    /** Remove a credential and invalidate outstanding undo tokens, even if already deleted. */
    fun forgetCredential(text: String): Boolean {
        epoch++
        val trimmed = text.trim()
        val removedPin = pinned.removeAll { it == text || it == trimmed }
        recent.removeAll { it.text == text || it.text == trimmed }
        return removedPin
    }
    fun clear() { epoch++; pinned.clear(); recent.clear() }
}
