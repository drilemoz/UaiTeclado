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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable internal fun PhraseMemorySettings(prefs: Prefs) {
    val context = LocalContext.current
    val memory = remember(context) { PhraseMemoryStore.get(context) }
    var entries by remember(memory) { mutableStateOf(memory.entries()) }
    var expanded by remember { mutableStateOf(false) }
    var visibleCount by remember { mutableIntStateOf(20) }
    var confirm by remember { mutableStateOf(false) }
    var exportConfirm by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val exportFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            val data = memory.exportArchive()
            busy = true
            scope.launch {
                val ok = withContext(Dispatchers.IO) { runCatching { context.contentResolver.openOutputStream(uri, "wt")?.use { it.write(data.toByteArray(Charsets.UTF_8)); true } ?: false }.getOrDefault(false) }
                busy = false
                message = if (ok) "Expressões exportadas." else "Falha ao exportar."
            }
        }
    }
    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            busy = true
            scope.launch {
                pending = withContext(Dispatchers.IO) { runCatching { context.contentResolver.openInputStream(uri)?.use(PhraseArchive::read) }.getOrNull() }
                busy = false
                message = if (pending == null) "Arquivo inválido. Nada foi alterado." else ""
            }
        }
    }
    DisposableEffect(memory, prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == PhraseMemoryStore.DATA) entries = memory.entries()
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    Panel {
        Text("Memória de expressões", fontWeight = FontWeight.SemiBold)
        Toggle(
            prefs,
            PhraseMemoryStore.ENABLED,
            "Aprender frases recorrentes",
            "Aprende trechos digitados e, após três repetições, sugere expressões de até 14 palavras e continuações de até oito, inclusive modelos de aparelhos.",
            false
        )
        Text("${entries.size} de ${PhraseMemory.LIMIT} sequências locais • ${entries.count { it.count >= PhraseMemory.MIN_COUNT }} prontas para sugerir", style = MaterialTheme.typography.bodySmall)
        Text("Guarda trechos locais sem criptografia adicional. Desligar pausa, mas não apaga. Não registra colagens ou campos bloqueados. Evite dados sensíveis.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) { Text(if (expanded) "Ocultar expressões" else "Consultar expressões") }
        if (expanded) {
            if (entries.isEmpty()) Text("Nenhuma expressão registrada.")
            entries.take(visibleCount).forEach { entry ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(entry.text)
                        Text("${entry.count} ocorrências", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { memory.remove(entry.text); entries = memory.entries() }) { Text("Excluir") }
                }
                HorizontalDivider()
            }
            if (entries.size > visibleCount) TextButton(onClick = { visibleCount += 20 }) { Text("Ver mais") }
        }
        OutlinedButton(onClick = { exportConfirm = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Exportar expressões") }
        OutlinedButton(onClick = { importFile.launch(arrayOf("text/plain", "application/octet-stream")) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Importar expressões") }
        if (busy) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        if (message.isNotEmpty()) Text(message)
        OutlinedButton(onClick = { confirm = true }, enabled = entries.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Limpar memória de expressões") }
    }
    if (exportConfirm) AlertDialog(onDismissRequest = { exportConfirm = false }, title = { Text("Exportar expressões?") },
        text = { Text("Inclui trechos pessoais sem criptografia. Números e marcadores de credenciais são excluídos, mas outros dados sensíveis podem permanecer. Escolha um destino confiável.") },
        confirmButton = { TextButton(onClick = { exportConfirm = false; exportFile.launch("uai-expressoes.txt") }) { Text("Escolher destino") } },
        dismissButton = { TextButton(onClick = { exportConfirm = false }) { Text("Cancelar") } })
    pending?.let { data ->
        AlertDialog(onDismissRequest = { pending = null }, title = { Text("Substituir expressões?") },
            text = { Text("Substitui a memória de expressões e limpa os perfis de expressões por aplicativo. Palavras desconhecidas ou erros editoriais não são oferecidos pelo motor. Não ativa o aprendizado nem altera outras configurações.") },
            confirmButton = { TextButton(onClick = { val ok = memory.importArchive(data); entries = memory.entries(); pending = null; message = if (ok) "Expressões importadas." else "Importação rejeitada." }) { Text("Substituir") } },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Cancelar") } })
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Limpar expressões?") },
        text = { Text("Exclui todas as sequências e contagens, inclusive as que ainda não atingiram três ocorrências. Também apaga as expressões por aplicativo. As outras formas de aprendizado permanecem.") },
        confirmButton = { TextButton(onClick = { memory.clear(); entries = emptyList(); confirm = false }) { Text("Limpar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}
