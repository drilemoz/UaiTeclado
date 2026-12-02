package com.alsistemas.uaiteclado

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
    var soundStatus by remember { mutableStateOf("") }
    var hapticStatus by remember { mutableStateOf("") }
    Panel {
        SettingsSectionHeader(R.drawable.ic_settings_vibration, "Vibração")
        Toggle(prefs, "vibration", "Vibrar ao digitar", "Respeita o retorno tátil do Android.") { vibration = it; hapticStatus = "" }
        if (vibration) {
            FeedbackSlider("Intensidade", strength) { strength = it; prefs.put("vibration_strength", it); hapticStatus = "" }
            OutlinedButton(onClick = { hapticStatus = if (feedback.haptic(view)) "Pulso solicitado." else "Sem retorno: confira a vibração do Android." }, enabled = strength > 0, modifier = Modifier.fillMaxWidth()) { Text("Testar vibração") }
            if (hapticStatus.isNotBlank()) Text(hapticStatus, style = MaterialTheme.typography.bodySmall)
            Text("A força real depende do motor do aparelho.", style = MaterialTheme.typography.bodySmall)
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
