package com.alsistemas.uaiteclados

import org.junit.Assert.*
import org.junit.Test

class ClipboardSwipeRulesTest {
    @Test fun tapsAndShortDragsDoNotDelete() {
        val g = ClipboardSwipeRules(8f, 100f)
        assertEquals(ClipboardSwipeRules.Axis.PENDING, g.move(4f, 3f))
        assertFalse(g.deletes(4f, 3f))
        assertEquals(ClipboardSwipeRules.Axis.HORIZONTAL, g.move(20f, 2f))
        assertFalse(g.deletes(99f, 2f))
    }
    @Test fun horizontalBothDirectionsAndThreshold() {
        for (direction in listOf(-1, 1)) {
            val g = ClipboardSwipeRules(8f, 100f)
            assertEquals(ClipboardSwipeRules.Axis.HORIZONTAL, g.move(direction * 20f, 2f))
            assertTrue(g.deletes(direction * 100f, 10f))
            assertFalse(g.deletes(direction * 100f, 120f))
            assertFalse(g.deletes(direction * 20f, 2f))
        }
    }
    @Test fun verticalAndDiagonalStayScroll() {
        for ((x, y) in listOf(4f to 20f, 20f to 20f, 12f to 10f)) {
            val g = ClipboardSwipeRules(8f, 100f)
            assertEquals(ClipboardSwipeRules.Axis.VERTICAL, g.move(x, y))
            assertEquals(ClipboardSwipeRules.Axis.VERTICAL, g.move(200f, 1f))
            assertFalse(g.deletes(200f, 1f))
        }
    }
    @Test fun thresholdScalesWithWidthAndHasFloor() {
        assertTrue(ClipboardSwipeRules.threshold(100, 72f) == 72f)
        assertTrue(kotlin.math.abs(ClipboardSwipeRules.threshold(400, 72f) - 140f) < .01f)
    }
}
