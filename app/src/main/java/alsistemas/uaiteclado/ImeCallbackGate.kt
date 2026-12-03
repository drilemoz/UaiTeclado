package alsistemas.uaiteclado

/** Prevents background producers from posting new UI work after service teardown.
 * close() and queued callback execution belong to the UI thread. */
internal class ImeCallbackGate(private val enqueue: (Runnable) -> Boolean) {
    private val lock = Any()
    private var closed = false

    fun post(action: () -> Unit): Boolean = synchronized(lock) {
        if (closed) false else enqueue(Runnable {
            if (synchronized(lock) { !closed }) action()
        })
    }

    fun close() { synchronized(lock) { closed = true } }
}
