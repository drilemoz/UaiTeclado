package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class GlideTrailPointsTest {
    @Test fun ignoresDuplicatesAndTinyMovements() {
        val points = GlideTrailPoints(minDistance = 2f)
        assertTrue(points.add(0f, 0f))
        assertFalse(points.add(0f, 0f))
        assertFalse(points.add(1f, 1f))
        assertTrue(points.add(2f, 0f))
        assertEquals(2, points.size)
    }
    @Test fun ignoresNonFiniteSamples() {
        val points = GlideTrailPoints(minDistance = 0f)
        assertFalse(points.add(Float.NaN, 1f))
        assertFalse(points.add(1f, Float.POSITIVE_INFINITY))
        assertEquals(0, points.size)
    }
    @Test fun boundedRingMaintainsChronologicalOrder() {
        val points = GlideTrailPoints(capacity = 3, minDistance = 0f)
        for (i in 0..9) points.add(i.toFloat(), -i.toFloat())
        assertEquals(3, points.size)
        assertEquals(listOf(7f, 8f, 9f), (0 until points.size).map(points::x))
        assertEquals(listOf(-7f, -8f, -9f), (0 until points.size).map(points::y))
    }
    @Test fun clearStartsNewGesture() {
        val points = GlideTrailPoints(capacity = 2, minDistance = 2f)
        points.add(1f, 1f); points.add(5f, 5f); points.add(9f, 9f)
        points.clear()
        assertEquals(0, points.size)
        assertTrue(points.add(9f, 9f))
        assertEquals(9f, points.x(0), 0f)
    }
}
