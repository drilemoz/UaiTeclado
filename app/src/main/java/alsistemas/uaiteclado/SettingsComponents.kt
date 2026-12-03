package alsistemas.uaiteclado

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Shared settings UI; persistence and action policy stay in each caller. */
@Composable internal fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

@Composable internal fun SettingsLeadingIcon(symbol: Int) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            Icon(painterResource(symbol), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable internal fun SettingsSectionHeader(icon: Int, title: String, subtitle: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        SettingsLeadingIcon(icon)
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable internal fun SettingsSwitchRow(
    title: String, description: String, checked: Boolean, enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
        .padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium, color = colors.onSurface.copy(alpha = if (enabled) 1f else 0.38f))
            Text(description, style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant.copy(alpha = if (enabled) 1f else 0.38f))
        }
        // The row owns the only click target and accessibility action.
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable internal fun Toggle(prefs: Prefs, key: String, title: String, description: String,
    default: Boolean = true, onChanged: (Boolean) -> Unit = {}) {
    var on by remember(prefs, key, default) { mutableStateOf(prefs.bool(key, default)) }
    SettingsSwitchRow(title, description, on) { next ->
        on = next
        prefs.put(key, next)
        onChanged(next)
    }
}

@Composable internal fun SettingsRadioRow(title: String, selected: Boolean, subtitle: String? = null,
    onSelect: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)
        .padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        RadioButton(selected = selected, onClick = null)
        Column(Modifier.weight(1f)) {
            Text(title)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}


@Composable internal fun AppThemeChoiceRow(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        Triple("auto", "Automático", "Segue o Android"),
        Triple("light", "Claro", "Mais luminoso"),
        Triple("dark", "Escuro", "Menos brilho")
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (value, title, subtitle) ->
            FilterChip(
                selected = selected == value,
                onClick = { onSelect(value) },
                label = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(title)
                        Text(subtitle, style = MaterialTheme.typography.labelSmall)
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable internal fun KeyboardThemeCardGrid(selected: String, onSelect: (String) -> Unit) {
    val options = KeyboardPaletteDefaults.options
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (value, name) ->
                    KeyboardThemeCard(
                        title = name,
                        selected = selected == value,
                        mode = value,
                        onSelect = { onSelect(value) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable internal fun KeyboardThemeCard(
    title: String,
    selected: Boolean,
    mode: String,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val palette = remember(context, mode) { AndroidKeyboardTheme.resolve(context, mode) }
    OutlinedCard(
        onClick = onSelect,
        modifier = modifier,
        border = androidx.compose.foundation.BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Medium)
            KeyboardThemeMiniPreview(palette)
            Text(
                if (selected) "Selecionado" else "Toque para aplicar",
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable private fun KeyboardThemeMiniPreview(palette: KeyboardPalette) {
    val board = Color(palette.board)
    val key = Color(palette.key)
    val special = Color(palette.special)
    val accent = Color(palette.accent)
    val ink = Color(palette.ink)
    Column(
        Modifier.fillMaxWidth().background(board, RoundedCornerShape(12.dp)).padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            MiniThemeTool("⚙", ink, key, Modifier.weight(1f))
            MiniThemeTool("😀", ink, key, Modifier.weight(1f))
            MiniThemeTool("📋", ink, key, Modifier.weight(1f))
            MiniThemeTool("✨", ink, key, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            MiniThemeKey("q", key, ink, Modifier.weight(1f))
            MiniThemeKey("w", key, ink, Modifier.weight(1f))
            MiniThemeKey("e", key, ink, Modifier.weight(1f))
            MiniThemeKey("r", key, ink, Modifier.weight(1f))
            MiniThemeKey("↵", accent, Color(palette.onAccent), Modifier.weight(1.2f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            MiniThemeKey("123", special, ink, Modifier.weight(1.2f))
            MiniThemeKey("espaço", key, ink, Modifier.weight(2f))
            MiniThemeKey("⌫", special, ink, Modifier.weight(1.2f))
        }
    }
}

@Composable private fun MiniThemeTool(symbol: String, ink: Color, background: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.height(28.dp), color = background, shape = RoundedCornerShape(10.dp)) {
        Box(contentAlignment = Alignment.Center) { Text(symbol, color = ink) }
    }
}

@Composable private fun MiniThemeKey(label: String, background: Color, ink: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.height(26.dp), color = background, shape = RoundedCornerShape(8.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = ink, style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
    }
}

@Composable internal fun SettingsLinkRow(title: String, subtitle: String, icon: Int? = null, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick)
        .padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (icon != null) SettingsLeadingIcon(icon)
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("›", fontSize = 22.sp, color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.clearAndSetSemantics { })
    }
}
