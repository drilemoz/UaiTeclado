package com.alsistemas.uaiteclado

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable internal fun Panel(content:@Composable ColumnScope.()->Unit) { Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) { Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content) } }
@Composable internal fun Toggle(prefs:Prefs,key:String,title:String,description:String,default:Boolean=true,onChanged:(Boolean)->Unit = {}) { var on by remember(key){mutableStateOf(prefs.bool(key,default))}; Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title,fontWeight=FontWeight.Medium); Text(description,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }; Switch(on,{on=it;prefs.put(key,it);onChanged(it)}) } }
@Composable internal fun Preview(prefs:Prefs) {
    var ai by remember(prefs) { mutableStateOf(prefs.bool("toolbar_ai")) }
    var emoji by remember(prefs) { mutableStateOf(prefs.bool("toolbar_emoji")) }
    var clipboard by remember(prefs) { mutableStateOf(prefs.bool("toolbar_clipboard")) }
    var settings by remember(prefs) { mutableStateOf(prefs.bool("toolbar_settings")) }
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            ai = prefs.bool("toolbar_ai"); emoji = prefs.bool("toolbar_emoji"); clipboard = prefs.bool("toolbar_clipboard"); settings = prefs.bool("toolbar_settings")
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val palette = KeyboardPaletteDefaults.iosLike()
    val board = Color(palette.board)
    val key = Color(palette.key)
    val special = Color(palette.special)
    val ink = Color(palette.ink)
    Column(Modifier.fillMaxWidth().background(board,RoundedCornerShape(12.dp)).padding(5.dp),verticalArrangement=Arrangement.spacedBy((KeyboardGeometry.KEY_MARGIN_Y * 2).dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){listOf("Eu","Olá","Tudo").forEach{Text(it,color=ink,fontSize=13.sp)}}
        for((i,letters) in listOf("QWERTYUIOP","ASDFGHJKL","ZXCVBNM").withIndex()) Row(Modifier.fillMaxWidth().padding(horizontal=if(i==1) KeyboardGeometry.SECOND_ROW_INSET.dp else 0.dp),horizontalArrangement=Arrangement.spacedBy((KeyboardGeometry.KEY_MARGIN_X * 2).dp)) { if(i==2) PreviewKey("⇧",special,ink,Modifier.weight(1.35f)); letters.forEach{PreviewKey(it.toString(),key,ink,Modifier.weight(1f))}; if(i==2) PreviewKey("⌫",special,ink,Modifier.weight(1.35f)) }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy((KeyboardGeometry.KEY_MARGIN_X * 2).dp)) {
            KeyboardLayoutRules.bottomLabels(0,"↵").forEachIndexed { i, label ->
                PreviewKey(label,if(i==0 || i==3 || i==4) special else key,ink,Modifier.weight(KeyboardLayoutRules.bottomWeights[i]))
            }
        }
        if (ai || emoji || clipboard || settings) Row(Modifier.fillMaxWidth().padding(top = 2.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceEvenly) {
            if (ai) PreviewToolIcon(R.drawable.ic_toolbar_ai, "IA", ink, Modifier.weight(1f))
            if (clipboard) PreviewToolIcon(R.drawable.ic_clip_paste, "Colar", ink, Modifier.weight(1f))
            if (emoji) PreviewToolIcon(R.drawable.ic_toolbar_emoji, "Emoji", ink, Modifier.weight(1f))
            if (clipboard) PreviewToolIcon(R.drawable.ic_clipboard, "Área", ink, Modifier.weight(1f))
            if (settings) PreviewToolIcon(R.drawable.ic_toolbar_settings, "Ajustes", ink, Modifier.weight(1f))
        }
    }
}
@Composable private fun PreviewToolIcon(res:Int, label: String, ink:Color, modifier: Modifier) {
    Column(modifier.height(36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(painterResource(res), null, tint = ink, modifier = Modifier.size(18.dp))
        Text(label, color = ink, fontSize = 9.sp, maxLines = 1)
    }
}
@Composable private fun PreviewKey(text:String,bg:Color,ink:Color,modifier:Modifier) {
    Surface(modifier.height(36.dp), shape = RoundedCornerShape(KeyboardGeometry.KEY_RADIUS.dp), color = bg, shadowElevation = 0.dp) {
        Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center){Text(text,color=ink,fontSize=if(text.length>1)10.sp else 18.sp,maxLines=1)}
    }
}
