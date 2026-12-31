package alsistemas.uaiteclado

import android.content.Context
import android.content.res.ColorStateList
import android.text.TextUtils
import android.view.Gravity
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

/** Compact toolbar; recognition callbacks update these views without rebuilding keys. */
internal class VoiceInputPanel(private val context: Context, private val views: KeyboardViews) {
    private var status: TextView? = null
    private var preview: TextView? = null
    private var meter: ProgressBar? = null
    private var action: TextView? = null
    fun detach() { status = null; preview = null; meter = null; action = null }
    fun update(voice: VoiceInputController, punctuation: Boolean, mode: String) {
        fun updateLabel(view: TextView?, value: String) { if (view != null && view.text.toString() != value) view.text = value }
        updateLabel(status, "${voice.status} · $mode")
        updateLabel(preview, VoiceTextRules.tail(VoiceTextRules.normalize(voice.text, punctuation)).ifBlank { if (voice.failed) "" else if (voice.local) "PT-BR • Local" else "PT-BR • Serviço padrão" })
        val progress = (voice.level * 100).toInt()
        meter?.let { if (it.progress != progress) it.progress = progress }
        updateLabel(action, if (voice.failed) "Repetir" else "Parar")
    }
    fun render(base: LinearLayout, voice: VoiceInputController, cancel: () -> Unit,
               retry: () -> Unit, punctuation: Boolean, mode: String, togglePunctuation: (Boolean) -> Unit) {
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(views.dp(4), 0, views.dp(4), 0)
            background = views.surfaceBackground()
        }
        fun label(value: String, size: Float) = TextView(context).apply {
            text = value; textSize = size; setTextColor(views.ink); gravity = Gravity.CENTER
            maxLines = 1; ellipsize = TextUtils.TruncateAt.END
        }
        panel.addView(ImageView(context).apply {
            setImageResource(R.drawable.ic_toolbar_voice); imageTintList = ColorStateList.valueOf(views.onAccent)
            background = views.rounded(views.accent, 24); setPadding(views.dp(10), views.dp(10), views.dp(10), views.dp(10))
            contentDescription = "Ditado ativo"
        }, LinearLayout.LayoutParams(views.dp(40), views.dp(40)))
        val info = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(views.dp(6), 0, views.dp(4), 0) }
        status = label("", 13f).apply { gravity = Gravity.START }.also { info.addView(it) }
        preview = label("", 13f).apply { gravity = Gravity.START; maxLines = 2; ellipsize = null }.also { info.addView(it) }
        meter = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100; progressTintList = ColorStateList.valueOf(views.accent)
        }.also { info.addView(it, LinearLayout.LayoutParams(-1, views.dp(4))) }
        panel.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
        fun button(value: String, description: String, width: Int, callback: () -> Unit): TextView = label(value, 12f).apply {
            contentDescription = description; background = views.keyBackground(true); isFocusable = true
            setOnClickListener { callback() }
            panel.addView(this, LinearLayout.LayoutParams(views.dp(width), views.dp(48)).apply { marginStart = views.dp(2) })
        }
        button(".,?", if (punctuation) "Pontuação ligada; toque para desligar" else "Pontuação desligada; toque para ligar", 48) { togglePunctuation(!punctuation) }.apply {
            textSize = 16f
            if (!punctuation) { paintFlags = paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG; alpha = .55f }
        }
        action = button("Parar", "Parar ou repetir ditado", 56) { if (voice.failed) retry() else voice.stop() }
        button("×", "Fechar ditado", 48, cancel)
        base.addView(panel, LinearLayout.LayoutParams(-1, views.dp(68)))
        update(voice, punctuation, mode)
    }
}
