package alsistemas.uaiteclado

/** Remembers the last paste in memory only, so Desfazer can remove it in any app. */
internal class PasteUndo {
    data class Plan(val deleteLength: Int, val restore: String)
    private var pasted = ""
    private var replaced = ""
    fun clear() { pasted = ""; replaced = "" }
    fun record(text: String?, selected: String?) {
        clear()
        if (text.isNullOrEmpty() || text.length > MAX_TEXT) return
        pasted = normalize(text); replaced = selected.orEmpty()
    }
    /**
     * Only text sitting exactly before the cursor is removed. [clipboard] covers a paste made through
     * the app's own menu; it must be long, so ordinary typing is not mistaken for a paste.
     */
    fun plan(before: String?, clipboard: String?): Plan? {
        if (before == null) return null
        if (pasted.isNotEmpty() && before.endsWith(pasted)) return Plan(pasted.length, replaced)
        val clip = clipboard?.let(::normalize) ?: return null
        return Plan(clip.length, "").takeIf { clip.length in MIN_CLIPBOARD..MAX_TEXT && before.endsWith(clip) }
    }
    private fun normalize(text: String) = text.replace("\r\n", "\n")
    companion object { const val MAX_TEXT = 20_000; const val MIN_CLIPBOARD = 12 }
}
