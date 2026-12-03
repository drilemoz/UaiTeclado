package com.alsistemas.uaiteclado

/** Shared dimensions in dp for the native keyboard and its preview. */
internal object KeyboardGeometry {
    const val KEY_MARGIN_X = 2
    const val KEY_MARGIN_Y = 3
    const val KEY_RADIUS = 8
    const val TOOL_HEIGHT = 34
    const val TOOL_PADDING_Y = 1
    const val SUGGESTION_HEIGHT = 35
    const val DEFAULT_KEY_HEIGHT = 50
    const val MIN_KEY_HEIGHT = 38
    const val MAX_KEY_HEIGHT = 60
    const val DEFAULT_KEY_TEXT = 24
    const val MIN_KEY_TEXT = 18
    const val MAX_KEY_TEXT = 28
    const val TOOL_ICON_SIZE = 14
    const val TOOL_TEXT_SIZE = 10
    const val TOOL_GAP = 2
    const val TOOL_MARGIN = 1
    const val TOOL_RADIUS = 5
    const val TOOL_PADDING_X = 4
    fun keyHeight(value: Int) = value.coerceIn(MIN_KEY_HEIGHT, MAX_KEY_HEIGHT)
    fun keyText(value: Int) = value.coerceIn(MIN_KEY_TEXT, MAX_KEY_TEXT)
    fun toolWeight(label: String) = when (label) {
        "IA", "IA…" -> .72f
        "TRAD." -> .65f
        "AJUSTES" -> 1.25f
        "COLAR", "EMOJI" -> 1.08f
        else -> 1f
    }
    // Visual margins are internal to the clickable cell, not gaps between hit targets.
    fun cellWidthBase(marginXPx: Int) = 2 * marginXPx
    fun cellHeight(faceHeightPx: Int, marginYPx: Int) = faceHeightPx + 2 * marginYPx
    fun spannedFaceHeight(rows: Int, faceHeightPx: Int, marginYPx: Int) =
        rows * cellHeight(faceHeightPx, marginYPx) - 2 * marginYPx
    const val SECOND_ROW_INSET = 16
    fun panelHeight(keyHeightPx: Int, marginYPx: Int, suggestionHeightPx: Int) =
        4 * cellHeight(keyHeightPx, marginYPx) + suggestionHeightPx
}
