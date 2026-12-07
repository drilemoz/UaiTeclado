package alsistemas.uaiteclado

/** Opt-in, bounded, in-memory history of confirmed edits in one editor session. */
internal class EditHistory {
    companion object {
        const val PREF = "local_edit_history"
        const val MAX_TEXT = 2048
        const val MAX_STEPS = 20
    }
    private data class Entry(val before: WritingSnapshot, val after: WritingSnapshot)
    data class Plan(val expected: WritingSnapshot, val desired: WritingSnapshot,
                    val span: WritingSpan, val replacement: String, val redo: Boolean) {
        override fun toString() = "EditHistory.Plan([redacted], redo=$redo)"
    }
    private val undo = java.util.ArrayDeque<Entry>()
    private val redo = java.util.ArrayDeque<Entry>()
    private var current: WritingSnapshot? = null
    fun clear() { undo.clear(); redo.clear(); current = null }
    private fun valid(s: WritingSnapshot?) = s != null && s.text.length <= MAX_TEXT &&
        s.selection.valid(s.text.length) && '\uFFFC' !in s.text
    fun record(before: WritingSnapshot?, after: WritingSnapshot?) {
        if (before == null || after == null || !valid(before) || !valid(after)) { clear(); return }
        if (current != null && current != before) clear()
        if (before == after) return
        if (before.text == after.text) { clear(); return }
        undo.addLast(Entry(before, after)); redo.clear(); current = after
        if (undo.size > MAX_STEPS) undo.removeFirst()
    }
    fun plan(observed: WritingSnapshot?, forward: Boolean): Plan? {
        if (!valid(observed) || observed != current) { clear(); return null }
        val entry = (if (forward) redo else undo).lastOrNull() ?: return null
        val from = if (forward) entry.before else entry.after
        val to = if (forward) entry.after else entry.before
        if (observed != from) { clear(); return null }
        val (a, b) = WritingRules.changedRegions(from.text, to.text) ?: return null
        return Plan(from, to, a, to.text.substring(b.start, b.end), forward)
    }
    /** Advance only after the editor confirms the exact resulting text and selection. */
    fun complete(plan: Plan, confirmed: WritingSnapshot?): Boolean {
        if (confirmed != plan.desired || plan != plan(current, plan.redo)) { clear(); return false }
        val source = if (plan.redo) redo else undo
        val dest = if (plan.redo) undo else redo
        dest.addLast(source.removeLast()); current = confirmed
        return true
    }
}
