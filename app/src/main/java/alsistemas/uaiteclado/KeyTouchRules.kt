package alsistemas.uaiteclado

/** Shared hit slop for release-driven keys and repeat cancellation. */
internal object KeyTouchRules {
    fun inside(x: Float, y: Float, width: Int, height: Int, slop: Int): Boolean =
        width > 0 && height > 0 && x >= -slop && y >= -slop &&
            x < width.toFloat() + slop && y < height.toFloat() + slop

    fun glideStarted(dx: Float, dy: Float, slop: Int): Boolean =
        dx.isFinite() && dy.isFinite() && dx * dx + dy * dy > slop.toFloat() * slop
}

/** One gesture can produce either a short click or a long action, never both. */
internal class KeyPressState {
    var active = false; private set
    var longConsumed = false; private set
    private var tapSuppressed = false
    fun start() { active = true; longConsumed = false; tapSuppressed = false }
    /** An interrupted intentional glide must not turn into an accidental letter. */
    fun interruptGlide(moved: Boolean) { if (active && moved) tapSuppressed = true }
    fun consumeLong(): Boolean {
        if (!active || longConsumed || tapSuppressed) return false
        longConsumed = true; return true
    }
    fun cancel() { active = false; longConsumed = false; tapSuppressed = false }
    fun release(): Boolean {
        val click = active && !longConsumed && !tapSuppressed
        cancel(); return click
    }
}

/** Independent fingers on a single key. Only the first finger owns glide/long press.
 * Android pointer IDs are stable for a gesture and may be reused after release. */
internal class KeyPointerState {
    enum class Release { PRIMARY, SECONDARY, UNKNOWN }
    var primaryId = -1; private set
    private var secondaryMask = 0
    val active get() = primaryId >= 0 || secondaryMask != 0
    fun start(id: Int) { clear(); if (id in 0..31) primaryId = id }
    fun add(id: Int): Boolean {
        if (!active || id !in 0..31 || id == primaryId) return false
        val bit = 1 shl id
        if (secondaryMask and bit != 0) return false
        secondaryMask = secondaryMask or bit
        return true
    }
    fun release(id: Int): Release {
        if (id !in 0..31) return Release.UNKNOWN
        if (id == primaryId) { primaryId = -1; return Release.PRIMARY }
        val bit = 1 shl id
        if (secondaryMask and bit == 0) return Release.UNKNOWN
        secondaryMask = secondaryMask and bit.inv()
        return Release.SECONDARY
    }
    fun clear() { primaryId = -1; secondaryMask = 0 }
}

/** Skip only ordinary cursor acknowledgements, not same-position or composing updates. */
internal object SelectionRefreshRules {
    fun needsRefresh(trackedStart: Int, trackedEnd: Int, oldStart: Int, oldEnd: Int,
                     newStart: Int, newEnd: Int, candidatesStart: Int, candidatesEnd: Int): Boolean =
        trackedStart < 0 || trackedEnd < 0 || trackedStart != newStart || trackedEnd != newEnd ||
            (oldStart == newStart && oldEnd == newEnd) || candidatesStart >= 0 || candidatesEnd >= 0
}
