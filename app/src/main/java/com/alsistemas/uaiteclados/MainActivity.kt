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
import androidx.compose.ui.res.painterResource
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
    val transfer = remember { UpdateTransfer.get(context) }; val transferState by transfer.state.collectAsState()
    var autoDownload by remember { mutableStateOf(prefs.bool("auto_download_updates", false)) }
    var release by remember { mutableStateOf<Updates.Release?>(transfer.state.value.release) }; var dismissed by remember { mutableStateOf("") }; var checking by remember { mutableStateOf(false) }; var updateMessage by remember { mutableStateOf("") }
    val imm = context.getSystemService(InputMethodManager::class.java)
    LifecycleResumeEffect(Unit) {
        enabled = imm.enabledInputMethodList.any { it.packageName == context.packageName }
        selected = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)?.substringBefore('/') == context.packageName
        onPauseOrDispose { }
    }
    suspend fun check(manual: Boolean) {
        if(checking) return
        checking = true; if(manual) { dismissed = ""; updateMessage = "Verificando..." }
        try { val found = Updates.check(); release = transfer.state.value.release ?: found; if(manual) updateMessage = if(release == null) "Nenhuma atualização disponível." else "Nova versão encontrada." }
        catch(e: CancellationException) { throw e } catch(e: Exception) { if(manual) updateMessage = "Não foi possível verificar: ${e.message ?: "erro de conexão"}" } finally { checking = false }
    }
    LaunchedEffect(owner) { owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { while(true) { check(false); delay(120_000) } } }
    LaunchedEffect(release, autoDownload) { val r = release; if(autoDownload && r != null && transfer.state.value.phase == UpdateTransfer.Phase.IDLE) transfer.start(r) }
    BackHandler(screen != "Início") { screen = if(screen == "Ajustes") "Início" else "Ajustes" }
    val colors = if(dark) darkColorScheme(primary=Color(0xFF9ABCFF), background=Color(0xFF17181C), surface=Color(0xFF23252A), surfaceVariant=Color(0xFF303238)) else lightColorScheme(primary=blue, background=Color(0xFFF2F2F7), surface=Color.White, surfaceVariant=Color(0xFFE8E9EE))
    MaterialTheme(colorScheme=colors) {
        Scaffold(containerColor=colors.background, topBar={ TopAppBar(title={ Text(if(screen == "Início") "Uai Teclados" else screen, fontWeight=FontWeight.SemiBold) }, navigationIcon={ if(screen != "Início") IconButton(onClick={ screen = if(screen == "Ajustes") "Início" else "Ajustes" }) { Icon(Icons.Default.ArrowBack,"Voltar") } }, actions={ if(screen == "Início") IconButton(onClick={screen="Ajustes"}) { Icon(Icons.Default.Settings,"Ajustes") } }, colors=TopAppBarDefaults.topAppBarColors(containerColor=colors.background)) }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(horizontal=16.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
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
                        if(transferState.release != null && dismissed == transferState.release?.version) Panel {
                            Text("Atualização ${transferState.release?.version}", fontWeight=FontWeight.Medium)
                            transferState.release?.let { TransferDetails(it,transferState) }
                            OutlinedButton(onClick={screen="Atualizações"},modifier=Modifier.fillMaxWidth()) { Text("Acompanhar atualização") }
                        }
                        val groups = listOf("◐" to "Aparência", "⌨" to "Digitação", "♪" to "Sons e vibração", "⌘" to "Privacidade")
                        groups.chunked(2).forEach { pair -> Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) { pair.forEach { (symbol,name) -> Card(Modifier.weight(1f).clickable { screen=name },shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=colors.surface)) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) { Text(symbol,color=colors.primary,fontSize=25.sp); Text(name,fontWeight=FontWeight.Medium,fontSize=14.sp) } } } } }
                        Panel { Text("Experimente seu teclado",fontWeight=FontWeight.Medium); OutlinedTextField(sample,{sample=it},Modifier.fillMaxWidth(),placeholder={Text("Digite alguma coisa...")},shape=RoundedCornerShape(13.dp),maxLines=3); Preview(dark,prefs) }
                        Text("Uai Teclados • ${BuildConfig.VERSION_NAME}",Modifier.align(Alignment.CenterHorizontally),style=MaterialTheme.typography.labelSmall,color=colors.onSurfaceVariant)
                    }
                    "Ajustes" -> { Panel { listOf("Aparência","Digitação","Sons e vibração","Privacidade","Atualizações").forEach { name -> Row(Modifier.fillMaxWidth().clickable { screen=name }.padding(vertical=12.dp),verticalAlignment=Alignment.CenterVertically) { Text(name,Modifier.weight(1f)); Text("›",fontSize=22.sp,color=colors.primary) }; HorizontalDivider(color=colors.surfaceVariant) } } }
                    "Aparência" -> {
                        Panel { Text("Tema",fontWeight=FontWeight.SemiBold); listOf("auto" to "Automático","light" to "Claro","dark" to "Escuro").forEach { (value,name) -> Row(Modifier.fillMaxWidth().clickable { theme=value; prefs.put("theme",value) },verticalAlignment=Alignment.CenterVertically) { RadioButton(theme==value,{theme=value;prefs.put("theme",value)}); Text(name) } }; var h by remember { mutableFloatStateOf(prefs.height().toFloat()) }; Text("Altura das teclas: ${h.toInt()} dp"); Slider(h,{h=it;prefs.put("height",it.toInt())},valueRange=38f..60f) }
                        Panel {
                            Text("Barra de ferramentas",fontWeight=FontWeight.SemiBold)
                            Toggle(prefs,"toolbar_language","Seletor de teclado","Mostrar o globo na barra inferior")
                            Toggle(prefs,"toolbar_clipboard","Área de transferência","Mostrar o atalho ao lado dos ajustes")
                            Toggle(prefs,"toolbar_settings","Configurações","Mostrar a engrenagem")
                            HorizontalDivider()
                            Toggle(prefs,"clipboard_history","Histórico da área de transferência","Opcional. Captura mesmo com teclado fechado enquanto Uai for o teclado padrão e seu serviço estiver ativo. Recentes em memória por até uma hora.",false) { on -> if (!on) ClipboardHistory.get(context).clear() }
                            var confirmClear by remember { mutableStateOf(false) }
                            OutlinedButton(onClick={confirmClear=true},modifier=Modifier.fillMaxWidth()) { Text("Limpar histórico e fixados") }
                            if(confirmClear) AlertDialog(onDismissRequest={confirmClear=false},title={Text("Limpar histórico?")},text={Text("Remove os textos guardados pelo teclado, inclusive os fixados. O conteúdo atual da área de transferência do Android não será alterado.")},confirmButton={TextButton(onClick={ClipboardHistory.get(context).clear(); confirmClear=false}){Text("Limpar")}},dismissButton={TextButton(onClick={confirmClear=false}){Text("Cancelar")}})
                            Preview(dark,prefs)
                        }
                    }
                    "Digitação" -> Panel {
                        Toggle(prefs,"suggestions","Sugestões de palavras","Dicionário local em português, com acentos e correções")
                        var auto by remember { mutableStateOf(prefs.bool("autocorrect")) }
                        Toggle(prefs,"autocorrect","Correção automática","Corrigir ao finalizar a palavra com espaço, pontuação ou Enter",onChanged={auto=it})
                        if (auto) {
                            Toggle(prefs,"autocorrect_accents","Corrigir acentuação","Restaurar acentos em palavras confiáveis")
                            Toggle(prefs,"autocorrect_spelling","Corrigir ortografia","Erros comuns e abreviações conforme o nível")
                            var level by remember { mutableStateOf(prefs.store.getString("autocorrect_level","balanced") ?: "balanced") }
                            Text("Nível de correção",fontWeight=FontWeight.Medium)
                            listOf("safe" to "Conservador — regras conhecidas", "balanced" to "Equilibrado — acentos e erros de alta confiança", "strong" to "Agressivo — inclui correções aproximadas confiáveis").forEach { (value,name) ->
                                Row(Modifier.fillMaxWidth().clickable { level=value; prefs.put("autocorrect_level",value) },verticalAlignment=Alignment.CenterVertically) {
                                    RadioButton(level==value,{level=value;prefs.put("autocorrect_level",value)}); Text(name)
                                }
                            }
                            Text("Apague imediatamente após uma autocorreção para recuperar a palavra original, quando o editor permitir.",style=MaterialTheme.typography.bodySmall)
                        }
                        Toggle(prefs,"capitalization","Maiúsculas automáticas","Quando solicitadas pelo campo de texto")
                        Toggle(prefs,"preview","Ampliação das teclas","Exibir a letra ao tocar")
                        Text("Toque em uma sugestão para completar a palavra. Segure uma letra para escolher acentos; toque duas vezes em Shift para ativar Caps Lock.",style=MaterialTheme.typography.bodySmall)
                    }
                    "Sons e vibração" -> Panel { Toggle(prefs,"vibration","Vibração","Respeita os ajustes do sistema"); Toggle(prefs,"sound","Som das teclas","Desativado por padrão",false) }
                    "Privacidade" -> Panel { Text("Digitação local",fontWeight=FontWeight.SemiBold); Text("O teclado não registra histórico de digitação nem envia texto digitado ou copiado. O histórico opcional da área de transferência fica desativado por padrão. Quando ativo, com Uai como teclado padrão e seu serviço em execução, guarda textos simples recentes mesmo com teclado fechado em memória por até uma hora. Se o Android encerrar o serviço, apenas o último texto ainda disponível poderá ser recuperado; os fixados ficam no armazenamento privado do app até serem removidos. Conteúdo marcado como sensível pelo Android é ignorado. Sugestões e painel são desativados em campos de senha identificados pelo Android e campos que pedem ausência de aprendizado. Outros apps podem deixar de marcar dados sensíveis: evite guardar senhas e códigos. A internet é usada apenas para atualizações do GitHub, com verificação do APK antes da instalação.") }
                    "Atualizações" -> {
                        Panel { Text("Versão ${BuildConfig.VERSION_NAME}",fontWeight=FontWeight.SemiBold); Text("Verificação automática a cada dois minutos com o aplicativo aberto.",style=MaterialTheme.typography.bodySmall); Button(onClick={scope.launch{check(true)}},enabled=!checking) { Text(if(checking) "Verificando…" else "Verificar agora") }; if(updateMessage.isNotEmpty()) Text(updateMessage) }
                        Panel { Row(verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Download automático",fontWeight=FontWeight.Medium); Text("Baixar novas versões ao detectar uma atualização. A instalação sempre pede confirmação.",style=MaterialTheme.typography.bodySmall) }; Switch(autoDownload,{autoDownload=it;prefs.put("auto_download_updates",it)}) } }
                        val r = transferState.release ?: release
                        if(r != null) Panel {
                            Text("Atualização ${r.version}",fontWeight=FontWeight.SemiBold)
                            TransferDetails(r, transferState)
                            TransferButtons(r,transferState,transfer,context)
                            OutlinedButton(onClick={dismissed=""},modifier=Modifier.fillMaxWidth()) { Text("Ver detalhes") }
                            if(transferState.release != null && transferState.phase in listOf(UpdateTransfer.Phase.PAUSED,UpdateTransfer.Phase.ERROR,UpdateTransfer.Phase.READY)) TextButton(onClick={transfer.discard();autoDownload=false;prefs.put("auto_download_updates",false);dismissed=r.version;release=r;scope.launch { check(false) }}) { Text("Excluir download") }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
        val available = transferState.release ?: release
        if(available != null && dismissed != available.version) AlertDialog(
            onDismissRequest = { dismissed = available.version },
            title = { Text("Nova atualização") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${BuildConfig.VERSION_NAME} → ${available.version}", fontWeight = FontWeight.SemiBold)
                Text(available.notes.ifBlank { "Melhorias e correções." }.lineSequence().joinToString("\n") { it.trimStart().removePrefix("## ").removePrefix("# ").replace("**", "").let { line -> if(line.startsWith("- ")) "• " + line.drop(2) else line } }.take(700), Modifier.heightIn(max = 150.dp).verticalScroll(rememberScrollState()), style=MaterialTheme.typography.bodySmall)
                TransferDetails(available,transferState)
                TransferButtons(available,transferState,transfer,context)
            } },
            confirmButton = { TextButton(onClick = { dismissed = available.version }) { Text(if(transferState.phase == UpdateTransfer.Phase.DOWNLOADING) "Minimizar" else "Fechar") } },
            dismissButton = { TextButton(onClick = { dismissed = available.version; screen="Atualizações" }) { Text("Atualizações") } }
        )
    }
}
@Composable private fun TransferDetails(r: Updates.Release, state: UpdateTransfer.State) {
    val s = if(state.release?.version == r.version) state else UpdateTransfer.State()
    val active = s.phase != UpdateTransfer.Phase.IDLE
    val progress = (s.bytes.toDouble()/r.size).coerceIn(0.0,1.0).toFloat()
    val title = when(s.phase) {
        UpdateTransfer.Phase.IDLE -> "Pronto para baixar"
        UpdateTransfer.Phase.DOWNLOADING -> "Baixando atualização…"
        UpdateTransfer.Phase.PAUSING -> "Pausando…"
        UpdateTransfer.Phase.PAUSED -> "Download pausado"
        UpdateTransfer.Phase.VERIFYING -> "Verificando integridade…"
        UpdateTransfer.Phase.READY -> "APK pronto para instalar"
        UpdateTransfer.Phase.ERROR -> "Não foi possível concluir"
    }
    Text(title,fontWeight=FontWeight.Medium, color=if(s.phase==UpdateTransfer.Phase.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
    if(active) {
        if(s.phase==UpdateTransfer.Phase.VERIFYING) LinearProgressIndicator(modifier=Modifier.fillMaxWidth())
        else LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text("${(progress*100).toInt()}%",style=MaterialTheme.typography.labelMedium); Text("${mb(s.bytes)} / ${mb(r.size)}",style=MaterialTheme.typography.labelMedium) }
        if(s.speed>0 && s.phase==UpdateTransfer.Phase.DOWNLOADING) Text("${mb(s.speed)}/s",style=MaterialTheme.typography.bodySmall)
    } else Text("Tamanho: ${mb(r.size)}",style=MaterialTheme.typography.bodySmall)
    if(s.message.isNotBlank()) Text(s.message,style=MaterialTheme.typography.bodySmall)
}
private fun mb(bytes: Long): String = String.format(java.util.Locale("pt","BR"),"%.1f MB",bytes/1048576.0)
@Composable private fun TransferButtons(r: Updates.Release, state: UpdateTransfer.State, transfer: UpdateTransfer, context: android.content.Context) {
    val phase = if(state.release?.version == r.version) state.phase else UpdateTransfer.Phase.IDLE
    when(phase) {
        UpdateTransfer.Phase.IDLE -> Button(onClick={transfer.start(r)},modifier=Modifier.fillMaxWidth()) { Text("Baixar atualização") }
        UpdateTransfer.Phase.DOWNLOADING -> OutlinedButton(onClick={transfer.pause()},modifier=Modifier.fillMaxWidth()) { Text("Pausar download") }
        UpdateTransfer.Phase.PAUSED, UpdateTransfer.Phase.ERROR -> Button(onClick={transfer.start(r)},modifier=Modifier.fillMaxWidth()) { Text("Retomar download") }
        UpdateTransfer.Phase.READY -> Button(onClick={transfer.install(context)},modifier=Modifier.fillMaxWidth()) { Text("Instalar atualização") }
        UpdateTransfer.Phase.PAUSING, UpdateTransfer.Phase.VERIFYING -> Unit
    }
}
@Composable private fun Panel(content:@Composable ColumnScope.()->Unit) { Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.surface)) { Column(Modifier.padding(15.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content) } }
@Composable private fun Toggle(prefs:Prefs,key:String,title:String,description:String,default:Boolean=true,onChanged:(Boolean)->Unit = {}) { var on by remember(key){mutableStateOf(prefs.bool(key,default))}; Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title,fontWeight=FontWeight.Medium); Text(description,style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant) }; Switch(on,{on=it;prefs.put(key,it);onChanged(it)}) } }
@Composable private fun Preview(dark:Boolean,prefs:Prefs) {
    var language by remember(prefs) { mutableStateOf(prefs.bool("toolbar_language")) }
    var clipboard by remember(prefs) { mutableStateOf(prefs.bool("toolbar_clipboard")) }
    var settings by remember(prefs) { mutableStateOf(prefs.bool("toolbar_settings")) }
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            language = prefs.bool("toolbar_language"); clipboard = prefs.bool("toolbar_clipboard"); settings = prefs.bool("toolbar_settings")
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val board=if(dark)Color(0xFF292A2D)else Color(0xFFD1D3DA); val key=if(dark)Color(0xFF515256)else Color.White; val special=if(dark)Color(0xFF3A3B40)else Color(0xFFAAB0BB); val ink=if(dark)Color.White else Color(0xFF17181C)
    Column(Modifier.fillMaxWidth().background(board,RoundedCornerShape(12.dp)).padding(5.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){listOf("Eu","Olá","Tudo").forEach{Text(it,color=ink,fontSize=13.sp)}}
        for((i,letters) in listOf("QWERTYUIOP","ASDFGHJKL","ZXCVBNM").withIndex()) Row(Modifier.fillMaxWidth().padding(horizontal=if(i==1) 12.dp else 0.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)) { if(i==2) PreviewKey("⇧",special,ink,Modifier.weight(1.4f)); letters.forEach{PreviewKey(it.toString(),key,ink,Modifier.weight(1f))}; if(i==2) PreviewKey("⌫",special,ink,Modifier.weight(1.4f)) }
        Row(horizontalArrangement=Arrangement.spacedBy(3.dp)){PreviewKey("123",special,ink,Modifier.weight(1.4f));PreviewKey("☺",special,ink,Modifier.weight(1f));PreviewKey("espaço",key,ink,Modifier.weight(4f));PreviewKey("retorno",special,ink,Modifier.weight(2f))}
        if (language || clipboard || settings) Row(Modifier.fillMaxWidth().padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
            if (language) Text("🌐",color=ink)
            Spacer(Modifier.weight(1f))
            if (clipboard) Icon(painterResource(R.drawable.ic_clipboard),"Área de transferência",tint=ink,modifier=Modifier.size(20.dp))
            if (settings) Text("⚙",color=ink)
        }
    }
}
@Composable private fun PreviewKey(text:String,bg:Color,ink:Color,modifier:Modifier) { Box(modifier.height(32.dp).background(bg,RoundedCornerShape(5.dp)),contentAlignment=Alignment.Center){Text(text,color=ink,fontSize=if(text.length>1)10.sp else 16.sp,maxLines=1)} }
