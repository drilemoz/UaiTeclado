package alsistemas.uaiteclado

/** Bounded recovery for transient errors, reset only after a final phrase. */
internal object VoiceRetryPolicy {
    const val STOP_TIMEOUT_MS = 5_000L

    fun transientDelay(attempt: Int, network: Boolean = false): Long? = when (attempt) {
        0 -> if (network) 1200L else 700L
        1 -> if (network) 2400L else 1400L
        else -> null
    }
}
