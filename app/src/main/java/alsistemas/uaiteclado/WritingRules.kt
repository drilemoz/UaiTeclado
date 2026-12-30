package alsistemas.uaiteclado

import java.text.BreakIterator
import java.util.Locale

internal enum class WritingScope(val title: String) { SELECTION("Seleção"), SENTENCE("Frase"), PARAGRAPH("Parágrafo") }
internal enum class WritingCommand(val title: String, val instruction: String) {
    SPELLING("Ortografia", "Corrija somente ortografia e acentuação."),
    GRAMMAR("Gramática", "Corrija todos os erros do texto inteiro, frase por frase: ortografia, acentuação (inclusive palavras digitadas sem acento), concordância, regência, crase, conjugação, maiúsculas e pontuação. Releia antes de responder. Não responda ao conteúdo. Só devolva o texto igual se não houver nenhum erro."),
    IMPROVE("Melhorar", "Melhore a clareza e a fluidez sem mudar o sentido nem responder ao conteúdo."),
    REWRITE("Reescrever", "Reescreva de forma natural preservando o sentido."),
    PROFESSIONAL("Profissional", "Use tom profissional."), INFORMAL("Informal", "Use tom informal natural."),
    SHORTEN("Encurtar", "Reduza o tamanho do texto mantendo todos os fatos e a intenção, sem resumir informações essenciais."),
    SUMMARY("Resumir", "Resuma preservando as informações essenciais."), EXPAND("Expandir", "Expanda com clareza sem inventar fatos."),
    TRANSLATE("Traduzir", "Traduza para o idioma solicitado."), CUSTOM("Personalizada", "Siga a instrução de revisão solicitada.")
}
internal data class WritingSpan(val start: Int, val end: Int) {
    fun valid(length: Int) = start >= 0 && end >= start && end <= length
}
internal data class WritingSnapshot(val text: String, val selection: WritingSpan) {
    override fun toString() = "WritingSnapshot([redacted], selection=$selection)"
}
internal object WritingRules {
    const val CONSENT_VERSION = 2
    /** A completed response may remain copy-only, never reattached to a different target. */
    fun copyOnlyResult(result: String?, requested: Boolean, authorized: Boolean): String? =
        result.takeIf { requested && authorized }
    fun savedCommand(value: String?) = WritingCommand.entries.firstOrNull { it.name == value && it !in listOf(WritingCommand.CUSTOM, WritingCommand.TRANSLATE) } ?: WritingCommand.GRAMMAR
    fun savedLanguage(value: String?) = value?.takeIf { it in languages } ?: "Inglês"
    const val TRANSLATION_SCOPE_PREF = "translation_scope"
    fun savedTranslationScope(value: String?) = if (value == WritingScope.SENTENCE.name) WritingScope.SENTENCE else WritingScope.PARAGRAPH
    fun defaultScope(snapshot: WritingSnapshot?, preferred: WritingScope = WritingScope.SENTENCE) =
        if (snapshot?.selection?.let { it.start != it.end } == true) WritingScope.SELECTION
        else if (preferred == WritingScope.PARAGRAPH) WritingScope.PARAGRAPH else WritingScope.SENTENCE
    fun isProofreading(command: WritingCommand) = command == WritingCommand.GRAMMAR || command == WritingCommand.SPELLING
    /** Proofreading covers the whole paragraph, so errors outside the cursor's sentence are not left behind. */
    fun commandScope(snapshot: WritingSnapshot?, command: WritingCommand, translation: WritingScope): WritingScope {
        val preferred = when {
            command == WritingCommand.TRANSLATE -> translation
            isProofreading(command) -> WritingScope.PARAGRAPH
            else -> WritingScope.SENTENCE
        }
        val scope = defaultScope(snapshot, preferred)
        // A paragraph over the input limit still allows its current sentence.
        return if (isProofreading(command) && scope == WritingScope.PARAGRAPH && snapshot != null && span(snapshot, scope) == null)
            WritingScope.SENTENCE else scope
    }
    private const val OBJECT_REPLACEMENT = '\uFFFC'
    const val MAX_EDITOR = 24_000
    const val MAX_INPUT = 4_000
    const val MAX_OUTPUT = 8_000
    const val CUSTOM_PREF = "writing_custom_instruction"
    val languages = listOf("Português (Brasil)", "Inglês", "Espanhol", "Francês", "Italiano", "Alemão")
    /** Accept only a complete, matching surrounding snapshot with known absolute offset. */
    fun snapshotFromSurrounding(text: String, surrounding: String, offset: Int, start: Int, end: Int): WritingSnapshot? {
        val sel = WritingSpan(minOf(start,end), maxOf(start,end))
        if (offset != 0 || text.length > MAX_EDITOR || text != surrounding || !sel.valid(text.length)) return null
        return WritingSnapshot(text,sel)
    }
    /** Derive selection from the live editor, not a potentially stale ExtractedText selection. */
    fun snapshotFromFragments(text: String, before: String, selected: String, after: String): WritingSnapshot? {
        if (text.length > MAX_EDITOR || before.length + selected.length + after.length != text.length) return null
        val end = before.length + selected.length
        if (!text.startsWith(before) || !text.regionMatches(before.length,selected,0,selected.length) || !text.endsWith(after)) return null
        return WritingSnapshot(text, WritingSpan(before.length,end))
    }
    fun span(snapshot: WritingSnapshot, scope: WritingScope): WritingSpan? {
        val text = snapshot.text; val sel = snapshot.selection
        if (text.length > MAX_EDITOR || !sel.valid(text.length)) return null
        if (sel.start != sel.end) return sel.takeIf { scope == WritingScope.SELECTION && usable(text, it) }
        if (scope == WritingScope.SELECTION || text.isEmpty()) return null
        val cursor = sel.start
        val start = if (cursor == 0) 0 else text.lastIndexOfAny(charArrayOf('\n', '\r', OBJECT_REPLACEMENT), cursor - 1) + 1
        val end = text.indexOfAny(charArrayOf('\n', '\r', OBJECT_REPLACEMENT), cursor).let { if (it < 0) text.length else it }
        if (start >= end) return null
        var a = start; var b = end
        if (scope == WritingScope.SENTENCE) {
            val paragraph = text.substring(start, end)
            val iterator = BreakIterator.getSentenceInstance(Locale.forLanguageTag("pt-BR")); iterator.setText(paragraph)
            val pos = (cursor - start).coerceIn(0, paragraph.length)
            val probe = if (pos == paragraph.length) pos - 1 else pos
            a = start + iterator.preceding(probe + 1).let { if (it == BreakIterator.DONE) 0 else it }
            b = start + iterator.following(probe).let { if (it == BreakIterator.DONE) paragraph.length else it }
        }
        while (a < b && text[a].isWhitespace()) a++
        while (b > a && text[b - 1].isWhitespace()) b--
        return WritingSpan(a,b).takeIf { usable(text, it) }
    }
    fun usable(text: String, span: WritingSpan) = span.valid(text.length) && span.end - span.start in 1..MAX_INPUT &&
        !splitsSurrogate(text, span.start) && !splitsSurrogate(text, span.end) && text.substring(span.start,span.end).let { it.isNotBlank() && OBJECT_REPLACEMENT !in it }
    private fun splitsSurrogate(text: String, i: Int) = i in 1 until text.length && Character.isHighSurrogate(text[i-1]) && Character.isLowSurrogate(text[i])
    fun expected(snapshot: WritingSnapshot, span: WritingSpan, result: String): WritingSnapshot? {
        if (!span.valid(snapshot.text.length) || result.length > MAX_OUTPUT || OBJECT_REPLACEMENT in result ||
            OBJECT_REPLACEMENT in snapshot.text.substring(span.start, span.end) || splitsSurrogate(snapshot.text,span.start) || splitsSurrogate(snapshot.text,span.end)) return null
        val updated = snapshot.text.replaceRange(span.start, span.end, result)
        if (updated.length > MAX_EDITOR) return null
        val cursor = span.start + result.length
        return WritingSnapshot(updated, WritingSpan(cursor,cursor))
    }
    /** Single changed region (not a word-by-word diff); boundaries never split surrogate pairs. */
    fun changedRegions(original: String, result: String): Pair<WritingSpan, WritingSpan>? {
        if (original == result) return null
        var prefix = 0
        val common = minOf(original.length, result.length)
        while (prefix < common && original[prefix] == result[prefix]) prefix++
        while (splitsSurrogate(original,prefix) || splitsSurrogate(result,prefix)) prefix--
        var suffix = 0
        while (suffix < common - prefix && original[original.length-1-suffix] == result[result.length-1-suffix]) suffix++
        while (splitsSurrogate(original,original.length-suffix) || splitsSurrogate(result,result.length-suffix)) suffix--
        return WritingSpan(prefix,original.length-suffix) to WritingSpan(prefix,result.length-suffix)
    }
    fun command(command: WritingCommand, extra: String): String? = when(command) {
        WritingCommand.TRANSLATE -> extra.takeIf { it in languages }?.let { "Detecte automaticamente o idioma de origem. Idioma de destino: $it. Traduza preservando sentido, nomes próprios e formatação; se já estiver nesse idioma, mantenha o texto." }
        WritingCommand.CUSTOM -> extra.trim().takeIf { it.isNotBlank() && it.length <= 500 }?.let { "${command.instruction} Instrução: $it" }
        else -> command.instruction
    }
}
