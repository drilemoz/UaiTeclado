package alsistemas.uaiteclado

internal enum class WritingStyle(val key: String, val title: String) {
    NATURAL("natural", "Natural"), DIRECT("direct", "Direta"), ELABORATE("elaborate", "Elaborada")
}
internal data class WritingAlternative(val style: WritingStyle, val text: String)

/** Validate all fields before exposing any option. Duplicate text is shown only once. */
internal object WritingAlternatives {
    const val INSTRUCTION = "Três versões completas no idioma original: natural (fluida), direct (concisa), elaborate (desenvolvida, sem inventar fatos). Cada versão deve reformular o texto de origem, nunca respondê-lo; mantenha perguntas e pedidos como tais nas três versões."
    fun validate(values: Map<WritingStyle, String?>): List<WritingAlternative>? {
        val options = WritingStyle.entries.map { style ->
            val text = values[style] ?: return null
            if (text.isBlank() || text.length > WritingRules.MAX_OUTPUT || '\uFFFC' in text) return null
            WritingAlternative(style, text)
        }
        return options.distinctBy { it.text.trim() }
    }
    fun select(options: List<WritingAlternative>, style: WritingStyle): WritingAlternative? =
        options.firstOrNull { it.style == style }
    fun canReplace(snapshot: WritingSnapshot?, span: WritingSpan?, text: String?): Boolean =
        snapshot != null && span != null && text != null && span.valid(snapshot.text.length) &&
            text != snapshot.text.substring(span.start, span.end) && WritingRules.expected(snapshot, span, text) != null
}
