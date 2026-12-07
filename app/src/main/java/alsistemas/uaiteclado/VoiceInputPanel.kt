package alsistemas.uaiteclado

import android.content.Context
import android.content.res.ColorStateList
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

internal class VoiceInputPanel(private val context: Context, private val views: KeyboardViews) {
    fun render(base: LinearLayout, height: Int, voice: VoiceInputController, cancel: () -> Unit,
               retry: () -> Unit, punctuation: Boolean, togglePunctuation: (Boolean) -> Unit) {
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(views.dp(12), views.dp(6), views.dp(12), views.dp(6))
            setBackgroundColor(views.board)
        }
        fun label(value: String, size: Float) = TextView(context).apply {
            text = value; textSize = size; setTextColor(views.ink); gravity = Gravity.CENTER
        }
        val header = LinearLayout(context).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(label("Ditado • PT-BR", 13f), LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(label(if (punctuation) "Pontuação: sim" else "Pontuação: não", 12f).apply {
            minimumHeight = views.dp(44); setPadding(views.dp(10), 0, views.dp(10), 0)
            background = views.keyBackground(true); setOnClickListener { togglePunctuation(!punctuation) }
        })
        panel.addView(header, LinearLayout.LayoutParams(-1, -2))
        panel.addView(ImageView(context).apply {
            setImageResource(R.drawable.ic_toolbar_voice)
            imageTintList = ColorStateList.valueOf(views.onAccent)
            background = views.rounded(views.accent, 28)
            setPadding(views.dp(12), views.dp(12), views.dp(12), views.dp(12))
            contentDescription = "Microfone"
        }, LinearLayout.LayoutParams(views.dp(50), views.dp(50)))
        panel.addView(label(voice.status, 16f))
        val scroll = ScrollView(context).apply {
            addView(label(VoiceTextRules.normalize(voice.text, punctuation).ifBlank {
                if (voice.failed) "Toque em tentar novamente." else "Fale naturalmente. O texto será inserido automaticamente."
            }, 14f).apply { setPadding(views.dp(8), views.dp(4), views.dp(8), views.dp(4)) })
        }
        panel.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val actions = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        fun action(value: String, primary: Boolean, callback: () -> Unit) {
            actions.addView(label(value, 14f).apply {
                minimumHeight = views.dp(44); isFocusable = true
                background = if (primary) views.enterBackground() else views.keyBackground(true)
                if (primary) setTextColor(views.onAccent)
                setOnClickListener { callback() }
            }, LinearLayout.LayoutParams(0, -2, 1f).apply { marginEnd = views.dp(4) })
        }
        action("Cancelar", false, cancel)
        if (voice.failed) action("Tentar novamente", true, retry)
        else if (voice.canStop()) action("Parar", true, voice::stop)
        panel.addView(actions)
        base.addView(panel, LinearLayout.LayoutParams(-1, height.coerceAtLeast(views.dp(210))))
    }
}
