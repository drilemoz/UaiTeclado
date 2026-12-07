package alsistemas.uaiteclado

/** Bounded recovery for recognizer busy/disconnected, reset only after a final phrase. */
internal object VoiceRetryPolicy {
    fun transientDelay(attempt: Int): Long? = when (attempt) {
        0 -> 700L
        1 -> 1400L
        else -> null
    }
}
