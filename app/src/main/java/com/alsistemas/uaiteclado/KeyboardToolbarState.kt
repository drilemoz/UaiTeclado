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
    val aiOpen: Boolean
) {
    enum class Tool { AI, TRANSLATE, SETTINGS, EMOJI, CLIPBOARD, PASTE }
    fun visibleTools() = listOfNotNull(
        Tool.AI.takeIf { ai }, Tool.TRANSLATE.takeIf { ai }, Tool.SETTINGS.takeIf { settings }, Tool.EMOJI.takeIf { emoji },
        Tool.CLIPBOARD.takeIf { clipboard }, Tool.PASTE.takeIf { paste }
    )
    fun hasVisibleTools() = visibleTools().isNotEmpty()
}
