package alsistemas.uaiteclado

import android.content.SharedPreferences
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
            "Após três escolhas explícitas iguais, pode corrigir automaticamente em minúsculas. Escolher o original ou desfazer elimina o aprendizado daquela correção.", false)
        Toggle(prefs, PersonalFrequencyStore.LEARN_CONTEXT, "Aprender palavras consecutivas",
            "Registra pares de palavras conhecidas para prever a próxima. Opcional.", false)
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("$pairs de ${PersonalContext.LIMIT} pares de contexto", style = MaterialTheme.typography.bodySmall)
                Text("$size de ${PersonalFrequency.LIMIT} palavras registradas", style = MaterialTheme.typography.bodySmall)
                Text("$corrections de ${LearnedCorrections.LIMIT} correções aprendidas", style = MaterialTheme.typography.bodySmall)
            }
        }
        LinearProgressIndicator(progress = { size.toFloat() / PersonalFrequency.LIMIT }, modifier = Modifier.fillMaxWidth())
        Text("Guarda palavras isoladas, contagens e pares de contexto neste aparelho. Não guarda frases completas, endereços, texto colado nem campos bloqueados. A memória de expressões abaixo é separada.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { confirm = true }, modifier = Modifier.fillMaxWidth()) { Text("Limpar aprendizado pessoal") }
    }
    PhraseMemorySettings(prefs)
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, title = { Text("Limpar aprendizado pessoal?") },
        text = { Text("Apaga contagens, pares de contexto e correções aprendidas. Seu dicionário pessoal e as demais configurações continuam intactos.") },
        confirmButton = { TextButton(onClick = { frequency.clear(); size = 0; corrections = 0; pairs = 0; confirm = false }) { Text("Limpar") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancelar") } })
}
