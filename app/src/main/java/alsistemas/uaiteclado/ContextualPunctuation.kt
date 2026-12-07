package alsistemas.uaiteclado

/** Short, reversible, explicit prose suggestions; never automatic grammatical edits. */
object ContextualPunctuation {
    enum class Kind { COMMA, QUESTION, COLON, CLOSING, ELLIPSIS, GRAMMAR }
    data class Span(val original: String, val replacement: String, val kind: Kind)
    private val words = Regex("[\\p{L}\\p{M}]+(?: [\\p{L}\\p{M}]+)*")
    private val sentenceBoundary = Regex("(?:[.!?] +|\\n)")
    private val introductory = listOf("por isso", "além disso", "por exemplo", "no entanto", "por outro lado", "mesmo assim", "nesse caso", "em primeiro lugar", "ou seja", "portanto", "contudo", "entretanto", "todavia", "olá", "oi", "bom dia", "boa tarde", "boa noite", "sim", "não", "uai")
    private val address = setOf("amigo", "amiga", "pessoal", "gente", "senhor", "senhora", "mãe", "pai", "professor", "professora")
    private val questions = listOf("como você", "como faço", "como posso", "como funciona", "onde fica", "onde está", "onde posso", "quando você", "quando vai", "quando chega", "quanto custa", "quantos dias", "quantas horas", "qual é", "quais são", "o que você", "o que significa", "por que você", "por que isso", "você pode", "você sabe", "você quer", "será que")
    private val colon get() = SmartPunctuation.colonCues
    private val closers = mapOf('(' to ')', '“' to '”', '«' to '»', '"' to '"')
    private fun lower(s: String) = WordForms.canonical(s.lowercase(WordForms.locale))
    private fun starts(text: String, cue: String) = text == cue || text.startsWith("$cue ")
    private fun plain(text: String) = words.matches(text) && text.split(' ').all { token -> token.drop(1).none(Char::isUpperCase) && !WordForms.allUppercase(token) }

    internal fun span(before: String, limit: Int = 96): Span? {
        // Only a complete, bounded sentence fragment; reject structured tokens, tabs, numbers and mixed punctuation.
        val boundaryText = if (before.endsWith("... ")) before.dropLast(4) else before
        val start = sentenceBoundary.findAll(boundaryText).lastOrNull()?.range?.last?.plus(1) ?: 0
        if (start == 0 && before.length >= limit) return null
        val raw = before.substring(start)
        if (raw.isEmpty() || raw.length > 48) return null
        val openingIndex = raw.indexOfFirst { it in closers }
        if (openingIndex >= 0) {
            val left = raw.substring(0, openingIndex)
            val body = raw.substring(openingIndex + 1)
            if ((left.isEmpty() || (left.endsWith(' ') && plain(left.dropLast(1)))) && plain(body) && body.length >= 2)
                return Span(raw, raw + closers.getValue(raw[openingIndex]), Kind.CLOSING)
            return null
        }
        if (raw.endsWith("... ")) {
            val body = raw.dropLast(4)
            if (plain(body) && body.length >= 2) return Span(raw, "$body…", Kind.ELLIPSIS)
        }
        if (!plain(raw)) return null
        val text = lower(raw)
        val tokens = text.split(' ')
        if (text in colon) return Span(raw, "$raw:", Kind.COLON)
        for (cue in introductory) {
            if (!text.startsWith("$cue ")) continue
            val n = raw.split(' ').take(cue.count { it == ' ' } + 1).joinToString(" ").length
            val tail = text.substring(cue.length + 1)
            // Negative/affirmative particles only before explicit replies; never "não quero".
            if (cue in setOf("sim", "não") && !listOf("eu", "obrigado", "obrigada", "claro", "mas").any { starts(tail, it) }) continue
            // "bom dia de trabalho", "boa noite de sono" etc. are not greetings.
            if (cue in setOf("bom dia", "boa tarde", "boa noite") && !listOf("pessoal", "amigo", "amiga", "gente", "como", "tudo", "senhor", "senhora").any { starts(tail, it) }) continue
            return Span(raw, raw.substring(0, n) + "," + raw.substring(n), Kind.COMMA)
        }
        if (tokens.size >= 3 && tokens.first() in address && tokens[1] in setOf("você", "vocês", "por", "me", "como", "onde", "vamos")) {
            val n = raw.substringBefore(' ').length
            return Span(raw, raw.substring(0, n) + "," + raw.substring(n), Kind.COMMA)
        }
        val conjunction = tokens.indexOfFirst { it in setOf("mas", "porém", "contudo", "entretanto", "todavia") }
        if (conjunction >= 2 && conjunction < tokens.lastIndex && tokens.take(conjunction).none { it in setOf("não", "nem", "só", "somente", "apenas") }) {
            val n = raw.split(' ').take(conjunction).joinToString(" ").length
            return Span(raw, raw.substring(0, n) + "," + raw.substring(n), Kind.COMMA)
        }
        if (tokens.size >= 3 && questions.any { starts(text, it) }) return Span(raw, "$raw?", Kind.QUESTION)
        return null
    }

    // The final word should be complete enough to be recognized. Explicit edits never feed learning.
    internal fun eligible(span: Span, personal: PersonalDictionaryLogic.SuggestionIndex?): Boolean {
        if (span.kind == Kind.GRAMMAR) return ContextualGrammar.eligible(span, personal)
        if (span.kind == Kind.COLON) return lower(span.original) in colon
        val final = span.original.trimEnd(' ', '.').takeLastWhile { it.isLetter() || Character.getType(it) == Character.NON_SPACING_MARK.toInt() }
        return final.isNotEmpty() && (KeyboardLogic.isKnownWord(final) || personal?.containsWord(final) == true)
    }
}
