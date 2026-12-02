package com.alsistemas.uaiteclado

import android.content.Context
import android.graphics.Typeface
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/** Stateless toolbar rendering with compact labels under each icon. */
internal class KeyboardToolbar(private val context: Context, private val views: KeyboardViews) {
    fun render(base: LinearLayout, state: KeyboardToolbarState, onAi: () -> Unit, onPaste: () -> Unit,
        onEmoji: () -> Unit, onClipboard: () -> Unit, onSettings: () -> Unit) {
        if (!state.hasVisibleTools()) return
        val tools = views.row(base, 6).apply {
            background = views.surfaceBackground(views.board, 8)
            setPadding(views.dp(6), views.dp(2), views.dp(6), views.dp(2))
            gravity = Gravity.CENTER
        }
        fun tool(resource: Int, label: String, description: String, selected: Boolean = false,
                 enabled: Boolean = true, action: () -> Unit) {
            val item = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isEnabled = enabled
                isClickable = enabled
                setPadding(views.dp(2), views.dp(2), views.dp(2), views.dp(2))
                if (enabled) setOnClickListener { action() }
            }
            val icon = ImageView(context).apply {
                setImageResource(resource)
                setColorFilter(if (selected) views.accent else views.ink)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(views.dp(12), views.dp(6), views.dp(12), views.dp(4))
                background = if (selected) views.surfaceBackground(views.keyColor, 14) else null
                contentDescription = description
                isEnabled = enabled
                isSelected = selected
            }
            val text = TextView(context).apply {
                this.text = label
                textSize = 10f
                setTextColor(if (selected) views.accent else views.ink)
                gravity = Gravity.CENTER
                includeFontPadding = false
                typeface = Typeface.create("sans-serif", Typeface.NORMAL)
                maxLines = 1
                isEnabled = enabled
            }
            item.addView(icon, LinearLayout.LayoutParams(-2, -2))
            item.addView(text, LinearLayout.LayoutParams(-2, -2))
            tools.addView(item, LinearLayout.LayoutParams(0, views.dp(50), 1f))
        }
        if (state.ai) tool(R.drawable.ic_toolbar_ai, "IA", if (state.aiOpen) "Fechar assistente de escrita" else "Assistente de escrita: revisar seleção ou frase atual com Gemini", state.aiOpen, action = onAi)
        if (state.paste) tool(R.drawable.ic_clip_paste, "Colar", "Colar conteúdo atual", action = onPaste)
        if (state.emoji) tool(R.drawable.ic_toolbar_emoji, "Emoji", if (state.emojiOpen) "Emojis abertos" else "Emojis", state.emojiOpen, !state.emojiOpen, onEmoji)
        if (state.clipboard) tool(R.drawable.ic_clipboard, "Área", if (state.clipboardOpen) "Voltar ao teclado" else "Área de transferência", state.clipboardOpen, action = onClipboard)
        if (state.settings) tool(R.drawable.ic_toolbar_settings, "Ajustes", "Ajustes", action = onSettings)
    }
}
