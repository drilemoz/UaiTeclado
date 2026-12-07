package alsistemas.uaiteclado

internal enum class UiDiagnosticOperation { COMMIT, SNAPSHOT, ERASE, ENTER_ACTION, HISTORY_CAPTURE, CAPITALIZATION, SUGGESTION_RENDER, SELECTION_UPDATE, KEY_FEEDBACK, LEARNING_ENCODE, LEARNING_PUBLISH }

internal enum class VoiceDiagnosticEvent { SESSION, RECOGNIZER_ERROR, RETRY, FALLBACK, REQUEST_TIMEOUT, STOP_TIMEOUT, SESSION_TIMEOUT, PARTIAL_RECOVERED, FAILURE }

/** Process-local aggregate counters; no text, editor identity, exceptions or event history. */
internal class KeyboardDiagnosticCounters(private val clock: () -> Long) {
    data class Snapshot(val samples: Long, val failures: Long, val totalMs: Long, val maxMs: Long,
        val lexiconFailures: Long, val captureSuccess: Long, val captureFailures: Long,
        val captureDenied: Long, val captureDiscarded: Long,
        val voice: Map<VoiceDiagnosticEvent, Long> = emptyMap(),
        val ui: Map<UiDiagnosticOperation, UiTiming> = emptyMap()) {
        fun voiceCount(event: VoiceDiagnosticEvent): Long = voice[event] ?: 0L
        val averageMs: Double? get() = if (samples == 0L) null else totalMs.toDouble() / samples
    }
    data class UiTiming(val count: Long = 0, val totalMs: Long = 0, val maxMs: Long = 0, val slow: Long = 0)
    // Mutable under the same lock; allocate immutable values only when a report is requested.
    private class UiAccumulator {
        private var count = 0L; private var total = 0L; private var max = 0L; private var slow = 0L
        fun add(ms: Long) { count++; total += ms; max = maxOf(max, ms); if (ms >= 16) slow++ }
        fun snapshot() = UiTiming(count, total, max, slow)
    }
    private val uiTimings = mutableMapOf<UiDiagnosticOperation, UiAccumulator>()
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
    private val voiceEvents = mutableMapOf<VoiceDiagnosticEvent, Long>()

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
    fun <T> measureUi(operation: UiDiagnosticOperation, action: () -> T): T {
        val generation = generation()
        val start = clock()
        try { return action() } finally {
            val elapsed = (clock() - start).coerceAtLeast(0L)
            synchronized(this) {
                if (epoch == generation) uiTimings.getOrPut(operation) { UiAccumulator() }.add(elapsed)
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
    @Synchronized fun voiceEvent(generation: Long, event: VoiceDiagnosticEvent) {
        if (generation == epoch) voiceEvents[event] = (voiceEvents[event] ?: 0L) + 1L
    }
    @Synchronized fun snapshot() = Snapshot(samples, failures, totalMs, maxMs, lexiconFailures,
        captureSuccess, captureFailures, captureDenied, captureDiscarded, voiceEvents.toMap(), uiTimings.mapValues { it.value.snapshot() })
    @Synchronized fun reset() {
        epoch++
        samples = 0; failures = 0; totalMs = 0; maxMs = 0
        lexiconFailures = 0; captureSuccess = 0; captureFailures = 0
        captureDenied = 0; captureDiscarded = 0; voiceEvents.clear(); uiTimings.clear()
    }
}

internal object KeyboardDiagnostics {
    val counters = KeyboardDiagnosticCounters { System.nanoTime() / 1_000_000L }
}
