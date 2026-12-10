package alsistemas.uaiteclado

/** Bounded, reversible prose edits at explicit word boundaries. Not a general grammar model. */
internal object AutomaticProse {
    private val sentenceBoundary = Regex("(?:[.!?] +|\\n)")
    private val plain = Regex("[\\p{L}\\p{M}]+(?: [\\p{L}\\p{M}]+)*")
    private val grammar = mapOf(
        "não quero mas nada" to "não quero mais nada",
        "quero mas um pouco" to "quero mais um pouco",
        "quero ir mais não posso" to "quero ir, mas não posso",
        "tentei mais não consegui" to "tentei, mas não consegui",
        "eu queria ir mais não consegui" to "eu queria ir, mas não consegui",
        "estou me sentindo mau" to "estou me sentindo mal",
        "vou a escola" to "vou à escola", "fui a escola" to "fui à escola",
        "vou a farmácia" to "vou à farmácia", "fui a farmácia" to "fui à farmácia",
        "vou a praia" to "vou à praia", "cheguei a conclusão" to "cheguei à conclusão",
        "preciso ajuda" to "preciso de ajuda", "precisamos ajuda" to "precisamos de ajuda",
        "não entendi o porque" to "não entendi o porquê",
        "não fui por que estava doente" to "não fui porque estava doente",
        "fiquei em casa por que choveu" to "fiquei em casa porque choveu"
    )
    private val greetings = listOf("olá tudo", "oi tudo", "olá como", "oi como", "bom dia pessoal", "boa tarde pessoal", "boa noite pessoal", "obrigado amigo", "obrigada amiga")
    private val questions = listOf("quanto custa", "como faço", "como funciona", "onde fica", "onde posso", "quando chega", "quantos dias", "quantas horas", "o que significa", "qual é", "quais são", "por que você", "por que isso")
    private fun cased(output: String, original: String) = if (original.first().isUpperCase()) output.replaceFirstChar(Char::uppercaseChar) else output
    private fun protected(raw: String, options: AutoCorrection.Options) = raw.split(' ').filter(String::isNotEmpty).any {
        options.protectedWord(it) || VocabularyLexicon.protects(it) || CityLexicon.contains(it)
    }
    fun decide(before: String, after: String, token: String, options: AutoCorrection.Options,
               limit: Int, separator: String): AutoCorrection.Change? {
        // Require end of editor, a typed separator and a non-conservative setting.
        if (!options.automaticProse || options.level == "safe" || after.isNotEmpty() || separator !in setOf(" ", "\n", ",", ".", "!", "?", ";", ":")) return null
        val span = SpacingCorrection.span(before, token, limit)
        if (options.spelling && span != null && !protected(span.original, options) && SpacingCorrection.eligible(span, null) &&
            (options.accents || !KeyboardLogic.hasAccentChange(WordForms.fold(span.original), span.replacement.lowercase(WordForms.locale)))) {
            return AutoCorrection.Change(span.original, span.replacement, before.dropLast(span.original.length).takeLast(24), after, contextual = true)
        }
        val start = sentenceBoundary.findAll(before).lastOrNull()?.range?.last?.plus(1) ?: 0
        if (start == 0 && before.length >= limit) return null
        val raw = before.substring(start)
        if (raw.length !in 4..64 || !plain.matches(raw) || raw.drop(1).any(Char::isUpperCase) || protected(raw, options)) return null
        val lower = WordForms.canonical(raw.lowercase(WordForms.locale))
        val rewrite = grammar[lower]?.takeIf { options.spelling && (options.accents || !KeyboardLogic.hasAccentChange(lower, it)) }
        val greeting = greetings.firstOrNull { lower == it || lower.startsWith("$it ") }
        val comma = if (greeting != null) {
            val cue = greeting.substringBeforeLast(' ')
            lower.substring(0, cue.length) + "," + lower.substring(cue.length)
        } else null
        val question = separator == "\n" && questions.any { cue ->
            lower.startsWith("$cue ") && lower.substring(cue.length + 1).split(' ').all(KeyboardLogic::isKnownWord)
        }
        val revised = rewrite ?: comma ?: lower
        val output = cased(if (question) "$revised?" else revised, raw)
        if (output == raw) return null
        return AutoCorrection.Change(raw, output, before.substring(0, start).takeLast(24), after, contextual = true)
    }
}
