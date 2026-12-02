package com.alsistemas.uaiteclados

/** A bounded, synchronous edit against one editor. Never retry a commit. */
internal interface WritingEditPort {
    fun capture(): WritingSnapshot?
    fun begin()
    fun end()
    fun finishComposition(): Boolean
    fun select(span: WritingSpan): Boolean
    fun commit(text: String): Boolean
}
internal sealed interface WritingEditResult {
    data class Confirmed(val snapshot: WritingSnapshot) : WritingEditResult
    data object Refused : WritingEditResult
    data object Unconfirmed : WritingEditResult
}
internal object WritingTransaction {
    fun replace(port: WritingEditPort, expected: WritingSnapshot, target: WritingSpan, replacement: String,
                restoreSelection: WritingSpan? = null): WritingEditResult {
        val next = WritingRules.expected(expected, target, replacement) ?: return WritingEditResult.Refused
        if (restoreSelection != null && !restoreSelection.valid(next.text.length)) return WritingEditResult.Refused
        var started = false
        var attempted = false
        var selectionAttempted = false
        val selected = expected.copy(selection = target)
        return try {
            if (port.capture() != expected) return WritingEditResult.Refused
            port.begin(); started = true
            if (!port.finishComposition() || port.capture() != expected) return WritingEditResult.Refused
            selectionAttempted = true
            if (!port.select(target) || port.capture() != selected) return WritingEditResult.Refused
            attempted = true
            if (!port.commit(replacement)) return WritingEditResult.Unconfirmed
            // End batch before checking the final editor state.
            started = false; port.end()
            if (port.capture() != next) return WritingEditResult.Unconfirmed
            if (restoreSelection != null && restoreSelection != next.selection) {
                if (!port.select(restoreSelection) || port.capture() != next.copy(selection = restoreSelection))
                    return WritingEditResult.Unconfirmed
                return WritingEditResult.Confirmed(next.copy(selection = restoreSelection))
            }
            WritingEditResult.Confirmed(next)
        } catch (_: Exception) {
            if (attempted) WritingEditResult.Unconfirmed else WritingEditResult.Refused
        } finally {
            if (started) runCatching { port.end() }
            // Restore only a selection we can prove we changed, never overwrite text.
            if (selectionAttempted && !attempted && target != expected.selection) runCatching {
                if (port.capture() == selected) port.select(expected.selection)
            }
        }
    }
}
