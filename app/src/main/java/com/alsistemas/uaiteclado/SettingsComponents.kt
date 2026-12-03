package com.alsistemas.uaiteclado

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

@Composable internal fun Panel(content:@Composable ColumnScope.()->Unit) { Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) { Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp),content=content) } }
@Composable internal fun Toggle(prefs:Prefs,key:String,title:String,description:String,default:Boolean=true,onChanged:(Boolean)->Unit = {}) { var on by remember(key){mutableStateOf(prefs.bool(key,default))}; Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title,fontWeight=FontWeight.Medium); Text(description,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }; Switch(on,{on=it;prefs.put(key,it);onChanged(it)}) } }
@Composable internal fun Preview(prefs:Prefs) {
    val g = KeyboardGeometry
    var ai by remember(prefs) { mutableStateOf(prefs.bool("toolbar_ai")) }
    var emoji by remember(prefs) { mutableStateOf(prefs.bool("toolbar_emoji")) }
    var clipboard by remember(prefs) { mutableStateOf(prefs.bool("toolbar_clipboard")) }
    var settings by remember(prefs) { mutableStateOf(prefs.bool("toolbar_settings")) }
    var suggestions by remember(prefs) { mutableStateOf(prefs.bool("suggestions")) }
    var height by remember(prefs) { mutableIntStateOf(prefs.height()) }
    var font by remember(prefs) { mutableIntStateOf(prefs.keyTextSize()) }
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            when (key) {
                "toolbar_ai" -> ai = prefs.bool("toolbar_ai")
                "toolbar_emoji" -> emoji = prefs.bool("toolbar_emoji")
                "toolbar_clipboard" -> clipboard = prefs.bool("toolbar_clipboard")
                "toolbar_settings" -> settings = prefs.bool("toolbar_settings")
                "suggestions" -> suggestions = prefs.bool("suggestions")
                "height" -> height = prefs.height()
                "key_text_size" -> font = prefs.keyTextSize()
                else -> Unit
            }
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val palette = KeyboardPaletteDefaults.iosLike()
    val board = Color(palette.board)
    val key = Color(palette.key)
    val special = Color(palette.special)
    val ink = Color(palette.ink)
    Column(Modifier.fillMaxWidth().background(board,RoundedCornerShape(12.dp))) {
        if (ai || emoji || clipboard || settings) Row(Modifier.fillMaxWidth().padding(horizontal = g.TOOL_PADDING_X.dp, vertical = g.TOOL_PADDING_Y.dp), verticalAlignment = Alignment.CenterVertically) {
            val state = KeyboardToolbarState(ai, clipboard, emoji, clipboard, settings, false, false, false)
            state.visibleTools().forEach { shortcut ->
                androidx.compose.runtime.key(shortcut) {
                    val (res, label) = when (shortcut) {
                        KeyboardToolbarState.Tool.AI -> R.drawable.ic_toolbar_ai to "IA"
                        KeyboardToolbarState.Tool.TRANSLATE -> R.drawable.ic_toolbar_translate to "TRAD."
                        KeyboardToolbarState.Tool.SETTINGS -> R.drawable.ic_toolbar_settings to "AJUSTES"
                        KeyboardToolbarState.Tool.EMOJI -> R.drawable.ic_toolbar_emoji to "EMOJI"
                        KeyboardToolbarState.Tool.CLIPBOARD -> R.drawable.ic_clipboard to "ÁREA"
                        KeyboardToolbarState.Tool.PASTE -> R.drawable.ic_clip_paste to "COLAR"
                    }
                    PreviewToolIcon(res, label, ink, special, Modifier.weight(g.toolWeight(label)))
                }
            }
        }
        if (suggestions) Row(Modifier.fillMaxWidth().height(g.SUGGESTION_HEIGHT.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf("Eu", "Olá", "Tudo").forEachIndexed { index, word ->
                if (index > 0) Box(Modifier.width(1.dp).height(20.dp).background(Color(palette.divider)))
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { Text(word, color = ink, fontSize = 15.sp, maxLines = 1) }
            }
        }
        for ((i, letters) in listOf("qwertyuiop", "asdfghjkl", "zxcvbnm").withIndex()) Row(Modifier.fillMaxWidth().padding(horizontal = if (i == 1) g.SECOND_ROW_INSET.dp else 0.dp)) {
            if (i == 2) PreviewKey("⇧", special, ink, Modifier.weight(1.35f), height, 24)
            letters.forEach { PreviewKey(it.toString(), key, ink, Modifier.weight(1f), height, font, true) }
            if (i == 2) PreviewKey("⌫", special, ink, Modifier.weight(1.35f), height, 23)
        }
        Row(Modifier.fillMaxWidth()) {
            KeyboardLayoutRules.bottomLabels(0, "↵").forEachIndexed { i, label ->
                PreviewKey(label, if (i == 0 || i == 3 || i == 4) special else key, ink,
                    Modifier.weight(KeyboardLayoutRules.bottomWeights[i]), height,
                    when (i) { 1, 3 -> font; 4 -> 22; else -> 15 }, i == 1 || i == 3)
            }
        }
    }
}
@Composable private fun PreviewToolIcon(res: Int, label: String, ink: Color, bg: Color, modifier: Modifier) {
    val g = KeyboardGeometry
    // Same native autosizing as the actual toolbar, even in a narrower settings card.
    androidx.compose.ui.viewinterop.AndroidView(
        factory = { context ->
            val views = KeyboardViews(context)
            android.widget.LinearLayout(context).apply {
                orientation = android.widget.LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER
                background = views.rounded(bg.toArgb(), g.TOOL_RADIUS)
                setPadding(views.dp(2), 0, views.dp(2), 0)
                addView(android.widget.ImageView(context).apply {
                    setImageResource(res); setColorFilter(ink.toArgb())
                    scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                }, android.widget.LinearLayout.LayoutParams(views.dp(g.TOOL_ICON_SIZE), views.dp(g.TOOL_ICON_SIZE)).apply { marginEnd = if (label == "TRAD.") 0 else views.dp(g.TOOL_GAP) })
                if (label != "TRAD.") addView(android.widget.TextView(context).apply {
                    text = label; textSize = g.TOOL_TEXT_SIZE.toFloat(); setTextColor(ink.toArgb())
                    gravity = android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL; includeFontPadding = false; maxLines = 1
                    typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    setAutoSizeTextTypeUniformWithConfiguration(7, g.TOOL_TEXT_SIZE, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                }, android.widget.LinearLayout.LayoutParams(0, -1, 1f))
                importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            }
        }, modifier = modifier.padding(horizontal = g.TOOL_MARGIN.dp).height(g.TOOL_HEIGHT.dp)
    )
}
@Composable private fun PreviewKey(text: String, bg: Color, ink: Color, modifier: Modifier, height: Int, size: Int, medium: Boolean = false) {
    val g = KeyboardGeometry
    androidx.compose.ui.viewinterop.AndroidView(
        factory = { context ->
            KeyboardViews(context).label(text, size.toFloat(), bg.toArgb()).apply {
                isClickable = false
                importantForAccessibility = android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
        },
        update = { view ->
            view.text = text
            view.setTextColor(ink.toArgb())
            view.typeface = android.graphics.Typeface.create(if (medium) "sans-serif-medium" else "sans-serif", android.graphics.Typeface.NORMAL)
            view.maxLines = 1
            view.setAutoSizeTextTypeUniformWithConfiguration(9, size.coerceAtLeast(10), 1, android.util.TypedValue.COMPLEX_UNIT_SP)
        },
        modifier = modifier.padding(horizontal = g.KEY_MARGIN_X.dp, vertical = g.KEY_MARGIN_Y.dp).height(height.dp)
    )
}
