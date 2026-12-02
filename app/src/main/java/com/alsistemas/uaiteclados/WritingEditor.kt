package com.alsistemas.uaiteclados

import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection

/** Fail closed when the host cannot prove the entire bounded snapshot and its selection. */
internal class WritingEditor(private val connection: () -> InputConnection?, private val allowed: () -> Boolean) {
    fun capture(): WritingSnapshot? = runCatching {
        if (!allowed()) return null
        val c = connection() ?: return null
        val x = c.getExtractedText(ExtractedTextRequest().apply { hintMaxChars = WritingRules.MAX_EDITOR + 1; hintMaxLines = 0 }, 0) ?: return null
        val text = x.text?.toString() ?: return null
        if (x.startOffset != 0 || x.partialStartOffset >= 0 || text.length > WritingRules.MAX_EDITOR) return null
        val sel = WritingSpan(minOf(x.selectionStart,x.selectionEnd), maxOf(x.selectionStart,x.selectionEnd))
        if (!sel.valid(text.length)) return null
        val before = c.getTextBeforeCursor(WritingRules.MAX_EDITOR + 1,0)?.toString() ?: return null
        val after = c.getTextAfterCursor(WritingRules.MAX_EDITOR + 1,0)?.toString() ?: return null
        val selected = if (sel.start != sel.end) c.getSelectedText(0)?.toString() ?: return null else ""
        if (before != text.substring(0,sel.start) || after != text.substring(sel.end) || selected != text.substring(sel.start,sel.end)) return null
        WritingSnapshot(text,sel)
    }.getOrNull()
    fun replace(expected: WritingSnapshot, span: WritingSpan, replacement: String): WritingSnapshot? = runCatching {
        if (!allowed() || capture() != expected) return null
        val next = WritingRules.expected(expected,span,replacement) ?: return null
        val c = connection() ?: return null
        c.beginBatchEdit()
        try {
            if (!c.finishComposingText() || !c.setSelection(span.start,span.end)) return null
            if (capture() != expected.copy(selection = span)) return null
            if (!c.commitText(replacement,1)) return null
        } finally { c.endBatchEdit() }
        // Never retry a potentially consumed edit. Undo only when the resulting snapshot is verified.
        next.takeIf { capture() == it }
    }.getOrNull()
}
