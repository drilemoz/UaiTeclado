package com.alsistemas.uaiteclados

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable internal fun AppearanceSettings(prefs: Prefs, dark: Boolean, theme: String, onTheme: (String) -> Unit) {
    val context = LocalContext.current
    Panel {
        Text("Tema do aplicativo",fontWeight=FontWeight.SemiBold)
        Text("O teclado usa aparência fixa branca para a versão final antes da beta. Estas opções alteram apenas as telas internas do app.", style = MaterialTheme.typography.bodySmall)
        listOf("auto" to "Automático","light" to "Claro","dark" to "Escuro").forEach { (value,name) -> Row(Modifier.fillMaxWidth().clickable { onTheme(value) },verticalAlignment=Alignment.CenterVertically) { RadioButton(theme==value,{onTheme(value)}); Text(name) } }
        var h by remember { mutableFloatStateOf(prefs.height().toFloat()) }
        Text("Altura das teclas: ${h.toInt()} dp")
        Slider(h,{ value -> val old = h.toInt(); h=value; if (old != value.toInt()) prefs.put("height",value.toInt()) },valueRange=38f..60f)
    }
    Panel {
        Text("Barra de ferramentas",fontWeight=FontWeight.SemiBold)
        Toggle(prefs,"toolbar_ai","Assistente de escrita","Exibir atalho do painel; configure Gemini em Inteligência artificial")
        Toggle(prefs,"toolbar_emoji","Emojis","Mostrar o atalho para a página de emojis")
        Toggle(prefs,"toolbar_clipboard","Área de transferência","Mostrar o painel ao lado dos ajustes e a colagem rápida ao lado do Gemini")
        Toggle(prefs,"toolbar_settings","Configurações","Mostrar a engrenagem")
        HorizontalDivider()
        Toggle(prefs,"clipboard_history","Histórico da área de transferência","Opcional. Captura mesmo com teclado fechado enquanto Uai for o teclado padrão e seu serviço estiver ativo. Recentes em memória por até uma hora. Até 100 mil unidades de texto por item; itens antigos podem sair antes por limite de memória.",false) { on -> if (!on) ClipboardHistory.get(context).clear() }
        var confirmClear by remember { mutableStateOf(false) }
        OutlinedButton(onClick={confirmClear=true},modifier=Modifier.fillMaxWidth()) { Text("Limpar histórico e fixados") }
        if(confirmClear) AlertDialog(onDismissRequest={confirmClear=false},title={Text("Limpar histórico?")},text={Text("Remove os textos guardados pelo teclado, inclusive os fixados. O conteúdo atual da área de transferência do Android não será alterado.")},confirmButton={TextButton(onClick={ClipboardHistory.get(context).clear(); confirmClear=false}){Text("Limpar")}},dismissButton={TextButton(onClick={confirmClear=false}){Text("Cancelar")}})
        Preview(dark,prefs)
    }
}

@Composable internal fun TypingSettings(prefs: Prefs, onDictionary: () -> Unit) {
    Panel {
        Toggle(prefs,"suggestions","Sugestões de palavras","Dicionário local em português; buscas compatíveis têm sugestões manuais. Alguns campos bloqueiam sugestões.")
        var auto by remember { mutableStateOf(prefs.bool("autocorrect")) }
        Toggle(prefs,"autocorrect","Correção automática","Corrigir ao finalizar a palavra com espaço, pontuação ou Enter",onChanged={auto=it})
        if (auto) {
            Toggle(prefs,"autocorrect_accents","Corrigir acentuação","Restaurar acentos em palavras confiáveis")
            Toggle(prefs,"autocorrect_spelling","Corrigir ortografia","Erros comuns e abreviações conforme o nível")
            var level by remember { mutableStateOf(prefs.store.getString("autocorrect_level","balanced") ?: "balanced") }
            Text("Nível de correção",fontWeight=FontWeight.Medium)
            listOf("safe" to "Conservador — regras conhecidas", "balanced" to "Equilibrado — acentos e erros de alta confiança", "strong" to "Agressivo — inclui correções aproximadas confiáveis").forEach { (value,name) ->
                Row(Modifier.fillMaxWidth().clickable { level=value; prefs.put("autocorrect_level",value) },verticalAlignment=Alignment.CenterVertically) {
                    RadioButton(level==value,{level=value;prefs.put("autocorrect_level",value)}); Text(name)
                }
            }
            Text("Apague imediatamente após uma autocorreção para recuperar a palavra original, quando o editor permitir.",style=MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(onClick=onDictionary,modifier=Modifier.fillMaxWidth()) { Text("Dicionário pessoal") }
        Toggle(prefs,"capitalization","Maiúsculas automáticas","Quando solicitadas pelo campo de texto")
        Toggle(prefs,"preview","Ampliação das teclas","Exibir a letra ao tocar")
        Text("Toque em uma sugestão para completar a palavra. Segure uma letra para escolher acentos; toque duas vezes em Shift para ativar Caps Lock.",style=MaterialTheme.typography.bodySmall)
    }
}


@Composable internal fun SoundSettings(prefs: Prefs) {
    Panel { Toggle(prefs,"vibration","Vibração","Respeita os ajustes do sistema"); Toggle(prefs,"sound","Som das teclas","Desativado por padrão",false) }
}

@Composable internal fun PrivacySettings() {
    Panel { Text("Digitação local",fontWeight=FontWeight.SemiBold); Text("A digitação e autocorreção são locais. O assistente Gemini opcional só envia o trecho autorizado explicitamente. O dicionário pessoal guarda somente palavras e endereços isolados no armazenamento privado do app, se cadastrados manualmente ou se você ativar o aprendizado opcional. E-mails e sites têm uma opção própria de aprendizado. Você pode desativar, excluir itens ou limpar o dicionário nos ajustes. A frequência pessoal é outra opção, desativada por padrão, que registra palavras conhecidas e contagens locais. Opções separadas permitem pares de erro/correção e de palavras consecutivas, sem histórico de frases completas ou endereços. É possível pausá-la ou limpar seus registros independentemente no Dicionário pessoal. Não guarde senhas ou códigos. O histórico opcional da área de transferência fica desativado por padrão. Quando ativo, com Uai como teclado padrão e seu serviço em execução, guarda textos simples recentes mesmo com teclado fechado em memória por até uma hora. Se o Android encerrar o serviço, apenas o último texto ainda disponível poderá ser recuperado; os fixados ficam no armazenamento privado do app até serem removidos. Conteúdo marcado como sensível pelo Android é ignorado. Sugestões e painel são desativados em campos de senha identificados pelo Android e campos que pedem ausência de aprendizado. Outros apps podem deixar de marcar dados sensíveis: evite guardar senhas e códigos. A internet é usada para atualizações do GitHub, com verificação do APK antes da instalação, e para informações institucionais públicas quando a API oficial for configurada. A Central Gemini opcional permite consultar modelos e executar um teste de texto fixo, apenas quando solicitado. Revisões experimentais enviam somente o trecho mostrado e a instrução escolhida após confirmação. Não envie dados pessoais ou sigilosos.") }
}
