package com.alsistemas.uaiteclados

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/** Stateless toolbar rendering; actions and permission checks stay in the IME. */
internal class KeyboardToolbar(private val context: Context, private val views: KeyboardViews) {
    fun render(base: LinearLayout, language: Boolean, clip: Boolean, settings: Boolean,
        clipboardOpen: Boolean, onLanguage: () -> Unit, onClipboard: () -> Unit, onSettings: () -> Unit) {
        if (!language && !clip && !settings) return
        val tools = views.row(base, 8)
        fun tool(text: String, description: String, action: () -> Unit) {
            val v = TextView(context).apply { this.text = text; textSize = 21f; setTextColor(views.ink); gravity = Gravity.CENTER; contentDescription = description; setOnClickListener { action() } }
            tools.addView(v, LinearLayout.LayoutParams(views.dp(45), views.dp(32)))
        }
        if (language) tool("🌐", "Trocar teclado") { onLanguage() }
        tools.addView(View(context), LinearLayout.LayoutParams(0, 1, 1f))
        if (clip) {
            val icon = ImageView(context).apply {
                setImageResource(R.drawable.ic_clipboard); setColorFilter(if (clipboardOpen) 0xFF3578E5.toInt() else views.ink)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(views.dp(11), views.dp(5), views.dp(11), views.dp(5))
                contentDescription = if (clipboardOpen) "Voltar ao teclado" else "Área de transferência"
                setOnClickListener { onClipboard() }
            }
            tools.addView(icon, LinearLayout.LayoutParams(views.dp(45), views.dp(32)))
        }
        if (settings) tool("⚙", "Ajustes") { onSettings() }
    }
}
