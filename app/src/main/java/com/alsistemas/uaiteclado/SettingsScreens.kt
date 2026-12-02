package com.alsistemas.uaiteclado

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable internal fun AppearanceSettings(prefs: Prefs, theme: String, onTheme: (String) -> Unit) {
    val context = LocalContext.current
    Panel {
        SettingsSectionHeader(R.drawable.ic_toolbar_settings, "Tema do aplicativo", "O teclado permanece branco; estas opções alteram apenas as telas internas do app.")
        listOf("auto" to "Automático", "light" to "Claro", "dark" to "Escuro").forEach { (value, name) ->
            Row(Modifier.fillMaxWidth().clickable { onTheme(value) }, verticalAlignment = Alignment.CenterVertically) {
                RadioButton(theme == value, { onTheme(value) })
                Text(name)
            }
        }
        var h by remember { mutableFloatStateOf(prefs.height().toFloat()) }
        Text("Altura das teclas: ${h.toInt()} dp")
        Slider(
            value = h,
            onValueChange = { value ->
                val old = h.toInt()
                h = value
                if (old != value.toInt()) prefs.put("height", value.toInt())
            },
            valueRange = 38f..60f
        )
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_keyboard, "Barra de ferramentas", "Atalhos acima das teclas, com ícones menores e foco em ações rápidas.")
        Toggle(prefs, "toolbar_ai", "Assistente de escrita", "Exibir o atalho do painel; configure Gemini em Inteligência artificial")
        Toggle(prefs, "toolbar_emoji", "Emojis", "Mostrar o atalho para a página de emojis")
        Toggle(prefs, "toolbar_clipboard", "Área de transferência", "Mostrar o painel ao lado dos ajustes e a colagem rápida ao lado do Gemini")
        Toggle(prefs, "toolbar_settings", "Ajustes", "Mostrar a engrenagem")
        HorizontalDivider()
        SettingsSectionHeader(R.drawable.ic_clipboard, "Histórico da área de transferência", "Opcional e local. Fixar/desafixar por gesto lateral, sem botão grande permanente.")
        Toggle(prefs, "clipboard_history", "Histórico da área de transferência", "Captura mesmo com teclado fechado enquanto Uai for o teclado padrão e seu serviço estiver ativo. Recentes em memória por até uma hora. Até 100 mil unidades de texto por item; itens antigos podem sair antes por limite de memória.", false) {
            on -> if (!on) ClipboardHistory.get(context).clear()
        }
        var confirmClear by remember { mutableStateOf(false) }
        OutlinedButton(onClick = { confirmClear = true }, modifier = Modifier.fillMaxWidth()) { Text("Limpar histórico e fixados") }
        if (confirmClear) AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Limpar histórico?") },
            text = { Text("Remove os textos guardados pelo teclado, inclusive os fixados. O conteúdo atual da área de transferência do Android não será alterado.") },
            confirmButton = { TextButton(onClick = { ClipboardHistory.get(context).clear(); confirmClear = false }) { Text("Limpar") } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancelar") } }
        )
        Preview(prefs)
    }
}

@Composable internal fun TypingSettings(prefs: Prefs, onDictionary: () -> Unit) {
    Panel {
        SettingsSectionHeader(R.drawable.ic_keyboard, "Digitação e sugestões", "O teclado tenta sugerir e corrigir sem exagerar; alguns campos do Android bloqueiam sugestões por segurança.")
        Toggle(prefs, "suggestions", "Sugestões de palavras", "Dicionário local em português; buscas compatíveis têm sugestões manuais. Alguns formulários, campos de senha ou apps podem suprimir sugestões.")
        var auto by remember { mutableStateOf(prefs.bool("autocorrect")) }
        Toggle(prefs, "autocorrect", "Correção automática", "Corrigir ao finalizar a palavra com espaço, pontuação ou Enter", onChanged = { auto = it })
        if (auto) {
            Toggle(prefs, "autocorrect_accents", "Corrigir acentuação", "Restaurar acentos em palavras confiáveis")
            Toggle(prefs, "autocorrect_spelling", "Corrigir ortografia", "Erros comuns e abreviações conforme o nível")
            var level by remember { mutableStateOf(prefs.store.getString("autocorrect_level", "balanced") ?: "balanced") }
            Text("Nível de correção", fontWeight = FontWeight.Medium)
            listOf(
                "safe" to "Conservador — regras conhecidas",
                "balanced" to "Equilibrado — acentos e erros de alta confiança",
                "strong" to "Agressivo — inclui correções aproximadas confiáveis"
            ).forEach { (value, name) ->
                Row(Modifier.fillMaxWidth().clickable { level = value; prefs.put("autocorrect_level", value) }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(level == value, { level = value; prefs.put("autocorrect_level", value) })
                    Text(name)
                }
            }
            Text("Apague imediatamente após uma autocorreção para recuperar a palavra original, quando o editor permitir.", style = MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(onClick = onDictionary, modifier = Modifier.fillMaxWidth()) { Text("Abrir dicionário pessoal") }
        Toggle(prefs, "capitalization", "Maiúsculas automáticas", "Quando solicitadas pelo campo de texto")
        Toggle(prefs, "preview", "Ampliação das teclas", "Exibir a letra ao tocar")
        Text("Toque em uma sugestão para completar a palavra. Segure uma letra para escolher acentos; toque duas vezes em Shift para ativar Caps Lock.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable internal fun SoundSettings(prefs: Prefs) {
    val context = LocalContext.current
    val view = LocalView.current
    val feedback = remember(context, prefs) { KeyboardFeedback(context, prefs) }
    var sound by remember { mutableStateOf(prefs.bool("sound", false)) }
    var vibration by remember { mutableStateOf(prefs.bool("vibration")) }
    var soundVolume by remember { mutableFloatStateOf(prefs.store.getInt("sound_volume", 55).coerceIn(0, 100).toFloat()) }
    var vibrationMode by remember { mutableStateOf(prefs.store.getString("vibration_mode", "light") ?: "light") }
    Panel {
        SettingsSectionHeader(R.drawable.ic_toolbar_settings, "Sons e vibração", "Controle a resposta tátil e o clique sonoro do teclado.")
        Toggle(prefs, "vibration", "Vibração", "Respeita as configurações do Android. Se o aparelho bloquear retorno tátil, o teclado também ficará sem vibração.") { vibration = it }
        if (vibration) {
            Text("Intensidade da vibração", fontWeight = FontWeight.Medium)
            listOf(
                "light" to "Leve",
                "normal" to "Padrão",
                "firm" to "Firme"
            ).forEach { (value, label) ->
                Row(Modifier.fillMaxWidth().clickable { vibrationMode = value; prefs.put("vibration_mode", value) }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(vibrationMode == value, { vibrationMode = value; prefs.put("vibration_mode", value) })
                    Text(label)
                }
            }
        }
        Toggle(prefs, "sound", "Som das teclas", "Usa o som do sistema. Se não tocar, verifique modo silencioso, volume do sistema e efeitos sonoros do Android.", false) { sound = it }
        if (sound) {
            Text("Volume do som das teclas: ${soundVolume.toInt()}%", fontWeight = FontWeight.Medium)
            Slider(
                value = soundVolume,
                onValueChange = {
                    soundVolume = it
                    prefs.put("sound_volume", it.toInt())
                },
                valueRange = 0f..100f
            )
        }
        OutlinedButton(
            onClick = { feedback.perform(view) },
            enabled = sound || vibration,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Testar resposta") }
        Text("Use o botão acima para testar as opções atuais. O volume vale apenas para o clique gerado pelo teclado.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable private fun PrivacyTopic(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold)
        Text(body, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable internal fun PrivacySettings() {
    Panel {
        SettingsSectionHeader(R.drawable.ic_toolbar_settings, "Privacidade e dados locais", "Resumo organizado do que o Uai Teclado guarda, do que pode enviar e do que convém evitar.")
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        PrivacyTopic("1. Digitação local", "A digitação, a autocorreção e as sugestões funcionam localmente no aparelho. O texto comum não é enviado automaticamente para serviços externos.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("2. Dicionário e aprendizado", "O dicionário pessoal pode guardar palavras, e-mails e sites cadastrados manualmente ou aprendidos, se você ativar as opções correspondentes. Há recursos separados para frequência pessoal, correções aprendidas, palavras consecutivas e memória de expressões. Todos ficam locais, podem ser desligados e podem ser limpos nos ajustes.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("3. Memória de expressões", "A memória opcional de expressões fica desativada por padrão. Quando ativada, pode registrar trechos de até oito palavras ou números curtos e suas contagens. Não usa criptografia adicional. Evite ativá-la ao escrever dados pessoais, sigilosos, senhas ou códigos.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("4. Área de transferência", "O histórico da área de transferência também é opcional e vem desativado por padrão. Quando ligado, guarda textos simples recentes por até uma hora enquanto Uai for o teclado padrão e o serviço estiver ativo. Itens fixados ficam salvos até serem removidos. Conteúdo marcado como sensível pelo Android é ignorado.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("5. Campos sensíveis", "Sugestões, aprendizado e painel são desativados em campos de senha identificados pelo Android e em campos que pedem ausência de aprendizado. Alguns aplicativos podem não marcar corretamente dados sensíveis, então não use esses recursos para senhas, códigos ou informações críticas.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("6. Internet e Gemini", "A internet é usada para verificar atualizações, baixar informações públicas e, se você configurar o Gemini, realizar testes e revisões solicitadas manualmente. Nessas ações, apenas o trecho mostrado e a instrução escolhida são enviados após sua confirmação. Dicionário e histórico da área de transferência não são enviados ao Gemini.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("7. Controle do usuário", "Você pode desligar os aprendizados opcionais, excluir termos e expressões, limpar o histórico da área de transferência e remover a chave Gemini quando quiser.")
    }
}

@Composable internal fun SettingsLeadingIcon(symbol: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
        Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
            Text(symbol, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable internal fun SettingsSectionHeader(icon: Int, title: String, subtitle: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                Icon(painterResource(icon), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
        }
        Column {
            Text(title, fontWeight = FontWeight.SemiBold)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
