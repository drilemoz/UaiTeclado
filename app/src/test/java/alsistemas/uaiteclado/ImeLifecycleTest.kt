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
}
