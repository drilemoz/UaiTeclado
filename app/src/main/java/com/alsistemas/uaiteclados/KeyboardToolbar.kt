package com.alsistemas.uaiteclados

import android.content.Context
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout

/** Stateless toolbar rendering; actions and permission checks stay in the IME. */
internal class KeyboardToolbar(private val context: Context, private val views: KeyboardViews) {
    fun render(base: LinearLayout, language: Boolean, ai: Boolean, paste: Boolean, emoji: Boolean, clip: Boolean, settings: Boolean,
        clipboardOpen: Boolean, emojiOpen: Boolean, aiOpen: Boolean, onLanguage: () -> Unit, onAi: () -> Unit, onPaste: () -> Unit,
        onEmoji: () -> Unit, onClipboard: () -> Unit, onSettings: () -> Unit) {
        if (!language && !ai && !paste && !emoji && !clip && !settings) return
        val tools = views.row(base, 4)
        fun tool(resource: Int, description: String, selected: Boolean = false, enabled: Boolean = true, action: () -> Unit) {
            val icon = ImageView(context).apply {
                setImageResource(resource); setColorFilter(if (selected) 0xFF3578E5.toInt() else views.ink)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(views.dp(12), views.dp(9), views.dp(12), views.dp(9))
                contentDescription = description
                isEnabled = enabled; isSelected = selected
                if (enabled) setOnClickListener { action() }
            }
            tools.addView(icon, LinearLayout.LayoutParams(views.dp(48), views.dp(44)))
        }
        if (language) tool(R.drawable.ic_toolbar_language, "Trocar teclado", action = onLanguage)
        tools.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        if (ai) tool(R.drawable.ic_toolbar_ai, if (aiOpen) "Fechar assistente de escrita" else "Assistente de escrita: revisar seleção ou frase atual com Gemini", aiOpen, action = onAi)
        if (paste) tool(R.drawable.ic_clip_paste, "Colar conteúdo atual", action = onPaste)
        if (emoji) tool(R.drawable.ic_toolbar_emoji, if (emojiOpen) "Emojis abertos" else "Emojis", emojiOpen, !emojiOpen, onEmoji)
        if (clip) tool(R.drawable.ic_clipboard, if (clipboardOpen) "Voltar ao teclado" else "Área de transferência", clipboardOpen, action = onClipboard)
        if (settings) tool(R.drawable.ic_toolbar_settings, "Ajustes", action = onSettings)
    }
}
