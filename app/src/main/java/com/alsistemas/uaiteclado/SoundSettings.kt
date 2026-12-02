package com.alsistemas.uaiteclado

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp

@Composable internal fun SoundSettings(prefs: Prefs) {
    val context = LocalContext.current
    val view = LocalView.current
    val feedback = remember(context, prefs) { KeyboardFeedback(context, prefs) }
    DisposableEffect(feedback) { feedback.prepare(); onDispose { feedback.release() } }
    var sound by remember { mutableStateOf(prefs.bool("sound", false)) }
    var vibration by remember { mutableStateOf(prefs.bool("vibration")) }
    var volume by remember { mutableIntStateOf(FeedbackRules.percent(prefs.store.getInt("sound_volume", FeedbackRules.DEFAULT_VOLUME))) }
    var strength by remember { mutableIntStateOf(prefs.vibrationStrength()) }
    var hapticMode by remember { mutableStateOf(prefs.hapticMode()) }
    var soundStatus by remember { mutableStateOf("") }
    var hapticStatus by remember { mutableStateOf("") }
    Panel {
        SettingsSectionHeader(R.drawable.ic_settings_vibration, "Vibração")
        Toggle(prefs, "vibration", "Vibrar ao digitar", "Respeita o retorno tátil do Android.") { vibration = it; hapticStatus = "" }
        if (vibration) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(FeedbackRules.SYSTEM_MODE to "Sistema", FeedbackRules.CUSTOM_MODE to "Ajustável").forEach { (mode, label) ->
                    FilterChip(selected = hapticMode == mode, onClick = {
                        hapticMode = mode; prefs.put("haptic_mode", mode); hapticStatus = ""
                    }, label = { Text(label) }, modifier = Modifier.weight(1f))
                }
            }
            if (hapticMode == FeedbackRules.CUSTOM_MODE) {
                FeedbackSlider("Intensidade", strength) { strength = it; prefs.put("haptic_mode", FeedbackRules.CUSTOM_MODE); prefs.put("vibration_strength", it); hapticStatus = "" }
            } else Text("Usa o toque de teclado do Android. A intensidade segue o aparelho.", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = { hapticStatus = FeedbackRules.resultMessage(feedback.haptic(view, diagnostic = true)) }, enabled = hapticMode == FeedbackRules.SYSTEM_MODE || strength > 0, modifier = Modifier.fillMaxWidth()) { Text("Testar vibração") }
            if (hapticStatus.isNotBlank()) Text(hapticStatus, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = {
                runCatching { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS)) }
                    .onFailure { hapticStatus = "Abra manualmente os ajustes de som e vibração do Android." }
            }, modifier = Modifier.fillMaxWidth()) { Text("Ajustes de som e vibração do Android") }
            Text("A força real depende do motor e do retorno tátil do sistema.", style = MaterialTheme.typography.bodySmall)
        }
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_settings_sound, "Som das teclas")
        Toggle(prefs, "sound", "Som ao digitar", "Clique curto próprio do teclado.", false) { sound = it; soundStatus = ""; if (it) feedback.prepare() }
        if (sound) {
            FeedbackSlider("Volume", volume) { volume = it; prefs.put("sound_volume", it); soundStatus = "" }
            OutlinedButton(onClick = { soundStatus = if (feedback.sound()) "Reprodução solicitada." else "Som indisponível. Confira o modo silencioso ou tente novamente." }, enabled = volume > 0, modifier = Modifier.fillMaxWidth()) { Text("Testar som") }
            if (soundStatus.isNotBlank()) Text(soundStatus, style = MaterialTheme.typography.bodySmall)
            Text("O volume do Android também influencia o clique. O modo silencioso ou vibrar é respeitado.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable private fun FeedbackSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text("$value%", style = MaterialTheme.typography.labelMedium)
    }
    Slider(value = value.toFloat(), onValueChange = { onChange(it.toInt()) }, valueRange = 0f..100f)
}
