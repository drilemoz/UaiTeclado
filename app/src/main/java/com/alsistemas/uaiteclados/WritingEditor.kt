package com.alsistemas.uaiteclados

import android.os.Build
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
        // ExtractedText may have an older selection even when its text is current.
        // Prefer the coherent surrounding snapshot (API 31+) if it covers the whole text.
        // Keep every access to SurroundingText inside the SDK guard, not just its creation.
        val coherent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                c.getSurroundingText(WritingRules.MAX_EDITOR + 1, WritingRules.MAX_EDITOR + 1, 0)?.let {
                    WritingRules.snapshotFromSurrounding(text, it.text.toString(), it.offset, it.selectionStart, it.selectionEnd)
                }
            }.getOrNull()
        } else null
        val snapshot = coherent ?: run {
            val before = c.getTextBeforeCursor(WritingRules.MAX_EDITOR + 1,0)?.toString() ?: return null
            val after = c.getTextAfterCursor(WritingRules.MAX_EDITOR + 1,0)?.toString() ?: return null
            val selected = c.getSelectedText(0)?.toString().orEmpty()
            // Derive selection from live fragments only when they reconstruct the entire text exactly.
            WritingRules.snapshotFromFragments(text, before, selected, after) ?: return null
        }
        if (!allowed() || connection() !== c) return null
        snapshot
    }.getOrNull()
    fun replace(expected: WritingSnapshot, span: WritingSpan, replacement: String,
                restoreSelection: WritingSpan? = null): WritingEditResult {
        val c = connection() ?: return WritingEditResult.Refused
        fun live() = allowed() && connection() === c
        val port = object : WritingEditPort {
            override fun capture() = captureBound(c)
            override fun finishComposition() = live() && c.finishComposingText()
            override fun select(span: WritingSpan) = live() && c.setSelection(span.start, span.end)
            override fun commit(text: String) = live() && c.commitText(text, 1)
        }
        return WritingTransaction.replace(port, expected, span, replacement, restoreSelection)
    }
}
