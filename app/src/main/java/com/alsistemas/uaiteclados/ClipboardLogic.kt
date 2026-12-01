package com.alsistemas.uaiteclados

/** Bounded, local history. The caller supplies a monotonic clock. */
internal class ClipboardLogic(private val now: () -> Long) {
    data class Entry(val text: String, val pinned: Boolean)
    private data class Recent(val text: String, val time: Long)
    private val recent = mutableListOf<Recent>()
    private val pinned = mutableListOf<String>()
    companion object {
        const val TTL_MS = 3_600_000L
        const val MAX_RECENT = 20
        const val MAX_PINNED = 10
        const val MAX_TEXT = 4096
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
        if (recent.size > MAX_RECENT) recent.removeAt(recent.lastIndex)
        return true
    }
    fun togglePin(text: String): Boolean {
        prune()
        if (pinned.remove(text)) { record(text); return true }
        if (pinned.size >= MAX_PINNED || recent.none { it.text == text }) return false
        recent.removeAll { it.text == text }; pinned.add(0, text); return true
    }
    fun remove(text: String) { pinned.remove(text); recent.removeAll { it.text == text } }
    fun clear() { pinned.clear(); recent.clear() }
}
