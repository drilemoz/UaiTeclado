package com.alsistemas.uaiteclado

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.StateListDrawable
import android.graphics.drawable.InsetDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/** Compact horizontal shortcuts, above the suggestions. */
internal class KeyboardToolbar(private val context: Context, private val views: KeyboardViews) {
    fun render(base: LinearLayout, state: KeyboardToolbarState, onAi: () -> Unit, onAiLong: () -> Unit, onTranslate: () -> Unit, onPaste: () -> Unit,
        onEmoji: () -> Unit, onClipboard: () -> Unit, onSettings: () -> Unit) {
        if (!state.hasVisibleTools()) return
        val g = KeyboardGeometry
        val tools = views.row(base, g.TOOL_PADDING_X).apply {
            isMotionEventSplittingEnabled = true
            setPadding(views.dp(g.TOOL_PADDING_X), views.dp(g.TOOL_PADDING_Y), views.dp(g.TOOL_PADDING_X), views.dp(g.TOOL_PADDING_Y))
        }
        fun tool(resource: Int, label: String, description: String, selected: Boolean = false,
                 enabled: Boolean = true, iconOnly: Boolean = false, longAction: (() -> Unit)? = null, action: () -> Unit) {
            val color = if (selected) views.accent else views.ink
            val item = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                isEnabled = enabled
                isSelected = selected
                isFocusable = enabled
                contentDescription = description
                tooltipText = description
                val margin = views.dp(g.TOOL_MARGIN)
                background = InsetDrawable(StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_pressed), views.rounded(0xFFB8DCE2.toInt(), g.TOOL_RADIUS))
                    addState(intArrayOf(), views.rounded(if (selected) views.keyColor else views.specialColor, g.TOOL_RADIUS))
                }, margin, 0, margin, 0)
                setPadding(margin + views.dp(2), 0, margin + views.dp(2), 0)
                if (enabled) {
                    setOnClickListener { action() }
                    if (longAction != null) setOnLongClickListener { longAction(); true }
                }
            }
            val icon = ImageView(context).apply {
                setImageResource(resource); setColorFilter(color)
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            val text = TextView(context).apply {
                this.text = label
                textSize = g.TOOL_TEXT_SIZE.toFloat()
                setTextColor(color)
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                includeFontPadding = false
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                setAutoSizeTextTypeUniformWithConfiguration(7, g.TOOL_TEXT_SIZE, 1, TypedValue.COMPLEX_UNIT_SP)
            }
            item.addView(icon, LinearLayout.LayoutParams(views.dp(g.TOOL_ICON_SIZE), views.dp(g.TOOL_ICON_SIZE)).apply { marginEnd = if (iconOnly) 0 else views.dp(g.TOOL_GAP) })
            if (!iconOnly) item.addView(text, LinearLayout.LayoutParams(0, -1, 1f))
            tools.addView(item, LinearLayout.LayoutParams(2 * views.dp(g.TOOL_MARGIN), views.dp(g.TOOL_HEIGHT), g.toolWeight(label)))
        }
        for (shortcut in state.visibleTools()) when (shortcut) {
            KeyboardToolbarState.Tool.AI -> tool(R.drawable.ic_toolbar_ai, if (state.aiBusy) "IA…" else "IA", when {
                state.aiBusy -> "Corrigindo com Gemini. Toque para cancelar."
                state.aiOpen -> "Fechar assistente de escrita"
                state.quickCorrection -> "Correção rápida. Toque prolongado para abrir assistente."
                else -> "Assistente de escrita: revisar seleção ou frase atual com Gemini"
            }, state.aiOpen || state.aiBusy, longAction = onAiLong, action = onAi)
            KeyboardToolbarState.Tool.TRANSLATE -> tool(R.drawable.ic_toolbar_translate, "TRAD.", "Tradutor Gemini", iconOnly = true, action = onTranslate)
            KeyboardToolbarState.Tool.SETTINGS -> tool(R.drawable.ic_toolbar_settings, "AJUSTES", "Ajustes", action = onSettings)
            KeyboardToolbarState.Tool.EMOJI -> tool(R.drawable.ic_toolbar_emoji, "EMOJI", if (state.emojiOpen) "Emojis abertos" else "Emojis", state.emojiOpen, !state.emojiOpen, action = onEmoji)
            KeyboardToolbarState.Tool.CLIPBOARD -> tool(R.drawable.ic_clipboard, "ÁREA", if (state.clipboardOpen) "Voltar ao teclado" else "Área de transferência", state.clipboardOpen, action = onClipboard)
            KeyboardToolbarState.Tool.PASTE -> tool(R.drawable.ic_clip_paste, "COLAR", "Colar conteúdo atual", action = onPaste)
        }
    }
}
