package com.alsistemas.uaiteclados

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
@Composable internal fun Preview(dark:Boolean,prefs:Prefs) {
    var language by remember(prefs) { mutableStateOf(prefs.bool("toolbar_language")) }
    var ai by remember(prefs) { mutableStateOf(prefs.bool("toolbar_ai")) }
    var emoji by remember(prefs) { mutableStateOf(prefs.bool("toolbar_emoji")) }
    var clipboard by remember(prefs) { mutableStateOf(prefs.bool("toolbar_clipboard")) }
    var settings by remember(prefs) { mutableStateOf(prefs.bool("toolbar_settings")) }
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            language = prefs.bool("toolbar_language"); ai = prefs.bool("toolbar_ai"); emoji = prefs.bool("toolbar_emoji"); clipboard = prefs.bool("toolbar_clipboard"); settings = prefs.bool("toolbar_settings")
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val board=if(dark)Color(0xFF292A2D)else Color(0xFFD1D3DA); val key=if(dark)Color(0xFF515256)else Color.White; val special=if(dark)Color(0xFF3A3B40)else Color(0xFFAAB0BB); val ink=if(dark)Color.White else Color(0xFF17181C)
    Column(Modifier.fillMaxWidth().background(board,RoundedCornerShape(12.dp)).padding(5.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){listOf("Eu","Olá","Tudo").forEach{Text(it,color=ink,fontSize=13.sp)}}
        for((i,letters) in listOf("QWERTYUIOP","ASDFGHJKL","ZXCVBNM").withIndex()) Row(Modifier.fillMaxWidth().padding(horizontal=if(i==1) 12.dp else 0.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)) { if(i==2) PreviewKey("⇧",special,ink,Modifier.weight(1.4f)); letters.forEach{PreviewKey(it.toString(),key,ink,Modifier.weight(1f))}; if(i==2) PreviewKey("⌫",special,ink,Modifier.weight(1.4f)) }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
            KeyboardLayoutRules.bottomLabels(0,"↵").forEachIndexed { i, label ->
                PreviewKey(label,if(i==0 || i==4) special else key,ink,Modifier.weight(KeyboardLayoutRules.bottomWeights[i]))
            }
        }
        if (language || ai || emoji || clipboard || settings) Row(Modifier.fillMaxWidth().padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            if (language) Icon(painterResource(R.drawable.ic_toolbar_language),"Trocar teclado",tint=ink,modifier=Modifier.size(20.dp))
            Spacer(Modifier.weight(1f))
            if (ai) Icon(painterResource(R.drawable.ic_toolbar_ai),"Assistente de escrita",tint=ink,modifier=Modifier.size(20.dp))
            if (clipboard) Icon(painterResource(R.drawable.ic_clip_paste),"Colar conteúdo atual",tint=ink,modifier=Modifier.size(20.dp))
            if (emoji) Icon(painterResource(R.drawable.ic_toolbar_emoji),"Emojis",tint=ink,modifier=Modifier.size(20.dp))
            if (clipboard) Icon(painterResource(R.drawable.ic_clipboard),"Área de transferência",tint=ink,modifier=Modifier.size(20.dp))
            if (settings) Icon(painterResource(R.drawable.ic_toolbar_settings),"Ajustes",tint=ink,modifier=Modifier.size(20.dp))
        }
    }
}
@Composable private fun PreviewKey(text:String,bg:Color,ink:Color,modifier:Modifier) { Box(modifier.height(32.dp).background(bg,RoundedCornerShape(5.dp)),contentAlignment=Alignment.Center){Text(text,color=ink,fontSize=if(text.length>1)10.sp else 16.sp,maxLines=1)} }
