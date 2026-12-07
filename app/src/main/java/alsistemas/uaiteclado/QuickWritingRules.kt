package alsistemas.uaiteclado

/** A single explicit tap authorizes grammar correction only, never a different writing operation. */
internal object QuickWritingRules {
    const val PREF = "writing_quick_correction"
    const val DEFAULT_ENABLED = true
    const val FLUENCY_PREF = "writing_quick_fluency"
    fun instruction(operation: String, fluency: Boolean) = operation +
        (if (fluency) " Melhore levemente a fluidez, somente quando necessário." else "") +
        " Preserve sentido, fatos, nomes e formatação. Não acrescente nem omita informações."
    enum class Completion { APPLY, UNCHANGED, REVIEW }
    fun start(requested: Boolean, configured: Boolean, consent: Boolean, translate: Boolean) =
        requested && configured && consent && !translate
    fun completion(enabled: Boolean, authorized: Boolean, command: WritingCommand,
                   snapshot: WritingSnapshot?, span: WritingSpan?, output: String?): Completion {
        if (!enabled || !authorized || command != WritingCommand.GRAMMAR || snapshot == null || span == null ||
            !span.valid(snapshot.text.length) || output.isNullOrBlank()) return Completion.REVIEW
        val original = snapshot.text.substring(span.start, span.end)
        if (output == original) return Completion.UNCHANGED
        if (!WritingIntentGuard.accepts(command, original, output)) return Completion.REVIEW
        return if (WritingAlternatives.canReplace(snapshot, span, output)) Completion.APPLY else Completion.REVIEW
    }
}
