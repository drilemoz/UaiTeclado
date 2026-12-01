package com.alsistemas.uaiteclados

import java.util.concurrent.Executor

/** Bounded mailbox: at most one running and one pending request. No editor access here. */
internal class LatestSuggestionWorker<Q, R>(
    private val executor: Executor,
    private val post: (() -> Unit) -> Unit,
    private val compute: (Q) -> R
) {
    private data class Job<Q, R>(val id: Long, val query: Q, val deliver: (R) -> Unit)
    private val lock = Any()
    private var generation = 0L
    private var pending: Job<Q, R>? = null
    private var running = false
    private var delivery: Pair<Job<Q, R>, R>? = null
    private var deliveryPosted = false
    private var closed = false

    // Lifecycle/submit and delivery are called on the same UI thread in the IME.
    fun submit(query: Q, deliver: (R) -> Unit) {
        val launch = synchronized(lock) {
            if (closed) return
            pending = Job(++generation, query, deliver)
            delivery = null
            if (running) false else { running = true; true }
        }
        if (launch) executor.execute { drain() }
    }

    fun invalidate() { synchronized(lock) { generation++; pending = null; delivery = null } }
    fun close() { synchronized(lock) { closed = true; generation++; pending = null; delivery = null } }
    private fun current(id: Long) = synchronized(lock) { !closed && id == generation }

    private fun deliverLatest() {
        val next = synchronized(lock) {
            deliveryPosted = false
            delivery.also { delivery = null }
        } ?: return
        if (current(next.first.id)) next.first.deliver(next.second)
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
            val result = try { compute(job.query) } catch (_: RuntimeException) { continue }
            // A stalled UI must not accumulate result callbacks and editor contexts.
            val notify = synchronized(lock) {
                if (closed || job.id != generation) false else {
                    delivery = job to result
                    if (deliveryPosted) false else { deliveryPosted = true; true }
                }
            }
            if (notify) post { deliverLatest() }
        }
    }
}
