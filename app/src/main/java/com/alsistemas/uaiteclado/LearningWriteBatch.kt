package com.alsistemas.uaiteclado

/** Main-thread-only write coalescing. The first mutation sets a fixed deadline. */
internal class LearningWriteBatch(
    private val schedule: (Runnable, Long) -> Unit,
    private val cancel: (Runnable) -> Unit,
    private val publish: (Map<String, String>) -> Unit
) {
    private val pending = linkedMapOf<String, () -> String>()
    private val task = Runnable { flush() }
    private var publishing = emptySet<String>()
    fun isPublishing(key: String?) = key != null && key in publishing
    fun mark(key: String, encode: () -> String) {
        val first = pending.isEmpty()
        pending[key] = encode
        if (first) schedule(task, DELAY_MS)
    }
    fun discard(vararg keys: String) {
        keys.forEach { pending.remove(it) }
        if (pending.isEmpty()) cancel(task)
    }
    fun flush() {
        cancel(task)
        if (pending.isEmpty()) return
        val values = pending.mapValues { it.value() }
        pending.clear()
        publishing = values.keys
        try { publish(values) } finally { publishing = emptySet() }
    }
    companion object { const val DELAY_MS = 750L }
}
