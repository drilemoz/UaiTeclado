package alsistemas.uaiteclado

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

/** Equal-width vertical icon/label shortcuts, above the suggestions. */
internal class KeyboardToolbar(private val context: Context, private val views: KeyboardViews) {
    fun render(base: LinearLayout, state: KeyboardToolbarState, onAi: () -> Unit, onAiLong: () -> Unit, onTranslate: () -> Unit, onImprove: () -> Unit, onPaste: () -> Unit,
        onEmoji: () -> Unit, onClipboard: () -> Unit, onSettings: () -> Unit, onVoice: () -> Unit, pins: List<KeyboardToolbarState.Tool>, onCustomize: () -> Unit, onVoiceSettings: () -> Unit, onUndo: () -> Unit, onRedo: () -> Unit, menuOrder: List<KeyboardToolbarState.Tool>, unpinnedFirst: Boolean, onCapture: (() -> Unit)? = null) {
        if (!state.hasVisibleTools() && onCapture == null) return
        val g = KeyboardGeometry
        val container = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        base.addView(container, LinearLayout.LayoutParams(-1, -2))
        fun newRow() = views.row(container, g.TOOL_PADDING_X).apply {
            isMotionEventSplittingEnabled = true
            setPadding(views.dp(g.TOOL_PADDING_X), views.dp(g.TOOL_PADDING_Y), views.dp(g.TOOL_PADDING_X), views.dp(g.TOOL_PADDING_Y))
        }
        var tools = newRow()
        var columns = 1
        var menuItems = 0
        var expanded = false
        lateinit var redraw: () -> Unit
        fun tool(resource: Int, label: String, description: String, selected: Boolean = false,
                 enabled: Boolean = true, loading: Boolean = false, menuControl: Boolean = false, longAction: (() -> Unit)? = null, action: () -> Unit) {
            if (expanded && menuItems > 0 && menuItems % columns == 0) tools = newRow()
            val iconSize = if (expanded) g.MENU_TOOL_ICON_SIZE else g.TOOL_ICON_SIZE
            val labelSize = if (expanded) g.MENU_TOOL_TEXT_SIZE else g.TOOL_TEXT_SIZE
            val height = if (expanded) g.MENU_TOOL_HEIGHT else g.TOOL_HEIGHT
            val color = if (selected) views.accent else views.ink
            val item = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                isEnabled = enabled
                isSelected = selected
                isFocusable = enabled
                contentDescription = description
                tooltipText = description
                val margin = views.dp(g.TOOL_MARGIN)
                background = InsetDrawable(StateListDrawable().apply {
                    addState(intArrayOf(android.R.attr.state_pressed), views.rounded(views.pressed, g.TOOL_RADIUS))
                    addState(intArrayOf(), views.rounded(if (selected) views.specialColor else views.toolbarColor, g.TOOL_RADIUS))
                }, margin, 0, margin, 0)
                setPadding(margin + views.dp(1), views.dp(2), margin + views.dp(1), views.dp(2))
                alpha = if (enabled) 1f else .55f
                if (enabled) {
                    setOnClickListener { if (expanded && !menuControl) { expanded = false; redraw() }; action() }
                    if (longAction != null) setOnLongClickListener { if (expanded) { expanded = false; redraw() }; longAction(); true }
                }
            }
            val icon = ImageView(context).apply {
                setImageResource(resource); setColorFilter(color)
                scaleType = ImageView.ScaleType.FIT_CENTER
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            val text = TextView(context).apply {
                this.text = label
                textSize = labelSize.toFloat()
                setTextColor(color)
                gravity = Gravity.CENTER
                includeFontPadding = false
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
                setAutoSizeTextTypeUniformWithConfiguration(7, labelSize, 1, TypedValue.COMPLEX_UNIT_SP)
            }
            val indicator: View = if (loading) android.widget.ProgressBar(context).apply {
                isIndeterminate = true
                indeterminateTintList = android.content.res.ColorStateList.valueOf(color)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            } else icon
            item.addView(indicator, LinearLayout.LayoutParams(views.dp(iconSize), views.dp(iconSize)))
            if (state.showLabels || expanded) item.addView(text, LinearLayout.LayoutParams(-1, views.dp(if (expanded) 14 else 16)).apply { topMargin = views.dp(g.TOOL_GAP) })
            tools.addView(item, LinearLayout.LayoutParams(0, views.dp(height), g.TOOL_WEIGHT))
            if (expanded) menuItems++
        }
        fun shortcutItem(shortcut: KeyboardToolbarState.Tool) {
            val resource = shortcut.iconResource()
            val label = shortcut.title
            when (shortcut) {
                KeyboardToolbarState.Tool.CORRECT -> tool(resource, if (state.aiBusy) "Corrigindo…" else label, when {
                    state.aiBusy -> "Corrigindo com Gemini. Toque para cancelar."
                    state.quickCorrection -> "Corrigir e substituir com Gemini. Segure para revisar."
                    else -> "Corrigir com revisão manual"
                }, state.aiOpen || state.aiBusy, loading = state.aiBusy, longAction = onAiLong, action = onAi)
                KeyboardToolbarState.Tool.TRANSLATE -> tool(resource, label, "Tradutor Gemini", enabled = !state.aiBusy, action = onTranslate)
                KeyboardToolbarState.Tool.IMPROVE -> tool(resource, label, "Menu de melhorias Gemini", enabled = !state.aiBusy, action = onImprove)
                KeyboardToolbarState.Tool.SETTINGS -> tool(resource, label, "Ajustes", action = onSettings)
                KeyboardToolbarState.Tool.EMOJI -> tool(resource, label, if (state.emojiOpen) "Voltar às letras" else "Emojis", state.emojiOpen, action = onEmoji)
                KeyboardToolbarState.Tool.CLIPBOARD -> tool(resource, label, if (state.clipboardOpen) "Voltar ao teclado" else "Área de transferência", state.clipboardOpen, action = onClipboard)
                KeyboardToolbarState.Tool.VOICE -> tool(resource, label, "Ditado por voz; segure para configurações", longAction = onVoiceSettings, action = onVoice)
                KeyboardToolbarState.Tool.UNDO -> tool(resource, label, "Desfazer edição no aplicativo", action = onUndo)
                KeyboardToolbarState.Tool.REDO -> tool(resource, label, "Refazer edição no aplicativo", action = onRedo)
                KeyboardToolbarState.Tool.PASTE -> tool(resource, label, "Colar conteúdo atual", action = onPaste)
            }
        }
        redraw = {
            val menuTools = if (expanded) state.menuTools(menuOrder, pins, unpinnedFirst) else emptyList()
            val widthDp = if (container.width > 0) (container.width / context.resources.displayMetrics.density).toInt()
                else context.resources.configuration.screenWidthDp
            columns = g.menuColumns(widthDp - 2 * g.TOOL_PADDING_X,
                1 + (if (onCapture != null) 1 else 0) + (if (state.settings) 1 else 0) + menuTools.size)
            menuItems = 0
            container.removeAllViews()
            tools = newRow()
            tool(R.drawable.ic_toolbar_menu, if (expanded) "Fechar" else "Menu", if (onCapture != null) "Menu de ferramentas; segure para capturar o teclado" else "Menu de ferramentas", expanded, menuControl = true, longAction = onCapture) { expanded = !expanded; redraw() }
            if (!expanded) state.pinnedTools(pins).forEach(::shortcutItem)
            else {
                // All enabled tools remain available in a compact grid, without a scroller.
                if (onCapture != null) tool(R.drawable.ic_toolbar_capture, "Captura", "Salvar imagem somente do teclado", action = onCapture)
                if (state.settings) tool(R.drawable.ic_toolbar_settings, "Organizar", "Personalizar atalhos", action = onCustomize)
                menuTools.forEach(::shortcutItem)
                // Keep the last row aligned with the previous rows.
                val missing = (columns - menuItems % columns) % columns
                repeat(missing) {
                    tools.addView(View(context), LinearLayout.LayoutParams(0, views.dp(g.MENU_TOOL_HEIGHT), g.TOOL_WEIGHT))
                }
            }
        }
        redraw()
    }
}
