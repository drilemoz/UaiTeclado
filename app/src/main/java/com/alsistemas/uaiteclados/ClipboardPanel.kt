package com.alsistemas.uaiteclados

import android.content.Context
import android.graphics.Typeface
import android.os.Handler
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Owns only the visible clipboard panel, not the system clipboard listener or editor. */
internal class ClipboardPanel(
    private val context: Context, private val views: KeyboardViews, private val handler: Handler,
    private val history: ClipboardHistory, private val allowed: () -> Boolean,
    private val readCurrent: () -> String?, private val onClose: (Boolean) -> Unit,
    private val onPasteCurrent: () -> Boolean, private val onPasteEntry: (String) -> Boolean
) {
    private var clipboardList: LinearLayout? = null
    private var displayed: Pair<Boolean, List<ClipboardLogic.Entry>>? = null
    private val clipboardExpiry = Runnable { refresh() }
    private val ink get() = views.ink
    private val keyColor get() = views.keyColor
    private val specialColor get() = views.specialColor
    private fun dp(n: Int) = views.dp(n)
    private fun row(parent: LinearLayout, padding: Int = 0) = views.row(parent, padding)
    private fun label(text: String, size: Float, color: Int) = views.label(text, size, color)
    private fun rounded(color: Int) = views.rounded(color)
    fun release() {
        handler.removeCallbacks(clipboardExpiry)
        clipboardList?.removeAllViews()
        clipboardList = null
        displayed = null
    }
    private fun usable() = clipboardList != null && allowed()
    private fun clipboardButton(parent: LinearLayout, text: String, description: String = text, action: () -> Unit) {
        val button = label(text, 13f, specialColor).apply { contentDescription = description; setPadding(dp(7), 0, dp(7), 0); elevation = 0f; setOnClickListener { if (usable() && isAttachedToWindow) action() } }
        parent.addView(button, LinearLayout.LayoutParams(-2, dp(34)).apply { setMargins(dp(2), dp(2), dp(2), dp(2)) })
    }
    fun render(base: LinearLayout, height: Int) {
        release()
        val panel = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        base.addView(panel, LinearLayout.LayoutParams(-1, height))
        val header = row(panel, 2)
        clipboardButton(header, "‹", "Voltar ao teclado") { onClose(false) }
        val title = TextView(context).apply { text = "Área de transferência"; textSize = 15f; setTextColor(ink); gravity = Gravity.CENTER_VERTICAL; typeface = Typeface.DEFAULT_BOLD; maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END }
        header.addView(title, LinearLayout.LayoutParams(0, dp(38), 1f))
        if (history.enabled()) {
            var confirmClear = false
            val clear = label("Limpar", 13f, specialColor).apply {
                contentDescription = "Limpar histórico e fixados"; elevation = 0f; setPadding(dp(7), 0, dp(7), 0)
            }
            header.addView(clear, LinearLayout.LayoutParams(-2, dp(34)).apply { setMargins(dp(2), dp(2), dp(2), dp(2)) })
            clear.setOnClickListener {
                if (usable() && clear.isAttachedToWindow) {
                    if (!confirmClear) { confirmClear = true; clear.text = "Confirmar?"; clear.contentDescription = "Confirmar exclusão de todo o histórico e fixados" }
                    else { history.clear(); confirmClear = false; clear.text = "Limpar"; clear.contentDescription = "Limpar histórico e fixados"; refresh() }
                }
            }
        }
        val actions = row(panel, 2)
        clipboardButton(actions, "Colar atual") {
            // Delegate to the editor on an explicit tap. Sensitive text is never previewed or saved.
            val pasted = onPasteCurrent()
            if (pasted) onClose(true)
            else Toast.makeText(context, "O campo não aceitou a colagem.", Toast.LENGTH_SHORT).show()
        }
        if (history.enabled()) clipboardButton(actions, "Guardar atual") {
            val text = readCurrent()
            if (text == null) Toast.makeText(context, "Nenhum texto simples elegível para guardar.", Toast.LENGTH_SHORT).show()
            else { history.record(text); refresh() }
        }
        val scroll = ScrollView(context).apply { isFillViewport = false }
        val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(3), 0, dp(3), dp(3)) }
        scroll.addView(list, android.widget.FrameLayout.LayoutParams(-1, -2))
        panel.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        clipboardList = list
        refresh()
    }
    fun refresh() {
        handler.removeCallbacks(clipboardExpiry)
        val list = clipboardList ?: return
        if (!allowed()) { list.removeAllViews(); displayed = null; return }
        fun message(text: String) {
            val v = TextView(context).apply { this.text = text; textSize = 13f; setTextColor(ink); setPadding(dp(6), dp(5), dp(6), dp(5)) }
            list.addView(v, LinearLayout.LayoutParams(-1, -2))
        }
        val enabled = history.enabled()
        val entries = if (enabled) history.entries() else emptyList()
        val snapshot = enabled to entries
        // Clipboard notifications may only renew expiration; do not rebuild identical rows.
        if (displayed == snapshot) { scheduleExpiry(); return }
        displayed = snapshot
        list.removeAllViews()
        if (!enabled) { message("Histórico desativado. Ative em Aparência → Barra de ferramentas, se desejar."); return }
        if (entries.isEmpty()) message("Sem textos guardados. Copie com o teclado aberto ou toque em Guardar atual.")
        for (pinned in listOf(true, false)) {
            val group = entries.filter { it.pinned == pinned }
            if (group.isEmpty()) continue
            message(if (pinned) "Fixados" else "Recentes · até 1 hora")
            for (entry in group) {
                val item = row(list).apply { background = rounded(keyColor); setPadding(dp(3), 0, dp(3), 0) }
                val text = TextView(context).apply {
                    this.text = entry.text; textSize = 14f; setTextColor(ink); maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END
                    gravity = Gravity.CENTER_VERTICAL; setPadding(dp(6), dp(3), dp(4), dp(3))
                    setOnClickListener {
                        if (usable() && isAttachedToWindow && history.entries().any { it.text == entry.text }) {
                            if (onPasteEntry(entry.text)) onClose(true)
                        } else refresh()
                    }
                }
                item.addView(text, LinearLayout.LayoutParams(0, dp(46), 1f))
                clipboardButton(item, if (pinned) "Soltar" else "Fixar", if (pinned) "Desafixar texto" else "Fixar texto") {
                    if (!history.togglePin(entry.text)) Toast.makeText(context, "Limite de 10 fixados ou texto expirado.", Toast.LENGTH_SHORT).show()
                    refresh()
                }
                clipboardButton(item, "×", "Excluir texto do histórico") { history.remove(entry.text); refresh() }
                (item.layoutParams as LinearLayout.LayoutParams).bottomMargin = dp(3)
            }
        }
        scheduleExpiry()
    }
    private fun scheduleExpiry() { history.nextExpiry()?.let { handler.postDelayed(clipboardExpiry, it) } }
}
