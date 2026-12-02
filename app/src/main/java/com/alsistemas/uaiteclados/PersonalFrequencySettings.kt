package com.alsistemas.uaiteclados

import android.content.SharedPreferences
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight

@Composable internal fun PersonalFrequencySettings(prefs: Prefs) {
    val context = LocalContext.current
    val frequency = remember(context) { PersonalFrequencyStore.get(context) }
    var size by remember(frequency) { mutableIntStateOf(frequency.size) }
    var confirm by remember { mutableStateOf(false) }
    DisposableEffect(frequency, prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == PersonalFrequencyStore.KEY) size = frequency.size
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    Panel {
        Text("Sugestões pessoais", fontWeight = FontWeight.SemiBold)
        Toggle(prefs, PersonalFrequencyStore.ENABLED, "Aprender frequência de palavras",
            "Prioriza palavras conhecidas que você digita repetidamente. Não altera a autocorreção. Desativado por padrão.", false)
        Text("$size de ${PersonalFrequency.LIMIT} palavras registradas", style = MaterialTheme.typography.bodySmall)
        LinearProgressIndicator(progress = { size.toFloat() / PersonalFrequency.LIMIT }, modifier = Modifier.fillMaxWidth())
        Text("Somente palavras isoladas e contagens, neste aparelho. Sem frases, endereços, senhas, campos que proíbem aprendizado ou texto colado. Desativar pausa o aprendizado e as sugestões; limpar apaga os registros. Alguns apps não sinalizam dados sensíveis; evite ativar o aprendizado ao digitar informações privadas.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { confirm = true }, enabled = size > 0, modifier = Modifier.fillMaxWidth()) { Text("Limpar frequência pessoal") }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Limpar frequência pessoal?") },
        text = { Text("Apaga as contagens locais. Seu dicionário pessoal e as demais configurações continuam intactos.") },
        confirmButton = { TextButton(onClick = { frequency.clear(); size = 0; confirm = false }) { Text("Limpar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}
