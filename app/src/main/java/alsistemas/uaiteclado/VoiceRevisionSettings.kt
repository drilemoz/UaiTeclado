package alsistemas.uaiteclado

import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

@Composable internal fun VoiceRevisionSettings(prefs: Prefs) {
    var voiceMode by remember { mutableStateOf(VoiceRevisionMode.from(prefs.store.getString(VoiceRevisionMode.PREF, null))) }
    Text("Modo de ditado", fontWeight = FontWeight.Medium)
    Text("Corrigido e Inteligente enviam apenas a frase ditada ao Gemini, automaticamente, usando sua chave e internet. Podem gerar custos. Requerem assistente habilitado e consentimento de escrita. Comandos falados não são enviados.", style = MaterialTheme.typography.bodySmall)
    Column(Modifier.selectableGroup()) {
        VoiceRevisionMode.entries.forEach { mode ->
            SettingsRadioRow(mode.label, voiceMode == mode, when (mode) {
                VoiceRevisionMode.NATURAL -> "Sem revisão Gemini (padrão)."
                VoiceRevisionMode.CORRECTED -> "Corrige a gramática e ortografia."
                VoiceRevisionMode.SMART -> "Melhora clareza e fluidez."
            }) { voiceMode = mode; prefs.put(VoiceRevisionMode.PREF, mode.name) }
        }
    }
}
