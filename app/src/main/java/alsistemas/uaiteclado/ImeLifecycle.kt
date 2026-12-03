package alsistemas.uaiteclado

/** Main-thread lifecycle state; a hidden window is not necessarily a finished editor. */
internal class ImeLifecycle {
    var activeInput = false
        private set
    var windowVisible = false
        private set
    var destroyed = false
        private set
    var privateField = false
        private set
    var clipboardEditorReady = false
        private set
    // Unknown until an editor arrives. Retain the last privacy classification while hidden.
    var clipboardPrivateEditor: Boolean? = null
        private set

    fun windowShown() { if (!destroyed) windowVisible = true }
    fun windowHidden() { windowVisible = false }

    fun beginEditor(isPrivate: Boolean) {
        if (destroyed) return
        finishInput()
        privateField = isPrivate
        clipboardPrivateEditor = isPrivate
    }

    fun startInputView(isPrivate: Boolean) {
        if (destroyed) return
        privateField = isPrivate
        clipboardPrivateEditor = isPrivate
        clipboardEditorReady = true
        activeInput = true
    }

    fun finishInput() {
        activeInput = false
        clipboardEditorReady = false
    }

    fun destroy() {
        destroyed = true
        windowVisible = false
        finishInput()
    }
}
