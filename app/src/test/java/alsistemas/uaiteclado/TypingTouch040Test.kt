package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class TypingTouch040Test {
    @Test fun releaseToleranceRecoversDriftButIsBounded() {
        val precise = TypingTouchPolicy.releaseSlop(5, 40, 56, 0)
        val tolerant = TypingTouchPolicy.releaseSlop(5, 40, 56, 70)
        assertEquals(5, precise)
        assertTrue(tolerant > precise)
        assertTrue(tolerant <= 40 / 3)
        assertFalse(KeyTouchRules.inside(47f, 20f, 40, 56, precise))
        assertTrue(KeyTouchRules.inside(47f, 20f, 40, 56, tolerant))
        assertFalse(KeyTouchRules.inside(60f, 20f, 40, 56, tolerant))
        assertEquals(5, TypingTouchPolicy.releaseSlop(5, 0, 56, 100))
        assertEquals(100, TypingTouchPolicy.sensitivity(150))
        assertEquals(0, TypingTouchPolicy.sensitivity(-1))
    }
    @Test fun greaterSensitivityExtendsEvidenceWithoutMovingCenters() {
        assertFalse(TouchGeometry.nearEdge(.73f, .5f, 0))
        assertTrue(TouchGeometry.nearEdge(.73f, .5f, 100))
        assertFalse(TouchGeometry.nearEdge(.5f, .5f, 100))
        assertFalse(TouchGeometry.nearEdge(Float.NaN, .5f, 100))
        assertFalse(TouchGeometry.nearEdge(2f, .5f, 100))
    }
    @Test fun previewAvoidsBurstWorkButStillAllowsSlowTap() {
        assertFalse(TypingTouchPolicy.previewDuringBurst(true, 75L))
        assertTrue(TypingTouchPolicy.previewDuringBurst(true, 181L))
        assertTrue(TypingTouchPolicy.previewDuringBurst(false, 75L))
        assertEquals(110L, TypingTouchPolicy.previewDelay(true))
        assertEquals(50L, TypingTouchPolicy.previewDelay(false))
    }
    @Test fun automaticNeedsUniqueKnownStrongNeighborAndUnprotectedOriginal() {
        val raw = "texte"
        val e = AdaptiveTouch.Evidence(raw, listOf(AdaptiveTouch.Alternative(2, 's', 3, true)))
        fun find(evidence: AdaptiveTouch.Evidence?, known: (String) -> Boolean = { it == "teste" }, protect: Boolean = false) =
            AdaptiveTouch.uniqueStrongCandidate(raw, evidence, known) { protect }
        assertEquals("teste", find(e))
        assertNull(find(null))
        assertNull(find(e, protect = true))
        assertNull(find(e, { false }))
        assertNull(find(e.copy(prefix = "outro")))
        assertNull(find(e.copy(alternatives = listOf(AdaptiveTouch.Alternative(2, 's', 4, false)))))
        assertNull(find(e.copy(alternatives = e.alternatives + AdaptiveTouch.Alternative(2, 'r', 1, false)), { true }))
    }
    @Test fun diagnosticsAreAggregateImmutableAndResettable() {
        val counters = KeyboardDiagnosticCounters { 0L }
        counters.touchEvent(TouchDiagnosticEvent.RELEASE)
        counters.touchEvent(TouchDiagnosticEvent.ACCEPTED)
        counters.touchEvent(TouchDiagnosticEvent.RECOVERED)
        val before = counters.snapshot()
        counters.touchEvent(TouchDiagnosticEvent.RELEASE)
        counters.touchEvent(TouchDiagnosticEvent.OUTSIDE)
        assertEquals(1L, before.touchCount(TouchDiagnosticEvent.RELEASE))
        assertEquals(2L, counters.snapshot().touchCount(TouchDiagnosticEvent.RELEASE))
        assertEquals(1L, counters.snapshot().touchCount(TouchDiagnosticEvent.OUTSIDE))
        counters.reset()
        assertTrue(counters.snapshot().touch.isEmpty())
    }
}
