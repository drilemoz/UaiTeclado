package alsistemas.uaiteclado

import android.view.KeyEvent
import android.view.inputmethod.InputConnection

/** Short-lived adapter: binds one edit to one Android InputConnection. */
internal class AndroidEditorPort(private val connection: InputConnection,
    private val diagnostics: KeyboardDiagnosticCounters? = null) : EditorPort {
    // A null result is legitimate: never fall back to a second IPC on null.
    private inline fun read(operation: UiDiagnosticOperation, crossinline action: () -> String?): String? {
        val counters = diagnostics ?: return action()
        return counters.measureUi(operation) { action() }
    }
    override fun selectedText() = read(UiDiagnosticOperation.EDITOR_SELECTION_READ) { connection.getSelectedText(0)?.toString() }
    override fun before(limit: Int) = read(UiDiagnosticOperation.EDITOR_BEFORE_READ) { connection.getTextBeforeCursor(limit, 0)?.toString() }
    override fun after(limit: Int) = read(UiDiagnosticOperation.EDITOR_AFTER_READ) { connection.getTextAfterCursor(limit, 0)?.toString() }
    override fun beginBatch() { connection.beginBatchEdit() }
    override fun endBatch() { connection.endBatchEdit() }
    override fun deleteBefore(units: Int) = connection.deleteSurroundingText(units, 0)
    override fun deleteCodePoint() = connection.deleteSurroundingTextInCodePoints(1, 0)
    override fun commit(text: String): Boolean = diagnostics?.measureEditorCommit { connection.commitText(text, 1) }
        ?: connection.commitText(text, 1)
    override fun sendDelete() {
        connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
        connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
    }
}
