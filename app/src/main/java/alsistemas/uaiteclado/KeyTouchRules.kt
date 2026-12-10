package alsistemas.uaiteclado

/** Shared hit slop for release-driven keys and repeat cancellation. */
internal object KeyTouchRules {
    fun inside(x: Float, y: Float, width: Int, height: Int, slop: Int): Boolean =
        width > 0 && height > 0 && x >= -slop && y >= -slop &&
            x < width.toFloat() + slop && y < height.toFloat() + slop

    fun glideStarted(dx: Float, dy: Float, slop: Int): Boolean =
        dx.isFinite() && dy.isFinite() && dx * dx + dy * dy > slop.toFloat() * slop
}

/** Local settings for release tolerance and lightweight feedback during bursts. */
internal object TypingTouchPolicy {
    const val SENSITIVITY = "touch_sensitivity"
    const val ADAPTIVE = "touch_adaptive"
    const val FAST = "touch_fast"
    const val COMPENSATE = "touch_compensate"
    const val DEFAULT = 70
    fun sensitivity(value: Int) = value.coerceIn(0, 100)
    fun releaseSlop(system: Int, width: Int, height: Int, sensitivity: Int): Int {
        val base = system.coerceAtLeast(0)
        val cell = minOf(width, height).coerceAtLeast(0)
        val extra = (cell * .24f * sensitivity(sensitivity) / 100f).toInt()
        return base + extra.coerceAtMost((cell / 3 - base).coerceAtLeast(0))
    }
    fun previewDelay(fast: Boolean) = if (fast) 110L else 50L
    fun previewDuringBurst(fast: Boolean, intervalMs: Long) = !fast || intervalMs !in 0..180L
    // Existing default geometry remains identical at 50; user sensitivity controls edge evidence.
    fun edgeThreshold(value: Int) = if (value == 50) .28f else .38f - .20f * sensitivity(value) / 100f
    fun strongDifference(value: Int) = if (value == 50) .22f else .12f + .20f * sensitivity(value) / 100f
}

/** One gesture can produce either a short click or a long action, never both. */
internal class KeyPressState {
    var active = false; private set
    var longConsumed = false; private set
    private var tapSuppressed = false
    private var holdAllowed = false
    fun start() { active = true; longConsumed = false; tapSuppressed = false; holdAllowed = true }
    /** A second finger or excursion ends the hold, but not the ordinary tap. */
    fun interruptHold() { holdAllowed = false }
    /** An interrupted intentional glide must not turn into an accidental letter. */
    fun interruptGlide(moved: Boolean) { if (active && moved) tapSuppressed = true }
    fun consumeLong(): Boolean {
        if (!active || longConsumed || tapSuppressed || !holdAllowed) return false
        longConsumed = true; return true
    }
    fun cancel() { active = false; longConsumed = false; tapSuppressed = false; holdAllowed = false }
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

/** Release-driven controls. A hold belongs only to the original finger;
 * overlapping taps stop the hold without losing either independent short tap. */
internal class ControlPressState {
    private val pointers = KeyPointerState()
    private val press = KeyPressState()
    private var holdAllowed = false
    val primaryId get() = pointers.primaryId
    val active get() = pointers.active
    val canHold get() = primaryId >= 0 && holdAllowed
    fun start(id: Int, allowHold: Boolean) {
        clear(); pointers.start(id)
        if (active) { press.start(); holdAllowed = allowHold }
    }
    fun add(id: Int): Boolean {
        interruptHold()
        return pointers.add(id)
    }
    fun interruptHold() { holdAllowed = false }
    /** May be called for successive repeat ticks; the first consumes the short click. */
    fun beginHold(): Boolean {
        if (!canHold) return false
        return press.longConsumed || press.consumeLong()
    }
    fun release(id: Int, valid: Boolean): Boolean = when (pointers.release(id)) {
        KeyPointerState.Release.PRIMARY -> {
            interruptHold()
            press.release() && valid
        }
        KeyPointerState.Release.SECONDARY -> valid
        KeyPointerState.Release.UNKNOWN -> false
    }
    fun clear() { pointers.clear(); press.cancel(); interruptHold() }
}

/** Skip only ordinary cursor acknowledgements, not same-position or composing updates. */
internal object SelectionRefreshRules {
    fun needsRefresh(trackedStart: Int, trackedEnd: Int, oldStart: Int, oldEnd: Int,
                     newStart: Int, newEnd: Int, candidatesStart: Int, candidatesEnd: Int): Boolean =
        trackedStart < 0 || trackedEnd < 0 || trackedStart != newStart || trackedEnd != newEnd ||
            (oldStart == newStart && oldEnd == newEnd) || candidatesStart >= 0 || candidatesEnd >= 0
}
