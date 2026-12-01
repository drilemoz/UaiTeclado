package com.alsistemas.core

import java.net.URI
import java.time.Instant

/** Independent rules: no Android or keyboard dependencies. */
internal object CorePolicy {
    const val MAX_CONFIG_BYTES = 256 * 1024
    const val REFRESH_MS = 24L * 60 * 60 * 1000
    const val MANUAL_RETRY_MS = 60_000L
    enum class Initial { NONE, WELCOME, UPDATED }
    fun initial(previous: String?, installed: String, upgraded: Boolean, welcome: Boolean, updates: Boolean): Initial = when {
        previous == installed -> Initial.NONE
        previous != null || upgraded -> if (updates) Initial.UPDATED else Initial.NONE
        welcome -> Initial.WELCOME
        else -> Initial.NONE
    }
    fun https(raw: String?): String? {
        if (raw.isNullOrBlank() || raw.length > 2048 || raw.any { it.isWhitespace() || it.isISOControl() || it == '\\' }) return null
        val uri = runCatching { URI(raw) }.getOrNull() ?: return null
        return raw.takeIf { uri.scheme.equals("https", true) && uri.host != null && uri.rawUserInfo == null && (uri.port == -1 || uri.port == 443) }
    }
    fun due(now: Long, lastAttempt: Long, manual: Boolean): Boolean = lastAttempt <= 0 || now < lastAttempt || now - lastAttempt >= if (manual) MANUAL_RETRY_MS else REFRESH_MS
    fun versionCode(raw: String): Long? {
        val m = Regex("""(\d{1,4})\.(\d{1,4})\.(\d{1,4})(?:-alpha\.(\d{1,6}))?""").matchEntire(raw) ?: return null
        val (major, minor, patch, alpha) = m.destructured
        return (((major.toLong()*10_000 + minor.toLong())*10_000 + patch.toLong())*1_000_001 + (alpha.toLongOrNull() ?: 1_000_000))
    }
    fun eligible(a: CoreAnnouncement, appId: String, version: String, now: Instant): Boolean {
        if (now < a.published || a.expires?.let { now >= it } == true) return false
        if (a.targets.isNotEmpty() && appId !in a.targets) return false
        val v = versionCode(version) ?: return false
        return (a.minVersion == null || v >= a.minVersion) && (a.maxVersion == null || v <= a.maxVersion)
    }
    fun canShow(a: CoreAnnouncement, seenAt: Long?, dismissed: Boolean, promotions: Boolean, now: Long): Boolean {
        if (dismissed || (a.promotional && !promotions)) return false
        return seenAt == null || (a.repeatHours > 0 && now >= seenAt && now - seenAt >= a.repeatHours * 3_600_000L)
    }
    /** Only use notes from the installed release, never from another tag. */
    fun matchingNotes(raw: String, installed: String): String? {
        val lines = raw.lineSequence().toList()
        if (lines.firstOrNull()?.trim() != installed) return null
        return lines.drop(1).joinToString("\n").trim().take(12_000).takeIf { it.isNotBlank() }
    }
    fun releaseNotes(raw: String, version: String): String {
        val lines = raw.lineSequence().toList()
        val header = Regex("""^## (\d+\.\d+\.\d+(?:-alpha\.\d+)?)(?:\s.*)?$""")
        val start = lines.indexOfFirst { header.matchEntire(it)?.groupValues?.get(1) == version }
        val selected = if (start >= 0) lines.drop(start+1).takeWhile { !header.matches(it) }
            else if(lines.any { header.matches(it) }) emptyList() else lines
        return selected.joinToString("\n").trim().take(12_000)
    }
}
internal data class CoreAnnouncement(
    val id: String, val title: String, val message: String, val type: String, val priority: Int,
    val published: Instant, val expires: Instant?, val targets: Set<String>, val minVersion: Long?, val maxVersion: Long?,
    val link: String?, val dismissible: Boolean, val repeatHours: Int, val promotional: Boolean
)
