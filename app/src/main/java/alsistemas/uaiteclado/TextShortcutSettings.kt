package alsistemas.uaiteclado

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.json.JSONObject

internal fun Prefs.textShortcuts(): Map<String, String> = runCatching {
    val json = JSONObject(store.getString(TextShortcuts.KEY, "{}") ?: "{}")
    json.keys().asSequence().take(TextShortcuts.MAX).mapNotNull { k ->
        val value = json.optString(k, "")
        if (TextShortcuts.key(k) == k && TextShortcuts.validText(value)) k to value else null
    }.toMap()
}.getOrDefault(emptyMap())

@Composable internal fun TextShortcutSettings(prefs: Prefs) {
    var entries by remember(prefs) { mutableStateOf(prefs.textShortcuts()) }
    var abbreviation by remember { mutableStateOf("") }
    var phrase by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    fun save(next: Map<String, String>) {
        prefs.put(TextShortcuts.KEY, JSONObject(next).toString())
        entries = next
    }
    Panel {
        Text("Atalhos de textos · ${entries.size}/${TextShortcuts.MAX}", style=MaterialTheme.typography.titleMedium)
        Toggle(prefs, TextShortcuts.ENABLED, "Expandir abreviações", "Digite o atalho e toque em espaço em campos comuns. Ex.: bdia → Bom dia, tudo bem?", false)
        Text("Salvos localmente. Não cadastre senhas ou outros dados sensíveis.")
        OutlinedTextField(abbreviation, { abbreviation=it.take(20); message="" }, Modifier.fillMaxWidth(), singleLine=true, label={Text("Abreviação (2–20 letras/números)")})
        OutlinedTextField(phrase, { phrase=it.take(500); message="" }, Modifier.fillMaxWidth(), label={Text("Texto completo")})
        Button(onClick={
            val key=TextShortcuts.key(abbreviation)
            if (key == null || !TextShortcuts.validText(phrase)) message="Atalho inválido. Comece com uma letra; use letras sem acento e números."
            else if (key !in entries && entries.size >= TextShortcuts.MAX) message="Limite atingido."
            else { save(entries + (key to phrase)); abbreviation=""; phrase=""; message="Salvo." }
        }, modifier=Modifier.fillMaxWidth()) { Text("Salvar / atualizar") }
        if (message.isNotEmpty()) Text(message)
        entries.toSortedMap().forEach { (key, value) ->
            HorizontalDivider()
            Text(key, style=MaterialTheme.typography.titleSmall)
            Text(value, maxLines=3)
            Row {
                TextButton(onClick={ abbreviation=key; phrase=value; message="" }) { Text("Editar") }
                TextButton(onClick={ save(entries - key) }) { Text("Excluir") }
            }
        }
    }
}
