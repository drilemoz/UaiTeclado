package com.alsistemas.uaiteclado

internal enum class WritingStyle(val key: String, val title: String) {
    NATURAL("natural", "Natural"), DIRECT("direct", "Direta"), ELABORATE("elaborate", "Elaborada")
}
internal data class WritingAlternative(val style: WritingStyle, val text: String)

/** Validate all fields before exposing any option. Duplicate text is shown only once. */
internal object WritingAlternatives {
    const val INSTRUCTION = "Produza três versões completas do trecho, preservando fatos, idioma, intenção e formatação pertinente. natural: linguagem fluida e próxima do original; direct: mais objetiva e concisa; elaborate: mais desenvolvida, sem inventar informações. Responda somente com o objeto JSON solicitado, sem comentários."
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
