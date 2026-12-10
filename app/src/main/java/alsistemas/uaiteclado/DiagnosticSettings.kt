package alsistemas.uaiteclado

import android.content.Intent
import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.text.selection.SelectionContainer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

private fun diagnosticReport(): String {
    val s = KeyboardDiagnostics.counters.snapshot()
    val window = ImeWindowDiagnostics.snapshot()
    val runtime = Runtime.getRuntime()
    val mib = 1024L * 1024L
    val used = (runtime.totalMemory() - runtime.freeMemory()) / mib
    val max = runtime.maxMemory() / mib
    val average = s.averageMs?.let { String.format(Locale("pt", "BR"), "%.1f ms", it) } ?: "sem amostras"
    fun uiLine(operation: UiDiagnosticOperation, label: String): String {
        val timing = s.ui[operation] ?: return "$label: sem amostras"
        val mean = String.format(Locale("pt", "BR"), "%.1f", timing.totalMs.toDouble() / timing.count)
        return "$label: ${timing.count} amostras, média $mean ms, máximo ${timing.maxMs} ms, >=16 ms: ${timing.slow}"
    }
    val releaseP95 = s.releaseP95?.let {
        if (it.lowerMs == it.upperMs) "${it.lowerMs} ms" else "entre ${it.lowerMs} e ${it.upperMs} ms"
    } ?: "sem amostras"
    return listOf(
        "Uai Teclado ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
        "Android API ${Build.VERSION.SDK_INT}",
        "Janelas IME mostradas: ${window[ImeWindowEvent.WINDOW_SHOWN]}; ocultadas: ${window[ImeWindowEvent.WINDOW_HIDDEN]}",
        "Raízes criadas: ${window[ImeWindowEvent.ROOT_CREATED]}; aposentadas: ${window[ImeWindowEvent.ROOT_RETIRED]}",
        "Sessões de interface iniciadas: ${window[ImeWindowEvent.INPUT_VIEW_STARTED]}; encerradas: ${window[ImeWindowEvent.INPUT_VIEW_FINISHED]}",
        "Desenhos concluídos: ${window[ImeWindowEvent.RENDER_COMPLETED]}; bloqueados enquanto oculto: ${window[ImeWindowEvent.RENDER_HIDDEN]}; agrupados: ${window[ImeWindowEvent.RENDER_COALESCED]}",
        "Heap Java/Kotlin: $used MiB usados / $max MiB de limite",
        "Sugestões processadas: ${s.samples}",
        "Tempo médio de processamento: $average",
        "Maior tempo: ${if (s.samples == 0L) "sem amostras" else "${s.maxMs} ms"}",
        "Falhas no processamento de sugestões: ${s.failures}",
        "Pesquisas de sugestões canceladas durante o cálculo: ${s.suggestionCancelled}",
        "Solicitações de inserção ao editor: ${s.editorCommits}; recusadas: ${s.editorRefused}; exceções: ${s.editorExceptions}",
        uiLine(UiDiagnosticOperation.TOUCH_RELEASE_AGE, "Soltura física até iniciar a ação da tecla"),
        "Percentil 95 da soltura até ação: $releaseP95",
        "Solturas de letras recebidas: ${s.touchCount(TouchDiagnosticEvent.RELEASE)}; aceitas: ${s.touchCount(TouchDiagnosticEvent.ACCEPTED)}; fora da área: ${s.touchCount(TouchDiagnosticEvent.OUTSIDE)}; ignoradas: ${s.touchCount(TouchDiagnosticEvent.IGNORED)}",
        "Solturas recuperadas pela tolerância adicional: ${s.touchCount(TouchDiagnosticEvent.RECOVERED)}; com indício de vizinha: ${s.touchCount(TouchDiagnosticEvent.HINT)}",
        "Gestos de letras cancelados: ${s.touchCount(TouchDiagnosticEvent.CANCELED)}; deslizamento/longa pressão (sem toque simples): ${s.touchCount(TouchDiagnosticEvent.GLIDE_OR_HOLD)}",
        uiLine(UiDiagnosticOperation.COMMIT, "Inserção: trabalho na thread principal"),
        uiLine(UiDiagnosticOperation.EDITOR_COMMIT, "Editor: chamada commitText"),
        uiLine(UiDiagnosticOperation.EDITOR_SELECTION_READ, "Editor: leitura da seleção"),
        uiLine(UiDiagnosticOperation.EDITOR_BEFORE_READ, "Editor: leitura antes do cursor"),
        uiLine(UiDiagnosticOperation.EDITOR_AFTER_READ, "Editor: leitura após o cursor"),
        uiLine(UiDiagnosticOperation.SNAPSHOT, "Leitura e análise do editor: thread principal"),
        uiLine(UiDiagnosticOperation.ERASE, "Apagar: thread principal"),
        uiLine(UiDiagnosticOperation.ENTER_ACTION, "Enter: ação do editor"),
        uiLine(UiDiagnosticOperation.HISTORY_CAPTURE, "Histórico local: captura do editor"),
        uiLine(UiDiagnosticOperation.CAPITALIZATION, "Capitalização: consulta ao editor"),
        uiLine(UiDiagnosticOperation.SUGGESTION_QUEUE, "Sugestões: espera da solicitação até iniciar cálculo"),
        uiLine(UiDiagnosticOperation.SUGGESTION_DELIVERY, "Sugestões: espera do resultado atual até callback na UI"),
        uiLine(UiDiagnosticOperation.SUGGESTION_RENDER, "Barra de sugestões: atualização de views"),
        uiLine(UiDiagnosticOperation.SELECTION_UPDATE, "Cursor: processamento da notificação de seleção"),
        uiLine(UiDiagnosticOperation.KEY_FEEDBACK, "Teclas: solicitação de som e vibração"),
        uiLine(UiDiagnosticOperation.KEY_PREVIEW_SHOW, "Prévia da tecla: solicitação de abertura"),
        uiLine(UiDiagnosticOperation.KEY_PREVIEW_DISMISS, "Prévia da tecla: solicitação de fechamento"),
        uiLine(UiDiagnosticOperation.LEARNING_ENCODE, "Aprendizado: serialização local"),
        uiLine(UiDiagnosticOperation.LEARNING_PUBLISH, "Aprendizado: publicação das preferências (não inclui gravação em disco)"),
        "Falhas notificadas no carregamento de dicionários: ${s.lexiconFailures}",
        "Capturas salvas: ${s.captureSuccess}",
        "Falhas ao gerar ou salvar captura: ${s.captureFailures}",
        "Pedidos de captura recusados: ${s.captureDenied}",
        "Pedidos descartados ou expirados antes de desenhar: ${s.captureDiscarded}",
        "Sessões de voz iniciadas: ${s.voiceCount(VoiceDiagnosticEvent.SESSION)}",
        "Erros notificados pelo reconhecedor: ${s.voiceCount(VoiceDiagnosticEvent.RECOGNIZER_ERROR)}",
        "Reconexões de voz solicitadas: ${s.voiceCount(VoiceDiagnosticEvent.RETRY)}",
        "Alternativas ao reconhecimento local: ${s.voiceCount(VoiceDiagnosticEvent.FALLBACK)}",
        "Expirações de reconhecimento: ${s.voiceCount(VoiceDiagnosticEvent.REQUEST_TIMEOUT)}",
        "Expirações do limite de sessão: ${s.voiceCount(VoiceDiagnosticEvent.SESSION_TIMEOUT)}",
        "Expirações ao parar: ${s.voiceCount(VoiceDiagnosticEvent.STOP_TIMEOUT)}",
        "Frases parciais recuperadas e aceitas: ${s.voiceCount(VoiceDiagnosticEvent.PARTIAL_RECOVERED)}",
        "Falhas finais de voz: ${s.voiceCount(VoiceDiagnosticEvent.FAILURE)}"
    ).joinToString("\n")
}

@Composable internal fun DiagnosticSettings() {
    val context = LocalContext.current
    var report by remember { mutableStateOf(diagnosticReport()) }
    var shareError by remember { mutableStateOf(false) }
    var errors by remember { mutableStateOf("Carregando registros…") }
    var busy by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    var clearConfirm by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    suspend fun collectErrors(): String = withContext(Dispatchers.IO) { CrashDiagnostics.report(context.applicationContext) }
    fun share(text: String, title: String) {
        shareError = runCatching {
            context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }, title))
        }.isFailure
    }
    LaunchedEffect(Unit) {
        busy = true
        try { errors = collectErrors() } finally { busy = false }
    }
    if (clearConfirm) AlertDialog(
        onDismissRequest = { clearConfirm = false },
        title = { Text("Apagar registros locais?") },
        text = { Text("Apaga as etapas e falhas guardadas pelo Uai Teclado. O histórico do Android continua disponível e não pode ser apagado aqui.") },
        confirmButton = { TextButton(onClick = {
            clearConfirm = false
            busy = true
            scope.launch {
                try {
                    val cleared = withContext(Dispatchers.IO) { CrashDiagnostics.clearLocal() }
                    errors = collectErrors()
                    notice = if (cleared) "Registros locais apagados." else "Não foi possível apagar todos os registros locais."
                } finally { busy = false }
            }
        }) { Text("Apagar") } },
        dismissButton = { TextButton(onClick = { clearConfirm = false }) { Text("Cancelar") } }
    )
    Panel {
        SettingsSectionHeader(R.drawable.ic_settings_info, "Coletor de erros",
            "Ativo automaticamente, inclusive quando o teclado fecha. Registra etapas, tipos de exceções e pilhas sem mensagens. Consulta também os encerramentos do Android 11 ou superior.")
        Text("Os registros ficam no armazenamento privado, com tamanho limitado. Não são enviados automaticamente; não incluem texto do editor, mensagens de exceções, áudio ou conteúdo da área de transferência.", style = MaterialTheme.typography.bodySmall)
        Button(enabled = !busy, onClick = {
            busy = true; expanded = true; notice = ""
            scope.launch { try { errors = collectErrors() } finally { busy = false } }
        }, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Coletando…" else "Recolher erros") }
        OutlinedButton(enabled = !busy, onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
            Text(if (expanded) "Ocultar registros" else "Ver registros")
        }
        if (expanded) SelectionContainer { Text(errors, style = MaterialTheme.typography.bodySmall) }
        OutlinedButton(enabled = !busy, onClick = {
            busy = true
            scope.launch {
                try {
                    errors = collectErrors()
                    val copied = runCatching {
                        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: error("clipboard")
                        clipboard.setPrimaryClip(ClipData.newPlainText("Erros do Uai Teclado", errors))
                    }.isSuccess
                    notice = if (copied) "Relatório copiado." else "Não foi possível copiar o relatório."
                } finally { busy = false }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Copiar erros") }
        OutlinedButton(enabled = !busy, onClick = {
            busy = true
            scope.launch { try { errors = collectErrors(); share(errors, "Compartilhar erros") } finally { busy = false } }
        }, modifier = Modifier.fillMaxWidth()) { Text("Compartilhar erros") }
        TextButton(enabled = !busy, onClick = { clearConfirm = true }, modifier = Modifier.fillMaxWidth()) { Text("Apagar registros locais") }
        if (notice.isNotBlank()) Text(notice, style = MaterialTheme.typography.bodySmall)
        if (shareError) Text("Não foi possível abrir o compartilhamento.")
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_settings_info, "Diagnóstico e desempenho",
            "Contadores locais do processo atual. Nenhum texto digitado, áudio, credencial ou nome de aplicativo é registrado.")
        Text(report, style = MaterialTheme.typography.bodyMedium)
        Text("Os tempos separam cálculo de sugestões no executor, inserção e leitura/análise do editor na thread principal. A idade da soltura usa o relógio uptime do Android e inclui a espera e o tratamento anterior à ação; não inclui o tempo com o dedo pressionado. A contagem de inserções mede chamadas ao editor, não caracteres exibidos. Cancelamentos cooperativos não são falhas. A fila de sugestões mede apenas solicitações que começam o cálculo; a entrega mede resultados ainda atuais no worker, não garante renderização. Não inclui a janela de agrupamento. O percentil 95 da soltura usa contadores agregados de 0 a 64 ms e um intervalo a partir de 65 ms; não guarda eventos individuais. São durações internas, não a latência completa do toque até a tela; operações de 16 ms ou mais são destacadas. Campos privados não geram amostras de inserção ou leitura. O heap não representa toda a RAM do aplicativo. Os contadores são zerados quando o processo termina. Operações iniciadas antes de zerar não entram no novo relatório. Os eventos de voz são agregados por sessão; uma sessão pode ter vários erros e reconexões. Pedidos sem novo desenho expiram após dois segundos e são contabilizados como descartados.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = { report = diagnosticReport() }, modifier = Modifier.fillMaxWidth()) { Text("Atualizar diagnóstico") }
        OutlinedButton(onClick = { KeyboardDiagnostics.counters.reset(); ImeWindowDiagnostics.reset(); report = diagnosticReport() }, modifier = Modifier.fillMaxWidth()) { Text("Zerar contadores") }
        Button(enabled = !busy, onClick = {
            busy = true
            scope.launch {
                try {
                    report = diagnosticReport()
                    errors = collectErrors()
                    share("$report\n\n$errors", "Compartilhar diagnóstico completo")
                } finally { busy = false }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Compartilhar diagnóstico completo") }
    }
}
