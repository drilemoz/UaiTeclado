package com.alsistemas.uaiteclado

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Typeface
import android.os.PersistableBundle
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Fixed controls; only the result or preference contents scroll. */
internal class WritingPanel(private val context: Context, private val views: KeyboardViews) {
    private fun dp(n: Int) = views.dp(n)
    private fun label(parent: LinearLayout, value: String, size: Float = 13f, bold: Boolean = false) = TextView(context).apply {
        text = value; textSize = size; setTextColor(views.ink); setPadding(dp(8),dp(3),dp(8),dp(3))
        if (bold) setTypeface(null,Typeface.BOLD)
        parent.addView(this,LinearLayout.LayoutParams(-1,-2))
    }
    private fun buttons(parent: LinearLayout, vararg items: Pair<String, () -> Unit>) {
        val row = views.row(parent)
        items.forEach { (name, action) ->
            row.addView(views.label(name,13f,if(name == "Substituir") 0xFF285CA8.toInt() else views.keyColor).apply {
                setPadding(dp(3),0,dp(3),0); maxLines = 2
                if(name == "Substituir") {
                    setTextColor(0xFFFFFFFF.toInt()); setTypeface(null,Typeface.BOLD)
                }
                setOnClickListener { if (isAttachedToWindow) action() }
            }, LinearLayout.LayoutParams(0,dp(44),1f).apply { setMargins(dp(2),dp(1),dp(2),dp(1)) })
        }
    }
    /** Operation selectors stay above the scroll area; result actions stay below it. */
    private fun operationButtons(parent: LinearLayout, s: WritingSession) {
        val row = views.row(parent)
        WritingPanelRules.operations.forEach { (command, title) ->
            val active = s.command == command
            row.addView(views.label(title,13f,if(active) views.specialColor else views.keyColor).apply {
                maxLines = 2; setPadding(dp(3),0,dp(3),0)
                if(active) {
                    background = views.rounded(views.specialColor,8,true,views.accent)
                    setTypeface(null,Typeface.BOLD)
                }
                isSelected = active
                contentDescription = if(active) "$title, operação atual" else title
                isEnabled = !s.busy
                alpha = if(s.busy && !active) 0.5f else 1f
                setOnClickListener { if (isAttachedToWindow && isEnabled) { if (command == WritingCommand.IMPROVE) s.toggleTools() else s.runCommand(command) } }
            }, LinearLayout.LayoutParams(0,dp(44),1f).apply { setMargins(dp(2),dp(1),dp(2),dp(1)) })
        }
    }
    private fun icon(row: LinearLayout, resource: Int, description: String, action: () -> Unit) {
        row.addView(ImageView(context).apply {
            setImageResource(resource); setColorFilter(views.ink); scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(dp(12),dp(12),dp(12),dp(12)); contentDescription = description
            setOnClickListener { if (isAttachedToWindow) action() }
        },LinearLayout.LayoutParams(dp(48),dp(44)))
    }
    private fun card(parent: LinearLayout, name: String, value: String) {
        label(parent,name,11f,true)
        label(parent,value,15f).apply {
            background = views.surfaceBackground(views.keyColor,12); setPadding(dp(10),dp(8),dp(10),dp(8))
        }
    }
    private fun copy(s: WritingSession, output: String) {
        if (!s.canCopyResult(output)) return
        runCatching {
            val clip = ClipData.newPlainText("Revisão Gemini",output)
            clip.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE",true) }
            (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip)
            Toast.makeText(context,"Resultado copiado",Toast.LENGTH_SHORT).show()
        }.onFailure { Toast.makeText(context,"Não foi possível copiar o resultado",Toast.LENGTH_SHORT).show() }
    }
    fun render(parent: LinearLayout, height: Int, s: WritingSession, close: () -> Unit, settings: () -> Unit) {
        val panel = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(3),0,dp(3),dp(2)) }
        parent.addView(panel,LinearLayout.LayoutParams(-1,height))
        val header = views.row(panel)
        header.addView(TextView(context).apply {
            text = if (s.translating) "Tradutor Gemini" else if (s.expanded) "Preferências de escrita" else if (s.choosingTool) "Melhorar texto" else "✦ Assistente de escrita"
            textSize = 15f; setTextColor(views.ink); setTypeface(null,Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL; setPadding(dp(6),0,0,0); maxLines = 1
        }, LinearLayout.LayoutParams(0,dp(44),1f))
        if (s.configured && s.consent && !s.busy && !s.translating) icon(header,R.drawable.ic_toolbar_settings,if(s.expanded) "Voltar ao resultado" else "Preferências do assistente",s::toggleMore)
        header.addView(views.label("×",23f,views.toolbarColor).apply { elevation = 0f; contentDescription = "Fechar assistente"; setOnClickListener { if(isAttachedToWindow) close() } },LinearLayout.LayoutParams(dp(48),dp(44)))
        if (s.configured && s.consent && !s.expanded && !s.translating && !s.choosingTool) operationButtons(panel,s)
        if (s.configured && s.consent && s.translating) translationLanguages(panel,s)
        val body = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(2),0,dp(2),dp(2)) }
        panel.addView(ScrollView(context).apply { isFillViewport = true; clipToPadding = true; addView(body) }, LinearLayout.LayoutParams(-1,0,1f))
        if (!s.configured) { label(body,s.message); buttons(panel,"Configurar Gemini" to settings); return }
        if (!s.consent) {
            label(body,"Primeiro uso • 18+",14f,true)
            label(body,"Uso experimental profissional/de desenvolvimento, exclusivo para maiores de 18 anos. Ao solicitar uma revisão ou tradução, a seleção ou frase atual poderá ser enviada ao Google pela internet. Resultados idênticos podem ser reutilizados em memória temporária (opcional nos Ajustes). O plano gratuito pode usar conteúdo para melhoria. Não envie dados pessoais ou sigilosos. Pode consumir cota ou gerar cobrança. No assistente, nada será substituído sem sua confirmação. Se ativar a Correção rápida nos Ajustes, o toque em Corrigir autoriza também a substituição automática.",12f)
            if (s.message != "Antes de começar") label(body,s.message,12f)
            buttons(panel,"Agora não" to close,"Tenho 18+ e aceito" to s::authorize); return
        }
        if (s.translating) { renderTranslation(panel,body,s); return }
        if (s.choosingTool) {
            label(body,"Escolha como melhorar o texto",13f,true)
            if (s.canChooseScope) buttons(body,(if(s.sourceScope == WritingScope.SENTENCE) "✓ Frase" else "Frase") to { s.chooseScope(WritingScope.SENTENCE) },(if(s.sourceScope == WritingScope.PARAGRAPH) "✓ Parágrafo" else "Parágrafo") to { s.chooseScope(WritingScope.PARAGRAPH) })
            if (s.span == null) label(body,s.message,12f)
            WritingPanelRules.improvementTools.chunked(2).forEach { pair ->
                buttons(body,*pair.map { c -> WritingPanelRules.toolTitle(c) to { if(c == WritingCommand.CUSTOM && s.custom.isBlank()) settings() else s.runCommand(c) } }.toTypedArray())
            }
            return
        }
        if (s.expanded) {
            label(body,"Operação padrão: ${s.preferredCommand.title}",12f,true)
            val defaults = listOf(WritingCommand.GRAMMAR,WritingCommand.IMPROVE,WritingCommand.REWRITE)
            defaults.chunked(2).forEach { pair -> buttons(body,*pair.map { c -> (if(s.preferredCommand == c) "✓ ${c.title}" else c.title) to { s.chooseDefault(c) } }.toTypedArray()) }
            if(s.canChooseScope) buttons(body,(if(s.sourceScope == WritingScope.SENTENCE) "✓ Frase" else "Frase") to { s.chooseScope(WritingScope.SENTENCE) },(if(s.sourceScope == WritingScope.PARAGRAPH) "✓ Parágrafo" else "Parágrafo") to { s.chooseScope(WritingScope.PARAGRAPH) })
            buttons(body,(if(s.showOriginal) "Ocultar original" else "Ver original") to s::toggleOriginal)
            if(s.showOriginal && s.span != null) card(body,"Original",s.original)
            label(body,"Outras ferramentas • toque para revisar",12f,true)
            WritingCommand.entries.filterNot { it in listOf(WritingCommand.GRAMMAR,WritingCommand.IMPROVE,WritingCommand.TRANSLATE) }.chunked(2).forEach { pair ->
                buttons(body,*pair.map { c -> c.title to { if(c == WritingCommand.CUSTOM && s.custom.isBlank()) settings() else s.runCommand(c) } }.toTypedArray())
            }
            buttons(panel,"Voltar" to s::toggleMore); return
        }
        val scope = if(s.span != null) s.sourceScope.title else "Trecho indisponível"
        label(body,"$scope • ${s.command.title}${if(s.command == WritingCommand.TRANSLATE) " · ${s.language}" else ""} • Gemini",11f,true)
        if (s.busy) {
            label(body,"Revisando…")
            body.addView(ProgressBar(context,null,android.R.attr.progressBarStyleHorizontal).apply { isIndeterminate = true })
            buttons(panel,"Cancelar" to s::cancel); return
        }
        val output = s.result
        if (output != null) {
            if (s.alternatives.isNotEmpty()) {
                label(body, if (s.alternatives.size == 3) "Escolha uma alternativa" else "${s.alternatives.size} alternativa(s) distinta(s)",12f,true)
                val row = views.row(body)
                s.alternatives.forEach { option ->
                    val active = s.selectedStyle == option.style
                    row.addView(views.label(option.style.title,13f,if(active) views.specialColor else views.keyColor).apply {
                        if (active) {
                            background = views.rounded(views.specialColor,8,true,views.accent)
                            setTypeface(null,Typeface.BOLD)
                        }
                        isSelected = active
                        contentDescription = if (active) "${option.style.title}, selecionada" else option.style.title
                        setOnClickListener { if (isAttachedToWindow) s.selectAlternative(option.style) }
                    }, LinearLayout.LayoutParams(0,dp(44),1f).apply { setMargins(dp(2),dp(1),dp(2),dp(1)) })
                }
            }
            if (s.message !in listOf("Revise o resultado antes de substituir.", "Nenhuma alteração sugerida.")) label(body,s.message,12f)
            card(body,WritingPanelRules.resultTitle(s.command, s.span != null, output == s.original),output)
            if(s.showOriginal && s.span != null) card(body,"Original",s.original)
            if (!s.canReplaceResult) buttons(panel,"Copiar" to { copy(s, output) },"Refazer" to s::retry)
            else buttons(panel,"Copiar" to { copy(s, output) },"Substituir" to s::apply,"Refazer" to s::retry)
        } else {
            label(body,s.message,13f)
            if(s.showOriginal && s.span != null) card(body,"Original",s.original)
            if(s.span != null) buttons(panel,"Refazer" to s::retry)
        }
    }
    private fun translationLanguages(parent: LinearLayout, s: WritingSession) {
        val row = views.row(parent)
        row.addView(views.label("Origem: automática",12f,views.keyColor),LinearLayout.LayoutParams(0,dp(44),1f).apply { setMargins(dp(2),dp(1),dp(2),dp(1)) })
        val target = views.label("${s.language} ▾",13f,views.specialColor).apply {
            contentDescription = "Idioma de destino: ${s.language}"
            isEnabled = !s.busy
            setOnClickListener {
                if (isAttachedToWindow && isEnabled) s.toggleLanguages()
            }
        }
        row.addView(target,LinearLayout.LayoutParams(0,dp(44),1f).apply { setMargins(dp(2),dp(1),dp(2),dp(1)) })
    }
    private fun renderTranslation(panel: LinearLayout, body: LinearLayout, s: WritingSession) {
        if (s.choosingLanguage) {
            label(body,"Idioma de destino",12f,true)
            WritingRules.languages.chunked(2).forEach { pair ->
                buttons(body,*pair.map { l -> (if(s.language == l) "✓ $l" else l) to { s.chooseLanguage(l) } }.toTypedArray())
            }
            buttons(panel,"Voltar" to s::toggleLanguages); return
        }
        if (s.span != null) card(body,"Original • ${s.sourceScope.title}",s.original)
        if (!s.busy && s.canChooseScope && s.result == null) {
            buttons(body,(if(s.sourceScope == WritingScope.SENTENCE) "✓ Frase" else "Frase") to { s.chooseScope(WritingScope.SENTENCE) },
                (if(s.sourceScope == WritingScope.PARAGRAPH) "✓ Parágrafo" else "Parágrafo") to { s.chooseScope(WritingScope.PARAGRAPH) })
        }
        if (s.busy) {
            label(body,"Traduzindo…")
            body.addView(ProgressBar(context,null,android.R.attr.progressBarStyleHorizontal).apply { isIndeterminate = true })
            buttons(panel,"Cancelar" to s::cancel); return
        }
        val output = s.result
        if (output == null) {
            label(body,s.message,12f)
            buttons(panel,"Traduzir" to s::retry); return
        }
        if (s.message !in listOf("Revise o resultado antes de substituir.", "Nenhuma alteração sugerida.")) label(body,s.message,12f)
        card(body,WritingPanelRules.resultTitle(s.command,s.span != null,output == s.original),output)
        if (s.canReplaceResult) buttons(panel,"Copiar" to { copy(s,output) },"Substituir" to s::apply,"Refazer" to s::retry)
        else buttons(panel,"Copiar" to { copy(s,output) },"Refazer" to s::retry)
    }
    fun renderUndo(parent: LinearLayout, undo: () -> Unit, dismiss: () -> Unit) {
        buttons(parent,"Texto revisado • Desfazer" to undo,"× Fechar" to dismiss)
    }
}
