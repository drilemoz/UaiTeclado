package com.alsistemas.uaiteclados

import android.content.Context
import android.widget.ImageView
import android.widget.LinearLayout

/** Stateless toolbar rendering; compact and visually close to modern mobile keyboards. */
internal class KeyboardToolbar(private val context: Context, private val views: KeyboardViews) {
    fun render(base: LinearLayout, state: KeyboardToolbarState, onAi: () -> Unit, onPaste: () -> Unit,
        onEmoji: () -> Unit, onClipboard: () -> Unit, onSettings: () -> Unit) {
        if (!state.hasVisibleTools()) return
        val tools = views.row(base, 6).apply {
            background = views.surfaceBackground(views.board, 8)
            setPadding(views.dp(6), views.dp(KeyboardGeometry.TOOL_PADDING_Y), views.dp(6), views.dp(KeyboardGeometry.TOOL_PADDING_Y))
        }
        fun tool(resource: Int, description: String, selected: Boolean = false, enabled: Boolean = true, action: () -> Unit) {
            val icon = ImageView(context).apply {
                setImageResource(resource)
                setColorFilter(if (selected) views.accent else views.ink)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(views.dp(14), views.dp(10), views.dp(14), views.dp(10))
                background = if (selected) views.surfaceBackground(views.keyColor, 18) else null
                contentDescription = description
                isEnabled = enabled
                isSelected = selected
                if (enabled) setOnClickListener { action() }
            }
            tools.addView(icon, LinearLayout.LayoutParams(0, views.dp(KeyboardGeometry.TOOL_HEIGHT), 1f))
        }
        if (state.ai) tool(R.drawable.ic_toolbar_ai, if (state.aiOpen) "Fechar assistente de escrita" else "Assistente de escrita: revisar seleção ou frase atual com Gemini", state.aiOpen, action = onAi)
        if (state.paste) tool(R.drawable.ic_clip_paste, "Colar conteúdo atual", action = onPaste)
        if (state.emoji) tool(R.drawable.ic_toolbar_emoji, if (state.emojiOpen) "Emojis abertos" else "Emojis", state.emojiOpen, !state.emojiOpen, onEmoji)
        if (state.clipboard) tool(R.drawable.ic_clipboard, if (state.clipboardOpen) "Voltar ao teclado" else "Área de transferência", state.clipboardOpen, action = onClipboard)
        if (state.settings) tool(R.drawable.ic_toolbar_settings, "Ajustes", action = onSettings)
    }
}
