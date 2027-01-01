package alsistemas.uaiteclado

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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
    var learn by remember { mutableStateOf(prefs.bool("personal_learning")) }
    var threshold by remember { mutableIntStateOf(PersonalDictionaryLogic.normalizeThreshold(prefs.store.getInt(PersonalDictionaryLogic.THRESHOLD_PREF, PersonalDictionaryLogic.WORD_OBSERVATIONS))) }
    var text by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(0) }
    var confirm by remember { mutableStateOf(false) }
    var confirmAutomatic by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf<List<VocabularyTextImport.Candidate>?>(null) }
    var selectedWords by remember { mutableStateOf(emptySet<String>()) }
    val scope = rememberCoroutineScope()
    val pickContact = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null && uri.scheme == "content") {
            val value = runCatching {
                context.contentResolver.query(uri, arrayOf(ContactsContract.Data.DATA1), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
            }.getOrNull()?.let { ContactCompletion.normalizeEmail(it) ?: ContactCompletion.normalizePhone(it) }
            if (value != null) { text = value; message = "Contato selecionado. Confira e toque em Salvar." }
            else message = "Contato indisponível ou número fora do padrão celular brasileiro."
        }
    }
    var listResult by remember { mutableStateOf<PersonalDictionaryLogic.ListResult?>(null) }
    val importList = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            importing = true
            scope.launch {
                val content = withContext(Dispatchers.IO) {
                    runCatching { context.contentResolver.openInputStream(uri)?.use { LearningArchive.readText(it, VocabularyTextImport.MAX_BYTES) } }.getOrNull()
                }
                importing = false
                if (content == null) message = "TXT inválido, ilegível ou maior que 512 KiB. Nada foi salvo."
                else { listResult = dictionary.importList(content); entries = dictionary.entries(); page = 0 }
            }
        }
    }
    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            importing = true
            scope.launch {
                val candidates = withContext(Dispatchers.IO) {
                    runCatching { context.contentResolver.openInputStream(uri)?.use(VocabularyTextImport::read) }.getOrNull()
                }
                importing = false
                if (candidates == null) message = "TXT inválido, ilegível ou maior que 512 KiB. Nada foi salvo."
                else {
                    val existing = dictionary.entries().map { WordForms.canonical(it.text.lowercase(java.util.Locale.ROOT)) }.toSet()
                    val newWords = candidates.filterNot { WordForms.canonical(it.word.lowercase(java.util.Locale.ROOT)) in existing }
                    if (newWords.isEmpty()) message = "Nenhuma palavra nova elegível encontrada."
                    else { selectedWords = newWords.map { it.word }.toSet(); preview = newWords }
                }
            }
        }
    }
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
            Toggle(prefs, "personal_learning", "Aprender automaticamente", "Aprende palavras desconhecidas após repetições completas, ignorando erros reconhecidos. Ativado por padrão.") { learn = it; dictionary.clearPending() }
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
                Toggle(prefs, PersonalDictionaryLogic.RENEW_PREF, "Renovar palavras aprendidas", "Ao atingir o limite, substitui a palavra automática menos usada por uma nova confirmada. Termos fixados, abreviações intencionais e endereços são preservados.", true)
                Toggle(prefs, PersonalDictionaryLogic.ABBREVIATIONS_PREF, "Aprender siglas e abreviações", "Siglas novas em maiúsculas após cinco usos. Abreviações conhecidas só são preservadas após três escolhas explícitas de manter o original.", true) { dictionary.clearPending() }
            }
            if (learn) Toggle(prefs, "personal_addresses", "Aprender e-mails e sites", "Aprende endereços simples após duas digitações completas, sem caminhos ou parâmetros. Não salve dados sensíveis.", false) { dictionary.clearPending() }
        }
        if (enabled) Toggle(prefs, PersonalDictionaryLogic.CONTACT_RANK_PREF, "Priorizar contatos utilizados", "Conta somente a escolha explícita de e-mails ou celulares já salvos, neste aparelho. Desativado por padrão; desligar pausa novas contagens.", false)
        Text("Celulares cadastrados manualmente só aparecem no campo de telefone, após cinco dígitos. Memória local e sem sincronização. Senhas e campos que proíbem aprendizado são ignorados.", style=MaterialTheme.typography.bodySmall)
    }
    PersonalFrequencySettings(prefs)
    Panel {
        Text("Adicionar termo", fontWeight=FontWeight.SemiBold)
        OutlinedTextField(text, { if (it.length <= PersonalDictionaryLogic.MAX_TOKEN) { text = it; message = "" } else message = "Termo acima de 80 unidades de texto." }, Modifier.fillMaxWidth(), singleLine=true,
            label={ Text("Palavra, e-mail, site ou celular (DDD + 9 dígitos)") })
        Button(onClick={
            if (dictionary.add(ContactCompletion.normalizePhone(text) ?: text)) { text = ""; entries = dictionary.entries(); page = 0; message = "Salvo." }
            else message = "Termo inválido, já cadastrado ou limite atingido."
        }, enabled=text.isNotBlank(), modifier=Modifier.fillMaxWidth()) { Text("Salvar") }
        OutlinedButton(onClick={
            runCatching { pickContact.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Email.CONTENT_URI)) }
                .onFailure { message = "Seletor de e-mail indisponível. Cadastre manualmente." }
        }, modifier=Modifier.fillMaxWidth()) { Text("Escolher e-mail de um contato") }
        OutlinedButton(onClick={
            runCatching { pickContact.launch(Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)) }
                .onFailure { message = "Seletor de telefone indisponível. Cadastre manualmente." }
        }, modifier=Modifier.fillMaxWidth()) { Text("Escolher celular de um contato") }
        HorizontalDivider()
        Text("Importar lista de palavras e nomes", fontWeight=FontWeight.SemiBold)
        Text("Um item por linha, com a grafia mantida. Itens já salvos (sem diferenciar maiúsculas) são ignorados.", style=MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick={ importList.launch(arrayOf("text/plain", "application/octet-stream")) }, enabled=!importing, modifier=Modifier.fillMaxWidth()) { Text("Importar lista TXT") }
        HorizontalDivider()
        Text("Aprender vocabulário de TXT", fontWeight=FontWeight.SemiBold)
        Text("Arquivo UTF-8 de até 512 KiB. Até 100 palavras por importação. Não importa frases, números ou endereços; revise a prévia para evitar dados privados. Não apaga termos existentes.", style=MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick={ importFile.launch(arrayOf("text/plain", "application/octet-stream")) }, enabled=!importing, modifier=Modifier.fillMaxWidth()) { Text("Importar vocabulário TXT") }
        if (importing) LinearProgressIndicator(modifier=Modifier.fillMaxWidth())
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
                    Text((if (entry.manual) "Manual" else if (entry.intentional) "Abreviação confirmada" else "Aprendido") + if (PersonalDictionaryLogic.kind(entry.text) == PersonalDictionaryLogic.Kind.WORD || entry.uses > 1) " · ${entry.uses} usos" else "", style=MaterialTheme.typography.labelSmall)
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
    listResult?.let { result ->
        AlertDialog(onDismissRequest={listResult=null}, title={Text("Resumo da importação")},
            text={Column(Modifier.heightIn(max=360.dp).verticalScroll(rememberScrollState())) {
                Text("Adicionados: ${result.added}")
                Text("Ignorados por já existirem: ${result.duplicates.size}")
                result.duplicates.forEach { Text("• $it") }
                Text("Não adicionados: ${result.rejected.size}")
                result.rejected.forEach { Text("• ${it.first}: ${it.second}") }
            }},
            confirmButton={TextButton(onClick={listResult=null}) { Text("Fechar") }})
    }
    preview?.let { candidates ->
        AlertDialog(onDismissRequest={preview=null}, title={Text("Revisar vocabulário TXT")},
            text={Column {
                Text("${selectedWords.size} selecionadas. Remova termos privados ou indesejados antes de importar.")
                TextButton(onClick={selectedWords=if (selectedWords.isEmpty()) candidates.map { it.word }.toSet() else emptySet()}) { Text(if (selectedWords.isEmpty()) "Selecionar todas" else "Desmarcar todas") }
                Column(Modifier.heightIn(max=280.dp).verticalScroll(rememberScrollState())) {
                    candidates.forEach { candidate ->
                        Row(verticalAlignment=Alignment.CenterVertically) {
                            Checkbox(checked=candidate.word in selectedWords, onCheckedChange={ checked ->
                                selectedWords=if (checked) selectedWords + candidate.word else selectedWords - candidate.word
                            })
                            Text("${candidate.word} · ${candidate.count} ocorrências")
                        }
                    }
                }
            }},
            confirmButton={TextButton(enabled=selectedWords.isNotEmpty(), onClick={
                val count=dictionary.importVocabulary(candidates.filter { it.word in selectedWords })
                entries=dictionary.entries(); page=0; preview=null
                message="${count} palavras importadas. Duplicatas e termos acima do limite foram ignorados."
            }) { Text("Importar") }},
            dismissButton={TextButton(onClick={preview=null}) { Text("Cancelar") }})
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
