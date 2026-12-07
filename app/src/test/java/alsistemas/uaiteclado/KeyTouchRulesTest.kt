package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class KeyTouchRulesTest {
    @Test fun shortPressOnlyCommitsOnce() {
        val press = KeyPressState(); press.start()
        assertTrue(press.release()); assertFalse(press.release())
    }
    @Test fun longPressSuppressesShortClick() {
        val press = KeyPressState(); press.start()
        assertTrue(press.consumeLong()); assertFalse(press.consumeLong()); assertFalse(press.release())
    }
    @Test fun cancellationAndReuse() {
        val press = KeyPressState(); press.start(); press.cancel()
        assertFalse(press.consumeLong()); assertFalse(press.release())
        press.start(); assertTrue(press.release())
    }
    @Test fun toleratesSmallMovementButNotExit() {
        assertTrue(KeyTouchRules.inside(-3f, 20f, 40, 50, 5))
        assertTrue(KeyTouchRules.inside(44f, 54f, 40, 50, 5))
        assertFalse(KeyTouchRules.inside(45f, 20f, 40, 50, 5))
        assertFalse(KeyTouchRules.inside(20f, -6f, 40, 50, 5))
        assertFalse(KeyTouchRules.inside(0f, 0f, 0, 50, 5))
    }
    @Test fun independentPressesAndBurst() {
        val a = KeyPressState(); val b = KeyPressState(); a.start(); b.start()
        assertTrue(b.release()); assertTrue(a.release())
        repeat(1000) { a.start(); assertTrue(a.release()); assertFalse(a.release()) }
    }
    @Test fun acknowledgementKeepsWorkerButExternalChangesRefresh() {
        assertFalse(SelectionRefreshRules.needsRefresh(4,4,3,3,4,4,-1,-1))
        assertTrue(SelectionRefreshRules.needsRefresh(4,4,3,3,2,2,-1,-1))
        assertTrue(SelectionRefreshRules.needsRefresh(4,4,4,4,4,4,-1,-1))
        assertTrue(SelectionRefreshRules.needsRefresh(4,4,3,3,4,4,0,4))
        assertTrue(SelectionRefreshRules.needsRefresh(-1,-1,3,3,4,4,-1,-1))
    }
    @Test fun interruptedGlidePreservesOrdinaryOverlappingTapsButNotIntentionalSwipe() {
        val a = KeyPressState(); val b = KeyPressState(); a.start(); b.start()
        a.interruptGlide(false); assertTrue(a.release()); assertTrue(b.release())
        a.start(); a.interruptGlide(true); assertFalse(a.consumeLong()); assertFalse(a.release())
        a.start(); assertTrue(a.release())
    }
    @Test fun tinyFingerMovementDoesNotPrepareGlide() {
        assertFalse(KeyTouchRules.glideStarted(3f, 4f, 8))
        assertFalse(KeyTouchRules.glideStarted(8f, 0f, 8))
        assertTrue(KeyTouchRules.glideStarted(6f, 6f, 8))
        assertTrue(KeyTouchRules.glideStarted(-9f, 0f, 8))
        assertFalse(KeyTouchRules.glideStarted(Float.NaN, 0f, 8))
    }
    @Test fun sameKeyPointersCanReleaseInEitherOrder() {
        val p = KeyPointerState()
        for (primaryFirst in listOf(true, false)) {
            p.start(7); assertTrue(p.add(19)); assertTrue(p.active)
            if (primaryFirst) {
                assertEquals(KeyPointerState.Release.PRIMARY, p.release(7))
                assertEquals(-1, p.primaryId); assertTrue(p.active)
                assertEquals(KeyPointerState.Release.SECONDARY, p.release(19))
            } else {
                assertEquals(KeyPointerState.Release.SECONDARY, p.release(19))
                assertEquals(7, p.primaryId); assertTrue(p.active)
                assertEquals(KeyPointerState.Release.PRIMARY, p.release(7))
            }
            assertFalse(p.active)
            assertEquals(KeyPointerState.Release.UNKNOWN, p.release(7))
            assertEquals(KeyPointerState.Release.UNKNOWN, p.release(19))
        }
    }
    @Test fun pointerIdsAreBoundedReusableAndNeverCommitTwice() {
        val p = KeyPointerState(); assertFalse(p.add(1)); p.start(0)
        assertFalse(p.add(0)); assertFalse(p.add(-1)); assertFalse(p.add(32))
        assertTrue(p.add(31)); assertFalse(p.add(31))
        assertEquals(KeyPointerState.Release.PRIMARY, p.release(0))
        assertTrue(p.add(0))
        assertEquals(KeyPointerState.Release.SECONDARY, p.release(31))
        assertEquals(KeyPointerState.Release.SECONDARY, p.release(0))
        assertFalse(p.active)
        p.start(12); p.add(9); p.clear()
        assertFalse(p.active); assertEquals(-1, p.primaryId)
        assertEquals(KeyPointerState.Release.UNKNOWN, p.release(12))
        assertEquals(KeyPointerState.Release.UNKNOWN, p.release(9))
        p.start(32); assertFalse(p.active)
    }
    @Test fun overlappingPointersPreserveTapStateAndCancellation() {
        val p = KeyPointerState(); val press = KeyPressState()
        repeat(1000) {
            p.start(0); press.start(); assertTrue(p.add(1))
            press.interruptGlide(false)
            assertEquals(KeyPointerState.Release.PRIMARY, p.release(0)); assertTrue(press.release())
            assertEquals(KeyPointerState.Release.SECONDARY, p.release(1)); assertFalse(p.active)
        }
        p.start(0); press.start(); p.add(1); press.interruptGlide(true)
        assertEquals(KeyPointerState.Release.PRIMARY, p.release(0)); assertFalse(press.release())
        p.clear(); assertEquals(KeyPointerState.Release.UNKNOWN, p.release(1))
    }
}
