package alsistemas.uaiteclado

/** Bounded recovery for transient errors, reset only after a final phrase. */
internal object VoiceRetryPolicy {
    /** Short gap between requests; a busy recognizer is retried with the transient backoff. */
    const val RESTART_DELAY_MS = 100L
    const val SILENCE_MS = 2500

    const val SESSION_TIMEOUT_MS = 300_000L
    const val STOP_TIMEOUT_MS = 5_000L

    fun usablePartial(text: String): String? = text.trim().takeIf { it.isNotEmpty() }

    fun transientDelay(attempt: Int, network: Boolean = false): Long? = when (attempt) {
        0 -> if (network) 1200L else 700L
        1 -> if (network) 2400L else 1400L
        else -> null
    }
}
