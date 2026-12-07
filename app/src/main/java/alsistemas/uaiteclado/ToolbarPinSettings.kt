package alsistemas.uaiteclado

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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
                TextButton(enabled = index > 0, onClick = { save(ToolPins.move(pins, index, -1)) }) { Text("↑") }
                TextButton(enabled = index < pins.lastIndex, onClick = { save(ToolPins.move(pins, index, 1)) }) { Text("↓") }
            }
        }
    }
    TextButton(onClick = { prefs.store.edit().remove(ToolPins.PREF).apply(); pins = ToolPins.decode(null) }) { Text("Restaurar atalhos padrão") }
    HorizontalDivider()
    ToolbarMenuSettings(prefs, pins)
}

@Composable private fun ToolbarMenuSettings(prefs: Prefs, pins: List<KeyboardToolbarState.Tool>) {
    var order by remember(prefs) { mutableStateOf(ToolPins.decodeMenu(prefs.store.getString(ToolPins.MENU_PREF, null))) }
    var prioritize by remember(prefs) { mutableStateOf(prefs.bool(ToolPins.MENU_UNPINNED_FIRST_PREF, false)) }
    var editing by remember(prefs) { mutableStateOf(false) }
    fun save(next: List<KeyboardToolbarState.Tool>) { order = next; prefs.put(ToolPins.MENU_PREF, ToolPins.encodeMenu(next)) }
    Text("Menu expandido", style = MaterialTheme.typography.titleSmall)
    Text("Fechar e Captura permanecem no início. Organizar continua antes da lista, quando Ajustes está ativado.", style = MaterialTheme.typography.bodySmall)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text("Priorizar ferramentas não fixadas", Modifier.weight(1f))
        Switch(checked = prioritize, onCheckedChange = { prioritize = it; prefs.put(ToolPins.MENU_UNPINNED_FIRST_PREF, it) })
    }
    val displayOrder = if (prioritize) order.filterNot { it in pins } + order.filter { it in pins } else order
    Text("Ordem configurada: " + displayOrder.joinToString(" · ") { it.title }, style = MaterialTheme.typography.bodySmall)
    Text("Ferramentas desativadas ou indisponíveis no campo são omitidas sem perder sua posição.", style = MaterialTheme.typography.bodySmall)
    OutlinedButton(onClick = { editing = !editing }, modifier = Modifier.fillMaxWidth()) { Text(if (editing) "Concluir organização" else "Ordenar ferramentas do menu") }
    if (editing) {
        if (prioritize) Text("As setas alteram a ordem base; os não fixados aparecem primeiro.", style = MaterialTheme.typography.bodySmall)
        order.forEachIndexed { index, tool ->
            key(tool) {
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${index + 1}. ${tool.title}", Modifier.weight(1f))
                    TextButton(enabled = index > 0, onClick = { save(ToolPins.move(order, index, -1)) }) { Text("↑") }
                    TextButton(enabled = index < order.lastIndex, onClick = { save(ToolPins.move(order, index, 1)) }) { Text("↓") }
                }
            }
        }
    }
    TextButton(onClick = {
        prefs.store.edit().remove(ToolPins.MENU_PREF).remove(ToolPins.MENU_UNPINNED_FIRST_PREF).apply()
        order = ToolPins.decodeMenu(null); prioritize = false
    }) { Text("Restaurar ordem do menu") }
}
