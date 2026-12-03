package com.alsistemas.uaiteclado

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
    val showLabels: Boolean = true
) {
    enum class Tool(val title: String) { CORRECT("Corrigir"), TRANSLATE("Traduzir"), IMPROVE("Melhorar"), SETTINGS("Ajustes"), EMOJI("Emoji"), CLIPBOARD("Área"), PASTE("Colar") }
    fun visibleTools() = listOfNotNull(
        Tool.SETTINGS.takeIf { settings }, Tool.EMOJI.takeIf { emoji }, Tool.CLIPBOARD.takeIf { clipboard },
        Tool.PASTE.takeIf { paste }, Tool.TRANSLATE.takeIf { ai }, Tool.IMPROVE.takeIf { ai }, Tool.CORRECT.takeIf { ai }
    )
    fun hasVisibleTools() = visibleTools().isNotEmpty()
}
