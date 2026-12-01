package com.alsistemas.uaiteclados

import android.view.KeyEvent
import android.view.inputmethod.InputConnection

/** Short-lived adapter: binds one edit to one Android InputConnection. */
internal class AndroidEditorPort(private val connection: InputConnection) : EditorPort {
    override fun selectedText() = connection.getSelectedText(0)?.toString()
    override fun before(limit: Int) = connection.getTextBeforeCursor(limit, 0)?.toString()
    override fun after(limit: Int) = connection.getTextAfterCursor(limit, 0)?.toString()
    override fun beginBatch() { connection.beginBatchEdit() }
    override fun endBatch() { connection.endBatchEdit() }
    override fun deleteBefore(units: Int) = connection.deleteSurroundingText(units, 0)
    override fun deleteCodePoint() = connection.deleteSurroundingTextInCodePoints(1, 0)
    override fun commit(text: String) = connection.commitText(text, 1)
    override fun sendDelete() {
        connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
        connection.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
    }
}
