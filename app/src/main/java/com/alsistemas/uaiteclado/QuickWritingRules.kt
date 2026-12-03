package com.alsistemas.uaiteclado

/** A single explicit tap authorizes grammar correction only, never a different writing operation. */
internal object QuickWritingRules {
    const val PREF = "writing_quick_correction"
    const val DEFAULT_ENABLED = true
    const val FLUENCY_PREF = "writing_quick_fluency"
    fun instruction(operation: String, fluency: Boolean) = operation +
        (if (fluency) " Melhore levemente a fluidez, somente quando necessário." else "") +
        " Preserve rigorosamente o sentido, os fatos, os nomes e a formatação. Não acrescente nem omita informações."
    enum class Completion { APPLY, UNCHANGED, REVIEW }
    fun start(requested: Boolean, configured: Boolean, consent: Boolean, translate: Boolean) =
        requested && configured && consent && !translate
    fun completion(enabled: Boolean, authorized: Boolean, command: WritingCommand,
                   snapshot: WritingSnapshot?, span: WritingSpan?, output: String?): Completion {
        if (!enabled || !authorized || command != WritingCommand.GRAMMAR || snapshot == null || span == null ||
            !span.valid(snapshot.text.length) || output.isNullOrBlank()) return Completion.REVIEW
        if (output == snapshot.text.substring(span.start, span.end)) return Completion.UNCHANGED
        return if (WritingAlternatives.canReplace(snapshot, span, output)) Completion.APPLY else Completion.REVIEW
    }
}
