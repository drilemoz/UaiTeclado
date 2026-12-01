package com.alsistemas.uaiteclados

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); enableEdgeToEdge(); setContent { App() } }
}
private val blue = Color(0xFF3578E5)
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun App() {
    val context = LocalContext.current; val prefs = remember { Prefs(context) }; val scope = rememberCoroutineScope(); val owner = LocalLifecycleOwner.current
    var theme by remember { mutableStateOf(prefs.theme()) }; val dark = theme == "dark" || (theme == "auto" && isSystemInDarkTheme())
    var screen by remember { mutableStateOf("Início") }; var sample by remember { mutableStateOf("") }
    var enabled by remember { mutableStateOf(false) }; var selected by remember { mutableStateOf(false) }
    var release by remember { mutableStateOf<Updates.Release?>(null) }; var dismissed by remember { mutableStateOf("") }; var checking by remember { mutableStateOf(false) }; var updateMessage by remember { mutableStateOf("") }; var downloadProgress by remember { mutableIntStateOf(-1) }; var downloaded by remember { mutableStateOf<File?>(null) }
    val imm = context.getSystemService(InputMethodManager::class.java)
    LifecycleResumeEffect(Unit) {
        enabled = imm.enabledInputMethodList.any { it.packageName == context.packageName }
        selected = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)?.substringBefore('/') == context.packageName
        onPauseOrDispose { }
    }
    suspend fun check(manual: Boolean) {
        if(checking || downloadProgress >= 0) return
        checking = true; if(manual) { dismissed = ""; updateMessage = "Verificando..." }
        try { val found = Updates.check(); if(found?.version != release?.version) downloaded = null; release = found; if(manual) updateMessage = if(found == null) "Nenhuma atualização disponível." else "Nova versão encontrada." }
        catch(e: CancellationException) { throw e } catch(e: Exception) { if(manual) updateMessage = "Não foi possível verificar: ${e.message ?: "erro de conexão"}" } finally { checking = false }
    }
    LaunchedEffect(owner) { owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { while(true) { check(false); delay(120_000) } } }
    BackHandler(screen != "Início") { screen = if(screen == "Ajustes") "Início" else "Ajustes" }
    val colors = if(dark) darkColorScheme(primary=Color(0xFF9ABCFF), background=Color(0xFF17181C), surface=Color(0xFF23252A), surfaceVariant=Color(0xFF303238)) else lightColorScheme(primary=blue, background=Color(0xFFF2F2F7), surface=Color.White, surfaceVariant=Color(0xFFE8E9EE))
    MaterialTheme(colorScheme=colors) {
        Scaffold(containerColor=colors.background, topBar={ TopAppBar(title={ Text(if(screen == "Início") "Uai Teclados" else screen, fontWeight=FontWeight.SemiBold) }, navigationIcon={ if(screen != "Início") IconButton(onClick={ screen = if(screen == "Ajustes") "Início" else "Ajustes" }) { Icon(Icons.Default.ArrowBack,"Voltar") } }, actions={ if(screen == "Início") IconButton(onClick={screen="Ajustes"}) { Icon(Icons.Default.Settings,"Ajustes") } }, colors=TopAppBarDefaults.topAppBarColors(containerColor=colors.background)) }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal=16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(2.dp))
                when(screen) {
                    "Início" -> {
                        Panel {
                            Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                Icon(Icons.Default.CheckCircle,null,tint=if(selected) Color(0xFF29934B) else colors.primary, modifier=Modifier.size(32.dp))
                                Column(Modifier.weight(1f)) { Text(if(selected) "Teclado ativado" else "Configure seu teclado",fontWeight=FontWeight.SemiBold); Text(if(selected) "Definido como teclado padrão" else "Dois passos para começar",style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant) }
                            }
                            if(!enabled) Button(onClick={context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))}, modifier=Modifier.fillMaxWidth()) { Text("1. Ativar teclado") }
                            if(!selected) OutlinedButton(onClick={imm.showInputMethodPicker()},enabled=enabled,modifier=Modifier.fillMaxWidth()) { Text("2. Selecionar Uai Teclados") }
                        }
                        val groups = listOf("◐" to "Aparência", "⌨" to "Digitação", "♪" to "Sons e vibração", "⌘" to "Privacidade")
                        groups.chunked(2).forEach { pair -> Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) { pair.forEach { (symbol,name) -> Card(Modifier.weight(1f).clickable { screen=name },shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=colors.surface)) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) { Text(symbol,color=colors.primary,fontSize=25.sp); Text(name,fontWeight=FontWeight.Medium,fontSize=14.sp) } } } } }
                        Panel { Text("Experimente seu teclado",fontWeight=FontWeight.Medium); OutlinedTextField(sample,{sample=it},Modifier.fillMaxWidth(),placeholder={Text("Digite alguma coisa...")},shape=RoundedCornerShape(13.dp),maxLines=3); Preview(dark) }
                        Text("Uai Teclados • ${BuildConfig.VERSION_NAME}",Modifier.align(Alignment.CenterHorizontally),style=MaterialTheme.typography.labelSmall,color=colors.onSurfaceVariant)
                    }
                    "Ajustes" -> { Panel { listOf("Aparência","Digitação","Sons e vibração","Privacidade","Atualizações").forEach { name -> Row(Modifier.fillMaxWidth().clickable { screen=name }.padding(vertical=12.dp),verticalAlignment=Alignment.CenterVertically) { Text(name,Modifier.weight(1f)); Text("›",fontSize=22.sp,color=colors.primary) }; HorizontalDivider(color=colors.surfaceVariant) } } }
                    "Aparência" -> { Panel { Text("Tema",fontWeight=FontWeight.SemiBold); listOf("auto" to "Automático","light" to "Claro","dark" to "Escuro").forEach { (value,name) -> Row(Modifier.fillMaxWidth().clickable { theme=value; prefs.put("theme",value) },verticalAlignment=Alignment.CenterVertically) { RadioButton(theme==value,{theme=value;prefs.put("theme",value)}); Text(name) } }; var h by remember { mutableFloatStateOf(prefs.height().toFloat()) }; Text("Altura das teclas: ${h.toInt()} dp"); Slider(h,{h=it;prefs.put("height",it.toInt())},valueRange=38f..60f); Preview(dark) } }
                    "Digitação" -> Panel { Toggle(prefs,"suggestions","Sugestões de palavras","Dicionário local em português, incluindo acentos"); Toggle(prefs,"capitalization","Maiúsculas automáticas","Quando solicitadas pelo campo de texto"); Toggle(prefs,"preview","Ampliação das teclas","Exibir a letra ao tocar"); Text("Toque em uma sugestão para completar a palavra. O texto não é corrigido automaticamente. Segure uma letra para escolher acentos; toque duas vezes em Shift para ativar Caps Lock.",style=MaterialTheme.typography.bodySmall) }
                    "Sons e vibração" -> Panel { Toggle(prefs,"vibration","Vibração","Respeita os ajustes do sistema"); Toggle(prefs,"sound","Som das teclas","Desativado por padrão",false) }
                    "Privacidade" -> Panel { Text("Digitação local",fontWeight=FontWeight.SemiBold); Text("O teclado não registra histórico nem envia texto digitado. Sugestões locais são desativadas em campos de senha identificados pelo Android e em campos que pedem ausência de aprendizado. A internet é usada para consultar e baixar atualizações do GitHub.") }
                    "Atualizações" -> Panel { Text("Versão ${BuildConfig.VERSION_NAME}",fontWeight=FontWeight.SemiBold); Text("Verificação automática a cada dois minutos com o aplicativo aberto.",style=MaterialTheme.typography.bodySmall); Button(onClick={scope.launch{check(true)}},enabled=!checking) { Text(if(checking) "Verificando…" else "Verificar agora") }; if(updateMessage.isNotEmpty()) Text(updateMessage); if(release!=null) OutlinedButton(onClick={dismissed=""}) { Text("Ver atualização") } }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
        val available = release
        if(available != null && dismissed != available.version) AlertDialog(onDismissRequest={if(downloadProgress<0) dismissed=available.version},title={Text("Nova atualização")},text={Column(verticalArrangement=Arrangement.spacedBy(10.dp)) { Text("${BuildConfig.VERSION_NAME} → ${available.version}",fontWeight=FontWeight.SemiBold); Text(available.notes.ifBlank { "Melhorias e correções." }.take(650),Modifier.heightIn(max=200.dp).verticalScroll(rememberScrollState())); if(downloadProgress>=0) { LinearProgressIndicator(progress={downloadProgress/100f},modifier=Modifier.fillMaxWidth()); Text("Baixando $downloadProgress%") }; if(updateMessage.isNotBlank()) Text(updateMessage,style=MaterialTheme.typography.bodySmall) }},confirmButton={Button(enabled=downloadProgress<0,onClick={scope.launch { try { updateMessage=""; val file=downloaded ?: run { downloadProgress=0; Updates.download(context,available){ p -> downloadProgress=p }.also { downloaded=it } }; downloadProgress=-1; if(!Updates.install(context,file)) updateMessage="Autorize a instalação e volte para tocar em Instalar." } catch(e:CancellationException){throw e} catch(e:Exception){updateMessage=e.message?:"Falha na atualização"} finally { downloadProgress=-1 } }}) { Text(if(downloaded==null) "Baixar e instalar" else "Instalar") }},dismissButton={TextButton(enabled=downloadProgress<0,onClick={dismissed=available.version}) { Text("Depois") }})
    }
}
@Composable private fun Panel(content:@Composable ColumnScope.()->Unit) { Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) { Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content) } }
@Composable private fun Toggle(prefs:Prefs,key:String,title:String,description:String,default:Boolean=true) { var on by remember(key){mutableStateOf(prefs.bool(key,default))}; Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title,fontWeight=FontWeight.Medium); Text(description,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }; Switch(on,{on=it;prefs.put(key,it)}) } }
@Composable private fun Preview(dark:Boolean) {
    val board=if(dark)Color(0xFF292A2D)else Color(0xFFD1D3DA); val key=if(dark)Color(0xFF515256)else Color.White; val special=if(dark)Color(0xFF3A3B40)else Color(0xFFAAB0BB); val ink=if(dark)Color.White else Color(0xFF17181C)
    Column(Modifier.fillMaxWidth().background(board,RoundedCornerShape(12.dp)).padding(5.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){listOf("Eu","Olá","Tudo").forEach{Text(it,color=ink,fontSize=13.sp)}}
        for((i,letters) in listOf("QWERTYUIOP","ASDFGHJKL","ZXCVBNM").withIndex()) Row(Modifier.fillMaxWidth().padding(horizontal=if(i==1) 12.dp else 0.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)) { if(i==2) PreviewKey("⇧",special,ink,Modifier.weight(1.4f)); letters.forEach{PreviewKey(it.toString(),key,ink,Modifier.weight(1f))}; if(i==2) PreviewKey("⌫",special,ink,Modifier.weight(1.4f)) }
        Row(horizontalArrangement=Arrangement.spacedBy(3.dp)){PreviewKey("123",special,ink,Modifier.weight(1.4f));PreviewKey("☺",special,ink,Modifier.weight(1f));PreviewKey("espaço",key,ink,Modifier.weight(4f));PreviewKey("retorno",special,ink,Modifier.weight(2f))}
        Row(Modifier.fillMaxWidth().padding(horizontal=8.dp),horizontalArrangement=Arrangement.SpaceBetween){Text("🌐",color=ink);Text("⚙",color=ink)}
    }
}
@Composable private fun PreviewKey(text:String,bg:Color,ink:Color,modifier:Modifier) { Box(modifier.height(32.dp).background(bg,RoundedCornerShape(5.dp)),contentAlignment=Alignment.Center){Text(text,color=ink,fontSize=if(text.length>1)10.sp else 16.sp,maxLines=1)} }
