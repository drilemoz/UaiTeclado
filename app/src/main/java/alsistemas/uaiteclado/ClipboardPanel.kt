package alsistemas.uaiteclado

import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.SystemClock
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/** Owns the visible panel, not the system clipboard listener or editor. */
internal class ClipboardPanel(
    private val context: Context, private val views: KeyboardViews, private val handler: Handler,
    private val history: ClipboardHistory, private val allowed: () -> Boolean,
    private val readCurrent: () -> ClipboardHistory.CurrentText, private val onClose: (Boolean) -> Unit,
    private val onPasteCurrent: () -> Boolean, private val onPasteEntry: (String) -> Boolean
) {
    private var clipboardList: LinearLayout? = null
    private var displayed: Pair<Boolean, List<ClipboardLogic.Entry>>? = null
    private var filter = ClipboardLogic.Filter.ALL
    private val filterButtons = mutableMapOf<ClipboardLogic.Filter, TextView>()
    private var clearButton: ImageView? = null
    private var clearArmed = false
    private var undoBar: LinearLayout? = null
    private var removed: ClipboardLogic.Removed? = null
    private val clipboardExpiry = Runnable { refresh() }
    private val clearExpiry = Runnable { disarmClear() }
    private val undoExpiry = Runnable { dismissUndo() }
    private val ink get() = views.ink
    private fun dp(n: Int) = views.dp(n)
    private fun row(parent: LinearLayout, padding: Int = 0) = views.row(parent, padding)
    fun release() {
        handler.removeCallbacks(clipboardExpiry)
        disarmClear(); dismissUndo()
        clearButton = null; undoBar = null
        filterButtons.clear(); filter = ClipboardLogic.Filter.ALL
        clipboardList?.removeAllViews()
        clipboardList = null; displayed = null
    }
    private fun usable() = clipboardList != null && allowed()
    private fun toast(text: String) = Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    private fun icon(parent: LinearLayout, res: Int, description: String, action: () -> Unit): ImageView {
        val button = ImageView(context).apply {
            setImageResource(res); setColorFilter(ink); contentDescription = description; tooltipText = description
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = views.surfaceBackground(views.specialColor, 12)
            isFocusable = true
            setOnClickListener { if (usable() && isAttachedToWindow) action() }
        }
        parent.addView(button, LinearLayout.LayoutParams(dp(42), dp(42)).apply { setMargins(dp(1), dp(1), dp(1), dp(1)) })
        return button
    }
    private fun disarmClear() {
        handler.removeCallbacks(clearExpiry); clearArmed = false
        clearButton?.apply { setImageResource(R.drawable.ic_clip_trash); setColorFilter(ink); contentDescription = "Limpar histórico e fixados"; tooltipText = contentDescription }
    }
    private fun clearHistory() {
        if (!history.enabled()) return
        if (!clearArmed) {
            clearArmed = true
            clearButton?.apply { setImageResource(R.drawable.ic_clip_confirm); setColorFilter(0xFFB3261E.toInt()); contentDescription = "Confirmar exclusão do histórico e fixados"; tooltipText = contentDescription }
            toast("Toque novamente para limpar o histórico e os fixados.")
            handler.postDelayed(clearExpiry, 4000L)
        } else {
            disarmClear(); dismissUndo(); history.clear(); refresh()
        }
    }
    fun render(base: LinearLayout, height: Int) {
        release()
        val panel = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; background = views.surfaceBackground(views.toolbarColor, 18) }
        base.addView(panel, LinearLayout.LayoutParams(-1, height))
        val header = row(panel, 2)
        icon(header, R.drawable.ic_clip_back, "Voltar ao teclado") { onClose(false) }
        val title = TextView(context).apply {
            text = "Área de transferência"; textSize = 14f; setTextColor(ink); gravity = Gravity.CENTER_VERTICAL
            typeface = Typeface.DEFAULT_BOLD; maxLines = 2; ellipsize = TextUtils.TruncateAt.END
            setPadding(dp(3), 0, dp(3), 0)
        }
        header.addView(title, LinearLayout.LayoutParams(0, dp(44), 1f))
        icon(header, R.drawable.ic_clip_paste, "Colar atual") {
            disarmClear()
            if (onPasteCurrent()) onClose(true) else toast("O campo não aceitou a colagem.")
        }
        if (history.enabled()) {
            icon(header, R.drawable.ic_clip_save, "Guardar atual") {
                disarmClear()
                when (val current = readCurrent()) {
                    is ClipboardHistory.CurrentText.Text -> {
                        if (!history.record(current.text)) toast("Texto já fixado ou histórico indisponível.")
                        refresh()
                    }
                    ClipboardHistory.CurrentText.TooLong -> toast("Texto acima de 100 mil unidades. Use Colar atual.")
                    ClipboardHistory.CurrentText.Unavailable -> toast("Nenhum texto simples elegível para guardar.")
                }
            }
            clearButton = icon(header, R.drawable.ic_clip_trash, "Limpar histórico e fixados", ::clearHistory)
        }
        if (history.enabled()) {
            val filters = row(panel, 2)
            for (option in ClipboardLogic.Filter.values()) {
                val button = TextView(context).apply {
                    textSize = 12f; gravity = Gravity.CENTER; setTextColor(ink)
                    maxLines = 1; ellipsize = TextUtils.TruncateAt.END; isFocusable = true
                    setOnClickListener {
                        if (usable() && isAttachedToWindow && filter != option) {
                            disarmClear(); filter = option; displayed = null; refresh()
                        }
                    }
                }
                filters.addView(button, LinearLayout.LayoutParams(0, dp(38), 1f).apply { setMargins(dp(2), 0, dp(2), 0) })
                filterButtons[option] = button
            }
        }
        val scroll = ScrollView(context).apply { isFillViewport = false }
        val list = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(3), 0, dp(3), dp(3)) }
        scroll.addView(list, android.widget.FrameLayout.LayoutParams(-1, -2))
        panel.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        undoBar = row(panel, 4).apply {
            visibility = View.GONE
            val message = TextView(context).apply { text = "Item excluído"; textSize = 13f; setTextColor(ink); gravity = Gravity.CENTER_VERTICAL }
            addView(message, LinearLayout.LayoutParams(0, dp(40), 1f))
            val undo = views.label("Desfazer", 13f, views.specialColor).apply {
                setPadding(dp(12), 0, dp(12), 0); isFocusable = true; elevation = 0f
                setOnClickListener { if (usable() && isAttachedToWindow) undoDelete() }
            }
            addView(undo, LinearLayout.LayoutParams(-2, dp(48)))
        }
        clipboardList = list
        refresh()
    }
    private fun dismissUndo() {
        handler.removeCallbacks(undoExpiry); removed = null; undoBar?.visibility = View.GONE
    }
    private fun undoDelete() {
        val item = removed ?: return
        dismissUndo(); disarmClear()
        if (!history.undoRemove(item)) toast("Não foi possível restaurar o item (expirado, invalidado, duplicado ou limite atingido).")
        refresh()
    }
    private fun delete(entry: ClipboardLogic.Entry, source: View) {
        if (!usable() || !source.isAttachedToWindow || !history.enabled()) return
        if (history.entries().none { it == entry }) { refresh(); return }
        disarmClear()
        val deleted = history.remove(entry.text) ?: return
        dismissUndo()
        val duration = deleted.time?.let { minOf(5000L, ClipboardLogic.TTL_MS - (SystemClock.elapsedRealtime() - it)) } ?: 5000L
        if (duration > 0) {
            removed = deleted; undoBar?.visibility = View.VISIBLE
            undoBar?.announceForAccessibility("Item excluído. Desfazer disponível.")
            handler.postDelayed(undoExpiry, duration)
        }
        refresh()
    }
    fun refresh() {
        handler.removeCallbacks(clipboardExpiry)
        val list = clipboardList ?: return
        if (!allowed()) { list.removeAllViews(); displayed = null; dismissUndo(); disarmClear(); return }
        fun message(text: String) {
            val v = TextView(context).apply { this.text = text; textSize = 13f; setTextColor(ink); setPadding(dp(6), dp(5), dp(6), dp(5)) }
            list.addView(v, LinearLayout.LayoutParams(-1, -2))
        }
        val enabled = history.enabled()
        val entries = if (enabled) history.entries() else emptyList()
        val pinnedCount = entries.count { it.pinned }
        for ((option, button) in filterButtons) {
            val count = when (option) {
                ClipboardLogic.Filter.ALL -> entries.size
                ClipboardLogic.Filter.PINNED -> pinnedCount
                ClipboardLogic.Filter.RECENT -> entries.size - pinnedCount
            }
            val label = when (option) {
                ClipboardLogic.Filter.ALL -> "Todos"
                ClipboardLogic.Filter.PINNED -> "Fixados"
                ClipboardLogic.Filter.RECENT -> "Recentes"
            }
            val caption = "$label ($count)"
            val selected = filter == option
            val firstRender = button.background == null
            if (button.text.toString() != caption) button.text = caption
            if (firstRender || button.isSelected != selected) {
                button.isSelected = selected
                button.typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                button.background = views.surfaceBackground(if (selected) views.specialColor else views.toolbarColor, 8)
            }
        }
        val snapshot = enabled to entries
        if (displayed == snapshot) { scheduleExpiry(); return }
        displayed = snapshot; list.removeAllViews()
        if (!enabled) { dismissUndo(); disarmClear(); message("Histórico desativado. Ative em Aparência → Barra de ferramentas, se desejar."); return }
        val visible = ClipboardLogic.filtered(entries, filter)
        if (visible.isEmpty()) message(when (filter) {
            ClipboardLogic.Filter.ALL -> "Sem textos guardados. Copie um texto ou toque em Guardar atual."
            ClipboardLogic.Filter.PINNED -> "Nenhum texto fixado."
            ClipboardLogic.Filter.RECENT -> "Nenhum texto recente."
        })
        for (pinned in listOf(true, false)) {
            val group = visible.filter { it.pinned == pinned }
            if (group.isEmpty()) continue
            message(if (pinned) "Fixados" else "Recentes · até 1 hora")
            for (entry in group) addEntry(list, entry)
        }
        if (visible.isNotEmpty()) message("Arraste para a direita para fixar ou desafixar e para a esquerda para excluir.")
        scheduleExpiry()
    }
    private fun addEntry(list: LinearLayout, entry: ClipboardLogic.Entry) {
        lateinit var item: ClipboardSwipeRow
        fun togglePin() {
            if (!usable() || !item.isAttachedToWindow || !history.enabled()) return
            disarmClear()
            if (history.entries().none { it == entry }) refresh()
            else if (!history.togglePin(entry.text)) toast("Limite de 10 fixados ou texto expirado.")
            refresh()
        }
        item = ClipboardSwipeRow(
            context,
            views,
            if (entry.pinned) "Desafixar" else "Fixar",
            "Excluir",
            ::togglePin,
            { delete(entry, item) }
        )
        val text = TextView(context).apply {
            this.text = ClipboardLogic.preview(entry.text); textSize = 14f; setTextColor(ink); maxLines = 2; ellipsize = TextUtils.TruncateAt.END
            gravity = Gravity.CENTER_VERTICAL; setPadding(dp(10), dp(6), dp(8), dp(6)); isFocusable = true
            setOnClickListener {
                if (usable() && isAttachedToWindow && history.entries().any { it == entry }) {
                    disarmClear()
                    if (onPasteEntry(entry.text)) onClose(true)
                    else toast("O campo não aceitou a colagem.")
                } else refresh()
            }
            accessibilityDelegate = object : View.AccessibilityDelegate() {
                override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                    super.onInitializeAccessibilityNodeInfo(host, info)
                    info.isDismissable = true
                    info.addAction(AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_DISMISS, "Excluir texto do histórico"))
                    info.addAction(AccessibilityNodeInfo.AccessibilityAction(AccessibilityNodeInfo.ACTION_SET_SELECTION, if (entry.pinned) "Desafixar" else "Fixar"))
                }
                override fun performAccessibilityAction(host: View, action: Int, args: Bundle?): Boolean {
                    return when (action) {
                        AccessibilityNodeInfo.ACTION_DISMISS -> { if (usable() && host.isAttachedToWindow) { delete(entry, item); true } else false }
                        AccessibilityNodeInfo.ACTION_SET_SELECTION -> { if (usable() && host.isAttachedToWindow) { togglePin(); true } else false }
                        else -> super.performAccessibilityAction(host, action, args)
                    }
                }
            }
        }
        item.content.addView(text, LinearLayout.LayoutParams(0, dp(50), 1f))
        if (entry.pinned) {
            val badge = ImageView(context).apply {
                setImageResource(R.drawable.ic_clip_pin)
                setColorFilter(ink)
                contentDescription = "Texto fixado"
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(dp(5), dp(5), dp(8), dp(5))
            }
            item.content.addView(badge, LinearLayout.LayoutParams(dp(24), dp(24)).apply { gravity = Gravity.CENTER_VERTICAL })
        }
        list.addView(item, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(3) })
    }
    private fun scheduleExpiry() { history.nextExpiry()?.let { handler.postDelayed(clipboardExpiry, it) } }
}
