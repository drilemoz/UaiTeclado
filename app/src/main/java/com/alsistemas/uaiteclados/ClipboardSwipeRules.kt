package com.alsistemas.uaiteclados

import kotlin.math.abs

/** Gesture policy in pixels, independent of Android events. Vertical movement wins ties. */
internal class ClipboardSwipeRules(private val slop: Float, private val threshold: Float) {
    enum class Axis { PENDING, HORIZONTAL, VERTICAL }
    var axis = Axis.PENDING
        private set
    fun move(dx: Float, dy: Float): Axis {
        if (axis == Axis.PENDING && maxOf(abs(dx), abs(dy)) > slop) {
            axis = if (abs(dx) > abs(dy) * 1.3f) Axis.HORIZONTAL else Axis.VERTICAL
        }
        return axis
    }
    fun deletes(dx: Float, dy: Float) = axis == Axis.HORIZONTAL && abs(dx) >= threshold && abs(dx) > abs(dy)
    companion object {
        fun threshold(width: Int, minimum: Float) = maxOf(minimum, width * .35f)
    }
}
