package alsistemas.uaiteclado

import android.content.SharedPreferences
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable internal fun PersonalFrequencySettings(prefs: Prefs) {
    val context = LocalContext.current
    val frequency = remember(context) { PersonalFrequencyStore.get(context) }
    val appLearning = remember(context) { AppLearningStore.get(context) }
    var appCount by remember(appLearning) { mutableIntStateOf(appLearning.size) }
    var confirmAppClear by remember { mutableStateOf(false) }
    var size by remember(frequency) { mutableIntStateOf(frequency.size) }
    var corrections by remember(frequency) { mutableIntStateOf(frequency.correctionSize) }
    var pairs by remember(frequency) { mutableIntStateOf(frequency.contextSize) }
    var confirmTouchClear by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var pendingImport by remember { mutableStateOf<LearningArchive.Data?>(null) }
    var confirmExport by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val exportFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            val data = LearningArchive.encode(frequency.exportLearning())
            busy = true
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching { context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(data.toByteArray(Charsets.UTF_8)); true } ?: false }.getOrDefault(false)
                }
                busy = false
                message = if (ok) "Aprendizado exportado." else "Não foi possível gravar o arquivo."
            }
        }
    }
    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val data = withContext(Dispatchers.IO) {
                    runCatching { context.contentResolver.openInputStream(uri)?.use(LearningArchive::read) }.getOrNull()
                }
                busy = false
                pendingImport = data
                message = if (data == null) "Arquivo inválido ou incompatível. Nada foi alterado." else ""
            }
        }
    }
    DisposableEffect(frequency, prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == AppLearning.DATA) appCount = appLearning.size
            if (key == PersonalFrequencyStore.KEY) size = frequency.size
            if (key == PersonalFrequencyStore.CONTEXT_COUNTS) pairs = frequency.contextSize
            if (key == PersonalFrequencyStore.CORRECTIONS) corrections = frequency.correctionSize
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    LearningCenter(prefs)
    Panel {
        Text("Sugestões pessoais", fontWeight = FontWeight.SemiBold)
        Toggle(prefs, PersonalFrequencyStore.ENABLED, "Aprender frequência de palavras",
            "Prioriza palavras conhecidas que você digita ou escolhe. Escolhas explícitas reforçam a palavra e reduzem o peso de alternativas aprendidas do mesmo prefixo. Desativado por padrão.", false)
        Toggle(prefs, PersonalFrequencyStore.LEARN_CORRECTIONS, "Aprender correções recorrentes",
            "Após três escolhas explícitas iguais, pode corrigir automaticamente em minúsculas. Escolher o original ou desfazer elimina o aprendizado daquela correção.", false)
        Toggle(prefs, PersonalFrequencyStore.LEARN_CONTEXT, "Aprender palavras consecutivas",
            "Registra pares de palavras conhecidas e ajusta previsões após escolhas explícitas. Opcional.", false)
        Toggle(prefs, AppLearning.ENABLED, "Aprender por aplicativo",
            "Prioriza hábitos do aplicativo atual. Requer as opções de aprendizado correspondentes. Guarda o identificador do app e contagens locais, sem enviar dados. Desligar pausa, mas não apaga.", false)
        Text("$appCount de ${AppLearning.APPS} perfis locais • incluídos no backup integrado", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { confirmAppClear = true }, modifier = Modifier.fillMaxWidth()) { Text("Limpar perfis por aplicativo") }
        Toggle(prefs, AdaptiveTouch.PERSIST, "Manter aprendizado dos toques",
            "Opcional e independente do aprendizado de frequência. Guarda somente contagens de pares de teclas após escolhas explícitas; desativar pausa a persistência.", false)
        OutlinedButton(onClick = { confirmTouchClear = true }, modifier = Modifier.fillMaxWidth()) { Text("Limpar aprendizado dos toques") }
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("$pairs de ${PersonalContext.LIMIT} pares de contexto", style = MaterialTheme.typography.bodySmall)
                Text("$size de ${PersonalFrequency.LIMIT} palavras registradas", style = MaterialTheme.typography.bodySmall)
                Text("$corrections de ${LearnedCorrections.LIMIT} correções aprendidas", style = MaterialTheme.typography.bodySmall)
            }
        }
        LinearProgressIndicator(progress = { size.toFloat() / PersonalFrequency.LIMIT }, modifier = Modifier.fillMaxWidth())
        Text("Guarda palavras isoladas, contagens e pares de contexto neste aparelho. Não guarda frases completas, endereços, texto colado nem campos bloqueados. A memória de expressões abaixo é separada.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { confirmExport = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Exportar aprendizado pessoal") }
        OutlinedButton(onClick = { importFile.launch(arrayOf("text/plain", "application/octet-stream")) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Importar aprendizado pessoal") }
        Text("O arquivo inclui contagens, pares de contexto e correções, sem frases da memória de expressões, dicionário pessoal ou configurações. Não é criptografado. Escolha um local confiável.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { confirm = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Limpar aprendizado pessoal") }
        if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        if (message.isNotEmpty()) Text(message, style = MaterialTheme.typography.bodySmall)
    }
    if (confirmAppClear) AlertDialog(onDismissRequest = { confirmAppClear = false }, title = { Text("Limpar perfis por aplicativo?") },
        text = { Text("Apaga o aprendizado separado por aplicativo. A memória geral permanece.") },
        confirmButton = { TextButton(onClick = { appLearning.clear(); appCount = 0; confirmAppClear = false }) { Text("Limpar") } },
        dismissButton = { TextButton(onClick = { confirmAppClear = false }) { Text("Cancelar") } })
    if (confirmExport) AlertDialog(onDismissRequest = { confirmExport = false }, title = { Text("Exportar aprendizado?") },
        text = { Text("O arquivo contém palavras, pares e correções do seu uso. Não é criptografado; o destino escolhido pode sincronizar arquivos. O teclado não envia esses dados automaticamente.") },
        confirmButton = { TextButton(onClick = { confirmExport = false; exportFile.launch("uai-aprendizado.txt") }) { Text("Escolher destino") } },
        dismissButton = { TextButton(onClick = { confirmExport = false }) { Text("Cancelar") } })
    pendingImport?.let { data ->
        AlertDialog(onDismissRequest = { pendingImport = null }, title = { Text("Substituir aprendizado pessoal?") },
            text = { Text("Substitui as três bases de aprendizado atuais. Correções importadas precisarão de novas confirmações locais antes de corrigir automaticamente. Limpa também os perfis de palavras e pares por aplicativo. Não altera opções nem a memória de expressões.") },
            confirmButton = { TextButton(onClick = {
                val ok = frequency.importLearning(data)
                size = frequency.size; pairs = frequency.contextSize; corrections = frequency.correctionSize
                pendingImport = null
                message = if (ok) "Aprendizado importado." else "Importação rejeitada. Nada foi alterado."
            }) { Text("Substituir") } },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text("Cancelar") } })
    }
    if (confirmTouchClear) AlertDialog(onDismissRequest = { confirmTouchClear = false }, title = { Text("Limpar aprendizado dos toques?") },
        text = { Text("Apaga as contagens de teclas vizinhas, sem alterar o dicionário ou as outras opções.") },
        confirmButton = { TextButton(onClick = {
            LearningPersistence.get(context).discard(AdaptiveTouch.PROFILE)
            prefs.store.edit().remove(AdaptiveTouch.PROFILE)
                .putBoolean(AdaptiveTouch.CLEARED, !prefs.bool(AdaptiveTouch.CLEARED, false)).apply()
            confirmTouchClear = false
        }) { Text("Limpar") } }, dismissButton = { TextButton(onClick = { confirmTouchClear = false }) { Text("Cancelar") } })
    PhraseMemorySettings(prefs)
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Limpar aprendizado pessoal?") },
        text = { Text("Apaga contagens, pares de contexto, correções e perfis de palavras e pares por aplicativo. Seu dicionário pessoal e as demais configurações continuam intactos.") },
        confirmButton = { TextButton(onClick = { frequency.clear(); size = 0; corrections = 0; pairs = 0; confirm = false }) { Text("Limpar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}
