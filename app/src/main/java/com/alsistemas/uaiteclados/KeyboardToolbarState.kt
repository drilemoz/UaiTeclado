package com.alsistemas.uaiteclados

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
    fun hasVisibleTools() = ai || paste || emoji || clipboard || settings
}
