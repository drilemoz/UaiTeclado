package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class ImeLifecycleTest {
    @Test fun startupDoesNotAuthorizeUnknownEditor() {
        val state = ImeLifecycle()
        assertFalse(state.activeInput)
        assertFalse(state.windowVisible)
        assertFalse(state.clipboardEditorReady)
        assertNull(state.clipboardPrivateEditor)
    }
    @Test fun editorWithoutViewRetainsPrivacyButIsNotReady() {
        val state = ImeLifecycle()
        state.beginEditor(false)
        assertEquals(false, state.clipboardPrivateEditor)
        assertFalse(state.activeInput)
        assertFalse(state.clipboardEditorReady)
        state.beginEditor(true)
        assertTrue(state.privateField)
        assertEquals(true, state.clipboardPrivateEditor)
        assertFalse(state.clipboardEditorReady)
    }
    @Test fun hidingIsNotFinishing() {
        val state = ImeLifecycle()
        state.beginEditor(false)
        state.startInputView(false)
        state.windowShown()
        assertTrue(state.windowVisible)
        state.windowHidden()
        assertFalse(state.windowVisible)
        assertTrue(state.activeInput)
        assertTrue(state.clipboardEditorReady)
        assertEquals(false, state.clipboardPrivateEditor)
        state.windowShown()
        assertTrue(state.windowVisible)
    }
    @Test fun switchingToPrivateEditorRevokesOldViewBeforeNewView() {
        val state = ImeLifecycle()
        state.startInputView(false)
        state.windowShown()
        state.beginEditor(true)
        assertTrue(state.windowVisible)
        assertTrue(state.privateField)
        assertEquals(true, state.clipboardPrivateEditor)
        assertFalse(state.activeInput)
        assertFalse(state.clipboardEditorReady)
        state.startInputView(true)
        assertTrue(state.activeInput)
        assertTrue(state.clipboardEditorReady)
        assertTrue(state.privateField)
    }
    @Test fun finishingTwiceRetainsLastPrivacyAndWindowState() {
        val state = ImeLifecycle()
        state.startInputView(true)
        state.windowShown()
        repeat(2) { state.finishInput() }
        assertFalse(state.activeInput)
        assertFalse(state.clipboardEditorReady)
        assertEquals(true, state.clipboardPrivateEditor)
        assertTrue(state.windowVisible)
        state.beginEditor(false)
        state.startInputView(false)
        assertFalse(state.privateField)
        assertTrue(state.activeInput)
    }
    @Test fun destroyedStateCannotBeReactivated() {
        val state = ImeLifecycle()
        state.startInputView(true)
        state.windowShown()
        state.destroy()
        state.beginEditor(false)
        state.windowShown()
        state.startInputView(false)
        state.finishInput()
        state.destroy()
        assertTrue(state.destroyed)
        assertFalse(state.windowVisible)
        assertFalse(state.activeInput)
        assertFalse(state.clipboardEditorReady)
        assertEquals(true, state.clipboardPrivateEditor)
    }
    @Test fun visibleSessionForSearchExpiresOnHideRestartOrDestroy() {
        val state = ImeLifecycle()
        assertNull(state.visibleSession())
        state.startInputView(true)
        assertNull(state.visibleSession())
        state.windowShown()
        val original = requireNotNull(state.visibleSession())
        assertNull(state.captureSession()) // privacy of capture remains unchanged
        assertTrue(state.isVisibleSessionCurrent(original))
        state.windowHidden()
        state.windowShown()
        assertFalse(state.isVisibleSessionCurrent(original))
        val reopened = requireNotNull(state.visibleSession())
        state.beginEditor(false)
        state.startInputView(false)
        assertFalse(state.isVisibleSessionCurrent(reopened))
        val next = requireNotNull(state.visibleSession())
        state.destroy()
        assertFalse(state.isVisibleSessionCurrent(next))
    }
    @Test fun captureRequiresVisiblePublicEditor() {
        val state = ImeLifecycle()
        assertNull(state.captureSession())
        state.windowShown()
        assertNull(state.captureSession())
        state.startInputView(true)
        assertNull(state.captureSession())
        state.startInputView(false)
        val token = requireNotNull(state.captureSession())
        assertTrue(state.isCaptureSessionCurrent(token))
    }
    @Test fun captureDoesNotSurviveHideAndReopen() {
        val state = ImeLifecycle()
        state.startInputView(false)
        state.windowShown()
        val token = requireNotNull(state.captureSession())
        state.windowHidden()
        state.windowShown()
        assertFalse(state.isCaptureSessionCurrent(token))
        assertNotNull(state.captureSession())
    }
    @Test fun captureDoesNotSurviveEditorRestartOrReplacement() {
        val state = ImeLifecycle()
        state.startInputView(false)
        state.windowShown()
        val old = requireNotNull(state.captureSession())
        state.beginEditor(false)
        state.startInputView(false)
        assertFalse(state.isCaptureSessionCurrent(old))
        val current = requireNotNull(state.captureSession())
        state.startInputView(false)
        assertFalse(state.isCaptureSessionCurrent(current))
        val latest = requireNotNull(state.captureSession())
        state.finishInput()
        assertFalse(state.isCaptureSessionCurrent(latest))
    }
    @Test fun captureDoesNotSurviveDestruction() {
        val state = ImeLifecycle()
        state.startInputView(false)
        state.windowShown()
        val token = requireNotNull(state.captureSession())
        state.destroy()
        assertNull(state.captureSession())
        assertFalse(state.isCaptureSessionCurrent(token))
    }
}
