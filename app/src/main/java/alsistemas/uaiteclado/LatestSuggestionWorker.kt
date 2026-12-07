package alsistemas.uaiteclado

import java.util.concurrent.Executor
import java.util.concurrent.RejectedExecutionException

/** Bounded mailbox: at most one running and one pending request. No editor access here. */
internal class LatestSuggestionWorker<Q, R>(
    private val executor: Executor,
    private val post: (() -> Unit) -> Unit,
    private val compute: (Q) -> R,
    private val diagnostics: KeyboardDiagnosticCounters? = null
) {
    private data class Job<Q, R>(val id: Long, val query: Q, val deliver: (R) -> Unit,
        val queued: KeyboardDiagnosticCounters.TimingStart?)
    private data class Delivery<Q, R>(val job: Job<Q, R>, val result: R, val ready: KeyboardDiagnosticCounters.TimingStart?)
    private val lock = Any()
    @Volatile private var generation = 0L
    private var pending: Job<Q, R>? = null
    private var running = false
    private var delivery: Delivery<Q, R>? = null
    private var deliveryPosted = false
    @Volatile private var closed = false
    private val drainTask = Runnable { drain() }
    private val deliveryTask: () -> Unit = { deliverLatest() }

    // Lifecycle/submit and delivery are called on the same UI thread in the IME.
    fun submit(query: Q, deliver: (R) -> Unit) {
        val queued = diagnostics?.startTiming()
        val launch = synchronized(lock) {
            if (closed) return
            pending = Job(++generation, query, deliver, queued)
            delivery = null
            if (running) false else { running = true; true }
        }
        if (launch) try {
            executor.execute(drainTask)
        } catch (_: RejectedExecutionException) {
            // The executor can be shutting down. Release the mailbox rather than
            // leaving it marked as running forever or retaining an editor context.
            synchronized(lock) { running = false; pending = null }
        }
    }

    fun invalidate() { synchronized(lock) { generation++; pending = null; delivery = null } }
    fun close() { synchronized(lock) { closed = true; generation++; pending = null; delivery = null } }
    private fun current(id: Long) = !closed && id == generation

    private fun deliverLatest() {
        val next = synchronized(lock) {
            deliveryPosted = false
            delivery.also { delivery = null }
        } ?: return
        if (current(next.job.id)) {
            next.ready?.let { diagnostics?.finishTiming(UiDiagnosticOperation.SUGGESTION_DELIVERY, it) }
            next.job.deliver(next.result)
        }
    }

    private fun drain() {
        while (true) {
            val job = synchronized(lock) {
                val next = pending
                pending = null
                if (next == null) running = false
                next
            } ?: return
            if (!current(job.id)) continue
            val result = try {
                SuggestionCancellation.scoped({ job.id != generation }) {
                    job.queued?.let { diagnostics?.finishTiming(UiDiagnosticOperation.SUGGESTION_QUEUE, it) }
                    compute(job.query)
                }
            } catch (_: RuntimeException) { continue }
            // A stalled UI must not accumulate result callbacks and editor contexts.
            val ready = diagnostics?.startTiming()
            val notify = synchronized(lock) {
                if (closed || job.id != generation) false else {
                    delivery = Delivery(job, result, ready)
                    if (deliveryPosted) false else { deliveryPosted = true; true }
                }
            }
            if (notify) try {
                post(deliveryTask)
            } catch (_: RejectedExecutionException) {
                synchronized(lock) { deliveryPosted = false; delivery = null }
            }
        }
    }
}
