package com.alsistemas.uaiteclados

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Typeface
import android.os.PersistableBundle
import android.view.Gravity
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.text.style.BackgroundColorSpan
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView

/** Compact native panel, with fixed header and a scrollable body inside the keyboard height. */
internal class WritingPanel(private val context: Context, private val views: KeyboardViews) {
    private fun dp(n: Int) = views.dp(n)
    private fun label(parent: LinearLayout, value: String, size: Float = 13f, bold: Boolean = false) = TextView(context).apply {
        text = value; textSize = size; setTextColor(views.ink); setPadding(dp(8),dp(4),dp(8),dp(4))
        if (bold) setTypeface(null,Typeface.BOLD)
        parent.addView(this,LinearLayout.LayoutParams(-1,-2))
    }
    private fun buttons(parent: LinearLayout, vararg items: Pair<String, () -> Unit>) {
        val row = views.row(parent)
        items.forEach { (name, action) ->
            row.addView(views.label(name,13f,views.keyColor).apply { setPadding(dp(4),0,dp(4),0); setOnClickListener { if (isAttachedToWindow) action() } },
                LinearLayout.LayoutParams(0,dp(44),1f).apply { setMargins(dp(2),dp(2),dp(2),dp(2)) })
        }
    }
    private fun card(parent: LinearLayout, name: String, text: String, highlight: WritingSpan? = null) {
        label(parent,name,12f,true)
        label(parent,text,14f).apply {
            background = views.rounded(views.keyColor,8); setPadding(dp(9),dp(8),dp(9),dp(8))
            if (highlight != null && highlight.valid(text.length) && highlight.start < highlight.end) {
                this.text = SpannableString(text).apply {
                    setSpan(StyleSpan(Typeface.BOLD),highlight.start,highlight.end,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    setSpan(BackgroundColorSpan( if (views.dark) 0xFF294B69.toInt() else 0xFFC8E4FF.toInt()),highlight.start,highlight.end,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
            }
        }
    }
    fun render(parent: LinearLayout, height: Int, s: WritingSession, close: () -> Unit, settings: () -> Unit) {
        val panel = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        parent.addView(panel,LinearLayout.LayoutParams(-1,height))
        val header = views.row(panel)
        header.addView(views.label("✦  Assistente de escrita",15f,views.specialColor).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(dp(8),0,0,0); isClickable = false }, LinearLayout.LayoutParams(0,dp(44),1f))
        header.addView(views.label("×",23f,views.specialColor).apply { contentDescription = "Fechar assistente"; setOnClickListener { close() } },LinearLayout.LayoutParams(dp(48),dp(44)))
        val body = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(3),dp(2),dp(3),dp(4)) }
        panel.addView(ScrollView(context).apply { isFillViewport = true; addView(body) }, LinearLayout.LayoutParams(-1,0,1f))
        label(body,s.message,13f)
        if (!s.configured) { buttons(body,"Configurar Gemini" to settings); return }
        if (!s.consent) {
            label(body,"Experimental: somente uso profissional/de desenvolvimento, maiores de 18 anos. O trecho autorizado será enviado ao Google pela internet. No plano gratuito, conteúdo pode ser usado para melhoria. Não envie dados pessoais, sigilosos ou senhas.")
            buttons(body,"Confirmo (18+), uso profissional" to s::authorize); return
        }
        if (s.snapshot == null || s.span == null) { buttons(body,"Atualizar trecho" to s::refreshSource); if (s.snapshot == null) return }
        if (s.snapshot?.selection?.let { it.start == it.end } == true && !s.busy && !s.applied) {
            buttons(body,(if(s.sourceScope == WritingScope.SENTENCE) "✓ Frase" else "Frase") to { s.chooseScope(WritingScope.SENTENCE) }, (if(s.sourceScope == WritingScope.PARAGRAPH) "✓ Parágrafo" else "Parágrafo") to { s.chooseScope(WritingScope.PARAGRAPH) })
        }
        if (s.span == null) return
        if (s.busy) {
            body.addView(ProgressBar(context,null,android.R.attr.progressBarStyleHorizontal).apply { isIndeterminate = true })
            buttons(body,"Cancelar" to s::cancel)
            card(body,"Trecho enviado",s.original)
            return
        }
        val comparison = s.result?.let { WritingRules.changedRegions(s.original,it) }
        if (comparison != null) label(body,"Destaque: região que contém as alterações.",12f)
        card(body,"Original • ${s.sourceScope.title} • ${s.original.length} unidades UTF-16",s.original,comparison?.first)
        s.result?.let { output ->
            card(body,if (output == s.original) "Resultado • sem alterações" else "Resultado • ${output.length} unidades UTF-16",output,comparison?.second)
            val copy = { runCatching {
                val clip = ClipData.newPlainText("Revisão Gemini",output)
                clip.description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE",true) }
                (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip)
                android.widget.Toast.makeText(context,"Resultado copiado",android.widget.Toast.LENGTH_SHORT).show()
            }.onFailure { android.widget.Toast.makeText(context,"Não foi possível copiar o resultado",android.widget.Toast.LENGTH_SHORT).show() }; Unit }
            if (s.applied) buttons(body,"Copiar" to copy,"Desfazer" to s::undo,"Fechar" to close)
            else if (output == s.original) buttons(body,"Copiar" to copy,"Tentar novamente" to s::submit)
            else buttons(body,"Copiar" to copy,"Substituir" to s::apply,"Tentar novamente" to s::submit)
            if (s.applied) return
        }
        label(body,"Operação",12f,true)
        val main = listOf(WritingCommand.GRAMMAR,WritingCommand.IMPROVE,WritingCommand.REWRITE,WritingCommand.TRANSLATE)
        val extra = WritingCommand.entries.filterNot { it in main }
        fun commands(list: List<WritingCommand>) { list.chunked(2).forEach { pair -> buttons(body,*pair.map { c -> (if(s.command == c) "✓ ${c.title}" else c.title) to { s.chooseCommand(c) } }.toTypedArray()) } }
        commands(main); buttons(body,(if(s.expanded) "Menos ferramentas" else "Mais ferramentas") to s::toggleMore)
        if (s.expanded) commands(extra)
        if (s.command == WritingCommand.TRANSLATE) { label(body,"Idioma de destino",12f,true); WritingRules.languages.chunked(2).forEach { pair -> buttons(body,*pair.map { lang -> (if(s.language == lang) "✓ $lang" else lang) to { s.chooseLanguage(lang) } }.toTypedArray()) } }
        if (s.command == WritingCommand.CUSTOM) { card(body,"Instrução personalizada",s.custom.ifBlank { "Defina uma instrução em Ajustes > Inteligência artificial." }); buttons(body,"Editar instrução" to settings) }
        if (s.instruction != null && s.result == null) { label(body,"Somente o trecho acima e a instrução escolhida serão enviados. Pode consumir cota ou gerar cobrança.",12f); buttons(body,"Enviar ao Gemini" to s::submit) }
    }
}
