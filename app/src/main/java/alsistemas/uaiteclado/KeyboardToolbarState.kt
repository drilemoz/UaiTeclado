package alsistemas.uaiteclado

/** Visible state of the compact keyboard toolbar. */
internal data class KeyboardToolbarState(
    val ai: Boolean,
    val paste: Boolean,
    val emoji: Boolean,
    val clipboard: Boolean,
    val settings: Boolean,
    val clipboardOpen: Boolean,
    val emojiOpen: Boolean,
    val aiOpen: Boolean,
    val aiBusy: Boolean = false,
    val quickCorrection: Boolean = true,
    val showLabels: Boolean = true,
    val voice: Boolean = false,
    val history: Boolean = false
) {
    enum class Tool(val title: String) { CORRECT("Corrigir"), TRANSLATE("Traduzir"), IMPROVE("Melhorar"), SETTINGS("Ajustes"), EMOJI("Emoji"), CLIPBOARD("Área"), PASTE("Colar"), VOICE("Voz"), UNDO("Desfazer"), REDO("Refazer") }
    fun visibleTools() = listOfNotNull(
        Tool.SETTINGS.takeIf { settings }, Tool.EMOJI.takeIf { emoji }, Tool.CLIPBOARD.takeIf { clipboard },
        Tool.PASTE.takeIf { paste }, Tool.TRANSLATE.takeIf { ai }, Tool.IMPROVE.takeIf { ai }, Tool.CORRECT.takeIf { ai }, Tool.VOICE.takeIf { voice },
        Tool.UNDO.takeIf { history }, Tool.REDO.takeIf { history }
    )
    fun pinnedTools(order: List<Tool>) = order.distinct().filter { it in visibleTools() }.take(ToolPins.MAX)
    fun menuTools(order: List<Tool>, pins: List<Tool>, unpinnedFirst: Boolean): List<Tool> {
        val visible = visibleTools().toSet()
        val ordered = ToolPins.normalizeMenu(order).filter { it in visible }
        if (!unpinnedFirst) return ordered
        val fixed = pinnedTools(pins).toSet()
        val (extra, pinned) = ordered.partition { it !in fixed }
        return extra + pinned
    }
    fun hasVisibleTools() = visibleTools().isNotEmpty()
}
