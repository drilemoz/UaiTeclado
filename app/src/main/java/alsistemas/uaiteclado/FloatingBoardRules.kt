package alsistemas.uaiteclado

internal object FloatingBoardRules {
    const val WIDTH = "floating_width_percent"
    const val X = "floating_x_percent"
    const val Y = "floating_y_percent"
    const val DEFAULT_WIDTH = 85
    const val MIN_WIDTH = 75
    const val MAX_WIDTH = 95
    const val VERTICAL_DP = 64
    fun available(widthDp: Int, heightDp: Int) = widthDp >= 350 && heightDp >= 580
    fun width(value: Int) = value.coerceIn(MIN_WIDTH, MAX_WIDTH)
    fun position(value: Int) = value.coerceIn(0, 100)
    fun offset(space: Int, percent: Int) = (space.coerceAtLeast(0).toLong() * position(percent) / 100).toInt()
    fun percent(offset: Float, space: Int, fallback: Int): Int =
        if (space <= 0 || !offset.isFinite()) position(fallback) else ((offset / space).coerceIn(0f, 1f) * 100).toInt()
    fun pixels(available: Int, percent: Int) = (available.coerceAtLeast(0).toLong() * width(percent) / 100).toInt()
}
