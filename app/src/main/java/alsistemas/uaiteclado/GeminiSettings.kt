package alsistemas.uaiteclado

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import java.text.DateFormat
import java.util.Date

private enum class GeminiNotice { INFO, SUCCESS, ERROR }
@Composable internal fun GeminiSettings() {
    val context = LocalContext.current
    val store = remember { GeminiStore(context) }
    val usage = remember { GeminiUsageStore(context) }; val client = remember { GeminiClient(usage) }
    var usageTotals by remember { mutableStateOf(usage.snapshot()) }
    var resetUsage by remember { mutableStateOf(false) }
    DisposableEffect(usage) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> usageTotals = usage.snapshot() }
        usage.preferences.registerOnSharedPreferenceChangeListener(listener)
        usageTotals = usage.snapshot()
        onDispose { usage.preferences.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf<GeminiConfig?>(null) }
    var key by remember { mutableStateOf("") }; var model by remember { mutableStateOf(GeminiRules.recommended) }
    val prefs = remember { Prefs(context) }
    var translationScope by remember { mutableStateOf(WritingRules.savedTranslationScope(prefs.store.getString(WritingRules.TRANSLATION_SCOPE_PREF, null))) }
    var quickCorrection by remember { mutableStateOf(prefs.bool(QuickWritingRules.PREF, QuickWritingRules.DEFAULT_ENABLED)) }
    var reuseResults by remember { mutableStateOf(prefs.bool(GeminiEconomy.REUSE_PREF, true)) }
    var quickFluency by remember { mutableStateOf(prefs.bool(QuickWritingRules.FLUENCY_PREF, false)) }
    var customInstruction by remember { mutableStateOf(prefs.store.getString(WritingRules.CUSTOM_PREF, "").orEmpty()) }
    var enabled by remember { mutableStateOf(false) }; var loaded by remember { mutableStateOf(false) }
    var unreadable by remember { mutableStateOf(false) }; var visible by remember { mutableStateOf(false) }
    var models by remember { mutableStateOf(emptyList<GeminiModel>()) }; var choose by remember { mutableStateOf(false) }
    var testedKey by remember { mutableStateOf<String?>(null) }; var testedModel by remember { mutableStateOf<String?>(null) }
    var test by remember { mutableStateOf<GeminiTest?>(null) }; var testedAt by remember { mutableLongStateOf(0L) }
    var job by remember { mutableStateOf<Job?>(null) }; var sequence by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf("") }; var notice by remember { mutableStateOf(GeminiNotice.INFO) }
    var message by remember { mutableStateOf("Teste a chave e o modelo antes de salvar.") }
    var help by remember { mutableStateOf(false) }; var diagnostics by remember { mutableStateOf(false) }; var privacy by remember { mutableStateOf(false) }; var remove by remember { mutableStateOf(false) }
    fun status(kind: GeminiNotice, text: String) { notice = kind; message = text }
    fun invalidate() { testedKey = null; testedModel = null; test = null; testedAt = 0; status(GeminiNotice.INFO, "Alteração não validada. Teste antes de salvar.") }
    fun cancel() { sequence++; job?.cancel(); job = null; busy = ""; status(GeminiNotice.INFO, "Operação cancelada. A configuração salva não foi alterada.") }
    fun launchOperation(label: String, network: Boolean = false, operation: suspend () -> Unit) {
        if (busy.isNotEmpty()) return
        val id = ++sequence; busy = label
        job = scope.launch {
            try { if (network) withTimeout(60_000) { operation() } else operation() }
            catch (_: TimeoutCancellationException) { if (sequence == id) status(GeminiNotice.ERROR, "Tempo limite atingido. Tente novamente.") }
            catch (e: CancellationException) { throw e }
            catch (e: GeminiFailure) { if (sequence == id) status(GeminiNotice.ERROR, e.message.orEmpty() + (e.status?.let { " (HTTP $it)" } ?: "")) }
            catch (_: Exception) { if (sequence == id) status(GeminiNotice.ERROR, "Não foi possível concluir a operação. Acesse o diagnóstico e tente novamente.") }
            finally { if (sequence == id) { busy = ""; job = null } }
        }
    }
    LifecycleResumeEffect(Unit) {
        onPauseOrDispose { visible = false; if (busy.isNotEmpty() && busy.startsWith("Consultando")) cancel() }
    }
    LaunchedEffect(Unit) {
        try {
            val record = withContext(Dispatchers.IO) { store.read() }
            saved = record; key = record?.key.orEmpty(); model = record?.model ?: GeminiRules.recommended
            enabled = record != null && store.enabled()
            if (record != null) status(GeminiNotice.INFO, "Configuração salva. Teste novamente para verificar a conexão atual.")
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { unreadable = true; status(GeminiNotice.ERROR, "Não foi possível acessar a chave protegida. Remova a credencial local e cadastre outra.") }
        finally { loaded = true }
    }
    val idle = loaded && busy.isEmpty()
    val canSave = idle && !unreadable && GeminiRules.canSave(key, model, testedKey, testedModel)
    val changed = saved?.let { it.key != key || it.model != model } ?: true
    fun open(url: String) { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.onFailure { status(GeminiNotice.ERROR, "Não foi possível abrir o navegador.") } }
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(painterResource(R.drawable.ic_toolbar_ai), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
            Column(Modifier.weight(1f)) {
                Text("Google Gemini", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                Text(if (enabled) "Assistente experimental ativado" else "Assistente desativado", style = MaterialTheme.typography.bodySmall)
            }
            Switch(enabled, { next -> launchOperation("Salvando preferência") { withContext(Dispatchers.IO) { store.setEnabled(next) }; enabled = next } }, enabled = idle && saved != null && !changed)
        }
        Text("Integração experimental para desenvolvedores adultos. A digitação continua offline. Após a autorização inicial, tocar em Corrigir, Traduzir ou em uma ação envia apenas a seleção ou frase atual (ou o parágrafo escolhido).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Oculte a chave antes de compartilhar capturas.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_toolbar_ai, "Correção rápida", "Defina o comportamento do botão Corrigir no teclado.")
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Corrigir com um toque", fontWeight = FontWeight.Medium)
                Text(if (quickCorrection) "Toque: corrige e substitui. Segure: abre o assistente completo." else "Toque: abre o assistente para revisão manual.", style = MaterialTheme.typography.bodySmall)
            }
            Switch(quickCorrection, { next -> prefs.put(QuickWritingRules.PREF, next); quickCorrection = next })
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Melhorar também a fluidez", fontWeight = FontWeight.Medium)
                Text("Ajustes leves de escrita sem mudar o sentido. Apenas no modo rápido.", style = MaterialTheme.typography.bodySmall)
            }
            Switch(quickFluency, { next -> prefs.put(QuickWritingRules.FLUENCY_PREF, next); quickFluency = next }, enabled = quickCorrection)
        }
        Text("Quando ativada, a correção rápida substitui automaticamente a seleção ou frase atual após a autorização inicial. A opção Desfazer aparece após a edição.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_toolbar_ai, "Tradução", "O atalho Traduzir usa o último idioma e inicia automaticamente.")
        listOf(WritingScope.SENTENCE, WritingScope.PARAGRAPH).forEach { option ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = translationScope == option, onClick = {
                    translationScope = option
                    prefs.put(WritingRules.TRANSLATION_SCOPE_PREF, option.name)
                })
                Text(option.title)
            }
        }
        Text("Uma seleção explícita tem prioridade. Alterar o idioma no tradutor inicia outra tradução; resultados idênticos podem ser reutilizados.", style = MaterialTheme.typography.bodySmall)
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_toolbar_ai, "Economia de tokens", "Evite chamadas repetidas ao Gemini.")
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Reutilizar resultados", fontWeight = FontWeight.Medium)
                Text("Até 16 resultados idênticos por 2 minutos, no mesmo campo, com limite de memória. Refazer consulta Gemini.", style = MaterialTheme.typography.bodySmall)
            }
            Switch(reuseResults, { next -> prefs.put(GeminiEconomy.REUSE_PREF, next); reuseResults = next })
        }
        Text("Somente memória temporária, sem gravação em disco. A troca de campo ou o fechamento do teclado limpa os resultados.", style = MaterialTheme.typography.bodySmall)
        HorizontalDivider()
        Text("${usageTotals.total} tokens informados • ${usageTotals.reused} chamadas economizadas", fontWeight = FontWeight.SemiBold)
        Text("${usageTotals.attempts} tentativas de geração • ${usageTotals.unmeasured} sem total informado", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { diagnostics = true }, modifier = Modifier.fillMaxWidth()) { Text("Ver consumo detalhado") }
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_toolbar_ai, "Conexão com Gemini", "Cadastre, teste e salve sua chave antes de ativar o assistente.")
        OutlinedTextField(key, { key = it.trim(); models = emptyList(); invalidate() }, modifier = Modifier.fillMaxWidth(), label = { Text("Chave API") }, placeholder = { Text("Cole sua chave do AI Studio") }, enabled = idle && !unreadable, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false), visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(), trailingIcon = {
                IconButton(onClick = { visible = !visible }, enabled = idle && key.isNotEmpty()) { Icon(painterResource(if (visible) R.drawable.ic_gemini_eye_off else R.drawable.ic_gemini_eye), if (visible) "Ocultar chave" else "Mostrar chave") }
            })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                val clip = runCatching { (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip }.getOrNull()
                val raw = clip?.takeIf { it.itemCount == 1 }?.getItemAt(0)?.text?.toString()
                val draft = raw?.trim().orEmpty()
                if (raw == null || !GeminiRules.validKey(draft)) status(GeminiNotice.ERROR, "Nenhuma credencial em formato válido disponível para colar.")
                else {
                    ClipboardHistory.get(context).forgetCredential(raw, clip?.description?.timestamp ?: 0L)
                    key = draft; visible = false; models = emptyList(); invalidate(); status(GeminiNotice.INFO, "Chave colada. Teste antes de salvar.")
                }
            }, enabled = idle && !unreadable, modifier = Modifier.weight(1f)) { Icon(painterResource(R.drawable.ic_clip_paste), null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Colar") }
            Button(onClick = {
                val draft = key; val target = model
                invalidate(); visible = false
                launchOperation("Consultando conexão", true) {
                    val result = client.test(draft, target)
                    testedKey = draft; testedModel = target; test = result; testedAt = System.currentTimeMillis()
                    status(GeminiNotice.SUCCESS, "Conexão estabelecida. O modelo devolveu texto; agora você pode salvar.")
                }
            }, enabled = idle && !unreadable && GeminiRules.validKey(key) && GeminiRules.validModel(model), modifier = Modifier.weight(1f)) { Text("Testar API") }
        }
        if (busy.isNotEmpty()) {
            LinearProgressIndicator(Modifier.fillMaxWidth()); Row(verticalAlignment = Alignment.CenterVertically) { Text(busy, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall); if (busy.startsWith("Consultando")) TextButton(onClick = ::cancel) { Text("Cancelar") } }
        }
        val tone = when (notice) { GeminiNotice.SUCCESS -> MaterialTheme.colorScheme.primaryContainer; GeminiNotice.ERROR -> MaterialTheme.colorScheme.errorContainer; else -> MaterialTheme.colorScheme.surfaceVariant }
        val ink = when (notice) { GeminiNotice.SUCCESS -> MaterialTheme.colorScheme.onPrimaryContainer; GeminiNotice.ERROR -> MaterialTheme.colorScheme.onErrorContainer; else -> MaterialTheme.colorScheme.onSurfaceVariant }
        Surface(color = tone, contentColor = ink, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (notice == GeminiNotice.SUCCESS) Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                Column(Modifier.weight(1f)) { Text(message, style = MaterialTheme.typography.bodySmall); test?.let { Text("${it.model} • ${it.elapsedMs} ms" + (it.tokens?.let { t -> " • $t tokens" } ?: ""), style = MaterialTheme.typography.labelSmall) } }
            }
        }
        Button(onClick = {
            val config = GeminiConfig(key, model, testedAt)
            launchOperation("Protegendo chave") { withContext(Dispatchers.IO) { store.save(config) }; saved = config; enabled = false; visible = false; status(GeminiNotice.SUCCESS, "Configuração salva com proteção Android Keystore. Ative o assistente quando desejar.") }
        }, enabled = canSave, modifier = Modifier.fillMaxWidth()) { Text("Salvar configuração") }
        saved?.let { Text("Último teste salvo: ${DateFormat.getDateTimeInstance().format(Date(it.testedAt))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_gemini_refresh, "Modelo de inteligência artificial", "Escolha o modelo e atualize a lista oficial quando precisar.")
        Text(if (model == GeminiRules.recommended) "Recomendado • econômico" else "Modelo selecionado", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
        OutlinedButton(onClick = { choose = true }, enabled = idle && models.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text(models.firstOrNull { it.id == model }?.name ?: model, Modifier.weight(1f)); Text("⌄") }
        OutlinedButton(onClick = {
            val draft = key
            launchOperation("Consultando modelos", true) {
                val result = client.models(draft); models = result
                if (result.isEmpty()) status(GeminiNotice.ERROR, "Nenhum modelo textual compatível foi retornado.")
                else {
                    if (result.none { it.id == model }) { invalidate(); model = ""; status(GeminiNotice.INFO, "O modelo anterior não está na lista. Selecione um dos disponíveis.") }
                    else status(GeminiNotice.INFO, "${result.size} modelos encontrados. A geração precisa de um teste separado.")
                    choose = true
                }
            }
        }, enabled = idle && !unreadable && GeminiRules.validKey(key), modifier = Modifier.fillMaxWidth()) { Icon(painterResource(R.drawable.ic_gemini_refresh), null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Atualizar modelos") }
        Text("Preferência por Flash-Lite estável. A disponibilidade, a cobrança e os limites dependem do seu projeto Google.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_settings_edit, "Instrução personalizada", "Defina um comando padrão curto para suas revisões personalizadas.")
        OutlinedTextField(customInstruction, { customInstruction = it.take(500) }, modifier = Modifier.fillMaxWidth(), label = { Text("Ex.: deixe o texto mais direto") }, maxLines = 3)
        Text("Instrução local opcional, usada ao escolher a ferramenta Personalizada. Não inclua dados privados.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { prefs.put(WritingRules.CUSTOM_PREF, customInstruction.trim()); status(GeminiNotice.SUCCESS, "Instrução personalizada salva.") }, modifier = Modifier.fillMaxWidth()) { Text("Salvar instrução") }
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_toolbar_settings, "Ajuda e administração", "Links rápidos para suporte, diagnóstico e privacidade.")
        GeminiSettingsLink("Como conseguir uma chave?", "Tutorial rápido no Google AI Studio", { help = true })
        HorizontalDivider()
        GeminiSettingsLink("Uso e diagnóstico", "Último teste, limites e consumo", { diagnostics = true })
        HorizontalDivider()
        GeminiSettingsLink("Privacidade", "Veja o que é enviado ao Google", { privacy = true })
        HorizontalDivider()
        TextButton(onClick = { remove = true }, enabled = idle && (saved != null || unreadable || key.isNotBlank()), modifier = Modifier.fillMaxWidth()) { Text("Remover chave", color = MaterialTheme.colorScheme.error) }
    }
    if (choose) AlertDialog(onDismissRequest = { choose = false }, title = { Text("Escolher modelo") }, text = {
        androidx.compose.foundation.lazy.LazyColumn(Modifier.heightIn(max = 340.dp)) {
            items(models.size) { i -> val item = models[i]; Row(verticalAlignment = Alignment.CenterVertically) { RadioButton(model == item.id, { if (model != item.id) { model = item.id; invalidate() }; choose = false }); Column { Text(item.name); Text(item.id, style = MaterialTheme.typography.labelSmall) } } }
        }
    }, confirmButton = { TextButton(onClick = { choose = false }) { Text("Fechar") } })
    if (help) AlertDialog(onDismissRequest = { help = false }, title = { Text("Obter chave Gemini") }, text = { Text("1. Abra o Google AI Studio e entre na sua conta.\n2. Crie uma chave API em um projeto habilitado.\n3. Copie a chave e volte aqui.\n4. Cole, teste o modelo e salve.\n\nNão compartilhe a chave. O acesso gratuito, a cobrança e os limites dependem do projeto.") }, confirmButton = { TextButton(onClick = { help = false; open("https://aistudio.google.com/apikey") }) { Text("Abrir AI Studio") } }, dismissButton = { TextButton(onClick = { help = false }) { Text("Fechar") } })
    if (diagnostics) AlertDialog(onDismissRequest = { diagnostics = false }, title = { Text("Uso e diagnóstico") }, text = { Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Modelo salvo: ${saved?.model ?: "Nenhum"}")
        Text("Último teste salvo: ${saved?.let { DateFormat.getDateTimeInstance().format(Date(it.testedAt)) } ?: "Nenhum"}")
        test?.let { Text("Teste nesta sessão: ${it.elapsedMs} ms • ${it.tokens?.let { t -> "$t tokens" } ?: "tokens não informados"}") }
        HorizontalDivider()
        Text("Consumo neste aparelho desde o último reset", fontWeight = FontWeight.SemiBold)
        Text("Tokens totais informados: ${usageTotals.total}")
        Text("Entrada: ${usageTotals.input} • Saída: ${usageTotals.output}")
        Text("Raciocínio: ${usageTotals.thoughts} • Entrada em cache do Google: ${usageTotals.cachedInput}")
        Text("Tentativas de geração: ${usageTotals.attempts} • Com total: ${usageTotals.measured}")
        Text("Sem total informado (inclui pendentes, falhas e cancelamentos): ${usageTotals.unmeasured}")
        Text("Chamadas economizadas pelo cache local: ${usageTotals.reused}")
        Text("Somente contagens informadas pela API; campos ausentes não são estimados. Os tokens em cache do Google fazem parte da entrada. Inclui testes da chave, mas não a listagem de modelos. Não representa a fatura nem o uso de outros aparelhos.", style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { diagnostics = false; resetUsage = true }) { Text("Zerar estatísticas") }
        TextButton(onClick = { open("https://aistudio.google.com/rate-limit") }) { Text("Consultar cotas") }; TextButton(onClick = { open("https://aistudio.google.com/usage") }) { Text("Consultar uso") }
    } }, confirmButton = { TextButton(onClick = { diagnostics = false }) { Text("Fechar") } })
    if (resetUsage) AlertDialog(onDismissRequest = { resetUsage = false }, title = { Text("Zerar estatísticas Gemini?") }, text = { Text("Apaga apenas os contadores deste aparelho. Não altera sua chave, a cota ou a cobrança do Google. Solicitações anteriores ao reset não serão contabilizadas quando terminarem.") }, confirmButton = { TextButton(onClick = { usage.reset(); usageTotals = usage.snapshot(); resetUsage = false }) { Text("Zerar") } }, dismissButton = { TextButton(onClick = { resetUsage = false }) { Text("Cancelar") } })
    if (privacy) AlertDialog(onDismissRequest = { privacy = false }, title = { Text("Privacidade Gemini") }, text = { Text("A chave autentica consultas, testes fixos e revisões autorizadas no endpoint oficial HTTPS. Somente a seleção ou frase atual (ou o parágrafo escolhido) e a instrução da operação são enviados ao tocar em Corrigir, Traduzir ou escolher uma ação de revisão, após a autorização inicial. Dicionário e histórico não são enviados. A reutilização opcional mantém até 16 resultados em memória, com validade de 2 minutos para consulta no mesmo campo e limite agregado de texto; nunca grava o texto em disco. Ao mudar de campo ou ocultar o teclado, os resultados são descartados. As estatísticas locais guardam somente números agregados de consumo e reutilização, com opção de zerar. A chave é protegida localmente pelo Android Keystore, mas não é invulnerável em um dispositivo comprometido. Evite copiar chaves em dispositivos compartilhados; o botão Colar remove a entrada correspondente do histórico local do Uai, mas não limpa a área de transferência do Android nem históricos de outros apps. O teste pode consumir cota ou gerar cobrança. No nível gratuito, o Google pode usar os conteúdos enviados para melhorar produtos; não envie informações pessoais ou confidenciais. No modo normal, a substituição exige confirmação. Com Correção rápida ativada, tocar em Corrigir autoriza também a substituição automática da correção gramatical, desde que o trecho não tenha mudado. Uso experimental profissional/de desenvolvimento, maiores de 18 anos.") }, confirmButton = { TextButton(onClick = { privacy = false }) { Text("Fechar") } }, dismissButton = { TextButton(onClick = { open("https://ai.google.dev/gemini-api/terms") }) { Text("Termos do Google") } })
    if (remove) AlertDialog(onDismissRequest = { remove = false }, title = { Text("Remover chave Gemini?") }, text = { Text("Apaga a configuração protegida neste aparelho e desativa a preferência de IA. A chave continua válida no Google até ser revogada por você.") }, confirmButton = { TextButton(onClick = {
        remove = false; launchOperation("Removendo chave") { withContext(Dispatchers.IO) { store.remove() }; prefs.put(WritingRules.CUSTOM_PREF, ""); customInstruction = ""; saved = null; key = ""; model = GeminiRules.recommended; enabled = false; unreadable = false; models = emptyList(); visible = false; invalidate(); status(GeminiNotice.INFO, "Credencial local removida.") }
    }) { Text("Remover") } }, dismissButton = { TextButton(onClick = { remove = false }) { Text("Cancelar") } })
}

@Composable private fun GeminiSettingsLink(title: String, subtitle: String, action: () -> Unit) {
    TextButton(onClick = action, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 6.dp)) {
        Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Medium); Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }; Text("›")
    }
}
