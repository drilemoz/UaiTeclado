package alsistemas.uaiteclado

/** Main-thread gate: hidden sessions cannot rebuild; nested requests coalesce. */
internal class ImeViewRenderGate {
    enum class Decision { HIDDEN, COALESCED, START }
    private var rendering = false
    private var pending = false

    fun begin(visible: Boolean): Decision {
        if (!visible) return Decision.HIDDEN
        if (rendering) {
            pending = true
            return Decision.COALESCED
        }
        rendering = true
        return Decision.START
    }

    fun finish(): Boolean {
        rendering = false
        val again = pending
        pending = false
        return again
    }

    fun cancelPending() { pending = false }
}

internal enum class ImeWindowEvent {
    ROOT_CREATED, ROOT_RETIRED, WINDOW_SHOWN, WINDOW_HIDDEN,
    INPUT_VIEW_STARTED, INPUT_VIEW_FINISHED, RENDER_COMPLETED, RENDER_HIDDEN, RENDER_COALESCED
}

/** Process-local aggregate counters only, no editor identity or typed text. */
internal object ImeWindowDiagnostics {
    private val counts = LongArray(ImeWindowEvent.entries.size)
    @Synchronized fun record(event: ImeWindowEvent) { counts[event.ordinal]++ }
    @Synchronized fun snapshot(): Map<ImeWindowEvent, Long> = ImeWindowEvent.entries.associateWith { counts[it.ordinal] }
    @Synchronized fun reset() { counts.fill(0) }
}
