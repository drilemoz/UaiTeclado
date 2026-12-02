package com.alsistemas.core

/** Shared release ordering; this ordinal is NOT the Android versionCode. */
internal object ReleaseVersion {
    const val PATTERN = "([0-9]{1,4})\\.([0-9]{1,4})\\.([0-9]{1,4})(?:-(alpha|beta)\\.([0-9]{1,6}))?"
    private val format = Regex(PATTERN)
    fun ordinal(raw: String): Long? {
        val match = format.matchEntire(raw) ?: return null
        val (major, minor, patch, channel, number) = match.destructured
        val stage = when (channel) {
            "alpha" -> number.toLong()
            "beta" -> 1_000_000L + number.toLong()
            else -> 2_000_000L
        }
        return ((major.toLong() * 10_000 + minor.toLong()) * 10_000 + patch.toLong()) * 2_000_001 + stage
    }
    fun valid(raw: String) = ordinal(raw) != null
    fun isNewer(candidate: String, current: String): Boolean {
        val a = ordinal(candidate) ?: return false
        val b = ordinal(current) ?: return false
        return a > b
    }
}
