package alsistemas.uaiteclado

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import alsistemas.core.WideDialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable internal fun TransferDetails(r: Updates.Release, state: UpdateTransfer.State) {
    val s = if(state.release?.let { TransferRules.sameAsset(it.version, it.url, it.size, it.digest, r.version, r.url, r.size, r.digest) } == true) state else UpdateTransfer.State()
    val active = s.phase != UpdateTransfer.Phase.IDLE
    val progress = (s.bytes.toDouble()/r.size).coerceIn(0.0,1.0).toFloat()
    val title = when(s.phase) {
        UpdateTransfer.Phase.IDLE -> "Pronto para baixar"
        UpdateTransfer.Phase.DOWNLOADING -> "Baixando atualização…"
        UpdateTransfer.Phase.PAUSING -> "Pausando…"
        UpdateTransfer.Phase.PAUSED -> "Download pausado"
        UpdateTransfer.Phase.VERIFYING -> "Verificando integridade…"
        UpdateTransfer.Phase.READY -> "APK pronto para instalar"
        UpdateTransfer.Phase.ERROR -> "Não foi possível concluir"
    }
    Text(title,fontWeight=FontWeight.Medium, color=if(s.phase==UpdateTransfer.Phase.ERROR) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
    if(active) {
        if(s.phase==UpdateTransfer.Phase.VERIFYING) LinearProgressIndicator(modifier=Modifier.fillMaxWidth())
        else LinearProgressIndicator(progress={progress},modifier=Modifier.fillMaxWidth())
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) {
            Text("${(progress*100).toInt()}%", style=MaterialTheme.typography.titleMedium, fontWeight=FontWeight.SemiBold)
            Column(horizontalAlignment=Alignment.End) {
                Text("${mb(s.bytes)} / ${mb(r.size)}",style=MaterialTheme.typography.labelMedium)
                if(s.speed>0 && s.phase==UpdateTransfer.Phase.DOWNLOADING) Text("${mb(s.speed)}/s",style=MaterialTheme.typography.bodySmall)
            }
        }
    } else Text("Tamanho: ${mb(r.size)}",style=MaterialTheme.typography.bodySmall)
    val message = if (state.release == null && state.phase == UpdateTransfer.Phase.ERROR) state.message else s.message
    if(message.isNotBlank()) Text(message,style=MaterialTheme.typography.bodySmall)
}
private fun mb(bytes: Long): String = String.format(java.util.Locale("pt","BR"),"%.1f MB",bytes/1048576.0)
@Composable internal fun TransferButtons(r: Updates.Release, state: UpdateTransfer.State, transfer: UpdateTransfer, context: android.content.Context) {
    val phase = if(state.release?.let { TransferRules.sameAsset(it.version, it.url, it.size, it.digest, r.version, r.url, r.size, r.digest) } == true) state.phase else UpdateTransfer.Phase.IDLE
    when(phase) {
        UpdateTransfer.Phase.IDLE -> Button(onClick={transfer.start(r)},modifier=Modifier.fillMaxWidth()) { Text("Baixar atualização") }
        UpdateTransfer.Phase.DOWNLOADING -> OutlinedButton(onClick={transfer.pause()},modifier=Modifier.fillMaxWidth()) { Text("Pausar download") }
        UpdateTransfer.Phase.PAUSED, UpdateTransfer.Phase.ERROR -> Button(onClick={transfer.start(r)},modifier=Modifier.fillMaxWidth()) { Text("Retomar download") }
        UpdateTransfer.Phase.READY -> Button(onClick={transfer.install(context)},modifier=Modifier.fillMaxWidth()) { Text("Instalar atualização") }
        UpdateTransfer.Phase.PAUSING, UpdateTransfer.Phase.VERIFYING -> Unit
    }
}

@Composable internal fun UpdateDialog(r: Updates.Release, state: UpdateTransfer.State, transfer: UpdateTransfer,
    context: android.content.Context, onDismiss: () -> Unit, onUpdates: () -> Unit, onCancel: () -> Unit) {
    val matching = state.release?.let { TransferRules.sameAsset(it.version, it.url, it.size, it.digest, r.version, r.url, r.size, r.digest) } == true
    val phase = if (matching) state.phase else UpdateTransfer.Phase.IDLE
    var expanded by remember(r.version) { mutableStateOf(false) }
    var confirmCancel by remember(r.version) { mutableStateOf(false) }
    val notes = remember(r.version, r.notes) { r.notes.lineSequence().map { it.trim().removePrefix("## ").removePrefix("# ").replace("**", "") }
        .filter { it.isNotBlank() && it != r.version && it != "v${r.version}" }.map { it.removePrefix("- ").removePrefix("• ") }.toList() }
    WideDialog("Nova atualização", onDismiss, actions = {
        if (confirmCancel) {
            Text("Excluir o download e desativar o download automático?", style = MaterialTheme.typography.bodyMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { confirmCancel = false }, modifier = Modifier.weight(1f)) { Text("Voltar") }
                Button(onClick = { confirmCancel = false; onCancel() }, modifier = Modifier.weight(1f)) { Text("Excluir") }
            }
        } else {
            TransferButtons(r, state, transfer, context)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onUpdates) { Text("Atualizações") }
                TextButton(onClick = onDismiss) { Text(if (phase == UpdateTransfer.Phase.DOWNLOADING || phase == UpdateTransfer.Phase.VERIFYING) "Ocultar" else "Mais tarde") }
            }
            if (phase in listOf(UpdateTransfer.Phase.DOWNLOADING, UpdateTransfer.Phase.PAUSED, UpdateTransfer.Phase.ERROR, UpdateTransfer.Phase.READY))
                TextButton(onClick = { confirmCancel = true }, modifier = Modifier.fillMaxWidth()) { Text("Cancelar download", color = MaterialTheme.colorScheme.error) }
        }
    }) {
        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${BuildConfig.VERSION_NAME} → ${r.version}", fontWeight = FontWeight.SemiBold)
                Text("${mb(r.size)} • ${if ("-beta." in r.version) "Beta" else if ("-alpha." in r.version) "Alpha" else "Release"}", style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("Novidades", fontWeight = FontWeight.Medium)
        if (notes.isEmpty()) Text("Notas da versão indisponíveis.", style = MaterialTheme.typography.bodySmall)
        else (if (expanded) notes else notes.take(4)).forEach { line -> Text("• ${if (expanded) line else line.take(240)}${if (!expanded && line.length > 240) "…" else ""}", style = MaterialTheme.typography.bodySmall) }
        if (notes.size > 4 || notes.any { it.length > 240 }) TextButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Ver menos" else "Ver todas as novidades") }
        HorizontalDivider()
        TransferDetails(r, state)
        Text("O APK é verificado antes da instalação.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
