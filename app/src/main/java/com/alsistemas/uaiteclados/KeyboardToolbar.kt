package com.alsistemas.uaiteclados

import android.content.Context
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout

/** Stateless toolbar rendering; actions and permission checks stay in the IME. */
internal class KeyboardToolbar(private val context: Context, private val views: KeyboardViews) {
    fun render(base: LinearLayout, state: KeyboardToolbarState, onAi: () -> Unit, onPaste: () -> Unit,
        onEmoji: () -> Unit, onClipboard: () -> Unit, onSettings: () -> Unit) {
        if (!state.hasVisibleTools()) return
        val tools = views.row(base, 4).apply { background = views.rounded(views.board, 10, stroked = false) }
        fun tool(resource: Int, description: String, selected: Boolean = false, enabled: Boolean = true, action: () -> Unit) {
            val icon = ImageView(context).apply {
                setImageResource(resource); setColorFilter(if (selected) views.accent else views.ink)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(views.dp(12), views.dp(9), views.dp(12), views.dp(9))
                background = views.rounded(views.keyColor, 10)
                contentDescription = description
                isEnabled = enabled; isSelected = selected
                if (enabled) setOnClickListener { action() }
            }
            tools.addView(icon, LinearLayout.LayoutParams(views.dp(48), views.dp(44)).apply {
                setMargins(views.dp(4), views.dp(2), views.dp(4), views.dp(2))
            })
        }
        tools.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        if (state.ai) tool(R.drawable.ic_toolbar_ai, if (state.aiOpen) "Fechar assistente de escrita" else "Assistente de escrita: revisar seleção ou frase atual com Gemini", state.aiOpen, action = onAi)
        if (state.paste) tool(R.drawable.ic_clip_paste, "Colar conteúdo atual", action = onPaste)
        if (state.emoji) tool(R.drawable.ic_toolbar_emoji, if (state.emojiOpen) "Emojis abertos" else "Emojis", state.emojiOpen, !state.emojiOpen, onEmoji)
        if (state.clipboard) tool(R.drawable.ic_clipboard, if (state.clipboardOpen) "Voltar ao teclado" else "Área de transferência", state.clipboardOpen, action = onClipboard)
        if (state.settings) tool(R.drawable.ic_toolbar_settings, "Ajustes", action = onSettings)
    }
}
