package alsistemas.uaiteclado

/** Single terminal outcome for a pending draw; confined to the IME main thread. */
internal class CaptureDrawTicket {
    private var pending = true
    fun claim(): Boolean {
        if (!pending) return false
        pending = false
        return true
    }
    companion object { const val TIMEOUT_MS = 2_000L }
}
