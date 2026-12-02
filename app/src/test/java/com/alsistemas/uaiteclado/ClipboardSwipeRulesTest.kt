package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test
import com.alsistemas.uaiteclado.ClipboardSwipeRules.Action

class ClipboardSwipeRulesTest {
    @Test fun tapsAndShortDragsDoNotAct() {
        val g = ClipboardSwipeRules(8f, 100f)
        assertEquals(ClipboardSwipeRules.Axis.PENDING, g.move(4f, 3f))
        assertEquals(Action.NONE, g.action(4f, 3f))
        assertEquals(ClipboardSwipeRules.Axis.HORIZONTAL, g.move(20f, 2f))
        assertEquals(Action.NONE, g.action(99f, 2f))
        assertEquals(Action.NONE, g.action(-99f, 2f))
    }
    @Test fun rightSwipeTogglesPinAndNeverDeletes() {
        val g = ClipboardSwipeRules(8f, 100f)
        assertEquals(ClipboardSwipeRules.Axis.HORIZONTAL, g.move(20f, 2f))
        assertEquals(Action.TOGGLE_PIN, g.action(100f, 10f))
        assertEquals(Action.TOGGLE_PIN, g.action(150f, -10f))
    }
    @Test fun leftSwipeDeletesAndNeverTogglesPin() {
        val g = ClipboardSwipeRules(8f, 100f)
        assertEquals(ClipboardSwipeRules.Axis.HORIZONTAL, g.move(-20f, 2f))
        assertEquals(Action.DELETE, g.action(-100f, 10f))
        assertEquals(Action.DELETE, g.action(-150f, -10f))
    }
    @Test fun reversedAndIncompleteDragsUseFinalDirectionAndThreshold() {
        val g = ClipboardSwipeRules(8f, 100f)
        g.move(20f, 2f)
        assertEquals(Action.NONE, g.action(100f, 120f))
        assertEquals(Action.NONE, g.action(-100f, 120f))
        assertEquals(Action.NONE, g.action(0f, 0f))
        assertEquals(Action.DELETE, g.action(-100f, 10f))
        assertEquals(Action.TOGGLE_PIN, g.action(100f, 10f))
    }
    @Test fun verticalAndDiagonalStayScroll() {
        for ((x, y) in listOf(4f to 20f, 20f to 20f, 12f to 10f)) {
            val g = ClipboardSwipeRules(8f, 100f)
            assertEquals(ClipboardSwipeRules.Axis.VERTICAL, g.move(x, y))
            assertEquals(ClipboardSwipeRules.Axis.VERTICAL, g.move(200f, 1f))
            assertEquals(Action.NONE, g.action(200f, 1f))
            assertEquals(Action.NONE, g.action(-200f, 1f))
        }
    }
    @Test fun thresholdScalesWithWidthAndHasFloor() {
        assertTrue(ClipboardSwipeRules.threshold(100, 72f) == 72f)
        assertTrue(kotlin.math.abs(ClipboardSwipeRules.threshold(400, 72f) - 140f) < .01f)
    }
}
