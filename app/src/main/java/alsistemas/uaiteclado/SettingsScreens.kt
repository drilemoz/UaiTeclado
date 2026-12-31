package alsistemas.uaiteclado

import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable internal fun AppearanceSettings(prefs: Prefs, theme: String, onTheme: (String) -> Unit) {
    val context = LocalContext.current
    Panel {
        SettingsSectionHeader(R.drawable.ic_toolbar_settings, "Tema do aplicativo", "Estas opções alteram apenas as telas internas do aplicativo.")
        AppThemeChoiceRow(selected = theme, onSelect = onTheme)
        HorizontalDivider()
        SettingsSectionHeader(R.drawable.ic_settings_keyboard, "Tema do teclado", "Escolha a aparência das teclas, independente do tema do aplicativo.")
        var keyboardTheme by remember(prefs) { mutableStateOf(prefs.keyboardTheme()) }
        KeyboardThemeCardGrid(selected = keyboardTheme) { value ->
            keyboardTheme = value
            prefs.put(KeyboardPaletteDefaults.PREF, value)
        }
        var h by remember { mutableFloatStateOf(prefs.height().toFloat()) }
        var fontSize by remember { mutableFloatStateOf(prefs.keyTextSize().toFloat()) }
        Text("Altura das teclas: ${h.toInt()} dp")
        Slider(
            value = h,
            onValueChange = { value ->
                val old = h.toInt()
                h = value
                if (old != value.toInt()) prefs.put("height", value.toInt())
            },
            valueRange = KeyboardGeometry.MIN_KEY_HEIGHT.toFloat()..KeyboardGeometry.MAX_KEY_HEIGHT.toFloat()
        )
        Text("Tamanho das letras: ${fontSize.toInt()} sp")
        Slider(value = fontSize, onValueChange = { value ->
            val old = fontSize.toInt(); fontSize = value
            if (old != value.toInt()) prefs.put("key_text_size", value.toInt())
        }, valueRange = KeyboardGeometry.MIN_KEY_TEXT.toFloat()..KeyboardGeometry.MAX_KEY_TEXT.toFloat())
        var radius by remember(prefs) { mutableFloatStateOf(prefs.keyRadius().toFloat()) }
        Text("Arredondamento das teclas: ${radius.toInt()} dp")
        Slider(value = radius, onValueChange = { value ->
            val old = radius.toInt(); radius = value
            if (old != value.toInt()) prefs.put(KeyboardGeometry.KEY_RADIUS_PREF, value.toInt())
        }, valueRange = 0f..16f, steps = 15)
        var insetX by remember(prefs) { mutableFloatStateOf(prefs.keyInsetX().toFloat()) }
        var insetY by remember(prefs) { mutableFloatStateOf(prefs.keyInsetY().toFloat()) }
        Text("Espaçamento horizontal: ${insetX.toInt() * 2} dp")
        Slider(value = insetX, onValueChange = { value ->
            val next = kotlin.math.round(value).toInt(); val old = insetX.toInt(); insetX = next.toFloat()
            if (next != old) prefs.put(KeyboardGeometry.KEY_INSET_X_PREF, next)
        }, valueRange = 0f..KeyboardGeometry.MAX_KEY_INSET_X.toFloat(), steps = KeyboardGeometry.MAX_KEY_INSET_X - 1)
        Text("Espaçamento vertical: ${insetY.toInt() * 2} dp")
        Slider(value = insetY, onValueChange = { value ->
            val next = kotlin.math.round(value).toInt(); val old = insetY.toInt(); insetY = next.toFloat()
            if (next != old) prefs.put(KeyboardGeometry.KEY_INSET_Y_PREF, next)
        }, valueRange = 0f..KeyboardGeometry.MAX_KEY_INSET_Y.toFloat(), steps = KeyboardGeometry.MAX_KEY_INSET_Y - 1)
        Text("Os espaços são visuais: a área de toque e a altura total permanecem iguais.", style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = {
            prefs.resetKeyDimensions()
            insetX = prefs.keyInsetX().toFloat(); insetY = prefs.keyInsetY().toFloat()
            radius = prefs.keyRadius().toFloat()
            h = prefs.height().toFloat(); fontSize = prefs.keyTextSize().toFloat()
        }, modifier = Modifier.align(Alignment.End)) { Text("Restaurar tamanhos padrão") }
        HorizontalDivider()
        Text("Posição do teclado", fontWeight = FontWeight.Medium)
        OneHandSettings(prefs)
        Text("Prévia do teclado (largura completa)", fontWeight = FontWeight.Medium)
        Preview(prefs)
    }
    Panel {
        SettingsSectionHeader(R.drawable.ic_settings_keyboard, "Barra de ferramentas", "Atalhos com ícones maiores acima das teclas.")
        Toggle(prefs, "toolbar_voice", "Ditado por voz", "Microfone em campos de texto, inclusive busca e endereço, exceto senha e anônimos; o serviço de fala do Android pode usar internet.")
        Toggle(prefs, "voice_punctuation", "Pontuação no ditado", "Remove sinais de frase quando desligada, preservando separadores numéricos. Também pode ser alternada no painel de voz.")
        Toggle(prefs, "voice_commands", "Comandos de voz", "Diga comando vírgula, comando nova linha, comando apagar última palavra, comando apagar frase, comando desfazer ou comando enviar. Insere ao terminar cada frase.", default = false)
        Toggle(prefs, "voice_prefer_online", "Preferir voz online", "Usa o serviço de voz padrão, que pode enviar o áudio pela internet e reconhecer melhor. Desligado, usa o reconhecimento no aparelho quando existir.", default = false)
        VoiceRevisionSettings(prefs)
        ToolbarPinSettings(prefs)
        Toggle(prefs, "toolbar_ai", "Assistente de escrita", "Exibir Traduzir, Melhorar e Corrigir; configure Gemini em Inteligência artificial")
        Toggle(prefs, KeyboardGeometry.TOOL_LABELS_PREF, "Nomes dos atalhos", "Mostrar os nomes abaixo dos ícones; desative para usar somente ícones", false)
        Toggle(prefs, "toolbar_emoji", "Emojis", "Mostrar o painel pesquisável de emojis")
        Toggle(prefs, "emoji_quick", "Linha rápida de emojis", "Mostrar favoritos e mais usados acima das letras", false)
        Toggle(prefs, "emoji_context", "Sugestões de emojis por contexto", "Na linha rápida, usa palavras da sugestão local; não envia dados. Requer sugestões de digitação ativadas.", false)
        Toggle(prefs, "emoji_history", "Personalizar emojis", "Recentes, frequentes e favoritos armazenados só no aparelho", true) { on -> if (!on) EmojiStore(context).clear() }
        TextButton(onClick = { EmojiStore(context).clear() }, modifier = Modifier.fillMaxWidth()) { Text("Limpar recentes, frequentes e favoritos") }
        Toggle(prefs, "toolbar_clipboard", "Área de transferência", "Mostrar o painel de histórico e a colagem rápida à direita")
        Toggle(prefs, "toolbar_settings", "Ajustes", "Mostrar ajustes no menu, nos símbolos e ao segurar a vírgula")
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
    }
}

@Composable internal fun TypingSettings(prefs: Prefs, onDictionary: () -> Unit) {
    var defaultsRevision by remember(prefs) { mutableIntStateOf(0) }
    key(defaultsRevision) {
    Panel {
        SettingsSectionHeader(R.drawable.ic_settings_keyboard, "Digitação e sugestões", "O teclado tenta sugerir e corrigir sem exagerar; alguns campos do Android bloqueiam sugestões por segurança.")
        OutlinedButton(onClick = { prefs.applyWritingDefaults(); defaultsRevision++ }, modifier = Modifier.fillMaxWidth()) {
            Text("Ativar recursos recomendados")
        }
        Text("Ativa as ajudas de escrita e aprendizado local no nível equilibrado, sem mudar a aparência, histórico de clipboard ou uso de IA.", style = MaterialTheme.typography.bodySmall)
        Text("Sensibilidade e digitação rápida", fontWeight = FontWeight.SemiBold)
        var sensitivity by remember(prefs) { mutableFloatStateOf(prefs.touchSensitivity().toFloat()) }
        Text("Tolerância ao toque: ${sensitivity.toInt()}%")
        Slider(value = sensitivity, onValueChange = { value -> sensitivity = value },
            onValueChangeFinished = { prefs.put(TypingTouchPolicy.SENSITIVITY, sensitivity.toInt()) }, valueRange = 0f..100f, steps = 19)
        Text("Maior tolerância a pequenos movimentos após tocar uma letra, sem aumentar as teclas visuais. Zero mantém a tolerância padrão do Android.", style = MaterialTheme.typography.bodySmall)
        Toggle(prefs, TypingTouchPolicy.ADAPTIVE, "Área de toque adaptativa", "Considera letras vizinhas próximas das bordas em campos de texto comuns.")
        Toggle(prefs, TypingTouchPolicy.FAST, "Priorizar digitação rápida", "Evita abrir a prévia ampliada durante sequências rápidas de toques; mantém os acentos ao segurar.")
        Toggle(prefs, TypingTouchPolicy.COMPENSATE, "Compensar erros de teclas vizinhas", "Com autocorreção ativa no nível equilibrado ou agressivo, corrige ao finalizar uma palavra quando houver evidência forte e uma alternativa confiável. Apagar desfaz.")
        Toggle(prefs, AdaptiveTouch.PERSIST, "Aprender com meus erros de digitação", "Guarda apenas contagens locais de pares de letras após escolhas explícitas de sugestões. Não guarda coordenadas ou palavras completas. Pode limpar em Sugestões pessoais.")
        HorizontalDivider()
        Toggle(prefs, "suggestions", "Sugestões de palavras", "Dicionário local em português; buscas compatíveis têm sugestões manuais. Alguns formulários, campos de senha ou apps podem suprimir sugestões.")
        Toggle(prefs, GlideWords.PREF, "Digitação por deslizamento (experimental)", "Deslize entre letras para escrever uma palavra do vocabulário local, com trilha visual na cor do tema. Tolera uma letra intermediária extra quando há uma única palavra compatível. Trajetos ambíguos aproximados não inserem texto.", default = false)
        Toggle(prefs, EditHistory.PREF, "Histórico de edição local (experimental)", "Desfazer e refazer até 20 alterações em campos comuns, usando somente memória temporária. Limite de 2.048 caracteres; pode aumentar a latência. O histórico é apagado ao fechar o teclado ou trocar de campo.", default = false)
        var auto by remember { mutableStateOf(prefs.bool("autocorrect")) }
        Toggle(prefs, "autocorrect", "Correção automática", "Corrigir ao finalizar a palavra com espaço, pontuação ou Enter", onChanged = { auto = it })
        if (auto) {
            Toggle(prefs, "autocorrect_accents", "Corrigir acentuação", "Restaurar acentos em palavras confiáveis")
            Toggle(prefs, "autocorrect_spelling", "Corrigir ortografia", "Erros comuns e abreviações conforme o nível")
            var level by remember { mutableStateOf(prefs.store.getString("autocorrect_level", "balanced") ?: "balanced") }
            Text("Nível de correção", fontWeight = FontWeight.Medium)
            Column(Modifier.selectableGroup()) {
                listOf(
                    "safe" to "Conservador — regras conhecidas",
                    "balanced" to "Equilibrado — acentos e erros de alta confiança",
                    "strong" to "Agressivo — inclui correções aproximadas confiáveis"
                ).forEach { (value, name) ->
                    SettingsRadioRow(name, level == value) { level = value; prefs.put("autocorrect_level", value) }
                }
            }
            Text("Apague imediatamente após uma autocorreção para recuperar a palavra original, quando o editor permitir.", style = MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(onClick = onDictionary, modifier = Modifier.fillMaxWidth()) { Text("Abrir dicionário pessoal") }
        var punctuation by remember { mutableStateOf(prefs.bool("smart_punctuation")) }
        Toggle(prefs, "smart_punctuation", "Pontuação inteligente", "Ajusta espaços automaticamente em texto comum e oferece sugestões de pontuação e gramática em frases curtas. Desfaça uma sugestão aceita com Backspace.") { punctuation = it }
        if (punctuation) Toggle(prefs, "automatic_prose", "Correção contextual automática", "Com autocorreção equilibrada ou agressiva: separa palavras, ajusta frases conhecidas e pontuação. Apagar desfaz.")
        if (punctuation) Toggle(prefs, "double_space_period", "Dois espaços viram ponto", "Toque rapidamente duas vezes; Apagar desfaz.")
        Toggle(prefs, "capitalization", "Maiúsculas automáticas", "No início de frases em texto comum ou quando solicitadas pelo campo")
        Toggle(prefs, "preview", "Ampliação das teclas", "Exibir a letra ao tocar")
        Text("Toque em uma sugestão para completar a palavra. Segure uma letra para escolher acentos; toque duas vezes em Shift para ativar Caps Lock.", style = MaterialTheme.typography.bodySmall)
    }
    }
    TextShortcutSettings(prefs)
}

@Composable private fun PrivacyTopic(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontWeight = FontWeight.SemiBold)
        Text(body, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable internal fun PrivacySettings() {
    Panel {
        SettingsSectionHeader(R.drawable.ic_settings_privacy, "Privacidade e dados locais", "Resumo organizado do que o Uai Teclado guarda, do que pode enviar e do que convém evitar.")
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        PrivacyTopic("1. Digitação local", "A digitação, a autocorreção e as sugestões funcionam localmente no aparelho. O texto comum não é enviado automaticamente para serviços externos.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("2. Dicionário e aprendizado", "O dicionário pessoal pode guardar palavras, e-mails e sites cadastrados manualmente ou aprendidos, se você ativar as opções correspondentes. O aprendizado de palavras, frequência, correções, pares de palavras e toques, a memória de expressões e os perfis por aplicativo fica ativado por padrão. O aprendizado de endereços é opcional. Todos ficam locais, podem ser desligados e podem ser limpos nos ajustes.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("3. Memória de expressões", "A memória de expressões fica ativada por padrão e pode ser desligada. Enquanto ligada, pode registrar trechos de até oito palavras ou números curtos e suas contagens. Não usa criptografia adicional. Desligue-a se for escrever dados pessoais, sigilosos, senhas ou códigos.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("4. Área de transferência", "O histórico da área de transferência também é opcional e vem desativado por padrão. Quando ligado, guarda textos simples recentes por até uma hora enquanto Uai for o teclado padrão e o serviço estiver ativo. Itens fixados ficam salvos até serem removidos. Conteúdo marcado como sensível pelo Android é ignorado.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("5. Campos sensíveis", "Sugestões, aprendizado e painel são desativados em campos de senha identificados pelo Android e em campos que pedem ausência de aprendizado. Alguns aplicativos podem não marcar corretamente dados sensíveis, então não use esses recursos para senhas, códigos ou informações críticas.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("6. Internet e Gemini", "A internet é usada para verificar atualizações, baixar informações públicas e, se você configurar o Gemini, realizar testes e revisões solicitadas manualmente. Nessas ações, apenas o trecho mostrado e a instrução escolhida são enviados após sua confirmação. Dicionário e histórico da área de transferência não são enviados ao Gemini.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("7. Controle do usuário", "Você pode desligar os aprendizados opcionais, excluir termos e expressões, limpar o histórico da área de transferência e remover a chave Gemini quando quiser.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("8. Ditado por voz", "O microfone é ativado somente por toque. O Uai não salva áudio nem transcrição; o serviço de reconhecimento do Android pode processar áudio pela internet quando não estiver usando reconhecimento local. Evite ditar dados confidenciais.")
        Spacer(Modifier.height(8.dp))
        PrivacyTopic("9. Emojis", "Busca, ordenação e sugestões de emojis são locais. Se Personalizar emojis estiver ligado, apenas emojis escolhidos, contagens e favoritos são salvos; a pesquisa e as palavras usadas para sugestões não são gravadas pelo painel. Limpe ou desative em Aparência. O painel não é oferecido em campos privados.")
    }
}
