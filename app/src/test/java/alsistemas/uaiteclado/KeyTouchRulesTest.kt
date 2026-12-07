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
}
