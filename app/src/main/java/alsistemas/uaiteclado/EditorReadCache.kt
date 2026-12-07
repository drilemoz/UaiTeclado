package alsistemas.uaiteclado

/** Reuses surrounding-text reads only within one synchronous editor operation.
 * Never retain across keystrokes; invalidate even when an edit fails.
 */
internal class EditorReadCache(private val source: EditorPort) : EditorPort by source {
    companion object {
        fun scoped(editor: EditorPort?): EditorPort? = when (editor) {
            null, is EditorReadCache -> editor
            else -> EditorReadCache(editor)
        }
    }
    private var selectionRead = false
    private var selection: String? = null
    private var leftLimit = 0
    private var left: String? = null
    private var rightLimit = 0
    private var right: String? = null
    override fun selectedText(): String? {
        if (!selectionRead) { selection = source.selectedText(); selectionRead = true }
        return selection
    }
    override fun before(limit: Int): String? {
        if (left != null && leftLimit >= limit) return left!!.takeLast(limit)
        return source.before(limit).also { left = it; leftLimit = limit }
    }
    override fun after(limit: Int): String? {
        if (right != null && rightLimit >= limit) return right!!.take(limit)
        return source.after(limit).also { right = it; rightLimit = limit }
    }
    private fun invalidate() {
        selectionRead = false; selection = null; left = null; right = null; leftLimit = 0; rightLimit = 0
    }
    override fun commit(text: String): Boolean { invalidate(); return source.commit(text) }
    override fun deleteBefore(units: Int): Boolean { invalidate(); return source.deleteBefore(units) }
    override fun deleteCodePoint(): Boolean { invalidate(); return source.deleteCodePoint() }
    override fun sendDelete() { invalidate(); source.sendDelete() }
    override fun beginBatch() { source.beginBatch() }
    override fun endBatch() { invalidate(); source.endBatch() }
}
