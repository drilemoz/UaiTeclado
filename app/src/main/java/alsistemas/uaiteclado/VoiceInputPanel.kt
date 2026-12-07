package alsistemas.uaiteclado

import android.content.Context
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

internal class VoiceInputPanel(private val context: Context, private val views: KeyboardViews) {
    fun render(base: LinearLayout, height: Int, voice: VoiceInputController, cancel: () -> Unit, confirm: () -> Unit) {
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(views.dp(8), views.dp(4), views.dp(8), views.dp(4))
            setBackgroundColor(views.board)
        }
        fun label(value: String, size: Float) = TextView(context).apply { text = value; textSize = size; setTextColor(views.ink); gravity = Gravity.CENTER }
        panel.addView(label("Ditado por voz • Português (Brasil)", 15f))
        panel.addView(label(voice.status, 14f))
        panel.addView(label(if (voice.local) "Reconhecimento local" else "O serviço de voz pode usar internet", 11f))
        val scroll = ScrollView(context).apply { addView(label(voice.text.ifBlank { "Fale após o microfone iniciar." }, 18f)) }
        panel.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val actions = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        fun action(value: String, callback: () -> Unit) {
            actions.addView(label(value, 15f).apply {
                minimumHeight = views.dp(44); isClickable = true; isFocusable = true
                background = views.rounded(views.specialColor, 6); setOnClickListener { callback() }
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = views.dp(3) })
        }
        action("Fechar", cancel)
        if (voice.canStop()) action("Concluir fala", voice::stop)
        if (voice.ready) action("Inserir texto", confirm)
        panel.addView(actions)
        base.addView(panel, LinearLayout.LayoutParams(-1, height.coerceAtLeast(views.dp(150))))
    }
}
