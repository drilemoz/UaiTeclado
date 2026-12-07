package alsistemas.uaiteclado

/** Bounded visual-only samples. Never feeds the word decoder. */
internal class GlideTrailPoints(private val capacity: Int = 96, private val minDistance: Float) {
    init { require(capacity >= 2 && minDistance.isFinite() && minDistance >= 0f) }
    private val coordinates = FloatArray(capacity * 2)
    private val minSquared = minDistance * minDistance
    private var first = 0
    var size = 0; private set
    fun x(index: Int) = coordinates[((first + index) % capacity) * 2]
    fun y(index: Int) = coordinates[((first + index) % capacity) * 2 + 1]
    fun add(x: Float, y: Float): Boolean {
        if (!x.isFinite() || !y.isFinite()) return false
        if (size > 0) {
            val dx = x - x(size - 1); val dy = y - y(size - 1)
            if (dx == 0f && dy == 0f || dx * dx + dy * dy < minSquared) return false
        }
        if (size == capacity) { first = (first + 1) % capacity; size-- }
        val offset = ((first + size) % capacity) * 2
        coordinates[offset] = x; coordinates[offset + 1] = y; size++
        return true
    }
    fun clear() { first = 0; size = 0 }
}
