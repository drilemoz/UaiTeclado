package com.alsistemas.uaiteclados

/** Shared dimensions in dp for the native keyboard and its preview. */
internal object KeyboardGeometry {
    const val KEY_MARGIN_X = 2
    const val KEY_MARGIN_Y = 3
    const val KEY_RADIUS = 8
    const val TOOL_HEIGHT = 44
    const val TOOL_PADDING_Y = 2
    const val SUGGESTION_HEIGHT = 37
    const val SECOND_ROW_INSET = 16
    fun panelHeight(keyHeightPx: Int, marginYPx: Int, suggestionHeightPx: Int) =
        4 * (keyHeightPx + 2 * marginYPx) + suggestionHeightPx
}
