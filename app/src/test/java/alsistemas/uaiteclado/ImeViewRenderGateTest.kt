package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class ImeViewRenderGateTest {
    @Test fun hiddenOrFinishedEditorCannotRender() {
        val gate = ImeViewRenderGate()
        val lifecycle = ImeLifecycle()
        fun begin() = gate.begin(lifecycle.canRender())
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, begin())
        lifecycle.startInputView(false)
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, begin())
        lifecycle.windowShown()
        assertEquals(ImeViewRenderGate.Decision.START, begin())
        assertFalse(gate.finish())
        lifecycle.windowHidden()
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, begin())
        lifecycle.windowShown()
        assertEquals(ImeViewRenderGate.Decision.START, begin())
        assertFalse(gate.finish())
        lifecycle.finishInput()
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, begin())
    }
    @Test fun openingCanPrepareBeforeWindowShownButOrdinaryCallbacksCannot() {
        val lifecycle = ImeLifecycle()
        val gate = ImeViewRenderGate()
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, gate.begin(lifecycle.canRender(opening = true)))
        lifecycle.beginEditor(false)
        lifecycle.startInputView(false)
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, gate.begin(lifecycle.canRender()))
        assertEquals(ImeViewRenderGate.Decision.START, gate.begin(lifecycle.canRender(opening = true)))
        assertFalse(gate.finish())
        lifecycle.windowShown()
        assertEquals(ImeViewRenderGate.Decision.START, gate.begin(lifecycle.canRender()))
        assertFalse(gate.finish())
        lifecycle.windowHidden()
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, gate.begin(lifecycle.canRender()))
        lifecycle.finishInput()
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, gate.begin(lifecycle.canRender(opening = true)))
        lifecycle.destroy()
        assertFalse(lifecycle.canRender(opening = true))
    }

    @Test fun nestedRequestsAreCoalescedIntoOneFollowup() {
        val gate = ImeViewRenderGate()
        assertEquals(ImeViewRenderGate.Decision.START, gate.begin(true))
        repeat(10) { assertEquals(ImeViewRenderGate.Decision.COALESCED, gate.begin(true)) }
        assertTrue(gate.finish())
        assertEquals(ImeViewRenderGate.Decision.START, gate.begin(true))
        assertFalse(gate.finish())
    }
    @Test fun suspensionRevokesPendingFollowup() {
        val gate = ImeViewRenderGate()
        assertEquals(ImeViewRenderGate.Decision.START, gate.begin(true))
        assertEquals(ImeViewRenderGate.Decision.COALESCED, gate.begin(true))
        gate.cancelPending()
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, gate.begin(false))
        assertFalse(gate.finish())
        assertEquals(ImeViewRenderGate.Decision.START, gate.begin(true))
        assertFalse(gate.finish())
    }
    @Test fun shownBeforeStartAndDestroyAreHandled() {
        val lifecycle = ImeLifecycle()
        val gate = ImeViewRenderGate()
        fun begin() = gate.begin(lifecycle.canRender())
        lifecycle.windowShown()
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, begin())
        lifecycle.startInputView(false)
        assertEquals(ImeViewRenderGate.Decision.START, begin())
        assertFalse(gate.finish())
        lifecycle.destroy()
        assertEquals(ImeViewRenderGate.Decision.HIDDEN, begin())
    }
    @Test fun diagnosticsCountAndResetWithoutContent() {
        ImeWindowDiagnostics.reset()
        repeat(2) { ImeWindowDiagnostics.record(ImeWindowEvent.ROOT_CREATED) }
        ImeWindowDiagnostics.record(ImeWindowEvent.ROOT_RETIRED)
        assertEquals(2L, ImeWindowDiagnostics.snapshot().getValue(ImeWindowEvent.ROOT_CREATED))
        assertEquals(1L, ImeWindowDiagnostics.snapshot().getValue(ImeWindowEvent.ROOT_RETIRED))
        ImeWindowDiagnostics.reset()
        assertTrue(ImeWindowDiagnostics.snapshot().values.all { it == 0L })
    }
}
