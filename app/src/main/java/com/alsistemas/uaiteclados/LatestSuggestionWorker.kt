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
    private var closed = false

    // Lifecycle/submit and delivery are called on the same UI thread in the IME.
    fun submit(query: Q, deliver: (R) -> Unit) {
        val launch = synchronized(lock) {
            if (closed) return
            pending = Job(++generation, query, deliver)
            if (running) false else { running = true; true }
        }
        if (launch) executor.execute { drain() }
    }

    fun invalidate() { synchronized(lock) { generation++; pending = null } }
    fun close() { synchronized(lock) { closed = true; generation++; pending = null } }
    private fun current(id: Long) = synchronized(lock) { !closed && id == generation }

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
            if (current(job.id)) post {
                if (current(job.id)) job.deliver(result)
            }
        }
    }
}
