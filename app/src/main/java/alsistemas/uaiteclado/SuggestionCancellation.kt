package alsistemas.uaiteclado

/** A worker-local cancellation scope; synchronous callers keep their original behavior. */
internal object SuggestionCancellation {
    private val active = ThreadLocal<() -> Boolean>()
    internal class Obsolete : RuntimeException(null, null, false, false)

    fun checkpoint() {
        if (active.get()?.invoke() == true) throw Obsolete()
    }

    fun <R> scoped(obsolete: () -> Boolean, compute: () -> R): R {
        val previous = active.get()
        active.set(obsolete)
        try {
            checkpoint()
            return compute().also { checkpoint() }
        } finally {
            if (previous == null) active.remove() else active.set(previous)
        }
    }
}
