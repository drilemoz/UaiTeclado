package alsistemas.uaiteclado

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Composable internal fun OneHandSettings(prefs: Prefs) {
    var mode by remember(prefs) { mutableStateOf(prefs.oneHandMode()) }
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == OneHandMode.PREF) mode = prefs.oneHandMode()
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OneHandMode.values().forEach { option ->
            FilterChip(selected = mode == option, onClick = {
                mode = option; prefs.put(OneHandMode.PREF, option.name)
            }, label = { Text(option.label) })
        }
    }
    Text("Esquerda e direita reduzem a largura. Flutuante permite arrastar dentro da área reservada ao teclado e ajustar a largura pelos botões. Painéis de edição e telas estreitas usam a largura completa.", style = MaterialTheme.typography.bodySmall)
}
