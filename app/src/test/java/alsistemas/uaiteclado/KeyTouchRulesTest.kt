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
    @Test fun controlOverlapStopsHoldButPreservesBothShortTaps() {
        val state = ControlPressState()
        for (first in listOf(3, 9)) {
            state.start(3, true); assertTrue(state.canHold)
            assertTrue(state.add(9)); assertFalse(state.canHold); assertFalse(state.beginHold())
            assertTrue(state.release(first, true)); assertTrue(state.active)
            assertTrue(state.release(if (first == 3) 9 else 3, true)); assertFalse(state.active)
            assertFalse(state.release(first, true))
        }
    }
    @Test fun controlRepeatNeverAddsAnotherDeleteOnPrimaryRelease() {
        val state = ControlPressState(); state.start(1, true)
        repeat(20) { assertTrue(state.beginHold()) }
        assertTrue(state.add(2)); assertFalse(state.beginHold())
        assertFalse(state.release(1, true)); assertTrue(state.release(2, true))
        assertFalse(state.active)
    }
    @Test fun controlReleaseRespectsCancellationAndOutsideBounds() {
        val state = ControlPressState(); state.start(0, false)
        assertFalse(state.beginHold()); assertFalse(state.release(0, false))
        state.start(1, true); state.add(2)
        assertFalse(state.release(2, false)); state.clear()
        assertFalse(state.release(1, true)); assertFalse(state.beginHold())
        state.start(1, true); state.interruptHold()
        assertFalse(state.beginHold()); assertTrue(state.release(1, true))
    }
    @Test fun controlAndLetterOverlapsInReleaseOrder() {
        val control = ControlPressState(); val letter = KeyPressState()
        repeat(1000) { i ->
            control.start(0, true); letter.start(); control.interruptHold()
            assertFalse(control.beginHold())
            val output = StringBuilder()
            if (i % 2 == 0) {
                if (letter.release()) output.append('a')
                if (control.release(0, true)) output.append(' ')
                assertEquals("a ", output.toString())
            } else {
                if (control.release(0, true)) output.append(' ')
                if (letter.release()) output.append('a')
                assertEquals(" a", output.toString())
            }
            assertFalse(control.active); assertFalse(control.release(0, true)); assertFalse(letter.release())
        }
    }
    @Test fun overlapStopsLetterAccentWithoutDiscardingEitherTap() {
        val first = KeyPressState(); val second = KeyPressState()
        repeat(1000) { i ->
            first.start(); second.start()
            first.interruptHold(); second.interruptHold()
            assertFalse(first.consumeLong()); assertFalse(second.consumeLong())
            val ordered = if (i % 2 == 0) listOf(first, second) else listOf(second, first)
            for (press in ordered) { assertTrue(press.release()); assertFalse(press.release()) }
        }
        first.start(); assertTrue(first.consumeLong()); first.interruptHold()
        assertFalse(first.release())
        first.start(); assertTrue(first.consumeLong()); assertFalse(first.release())
    }
    @Test fun interruptedHoldCanStillReleaseAfterReturningToTheKey() {
        val press = KeyPressState(); press.start(); press.interruptHold()
        assertFalse(press.consumeLong()); assertTrue(press.release())
        press.start(); press.interruptHold(); press.cancel()
        assertFalse(press.release()); assertFalse(press.consumeLong())
        press.start(); assertTrue(press.consumeLong()); assertFalse(press.release())
    }
    @Test fun punctuationAndDigitControlsRespectReleaseBoundsAndHold() {
        val control = ControlPressState()
        for (x in listOf(-5f, 0f, 20f, 44f, 45f, 46f, Float.NaN)) {
            control.start(0, false)
            val valid = KeyTouchRules.inside(x, 25f, 40, 50, 5)
            assertEquals(x in -5f..44f, control.release(0, valid))
            assertFalse(control.release(0, valid))
        }
        control.start(1, true); assertTrue(control.beginHold())
        assertFalse(control.release(1, true))
        control.start(1, true); assertTrue(control.add(2))
        assertFalse(control.beginHold()); assertTrue(control.release(2, true))
        assertTrue(control.release(1, true))
    }
}
