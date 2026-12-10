package alsistemas.uaiteclado

internal enum class UiDiagnosticOperation { COMMIT, SNAPSHOT, ERASE, ENTER_ACTION, HISTORY_CAPTURE, CAPITALIZATION, SUGGESTION_RENDER, SELECTION_UPDATE, KEY_FEEDBACK, LEARNING_ENCODE, LEARNING_PUBLISH, TOUCH_RELEASE_AGE, EDITOR_COMMIT, EDITOR_SELECTION_READ, EDITOR_BEFORE_READ, EDITOR_AFTER_READ, SUGGESTION_QUEUE, SUGGESTION_DELIVERY, KEY_PREVIEW_SHOW, KEY_PREVIEW_DISMISS }

internal enum class TouchDiagnosticEvent { RELEASE, ACCEPTED, OUTSIDE, RECOVERED, CANCELED, HINT, GLIDE_OR_HOLD, IGNORED }

internal enum class VoiceDiagnosticEvent { SESSION, RECOGNIZER_ERROR, RETRY, FALLBACK, REQUEST_TIMEOUT, STOP_TIMEOUT, SESSION_TIMEOUT, PARTIAL_RECOVERED, FAILURE }

/** Process-local aggregate counters; no text, editor identity, exceptions or event history. */
internal class KeyboardDiagnosticCounters(private val clock: () -> Long) {
    data class Snapshot(val samples: Long, val failures: Long, val totalMs: Long, val maxMs: Long,
        val lexiconFailures: Long, val captureSuccess: Long, val captureFailures: Long,
        val captureDenied: Long, val captureDiscarded: Long,
        val voice: Map<VoiceDiagnosticEvent, Long> = emptyMap(),
        val ui: Map<UiDiagnosticOperation, UiTiming> = emptyMap(),
        val suggestionCancelled: Long = 0, val editorCommits: Long = 0,
        val editorRefused: Long = 0, val editorExceptions: Long = 0,
        val releaseP95: LatencyPercentile? = null, val touch: Map<TouchDiagnosticEvent, Long> = emptyMap()) {
        fun touchCount(event: TouchDiagnosticEvent): Long = touch[event] ?: 0L
        fun voiceCount(event: VoiceDiagnosticEvent): Long = voice[event] ?: 0L
        val averageMs: Double? get() = if (samples == 0L) null else totalMs.toDouble() / samples
    }
    data class UiTiming(val count: Long = 0, val totalMs: Long = 0, val maxMs: Long = 0, val slow: Long = 0)
    /** Nearest-rank percentile. Beyond 64 ms, report an interval instead of false precision. */
    data class LatencyPercentile(val lowerMs: Long, val upperMs: Long)
    // Mutable under the same lock; allocate immutable values only when a report is requested.
    private class UiAccumulator(trackPercentile: Boolean) {
        // Exactly 0..64 ms, plus one overflow bucket. No per-event history.
        private val histogram = if (trackPercentile) LongArray(66) else null
        private var count = 0L; private var total = 0L; private var max = 0L; private var slow = 0L
        fun add(ms: Long) {
            count++; total += ms; max = maxOf(max, ms); if (ms >= 16) slow++
            histogram?.let { it[ms.coerceAtMost(65L).toInt()]++ }
        }
        fun p95(): LatencyPercentile? {
            val bins = histogram ?: return null
            if (count == 0L) return null
            val rank = count - count / 20L // ceil(0.95 * count), without multiplication overflow
            var cumulative = 0L
            for (i in bins.indices) {
                cumulative += bins[i]
                if (cumulative >= rank) return LatencyPercentile(i.toLong(), if (i == 65) max else i.toLong())
            }
            return null
        }
        fun snapshot() = UiTiming(count, total, max, slow)
    }
    private val uiTimings = mutableMapOf<UiDiagnosticOperation, UiAccumulator>()
    // Called only under the counters lock.
    private fun uiAccumulator(operation: UiDiagnosticOperation) = uiTimings.getOrPut(operation) {
        UiAccumulator(operation == UiDiagnosticOperation.TOUCH_RELEASE_AGE)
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
    @Volatile private var epoch = 0L
    private var suggestionCancelled = 0L
    private var editorCommits = 0L
    private var editorRefused = 0L
    private var editorExceptions = 0L
    private val voiceEvents = mutableMapOf<VoiceDiagnosticEvent, Long>()
    private val touchEvents = LongArray(TouchDiagnosticEvent.values().size)
    @Synchronized fun touchEvent(event: TouchDiagnosticEvent) { touchEvents[event.ordinal]++ }

    fun generation(): Long = epoch

    data class TimingStart(val generation: Long, val timeMs: Long)
    fun startTiming() = TimingStart(generation(), clock())
    fun finishTiming(operation: UiDiagnosticOperation, start: TimingStart) {
        val elapsed = (clock() - start.timeMs).coerceAtLeast(0L)
        synchronized(this) {
            if (epoch == start.generation) uiAccumulator(operation).add(elapsed)
        }
    }

    fun <T> measureSuggestion(action: () -> T): T {
        val generation = generation()
        val start = clock()
        var success = false
        var cancelled = false
        try {
            return action().also { SuggestionCancellation.checkpoint(); success = true }
        } catch (e: SuggestionCancellation.Obsolete) {
            cancelled = true
            throw e
        } finally {
            val elapsed = (clock() - start).coerceAtLeast(0L)
            synchronized(this) {
                if (epoch == generation) {
                    if (success) { samples++; totalMs += elapsed; maxMs = maxOf(maxMs, elapsed) }
                    else if (cancelled) suggestionCancelled++ else failures++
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
                if (epoch == generation) uiAccumulator(operation).add(elapsed)
            }
        }
    }
    /** Event and current time must use the same uptime clock. No coordinates or text retained. */
    fun releaseAge(eventMs: Long, nowMs: Long) {
        if (eventMs < 0 || nowMs < eventMs) return
        val generation = generation()
        synchronized(this) {
            if (epoch == generation) uiAccumulator(UiDiagnosticOperation.TOUCH_RELEASE_AGE).add(nowMs - eventMs)
        }
    }
    /** Preserve the return value and exception; never retry a possibly applied commit. */
    fun measureEditorCommit(action: () -> Boolean): Boolean {
        val generation = generation()
        val start = clock()
        var result: Boolean? = null
        try { return action().also { result = it } } finally {
            val elapsed = (clock() - start).coerceAtLeast(0L)
            synchronized(this) {
                if (epoch == generation) {
                    uiAccumulator(UiDiagnosticOperation.EDITOR_COMMIT).add(elapsed)
                    editorCommits++
                    when (result) { false -> editorRefused++; null -> editorExceptions++; true -> Unit }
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
    @Synchronized fun voiceEvent(generation: Long, event: VoiceDiagnosticEvent) {
        if (generation == epoch) voiceEvents[event] = (voiceEvents[event] ?: 0L) + 1L
    }
    @Synchronized fun snapshot() = Snapshot(samples, failures, totalMs, maxMs, lexiconFailures,
        captureSuccess, captureFailures, captureDenied, captureDiscarded, voiceEvents.toMap(), uiTimings.mapValues { it.value.snapshot() },
        suggestionCancelled, editorCommits, editorRefused, editorExceptions, uiTimings[UiDiagnosticOperation.TOUCH_RELEASE_AGE]?.p95(), TouchDiagnosticEvent.values().associateWith { touchEvents[it.ordinal] }.filterValues { it != 0L })
    @Synchronized fun reset() {
        epoch++
        samples = 0; failures = 0; totalMs = 0; maxMs = 0
        suggestionCancelled = 0; editorCommits = 0; editorRefused = 0; editorExceptions = 0
        lexiconFailures = 0; captureSuccess = 0; captureFailures = 0
        captureDenied = 0; captureDiscarded = 0; voiceEvents.clear(); uiTimings.clear(); touchEvents.fill(0)
    }
}

internal object KeyboardDiagnostics {
    val counters = KeyboardDiagnosticCounters { System.nanoTime() / 1_000_000L }
}
