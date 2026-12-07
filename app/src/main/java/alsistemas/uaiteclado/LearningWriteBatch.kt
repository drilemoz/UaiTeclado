package alsistemas.uaiteclado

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
        if (pending.isEmpty()) return
        keys.forEach { pending.remove(it) }
        if (pending.isEmpty()) cancel(task)
    }
    fun flush() {
        if (pending.isEmpty()) return
        val values = KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.LEARNING_ENCODE) {
            pending.mapValues { it.value() }
        }
        pending.clear()
        cancel(task)
        publishValues(values)
    }
    /** Explicit corrections and touch choices need only their own current data immediately.
     *  Unrelated entries keep the original deadline; do not serialize them on the key path. */
    fun flushKey(key: String) {
        val encode = pending[key] ?: return
        val value = KeyboardDiagnostics.counters.measureUi(UiDiagnosticOperation.LEARNING_ENCODE, encode)
        pending.remove(key)
        if (pending.isEmpty()) cancel(task)
        publishValues(mapOf(key to value))
    }
    private fun publishValues(values: Map<String, String>) {
        val previous = publishing
        publishing = previous + values.keys
        try { publish(values) } finally { publishing = previous }
    }
    companion object { const val DELAY_MS = 750L }
}
