package com.alsistemas.uaiteclados

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text("${(progress*100).toInt()}%",style=MaterialTheme.typography.labelMedium); Text("${mb(s.bytes)} / ${mb(r.size)}",style=MaterialTheme.typography.labelMedium) }
        if(s.speed>0 && s.phase==UpdateTransfer.Phase.DOWNLOADING) Text("${mb(s.speed)}/s",style=MaterialTheme.typography.bodySmall)
    } else Text("Tamanho: ${mb(r.size)}",style=MaterialTheme.typography.bodySmall)
    if(s.message.isNotBlank()) Text(s.message,style=MaterialTheme.typography.bodySmall)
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
