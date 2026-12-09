package alsistemas.uaiteclado

import android.content.SharedPreferences
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable internal fun LearningCenter(prefs: Prefs) {
    val context = LocalContext.current
    val frequency = remember(context) { PersonalFrequencyStore.get(context) }
    val phrases = remember(context) { PhraseMemoryStore.get(context) }
    val profiles = remember(context) { AppLearningStore.get(context) }
    val dictionary = remember(context) { PersonalDictionaryStore.get(context) }
    fun counts() = listOf(frequency.size, frequency.contextSize, frequency.correctionSize, phrases.size,
        profiles.size, profiles.recordCount, dictionary.entries().size)
    var stats by remember(context) { mutableStateOf(counts()) }
    var busy by remember { mutableStateOf(false) }
    var exportConfirm by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<IntegratedLearningArchive.Data?>(null) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key in setOf(PersonalFrequencyStore.KEY, PersonalFrequencyStore.CONTEXT_COUNTS, PersonalFrequencyStore.CORRECTIONS,
                    PhraseMemoryStore.DATA, AppLearning.DATA, PersonalDictionaryStore.KEY)) stats = counts()
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        stats = counts()
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            val snapshot = IntegratedLearningArchive.Data(frequency.exportLearning(), phrases.exportData(), profiles.exportProfiles())
            busy = true
            scope.launch {
                val ok = withContext(Dispatchers.IO) { runCatching {
                    val bytes = IntegratedLearningArchive.encode(snapshot).toByteArray(Charsets.UTF_8)
                    bytes.size <= IntegratedLearningArchive.MAX_BYTES && context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(bytes); true } == true
                }.getOrDefault(false) }
                busy = false
                message = if (ok) "Backup integrado salvo." else "Não foi possível salvar o backup."
            }
        }
    }
    val restoreFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                val data = withContext(Dispatchers.IO) { runCatching { context.contentResolver.openInputStream(uri)?.use(IntegratedLearningArchive::read) }.getOrNull() }
                busy = false
                pending = data
                message = if (data == null) "Backup inválido ou incompatível. Nada foi alterado." else ""
            }
        }
    }
    Panel {
        Text("Central de inteligência", fontWeight = FontWeight.SemiBold)
        Text("Memória local • registros observados, inclusive os ainda não confirmados", style = MaterialTheme.typography.bodySmall)
        Text("Palavras: ${stats[0]} / ${PersonalFrequency.LIMIT}")
        Text("Pares de contexto: ${stats[1]} / ${PersonalContext.LIMIT}")
        Text("Correções: ${stats[2]} / ${LearnedCorrections.LIMIT}")
        Text("Expressões: ${stats[3]} / ${PhraseMemory.LIMIT}")
        Text("Perfis: ${stats[4]} / ${AppLearning.APPS} • ${stats[5]} registros")
        Text("Dicionário pessoal: ${stats[6]} / ${PersonalDictionaryLogic.MAX_ENTRIES}")
        LinearProgressIndicator(progress = { stats[0].toFloat() / PersonalFrequency.LIMIT }, modifier = Modifier.fillMaxWidth())
        Text("O backup integrado inclui frequência, contexto, correções, expressões portáveis e perfis de aplicativos. Não inclui dicionário pessoal, contatos, números nas expressões, histórico da área de transferência, toques ou configurações. Os arquivos individuais continuam disponíveis.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { exportConfirm = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Exportar backup integrado") }
        OutlinedButton(onClick = { restoreFile.launch(arrayOf("text/plain", "application/octet-stream")) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Restaurar backup integrado") }
        if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        if (message.isNotEmpty()) Text(message, style = MaterialTheme.typography.bodySmall)
    }
    if (exportConfirm) AlertDialog(onDismissRequest = { exportConfirm = false }, title = { Text("Exportar memória de aprendizado?") },
        text = { Text("Contém vocabulário, expressões e identificadores dos aplicativos aprendidos. Não é criptografado; os filtros não garantem anonimização. Escolha um destino confiável.") },
        confirmButton = { TextButton(onClick = { exportConfirm = false; export.launch("uai-inteligencia.txt") }) { Text("Escolher destino") } },
        dismissButton = { TextButton(onClick = { exportConfirm = false }) { Text("Cancelar") } })
    pending?.let { data ->
        AlertDialog(onDismissRequest = { pending = null }, title = { Text("Substituir memória de aprendizado?") },
            text = { Text("Substitui palavras frequentes, contexto, correções, expressões e perfis atuais. Correções importadas exigem novas confirmações. Dicionário pessoal e configurações não serão alterados.") },
            confirmButton = { TextButton(onClick = {
                // All sections were validated before this explicit confirmation. Restore profiles last,
                // because individual general/phrase imports intentionally clear their local counterparts.
                val ok = frequency.importLearning(data.general) && phrases.importArchive(data.phrases)
                if (ok) profiles.restoreProfiles(data.profiles)
                stats = counts(); pending = null
                message = if (ok) "Memória integrada restaurada." else "Falha ao restaurar a memória."
            }) { Text("Substituir") } }, dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancelar") } })
    }
}
