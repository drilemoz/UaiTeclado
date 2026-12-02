package com.alsistemas.uaiteclados

import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection

/** Fail closed when the host cannot prove the entire bounded snapshot and its selection. */
internal class WritingEditor(private val connection: () -> InputConnection?, private val allowed: () -> Boolean) {
    fun capture(): WritingSnapshot? = connection()?.let(::captureBound)
    private fun captureBound(c: InputConnection): WritingSnapshot? = runCatching {
        if (!allowed() || connection() !== c) return null
        val x = c.getExtractedText(ExtractedTextRequest().apply { hintMaxChars = WritingRules.MAX_EDITOR + 1; hintMaxLines = 0 }, 0) ?: return null
        val text = x.text?.toString() ?: return null
        if (x.startOffset != 0 || x.partialStartOffset >= 0 || text.length > WritingRules.MAX_EDITOR) return null
        val sel = WritingSpan(minOf(x.selectionStart,x.selectionEnd), maxOf(x.selectionStart,x.selectionEnd))
        if (!sel.valid(text.length)) return null
        val before = c.getTextBeforeCursor(WritingRules.MAX_EDITOR + 1,0)?.toString() ?: return null
        val after = c.getTextAfterCursor(WritingRules.MAX_EDITOR + 1,0)?.toString() ?: return null
        val selected = if (sel.start != sel.end) c.getSelectedText(0)?.toString() ?: return null else ""
        if (before != text.substring(0,sel.start) || after != text.substring(sel.end) || selected != text.substring(sel.start,sel.end)) return null
        if (!allowed() || connection() !== c) return null
        WritingSnapshot(text,sel)
    }.getOrNull()
    fun replace(expected: WritingSnapshot, span: WritingSpan, replacement: String,
                restoreSelection: WritingSpan? = null): WritingEditResult {
        val c = connection() ?: return WritingEditResult.Refused
        fun live() = allowed() && connection() === c
        val port = object : WritingEditPort {
            override fun capture() = captureBound(c)
            override fun begin() { check(live()); c.beginBatchEdit() }
            override fun end() { c.endBatchEdit() }
            override fun finishComposition() = live() && c.finishComposingText()
            override fun select(span: WritingSpan) = live() && c.setSelection(span.start, span.end)
            override fun commit(text: String) = live() && c.commitText(text, 1)
        }
        return WritingTransaction.replace(port, expected, span, replacement, restoreSelection)
    }
}
