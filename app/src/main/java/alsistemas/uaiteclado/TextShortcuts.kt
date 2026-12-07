package alsistemas.uaiteclado

import java.util.Locale

internal object TextShortcuts {
    const val ENABLED = "text_shortcuts_enabled"
    const val KEY = "text_shortcuts_entries"
    const val MAX = 100
    private val token = Regex("[a-z][a-z0-9]{1,19}")
    fun key(raw: String): String? = raw.trim().lowercase(Locale.ROOT).takeIf { token.matches(it) }
    fun validText(raw: String) = raw.isNotBlank() && raw.length <= 500 && raw.none { it.isISOControl() && it != '\n' && it != '\t' }
    fun match(before: String, after: String, entries: Map<String, String>): Pair<String, String>? {
        if (after.isNotEmpty() && !after.first().isWhitespace()) return null
        val original = before.takeLastWhile { !it.isWhitespace() }
        val normalized = key(original) ?: return null
        return entries[normalized]?.takeIf(::validText)?.let { original to it }
    }
}
