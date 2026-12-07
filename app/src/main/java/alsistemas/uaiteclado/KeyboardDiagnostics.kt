package alsistemas.uaiteclado

/** Process-local aggregate counters; no text, editor identity, exceptions or event history. */
internal class KeyboardDiagnosticCounters(private val clock: () -> Long) {
    data class Snapshot(val samples: Long, val failures: Long, val totalMs: Long, val maxMs: Long,
        val lexiconFailures: Long, val captureSuccess: Long, val captureFailures: Long,
        val captureDenied: Long, val captureDiscarded: Long) {
        val averageMs: Double? get() = if (samples == 0L) null else totalMs.toDouble() / samples
    }
    private var samples = 0L
    private var failures = 0L
    private var totalMs = 0L
    private var maxMs = 0L
    private var lexiconFailures = 0L
    private var captureSuccess = 0L
    private var captureFailures = 0L
    private var captureDenied = 0L
    private var captureDiscarded = 0L
    private var epoch = 0L

    @Synchronized fun generation(): Long = epoch

    fun <T> measureSuggestion(action: () -> T): T {
        val generation = generation()
        val start = clock()
        var success = false
        try {
            return action().also { success = true }
        } finally {
            val elapsed = (clock() - start).coerceAtLeast(0L)
            synchronized(this) {
                if (epoch == generation) {
                    if (success) { samples++; totalMs += elapsed; maxMs = maxOf(maxMs, elapsed) }
                    else failures++
                }
            }
        }
    }
    @Synchronized fun lexiconFailed(generation: Long) {
        if (generation == epoch) lexiconFailures++
    }
    @Synchronized fun captureFinished(generation: Long, success: Boolean) {
        if (generation != epoch) return
        if (success) captureSuccess++ else captureFailures++
    }
    @Synchronized fun captureDenied(generation: Long) {
        if (generation == epoch) captureDenied++
    }
    @Synchronized fun captureDiscarded(generation: Long) {
        if (generation == epoch) captureDiscarded++
    }
    @Synchronized fun snapshot() = Snapshot(samples, failures, totalMs, maxMs, lexiconFailures,
        captureSuccess, captureFailures, captureDenied, captureDiscarded)
    @Synchronized fun reset() {
        epoch++
        samples = 0; failures = 0; totalMs = 0; maxMs = 0
        lexiconFailures = 0; captureSuccess = 0; captureFailures = 0
        captureDenied = 0; captureDiscarded = 0
    }
}

internal object KeyboardDiagnostics {
    val counters = KeyboardDiagnosticCounters { System.nanoTime() / 1_000_000L }
}
