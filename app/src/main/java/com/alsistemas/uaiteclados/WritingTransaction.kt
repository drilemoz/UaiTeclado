package com.alsistemas.uaiteclados

/** A bounded, synchronous edit against one editor. Never retry a commit. */
internal interface WritingEditPort {
    fun capture(): WritingSnapshot?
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
    // Some hosts expose the previous snapshot on the first read after an edit.
    // Re-read once ONLY if it is exactly the known previous state. Never retry a mutation.
    private fun verify(port: WritingEditPort, desired: WritingSnapshot, previous: WritingSnapshot): Boolean {
        val observed = port.capture()
        return observed == desired || (observed == previous && port.capture() == desired)
    }
    fun replace(port: WritingEditPort, expected: WritingSnapshot, target: WritingSpan, replacement: String,
                restoreSelection: WritingSpan? = null): WritingEditResult {
        val next = WritingRules.expected(expected, target, replacement) ?: return WritingEditResult.Refused
        if (restoreSelection != null && !restoreSelection.valid(next.text.length)) return WritingEditResult.Refused
        var attempted = false
        var selectionAttempted = false
        val selected = expected.copy(selection = target)
        return try {
            if (port.capture() != expected) return WritingEditResult.Refused
            // Some editors publish the selection only outside batch edits.
            // There is only one text mutation, so no batch is required.
            if (!port.finishComposition() || port.capture() != expected) return WritingEditResult.Refused
            if (target != expected.selection) {
                selectionAttempted = true
                if (!port.select(target) || !verify(port, selected, expected)) return WritingEditResult.Refused
            }
            attempted = true
            if (!port.commit(replacement)) return WritingEditResult.Unconfirmed
            if (!verify(port, next, selected)) return WritingEditResult.Unconfirmed
            if (restoreSelection != null && restoreSelection != next.selection) {
                if (!port.select(restoreSelection) || !verify(port, next.copy(selection = restoreSelection), next))
                    return WritingEditResult.Unconfirmed
                return WritingEditResult.Confirmed(next.copy(selection = restoreSelection))
            }
            WritingEditResult.Confirmed(next)
        } catch (_: Exception) {
            if (attempted) WritingEditResult.Unconfirmed else WritingEditResult.Refused
        } finally {
            // Restore only a selection we can prove we changed, never overwrite text.
            if (selectionAttempted && !attempted && target != expected.selection) runCatching {
                if (port.capture() == selected) port.select(expected.selection)
            }
        }
    }
}
