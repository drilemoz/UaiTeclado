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
    @Test fun revisionChangesOnlyForVisibleSamples() {
        val points = GlideTrailPoints(capacity = 3, minDistance = 2f)
        assertEquals(0L, points.revision)
        points.clear()
        assertEquals(0L, points.revision)
        assertTrue(points.add(0f, 0f))
        assertEquals(1L, points.revision)
        repeat(1000) {
            assertFalse(points.add(0f, 0f))
            assertFalse(points.add(1f, 1f))
        }
        assertFalse(points.add(Float.NaN, 1f))
        assertEquals(1L, points.revision)
        assertTrue(points.add(2f, 0f))
        assertTrue(points.add(4f, 0f))
        assertTrue(points.add(6f, 0f))
        assertEquals(4L, points.revision)
        assertEquals(3, points.size)
        assertEquals(2f, points.x(0), 0f)
        points.clear()
        assertEquals(5L, points.revision)
        points.clear()
        assertEquals(5L, points.revision)
        assertTrue(points.add(6f, 0f))
        assertEquals(6L, points.revision)
    }
}
