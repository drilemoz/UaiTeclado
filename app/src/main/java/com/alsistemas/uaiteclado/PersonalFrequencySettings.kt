package com.alsistemas.uaiteclado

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
    var corrections by remember(frequency) { mutableIntStateOf(frequency.correctionSize) }
    var pairs by remember(frequency) { mutableIntStateOf(frequency.contextSize) }
    var confirm by remember { mutableStateOf(false) }
    DisposableEffect(frequency, prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == PersonalFrequencyStore.KEY) size = frequency.size
            if (key == PersonalFrequencyStore.CONTEXT_COUNTS) pairs = frequency.contextSize
            if (key == PersonalFrequencyStore.CORRECTIONS) corrections = frequency.correctionSize
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    Panel {
        Text("Sugestões pessoais", fontWeight = FontWeight.SemiBold)
        Toggle(prefs, PersonalFrequencyStore.ENABLED, "Aprender frequência de palavras",
            "Prioriza palavras conhecidas que você digita ou escolhe. Desativado por padrão.", false)
        Toggle(prefs, PersonalFrequencyStore.LEARN_CORRECTIONS, "Aprender correções recorrentes",
            "Com a frequência ativa, aprende após três escolhas explícitas da mesma correção. Pode alterar a autocorreção. Opcional, desativado por padrão.", false)
        Toggle(prefs, PersonalFrequencyStore.LEARN_CONTEXT, "Aprender palavras consecutivas",
            "Com a frequência ativa, registra pares de palavras conhecidas digitadas em sequência para prever a próxima. Opcional, desativado por padrão.", false)
        Text("$pairs de ${PersonalContext.LIMIT} pares de contexto", style = MaterialTheme.typography.bodySmall)
        Text("$size de ${PersonalFrequency.LIMIT} palavras registradas", style = MaterialTheme.typography.bodySmall)
        Text("$corrections de ${LearnedCorrections.LIMIT} correções aprendidas", style = MaterialTheme.typography.bodySmall)
        LinearProgressIndicator(progress = { size.toFloat() / PersonalFrequency.LIMIT }, modifier = Modifier.fillMaxWidth())
        Text("Palavras isoladas, contagens, pares de erro/correção e, se autorizado, pares de palavras consecutivas neste aparelho. Desfazer invalida a correção aprendida. Estes três mecanismos não guardam frases completas, endereços, senhas sinalizadas, campos que proíbem aprendizado ou texto colado. A memória opcional de expressões abaixo é independente. Desativar pausa o aprendizado e as sugestões; limpar apaga os registros. Alguns apps não sinalizam dados sensíveis; evite ativar o aprendizado ao digitar informações privadas.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { confirm = true }, modifier = Modifier.fillMaxWidth()) { Text("Limpar aprendizado pessoal") }
    }
    PhraseMemorySettings(prefs)
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Limpar aprendizado pessoal?") },
        text = { Text("Apaga as contagens, pares de contexto e todas as correções aprendidas, inclusive as pendentes. Seu dicionário pessoal e as demais configurações continuam intactos.") },
        confirmButton = { TextButton(onClick = { frequency.clear(); size = 0; corrections = 0; pairs = 0; confirm = false }) { Text("Limpar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}
