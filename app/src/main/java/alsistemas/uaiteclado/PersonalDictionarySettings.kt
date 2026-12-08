package alsistemas.uaiteclado

import android.content.SharedPreferences
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable internal fun PersonalDictionarySettings(prefs: Prefs) {
    val context = LocalContext.current
    val dictionary = remember { PersonalDictionaryStore.get(context) }
    var entries by remember { mutableStateOf(dictionary.entries()) }
    var enabled by remember { mutableStateOf(prefs.bool("personal_dictionary")) }
    var learn by remember { mutableStateOf(prefs.bool("personal_learning", false)) }
    var threshold by remember { mutableIntStateOf(PersonalDictionaryLogic.normalizeThreshold(prefs.store.getInt(PersonalDictionaryLogic.THRESHOLD_PREF, PersonalDictionaryLogic.WORD_OBSERVATIONS))) }
    var text by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(0) }
    var confirm by remember { mutableStateOf(false) }
    var confirmAutomatic by remember { mutableStateOf(false) }
    DisposableEffect(dictionary, prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == PersonalDictionaryStore.KEY) entries = dictionary.entries()
        }
        prefs.store.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.store.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    Panel {
        Toggle(prefs, "personal_dictionary", "Usar dicionário pessoal", "Sugere e protege seus termos salvos. Toque em + palavra na barra de sugestões para cadastrar uma palavra desconhecida.") { enabled = it; dictionary.clearPending() }
        if (enabled) {
            Toggle(prefs, "personal_learning", "Aprender automaticamente", "Aprende palavras desconhecidas após repetições completas, ignorando erros reconhecidos. Desativado por padrão.", false) { learn = it; dictionary.clearPending() }
            if (learn) {
                Text("Ritmo de aprendizado", fontWeight=FontWeight.SemiBold)
                PersonalDictionaryLogic.THRESHOLDS.forEach { count ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                        RadioButton(selected=threshold == count, onClick={
                            threshold=count; dictionary.clearPending(); prefs.put(PersonalDictionaryLogic.THRESHOLD_PREF, count)
                        })
                        Text(when(count) { 2 -> "Rápido · 2 repetições"; 5 -> "Cauteloso · 5 repetições"; else -> "Equilibrado · 3 repetições" })
                    }
                }
                Toggle(prefs, PersonalDictionaryLogic.RENEW_PREF, "Renovar palavras aprendidas", "Ao atingir o limite, substitui a palavra automática mais antiga por uma nova confirmada. Termos manuais e endereços são preservados.", false)
            }
            if (learn) Toggle(prefs, "personal_addresses", "Aprender e-mails e sites", "Aprende endereços simples após duas digitações completas, sem caminhos ou parâmetros. Não salve dados sensíveis.", false) { dictionary.clearPending() }
        }
        Text("Celulares cadastrados manualmente só aparecem no campo de telefone, após cinco dígitos. Memória local e sem sincronização. Senhas e campos que proíbem aprendizado são ignorados.", style=MaterialTheme.typography.bodySmall)
    }
    PersonalFrequencySettings(prefs)
    Panel {
        Text("Adicionar termo", fontWeight=FontWeight.SemiBold)
        OutlinedTextField(text, { if (it.length <= PersonalDictionaryLogic.MAX_TOKEN) { text = it; message = "" } else message = "Termo acima de 80 unidades de texto." }, Modifier.fillMaxWidth(), singleLine=true,
            label={ Text("Palavra, e-mail, site ou celular (DDD + 9 dígitos)") })
        Button(onClick={
            if (dictionary.add(text)) { text = ""; entries = dictionary.entries(); page = 0; message = "Salvo." }
            else message = "Termo inválido, já cadastrado ou limite atingido."
        }, enabled=text.isNotBlank(), modifier=Modifier.fillMaxWidth()) { Text("Salvar") }
        if (message.isNotEmpty()) Text(message, style=MaterialTheme.typography.bodySmall)
    }
    Panel {
        Text("Termos salvos · ${entries.size}/${PersonalDictionaryLogic.MAX_ENTRIES}", fontWeight=FontWeight.SemiBold)
        Text("${entries.count { it.manual }} manuais · ${entries.count { !it.manual }} aprendidos", style=MaterialTheme.typography.bodySmall)
        OutlinedTextField(search, { search = it.take(80); page = 0 }, Modifier.fillMaxWidth(), singleLine=true, label={Text("Buscar")})
        val matches = remember(entries, search) { entries.asReversed().filter { it.text.contains(search.trim(), ignoreCase=true) } }
        val last = ((matches.size - 1).coerceAtLeast(0)) / 20
        val current = page.coerceIn(0, last)
        if (matches.isEmpty()) Text("Nenhum termo encontrado.", style=MaterialTheme.typography.bodySmall)
        matches.drop(current * 20).take(20).forEach { entry ->
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(entry.text)
                    Text(if (entry.manual) "Manual" else "Aprendido", style=MaterialTheme.typography.labelSmall)
                }
                if (!entry.manual) TextButton(onClick={ dictionary.add(entry.text); entries = dictionary.entries() }) { Text("Fixar") }
                TextButton(onClick={ dictionary.remove(entry.text); entries = dictionary.entries() }) { Text("Excluir") }
            }
            HorizontalDivider()
        }
        if (last > 0) Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically, horizontalArrangement=Arrangement.SpaceBetween) {
            TextButton(onClick={page=current-1}, enabled=current>0) { Text("Anterior") }
            Text("${current+1}/${last+1}")
            TextButton(onClick={page=current+1}, enabled=current<last) { Text("Próximo") }
        }
        OutlinedButton(onClick={confirmAutomatic=true}, modifier=Modifier.fillMaxWidth(), enabled=entries.any { !it.manual }) { Text("Limpar aprendidos") }
        OutlinedButton(onClick={confirm=true}, modifier=Modifier.fillMaxWidth(), enabled=entries.isNotEmpty()) { Text("Limpar dicionário") }
    }
    if (confirmAutomatic) AlertDialog(onDismissRequest={confirmAutomatic=false}, title={Text("Limpar termos aprendidos?")},
        text={Text("Remove somente termos aprendidos automaticamente e observações temporárias. Termos manuais e fixados serão mantidos.")},
        confirmButton={TextButton(onClick={dictionary.clearAutomatic(); entries=dictionary.entries(); page=0; confirmAutomatic=false}) { Text("Limpar") }},
        dismissButton={TextButton(onClick={confirmAutomatic=false}) { Text("Cancelar") }})
    if (confirm) AlertDialog(onDismissRequest={confirm=false}, title={Text("Limpar dicionário pessoal?")},
        text={Text("Exclui todos os termos salvos e as observações temporárias. O dicionário padrão não será alterado.")},
        confirmButton={TextButton(onClick={dictionary.clear(); entries=emptyList(); page=0; confirm=false}) { Text("Limpar") }},
        dismissButton={TextButton(onClick={confirm=false}) { Text("Cancelar") }})
}
