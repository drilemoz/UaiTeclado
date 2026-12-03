package com.alsistemas.uaiteclado

/** Presentation rules only. WritingSession still validates authorization and editor snapshots. */
internal object WritingPanelRules {
    val operations = listOf(
        WritingCommand.GRAMMAR to "Corrigir",
        WritingCommand.IMPROVE to "Melhorar",
        WritingCommand.TRANSLATE to "Traduzir"
    )
    fun resultTitle(command: WritingCommand, hasSource: Boolean, unchanged: Boolean): String = when {
        !hasSource -> "Resultado anterior"
        unchanged -> "Sem alterações"
        command == WritingCommand.TRANSLATE -> "Tradução"
        command == WritingCommand.IMPROVE -> "Texto melhorado"
        else -> "Texto revisado"
    }
    fun canOfferReplacement(hasSource: Boolean, unchanged: Boolean) = hasSource && !unchanged
}
