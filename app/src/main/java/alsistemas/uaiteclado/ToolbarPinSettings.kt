package alsistemas.uaiteclado

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable internal fun ToolbarPinSettings(prefs: Prefs) {
    var pins by remember(prefs) { mutableStateOf(ToolPins.decode(prefs.store.getString(ToolPins.PREF, null))) }
    fun save(next: List<KeyboardToolbarState.Tool>) { pins = next; prefs.put(ToolPins.PREF, ToolPins.encode(next)) }
    Text("Atalhos fixados (${pins.size}/${ToolPins.MAX})")
    Text("Escolha e ordene os atalhos. Os demais continuam no menu.", style = MaterialTheme.typography.bodySmall)
    (pins + KeyboardToolbarState.Tool.values().filterNot { it in pins }).forEach { tool ->
        val index = pins.indexOf(tool)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = index >= 0, enabled = index >= 0 || pins.size < ToolPins.MAX,
                onCheckedChange = { on -> save(if (on) pins + tool else pins.filterNot { it == tool }) })
            Text(tool.title, Modifier.weight(1f))
            if (index >= 0) {
                TextButton(enabled = index > 0, onClick = { save(pins.toMutableList().apply { add(index - 1, removeAt(index)) }) }) { Text("↑") }
                TextButton(enabled = index < pins.lastIndex, onClick = { save(pins.toMutableList().apply { add(index + 1, removeAt(index)) }) }) { Text("↓") }
            }
        }
    }
    TextButton(onClick = { prefs.store.edit().remove(ToolPins.PREF).apply(); pins = ToolPins.decode(null) }) { Text("Restaurar atalhos padrão") }
}
