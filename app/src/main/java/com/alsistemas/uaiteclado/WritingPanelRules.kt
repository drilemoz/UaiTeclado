package com.alsistemas.uaiteclado

/** Presentation rules only. WritingSession still validates authorization and editor snapshots. */
internal enum class WritingEntry {
    CORRECT, IMPROVE_MENU, TRANSLATE, FULL;
    fun command(preferred: WritingCommand) = when (this) {
        CORRECT -> WritingCommand.GRAMMAR
        IMPROVE_MENU -> WritingCommand.IMPROVE
        TRANSLATE -> WritingCommand.TRANSLATE
        FULL -> preferred
    }
    fun autoSubmit(command: WritingCommand) = this != IMPROVE_MENU && command != WritingCommand.TRANSLATE
}

internal object WritingPanelRules {
    val improvementTools = listOf(WritingCommand.IMPROVE, WritingCommand.REWRITE, WritingCommand.PROFESSIONAL,
        WritingCommand.INFORMAL, WritingCommand.SHORTEN, WritingCommand.EXPAND, WritingCommand.SUMMARY,
        WritingCommand.SPELLING, WritingCommand.CUSTOM)
    fun toolTitle(command: WritingCommand) = if (command == WritingCommand.IMPROVE) "3 alternativas" else command.title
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
