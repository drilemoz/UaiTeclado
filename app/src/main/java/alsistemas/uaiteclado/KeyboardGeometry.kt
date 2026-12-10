package alsistemas.uaiteclado

/** Shared dimensions in dp for the native keyboard and its preview. */
internal object KeyboardGeometry {
    const val KEY_MARGIN_X = 2
    const val KEY_MARGIN_Y = 3
    // Visual insets are independent of weighted touch-cell geometry.
    const val KEY_INSET_X_PREF = "key_inset_x"
    const val KEY_INSET_Y_PREF = "key_inset_y"
    const val MAX_KEY_INSET_X = 4
    const val MAX_KEY_INSET_Y = 5
    fun keyInsetX(value: Int) = value.coerceIn(0, MAX_KEY_INSET_X)
    fun keyInsetY(value: Int) = value.coerceIn(0, MAX_KEY_INSET_Y)
    const val KEY_RADIUS = 6
    const val KEY_RADIUS_PREF = "key_radius"
    fun keyRadius(value: Int) = value.coerceIn(0, 16)
    const val TOOL_HEIGHT = 48
    const val MENU_TOOL_HEIGHT = 44
    const val MENU_TOOL_ICON_SIZE = 17
    const val MENU_TOOL_TEXT_SIZE = 9
    // Balance rows instead of leaving a lone item in a wide last row.
    fun menuColumns(widthDp: Int, itemCount: Int): Int {
        val count = itemCount.coerceAtLeast(1)
        val maxColumns = (widthDp.coerceAtLeast(1) / 48).coerceIn(1, 6).coerceAtMost(count)
        val rows = (count + maxColumns - 1) / maxColumns
        return (count + rows - 1) / rows
    }
    const val TOOL_PADDING_Y = 1
    const val SUGGESTION_HEIGHT = 35
    const val DEFAULT_KEY_HEIGHT = 50
    const val MIN_KEY_HEIGHT = 38
    const val MAX_KEY_HEIGHT = 60
    const val DEFAULT_KEY_TEXT = 24
    const val MIN_KEY_TEXT = 18
    const val MAX_KEY_TEXT = 28
    const val TOOL_ICON_SIZE = 22
    const val TOOL_TEXT_SIZE = 10
    const val TOOL_GAP = 2
    const val TOOL_MARGIN = 1
    const val TOOL_RADIUS = 5
    const val TOOL_PADDING_X = 4
    fun keyHeight(value: Int) = value.coerceIn(MIN_KEY_HEIGHT, MAX_KEY_HEIGHT)
    fun keyText(value: Int) = value.coerceIn(MIN_KEY_TEXT, MAX_KEY_TEXT)
    const val TOOL_LABELS_PREF = "toolbar_labels"
    // Equal cells keep every shortcut reachable, including on compact phones.
    const val TOOL_WEIGHT = 1f
    // Visual margins are internal to the clickable cell, not gaps between hit targets.
    fun cellWidthBase(marginXPx: Int) = 2 * marginXPx
    fun cellHeight(faceHeightPx: Int, marginYPx: Int) = faceHeightPx + 2 * marginYPx
    fun spannedFaceHeight(rows: Int, faceHeightPx: Int, marginYPx: Int) =
        rows * cellHeight(faceHeightPx, marginYPx) - 2 * marginYPx
    const val KEY_MIN_FIT_TEXT = 9
    fun keyFitMax(size: Int) = size.coerceAtLeast(KEY_MIN_FIT_TEXT + 1)
    // Width in pixels: retain all choices in a scrollable popup, even on compact windows.
    fun popupWidth(desired: Int, available: Int) = desired.coerceAtLeast(1).coerceAtMost(available.coerceAtLeast(1))
    const val SECOND_ROW_INSET = 16
    fun panelHeight(keyHeightPx: Int, marginYPx: Int, suggestionHeightPx: Int) =
        4 * cellHeight(keyHeightPx, marginYPx) + suggestionHeightPx
}
