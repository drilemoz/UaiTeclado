package alsistemas.uaiteclado

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable internal fun Preview(prefs:Prefs) {
    val g = KeyboardGeometry
    val context = androidx.compose.ui.platform.LocalContext.current
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    var keyboardTheme by remember(prefs) { mutableStateOf(prefs.keyboardTheme()) }
    var quick by remember(prefs) { mutableStateOf(prefs.bool("emoji_quick", false)) }
    var voice by remember(prefs) { mutableStateOf(prefs.bool("toolbar_voice")) }
    var ai by remember(prefs) { mutableStateOf(prefs.bool("toolbar_ai")) }
    var emoji by remember(prefs) { mutableStateOf(prefs.bool("toolbar_emoji")) }
    var clipboard by remember(prefs) { mutableStateOf(prefs.bool("toolbar_clipboard")) }
    var settings by remember(prefs) { mutableStateOf(prefs.bool("toolbar_settings")) }
    var pins by remember(prefs) { mutableStateOf(ToolPins.decode(prefs.store.getString(ToolPins.PREF, null))) }
    var showLabels by remember(prefs) { mutableStateOf(prefs.bool(g.TOOL_LABELS_PREF, false)) }
    var suggestions by remember(prefs) { mutableStateOf(prefs.bool("suggestions")) }
    var height by remember(prefs) { mutableIntStateOf(prefs.height()) }
    var radius by remember(prefs) { mutableIntStateOf(prefs.keyRadius()) }
    var insetX by remember(prefs) { mutableIntStateOf(prefs.keyInsetX()) }
    var insetY by remember(prefs) { mutableIntStateOf(prefs.keyInsetY()) }
    var font by remember(prefs) { mutableIntStateOf(prefs.keyTextSize()) }
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            when (key) {
                KeyboardPaletteDefaults.PREF -> keyboardTheme = prefs.keyboardTheme()
                "emoji_quick" -> quick = prefs.bool("emoji_quick", false)
                "toolbar_voice" -> voice = prefs.bool("toolbar_voice")
                "toolbar_ai" -> ai = prefs.bool("toolbar_ai")
                "toolbar_emoji" -> emoji = prefs.bool("toolbar_emoji")
                "toolbar_clipboard" -> clipboard = prefs.bool("toolbar_clipboard")
                "toolbar_settings" -> settings = prefs.bool("toolbar_settings")
                ToolPins.PREF -> pins = ToolPins.decode(prefs.store.getString(ToolPins.PREF, null))
                g.TOOL_LABELS_PREF -> showLabels = prefs.bool(g.TOOL_LABELS_PREF, false)
                "suggestions" -> suggestions = prefs.bool("suggestions")
                g.KEY_RADIUS_PREF -> radius = prefs.keyRadius()
                g.KEY_INSET_X_PREF -> insetX = prefs.keyInsetX()
                g.KEY_INSET_Y_PREF -> insetY = prefs.keyInsetY()
                "height" -> height = prefs.height()
                "key_text_size" -> font = prefs.keyTextSize()
                else -> Unit
            }
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val palette = remember(context, configuration, keyboardTheme) { AndroidKeyboardTheme.resolve(context, keyboardTheme) }
    val board = Color(palette.board)
    val key = Color(palette.key)
    val special = Color(palette.special)
    val ink = Color(palette.ink)
    androidx.compose.runtime.key(palette) {
        Column(Modifier.fillMaxWidth().background(board,RoundedCornerShape(12.dp))) {
            if (voice || ai || emoji || clipboard || settings) Row(Modifier.fillMaxWidth().padding(horizontal = g.TOOL_PADDING_X.dp, vertical = g.TOOL_PADDING_Y.dp), verticalAlignment = Alignment.CenterVertically) {
                val state = KeyboardToolbarState(ai, clipboard, emoji, clipboard, settings, false, false, false, voice = voice)
                PreviewToolIcon(R.drawable.ic_toolbar_menu, "Menu", ink, Color(palette.toolbar), showLabels, Modifier.weight(g.TOOL_WEIGHT))
                state.pinnedTools(pins).forEach { shortcut ->
                    androidx.compose.runtime.key(shortcut) {
                        androidx.compose.runtime.key(showLabels) {
                            PreviewToolIcon(shortcut.iconResource(), shortcut.title, ink, Color(palette.toolbar), showLabels, Modifier.weight(g.TOOL_WEIGHT))
                        }
                    }
                }
            }
            if (quick && emoji) Row(Modifier.fillMaxWidth().height(34.dp), verticalAlignment = Alignment.CenterVertically) {
                EmojiCatalog.defaults.forEach { glyph ->
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(glyph, fontSize = 21.sp) }
                }
            }
            if (suggestions) Row(Modifier.fillMaxWidth().height(g.SUGGESTION_HEIGHT.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf("Eu", "Olá", "Tudo").forEachIndexed { index, word ->
                    if (index > 0) Box(Modifier.width(1.dp).height(20.dp).background(Color(palette.divider)))
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(word, color = if (index == 1) Color(palette.accent) else ink, fontWeight = if (index == 1) FontWeight.Medium else FontWeight.Normal, fontSize = 15.sp, maxLines = 1) }
                }
            }
            for ((i, letters) in listOf("qwertyuiop", "asdfghjkl", "zxcvbnm").withIndex()) Row(Modifier.fillMaxWidth().padding(horizontal = if (i == 1) g.SECOND_ROW_INSET.dp else 0.dp)) {
                if (i == 2) PreviewKey("⇧", special, ink, Modifier.weight(1.35f), height, 24, radius = radius, insetX = insetX, insetY = insetY)
                letters.forEach { PreviewKey(it.toString(), key, ink, Modifier.weight(1f), height, font, true, radius, insetX, insetY) }
                if (i == 2) PreviewKey("⌫", special, ink, Modifier.weight(1.35f), height, 23, radius = radius, insetX = insetX, insetY = insetY)
            }
            Row(Modifier.fillMaxWidth()) {
                val bottom = KeyboardLayoutRules.bottomKeys(0, "↵", emoji, settings)
                bottom.forEachIndexed { i, spec ->
                    val enter = i == bottom.lastIndex
                    PreviewKey(spec.label, if (enter) Color(palette.accent) else if (spec.label in listOf("123", "☺", ".")) special else key,
                        if (enter) Color(palette.onAccent) else ink, Modifier.weight(spec.weight), height,
                        if (enter || spec.label == "☺") 22 else if (spec.label in listOf(",", ".")) font else 15, spec.label in listOf(",", "."), radius, insetX, insetY)
                }
            }
        }
    }
}
@Composable private fun PreviewToolIcon(res: Int, label: String, ink: Color, bg: Color, showLabels: Boolean, modifier: Modifier) {
    val g = KeyboardGeometry
    // Same native autosizing as the actual toolbar, even in a narrower settings card.
    androidx.compose.ui.viewinterop.AndroidView(
        factory = { context ->
            val views = KeyboardViews(context)
            android.widget.LinearLayout(context).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                background = views.rounded(bg.toArgb(), g.TOOL_RADIUS)
                setPadding(views.dp(1), views.dp(2), views.dp(1), views.dp(2))
                addView(android.widget.ImageView(context).apply {
                    setImageResource(res); setColorFilter(ink.toArgb())
                    scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                }, android.widget.LinearLayout.LayoutParams(views.dp(g.TOOL_ICON_SIZE), views.dp(g.TOOL_ICON_SIZE)))
                if (showLabels) addView(android.widget.TextView(context).apply {
                    text = label; textSize = g.TOOL_TEXT_SIZE.toFloat(); setTextColor(ink.toArgb())
                    gravity = android.view.Gravity.CENTER; includeFontPadding = false; maxLines = 1
                    typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    setAutoSizeTextTypeUniformWithConfiguration(7, g.TOOL_TEXT_SIZE, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                }, android.widget.LinearLayout.LayoutParams(-1, views.dp(16)).apply { topMargin = views.dp(g.TOOL_GAP) })
                importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            }
        }, modifier = modifier.padding(horizontal = g.TOOL_MARGIN.dp).height(g.TOOL_HEIGHT.dp)
    )
}
@Composable private fun PreviewKey(text: String, bg: Color, ink: Color, modifier: Modifier, height: Int, size: Int, medium: Boolean = false, radius: Int = KeyboardGeometry.KEY_RADIUS, insetX: Int = KeyboardGeometry.KEY_MARGIN_X, insetY: Int = KeyboardGeometry.KEY_MARGIN_Y) {
    val g = KeyboardGeometry
    val context = androidx.compose.ui.platform.LocalContext.current
    val styling = remember(context) { KeyboardViews(context) }
    val face = remember(medium) { android.graphics.Typeface.create(if (medium) "sans-serif-medium" else "sans-serif", android.graphics.Typeface.NORMAL) }
    androidx.compose.ui.viewinterop.AndroidView(
        factory = { context ->
            styling.label(text, size.toFloat(), bg.toArgb()).apply {
                isClickable = false
                importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
        },
        update = { view ->
            if (!android.text.TextUtils.equals(view.text, text)) view.text = text
            val signature = Triple(bg.toArgb(), styling.dp(radius), size)
            if (view.tag != signature) {
                view.background = styling.rounded(bg.toArgb(), radius)
                styling.fitKeyLabel(view, size)
                view.tag = signature
            }
            if (view.currentTextColor != ink.toArgb()) view.setTextColor(ink.toArgb())
            if (view.typeface !== face) view.typeface = face
            view.maxLines = 1

        },
        modifier = modifier.height(g.cellHeight(height, g.KEY_MARGIN_Y).dp).padding(horizontal = insetX.dp, vertical = insetY.dp)
    )
}
