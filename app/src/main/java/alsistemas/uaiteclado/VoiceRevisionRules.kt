package alsistemas.uaiteclado

internal enum class VoiceRevisionMode(val label: String, val instruction: String) {
    NATURAL("Natural", ""),
    CORRECTED("Corrigido", "Corrija apenas ortografia, concordância e gramática em português brasileiro. Preserve palavras, tom e sentido sempre que possível."),
    SMART("Inteligente", "Melhore clareza e fluidez do ditado em português brasileiro. Preserve fatos, intenção e tom; não invente nem responda ao conteúdo.");
    companion object {
        const val PREF = "voice_revision_mode"
        fun from(value: String?) = entries.firstOrNull { it.name == value } ?: NATURAL
    }
}
internal object VoiceRevisionRules {
    const val MAX_INPUT = 1200
    fun eligible(mode: VoiceRevisionMode, text: String, commands: Boolean) =
        mode != VoiceRevisionMode.NATURAL && text.isNotBlank() && text.length <= MAX_INPUT &&
            !(commands && Regex("(?iu)\\bcomando\\b").containsMatchIn(text))
    fun output(original: String, revised: String?): String = revised?.trim()?.takeIf {
        it.isNotBlank() && it.length <= (original.length * 3 + 80).coerceAtMost(3600) &&
            it.none { c -> c == '\uFFFC' || (c.isISOControl() && c !in "\n\t") }
    } ?: original
}
