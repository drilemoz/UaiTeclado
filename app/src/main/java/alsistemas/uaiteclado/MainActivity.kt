package alsistemas.uaiteclado

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.focus.onFocusChanged
import alsistemas.core.CoreSession
import alsistemas.core.CoreAbout
import alsistemas.core.CoreDialog
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException

private class SettingsRequest(val screen: String)
class MainActivity : ComponentActivity() {
    private var navigation by mutableStateOf(SettingsRequest("Início"))
    private fun destination(intent: Intent): String? = when {
        intent.getBooleanExtra("open_settings", false) -> "Ajustes"
        intent.getBooleanExtra("open_gemini", false) -> "Inteligência artificial"
        intent.getBooleanExtra("open_appearance", false) -> "Aparência"
        else -> null
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        navigation = SettingsRequest(destination(intent) ?: "Início")
        enableEdgeToEdge(); setContent { App(navigation) }
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent); setIntent(intent)
        destination(intent)?.let { navigation = SettingsRequest(it) }
    }
}
private val blue = Color(0xFF3578E5)
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun App(navigation: SettingsRequest) {
    val context = LocalContext.current; val prefs = remember { Prefs(context) }; val scope = rememberCoroutineScope(); val owner = LocalLifecycleOwner.current
    var theme by remember { mutableStateOf(prefs.theme()) }; val dark = theme == "dark" || (theme == "auto" && isSystemInDarkTheme())
    var screen by remember { mutableStateOf(navigation.screen) }; var sample by remember { mutableStateOf("") }
    LaunchedEffect(navigation) { screen = navigation.screen }
    var enabled by remember { mutableStateOf(false) }; var selected by remember { mutableStateOf(false) }
    val core = remember { CoreSession(context, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE, BuildConfig.BUILD_TYPE) }
    var sampleFocused by remember { mutableStateOf(false) }; var initialReady by remember { mutableStateOf(false) }
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val transfer = remember { UpdateTransfer.get(context) }; val transferState by transfer.state.collectAsStateWithLifecycle()
    var autoDownload by remember { mutableStateOf(prefs.bool("auto_download_updates", false)) }
    var release by remember { mutableStateOf<Updates.Release?>(null) }; var dismissed by remember { mutableStateOf("") }; var checking by remember { mutableStateOf(false) }; var updateMessage by remember { mutableStateOf("") }
    val imm = context.getSystemService(InputMethodManager::class.java)
    LifecycleResumeEffect(Unit) {
        enabled = imm.enabledInputMethodList.any { it.packageName == context.packageName }
        selected = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)?.substringBefore('/') == context.packageName
        onPauseOrDispose { }
    }
    LaunchedEffect(core, owner) {
        core.repository.schedule()
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { core.refresh(false) }
    }
    LaunchedEffect(core, screen, sampleFocused, imeVisible, owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (!initialReady && screen == "Início" && !sampleFocused && !imeVisible) { core.openInitial(); initialReady = true }
        }
    }
    suspend fun check(manual: Boolean) {
        if(checking) return
        checking = true; if(manual) updateMessage = "Verificando..."
        try {
            when (val result = Updates.check(context, manual)) {
                is Updates.CheckResult.Checked -> {
                    release = result.release
                    if (manual) dismissed = ""
                    updateMessage = UpdateCheckPolicy.resultMessage(result.release?.version, transfer.state.value.release?.version, result.unavailableVersion)
                }
                is Updates.CheckResult.Deferred -> if (manual || result.failed || updateMessage.isBlank()) {
                    val date = java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT, java.text.DateFormat.SHORT).format(java.util.Date(result.until))
                    updateMessage = "${result.message} Próxima consulta permitida: $date."
                }
            }
        } catch(e: CancellationException) { throw e }
        catch(e: Exception) { updateMessage = "Não foi possível verificar as atualizações." }
        finally { checking = false }
    }
    LaunchedEffect(owner) { owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { while(true) { check(false); delay(UpdateCheckPolicy.POLL_MS) } } }
    LaunchedEffect(release, autoDownload, transferState.phase) { val r = release; if(autoDownload && r != null && transfer.state.value.phase == UpdateTransfer.Phase.IDLE) transfer.start(r) }
    BackHandler(screen != "Início") { screen = if(screen == "Ajustes") "Início" else "Ajustes" }
    val colors = if(dark) darkColorScheme(primary=Color(0xFF9ABCFF), background=Color(0xFF17181C), surface=Color(0xFF23252A), surfaceVariant=Color(0xFF303238)) else lightColorScheme(primary=blue, background=Color(0xFFF2F2F7), surface=Color.White, surfaceVariant=Color(0xFFE8E9EE))
    MaterialTheme(colorScheme=colors) {
        Scaffold(containerColor=colors.background, topBar={ TopAppBar(title={ Text(if(screen == "Início") stringResource(R.string.app_name) else screen, fontWeight=FontWeight.SemiBold) }, navigationIcon={ if(screen != "Início") IconButton(onClick={ screen = if(screen == "Ajustes") "Início" else "Ajustes" }) { Icon(Icons.Default.ArrowBack,"Voltar") } }, actions={ if(screen == "Início") IconButton(onClick={screen="Ajustes"}) { Icon(Icons.Default.Settings,"Ajustes") } }, colors=TopAppBarDefaults.topAppBarColors(containerColor=colors.background)) }) { padding ->
            Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(), contentAlignment = Alignment.TopCenter) {
                val screenScroll = key(screen) { rememberScrollState() }
                Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().verticalScroll(screenScroll).padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Spacer(Modifier.height(2.dp))
                    when(screen) {
                        "Início" -> {
                            Panel {
                                Row(verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                    Icon(Icons.Default.CheckCircle,null,tint=if(selected) Color(0xFF29934B) else colors.primary, modifier=Modifier.size(32.dp))
                                    Column(Modifier.weight(1f)) { Text(if(selected) "Teclado ativado" else "Configure seu teclado",fontWeight=FontWeight.SemiBold); Text(if(selected) "Definido como teclado padrão" else "Dois passos para começar",style=MaterialTheme.typography.bodySmall,color=colors.onSurfaceVariant) }
                                }
                                if(!enabled) Button(onClick={context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))}, modifier=Modifier.fillMaxWidth()) { Text("1. Ativar teclado") }
                                if(!selected) OutlinedButton(onClick={imm.showInputMethodPicker()},enabled=enabled,modifier=Modifier.fillMaxWidth()) { Text(stringResource(R.string.select_keyboard, stringResource(R.string.app_name))) }
                            }
                            if(transferState.release != null && dismissed == transferState.release?.version) Panel {
                                Text("Atualização ${transferState.release?.version}", fontWeight=FontWeight.Medium)
                                transferState.release?.let { TransferDetails(it,transferState) }
                                OutlinedButton(onClick={screen="Atualizações"},modifier=Modifier.fillMaxWidth()) { Text("Acompanhar atualização") }
                            }
                            val groups = listOf("◐" to "Aparência", "⌨" to "Digitação", "♪" to "Sons e vibração", "⌘" to "Privacidade")
                            groups.chunked(2).forEach { pair -> Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) { pair.forEach { (symbol,name) -> Card(Modifier.weight(1f).clickable { screen=name },shape=RoundedCornerShape(18.dp),colors=CardDefaults.cardColors(containerColor=colors.surface)) { Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) { Text(symbol,color=colors.primary,fontSize=25.sp); Text(name,fontWeight=FontWeight.Medium,fontSize=14.sp) } } } } }
                            Panel { Text("Experimente seu teclado",fontWeight=FontWeight.Medium); OutlinedTextField(sample,{sample=it},Modifier.fillMaxWidth().onFocusChanged { sampleFocused = it.isFocused },placeholder={Text("Digite alguma coisa...")},shape=RoundedCornerShape(13.dp),maxLines=3); Preview(prefs) }
                            TextButton(onClick={screen="Sobre"},modifier=Modifier.align(Alignment.CenterHorizontally)) { Text("Sobre • ${BuildConfig.VERSION_NAME}") }
                        }
                        "Ajustes" -> { Panel {
                            val items = listOf(
                                Triple(R.drawable.ic_settings_appearance, "Aparência", "Tema, altura das teclas e barra de ferramentas"),
                                Triple(R.drawable.ic_settings_keyboard, "Digitação", "Sugestões, autocorreção e capitalização"),
                                Triple(R.drawable.ic_settings_sound, "Sons e vibração", "Toques e resposta tátil"),
                                Triple(R.drawable.ic_settings_privacy, "Privacidade", "Resumo do armazenamento local e do Gemini"),
                                Triple(R.drawable.ic_toolbar_ai, "Inteligência artificial", "Gemini, teste de API e revisão"),
                                Triple(R.drawable.ic_settings_book, "Dicionário pessoal", "Termos, frequência e memória de expressões"),
                                Triple(R.drawable.ic_gemini_refresh, "Atualizações", "Nova versão, download e instalação"),
                                Triple(R.drawable.ic_settings_info, "Diagnóstico", "Memória, tempos de sugestões e falhas locais"),
                                Triple(R.drawable.ic_settings_info, "Sobre", "Informações do app e AL Sistemas Core")
                            )
                            items.forEachIndexed { index, (symbol, name, subtitle) ->
                                SettingsLinkRow(name, subtitle, symbol) { screen = name }
                                if (index != items.lastIndex) HorizontalDivider(color=colors.surfaceVariant)
                            }
                        } }
                        "Aparência" -> AppearanceSettings(prefs, theme) { theme=it; prefs.put("theme",it) }
                        "Digitação" -> TypingSettings(prefs) { screen = "Dicionário pessoal" }
                        "Dicionário pessoal" -> PersonalDictionarySettings(prefs)
                        "Sons e vibração" -> SoundSettings(prefs)
                        "Privacidade" -> PrivacySettings()
                        "Diagnóstico" -> DiagnosticSettings()
                        "Inteligência artificial" -> GeminiSettings()
                        "Sobre" -> CoreAbout(core) { screen="Atualizações" }
                        "Atualizações" -> {
                            Panel { Text("Versão ${BuildConfig.VERSION_NAME}",fontWeight=FontWeight.SemiBold); Text("Verificação automática a cada 15 minutos com o aplicativo aberto. Consultas manuais têm intervalo mínimo de 1 minuto e respeitam bloqueios do GitHub.",style=MaterialTheme.typography.bodySmall); Button(onClick={scope.launch{check(true)}},enabled=!checking) { Text(if(checking) "Verificando…" else "Verificar agora") }; if(updateMessage.isNotEmpty()) Text(updateMessage, style=MaterialTheme.typography.bodySmall); OutlinedButton(onClick={runCatching { Updates.openReleases(context) }.onFailure { updateMessage="Não foi possível abrir o navegador." }}, modifier=Modifier.fillMaxWidth()) { Text("Abrir releases no GitHub") } }
                            Panel {
                                SettingsSwitchRow("Download automático", "Baixar novas versões ao detectar uma atualização. A instalação sempre pede confirmação.", autoDownload) {
                                    autoDownload = it; prefs.put("auto_download_updates", it)
                                }
                            }
                            val r = transferState.release ?: release
                            if (r == null && transferState.phase == UpdateTransfer.Phase.ERROR) Panel {
                                Text(transferState.message, color = colors.error)
                                OutlinedButton(onClick = { autoDownload=false; prefs.put("auto_download_updates",false); transfer.discard() }) { Text("Tentar limpar novamente") }
                            }
                            if(r != null) Panel {
                                Text("Atualização ${r.version}",fontWeight=FontWeight.SemiBold)
                                TransferDetails(r, transferState)
                                TransferButtons(r,transferState,transfer,context)
                                OutlinedButton(onClick={dismissed=""},modifier=Modifier.fillMaxWidth()) { Text("Ver detalhes") }
                                if(transferState.release != null && transferState.phase in listOf(UpdateTransfer.Phase.PAUSED,UpdateTransfer.Phase.ERROR,UpdateTransfer.Phase.READY)) TextButton(onClick={transfer.discard();autoDownload=false;prefs.put("auto_download_updates",false);dismissed=r.version;scope.launch { check(false) }}) { Text("Excluir download") }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
        val available = transferState.release ?: release
        if(initialReady && core.dialog == null && !imeVisible && (screen == "Atualizações" || (screen == "Início" && !sampleFocused)) && available != null && dismissed != available.version) {
            UpdateDialog(available, transferState, transfer, context,
                onDismiss = { dismissed = available.version },
                onUpdates = { dismissed = available.version; screen = "Atualizações" },
                onCancel = {
                    autoDownload = false; prefs.put("auto_download_updates", false)
                    scope.launch { transfer.cancelDownload() }
                })
        }
        CoreDialog(core) { screen="Privacidade" }
    }
}
