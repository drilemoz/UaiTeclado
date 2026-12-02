package com.alsistemas.uaiteclado

import android.content.SharedPreferences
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
    DisposableEffect(memory, prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == PhraseMemoryStore.DATA) entries = memory.entries()
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    Panel {
        Text("Memória de expressões", fontWeight = FontWeight.SemiBold)
        Toggle(prefs, PhraseMemoryStore.ENABLED, "Aprender frases recorrentes",
            "Opcional. Aprende trechos digitados, inclusive termos desconhecidos e números de até três dígitos. Após três repetições pode sugerir até três palavras juntas.", false)
        Text("${entries.size} de ${PhraseMemory.LIMIT} sequências locais · ${entries.count { it.count >= PhraseMemory.MIN_COUNT }} prontas para sugerir", style = MaterialTheme.typography.bodySmall)
        Text("Guarda palavras reais e contagens neste aparelho, sem criptografia adicional. Não registra texto colado, senhas sinalizadas, pesquisas ou campos bloqueados. Outros campos podem conter informações sensíveis; não ative ao escrever dados privados. Desligar pausa a coleta e as sugestões, mas não apaga registros.", style = MaterialTheme.typography.bodySmall)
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
        OutlinedButton(onClick = { confirm = true }, enabled = entries.isNotEmpty(), modifier = Modifier.fillMaxWidth()) { Text("Limpar memória de expressões") }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Limpar expressões?") },
        text = { Text("Exclui todas as sequências e contagens, inclusive as que ainda não atingiram três ocorrências. As outras formas de aprendizado permanecem.") },
        confirmButton = { TextButton(onClick = { memory.clear(); entries = emptyList(); confirm = false }) { Text("Limpar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}
