package alsistemas.uaiteclado

import android.content.Context
import android.content.ClipboardManager
import android.content.ComponentName
import android.provider.Settings
import android.os.Handler
import android.widget.LinearLayout

/** Main-thread owner of clipboard capture, listener and panel. No editor text is read here. */
internal class ImeClipboardController(private val context: Context, private val prefs: Prefs,
    private val handler: Handler, private val destroyed: () -> Boolean,
    private val privateEditor: () -> Boolean?, private val allowed: () -> Boolean) {
    private var panel: ClipboardPanel? = null
    var open = false
    private val clipboard by lazy { context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager }
    private val clipboardHistory by lazy { ClipboardHistory.get(context) }
    private var clipboardListening = false
    private val clipboardListener = ClipboardManager.OnPrimaryClipChangedListener { capture() }
    private fun isDefaultIme(): Boolean = runCatching {
        val id = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        id != null && ComponentName.unflattenFromString(id) == ComponentName(context, UaiImeService::class.java)
    }.getOrDefault(false)
    fun capture() {
        val enabled = prefs.bool("clipboard_history", false)
        val shortcut = prefs.bool("toolbar_clipboard")
        if (!enabled || !shortcut || destroyed() || !isDefaultIme()) return
        when (ClipboardCaptureRules.decision(enabled, shortcut, true, privateEditor(), destroyed())) {
            ClipboardCaptureRules.Decision.IGNORE -> Unit
            // Do not read text in an unknown or private editor. Consume metadata when Android permits it.
            ClipboardCaptureRules.Decision.SKIP_METADATA -> clipboardHistory.skipCurrent(clipboard)
            ClipboardCaptureRules.Decision.CAPTURE -> { if (clipboardHistory.captureCurrent(clipboard) && open) panel?.refresh() }
        }
    }
    fun syncListener() {
        val wanted = !destroyed() && prefs.bool("toolbar_clipboard") && prefs.bool("clipboard_history", false)
        if (wanted && !clipboardListening) {
            clipboardListening = runCatching { clipboard.addPrimaryClipChangedListener(clipboardListener); true }.getOrDefault(false)
        } else if (!wanted) stopListener()
    }
    fun stopListener() {
        if (clipboardListening) { runCatching { clipboard.removePrimaryClipChangedListener(clipboardListener) }; clipboardListening = false }
    }
    fun clearHistory() = clipboardHistory.clear()
    fun releasePanel() { panel?.release(); panel = null }
    fun render(parent: LinearLayout, height: Int, views: KeyboardViews, onClose: (Boolean) -> Unit,
        onPasteCurrent: () -> Boolean, onPasteEntry: (String) -> Boolean) {
        releasePanel()
        panel = ClipboardPanel(context, views, handler, clipboardHistory,
            { open && allowed() }, { ClipboardHistory.readCurrent(clipboard) }, onClose,
            onPasteCurrent, { text -> open && allowed() && onPasteEntry(text) }).also { it.render(parent, height) }
    }
}
