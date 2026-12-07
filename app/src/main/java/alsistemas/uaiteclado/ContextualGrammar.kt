package alsistemas.uaiteclado

/** Explicit, bounded revision of common Brazilian Portuguese constructions.
 * These are alternatives for the user, not evidence for automatic correction. */
internal object ContextualGrammar {
    private val boundary = Regex("(?:[.!?] +|\\n)")
    private val prose = Regex("[\\p{L}\\p{M}]+(?: [\\p{L}\\p{M}]+)*")
    // Exact constructions avoid inferring a subject, gender, tense or meaning from a single word.
    private val examples = mapOf(
        // Subjunctive and future subjunctive.
        "espero que você está" to "espero que você esteja",
        "espero que ele está" to "espero que ele esteja",
        "espero que ela está" to "espero que ela esteja",
        "espero que vocês estão" to "espero que vocês estejam",
        "espero que tudo está bem" to "espero que tudo esteja bem",
        "espero que você consegue" to "espero que você consiga",
        "espero que você pode" to "espero que você possa",
        "espero que você tem" to "espero que você tenha",
        "tomara que ele vem" to "tomara que ele venha",
        "tomara que ela vem" to "tomara que ela venha",
        "tomara que dá certo" to "tomara que dê certo",
        "quero que você faz" to "quero que você faça",
        "quero que você vem" to "quero que você venha",
        "é importante que você sabe" to "é importante que você saiba",
        "quando eu ver você" to "quando eu vir você",
        "quando você ver isso" to "quando você vir isso",
        "se eu ver isso" to "se eu vir isso",
        "se você fazer isso" to "se você fizer isso",
        // Regência e crase: somente construções com complemento explícito.
        "vou a escola" to "vou à escola", "fui a escola" to "fui à escola",
        "vou a farmácia" to "vou à farmácia", "fui a farmácia" to "fui à farmácia",
        "vou a praia" to "vou à praia", "fui a praia" to "fui à praia",
        "cheguei a conclusão" to "cheguei à conclusão",
        "voltei a cidade" to "voltei à cidade",
        "a medida que" to "à medida que",
        "graças a ajuda" to "graças à ajuda", "em relação a proposta" to "em relação à proposta",
        "obedeço o regulamento" to "obedeço ao regulamento",
        "obedecer o regulamento" to "obedecer ao regulamento",
        "gosto música" to "gosto de música", "gostamos música" to "gostamos de música",
        "preciso ajuda" to "preciso de ajuda", "precisamos ajuda" to "precisamos de ajuda",
        // Homophones: preserve legitimate uses outside these contexts.
        "quero ir mais não posso" to "quero ir, mas não posso",
        "eu queria ir mais não consegui" to "eu queria ir, mas não consegui",
        "tentei mais não consegui" to "tentei, mas não consegui",
        "não quero mas nada" to "não quero mais nada",
        "quero mas um pouco" to "quero mais um pouco",
        "ele passou mau" to "ele passou mal", "ela passou mau" to "ela passou mal",
        "estou me sentindo mau" to "estou me sentindo mal",
        "ele está de mal humor" to "ele está de mau humor",
        "ela está de mal humor" to "ela está de mau humor",
        "foi um mal exemplo" to "foi um mau exemplo",
        "agente vai viajar" to "a gente vai viajar", "agente precisa conversar" to "a gente precisa conversar",
        "agente se conhece" to "a gente se conhece",
        "o a gente de saúde" to "o agente de saúde",
        "porque você saiu" to "por que você saiu?", "porquê você saiu" to "por que você saiu?",
        "porque você não veio" to "por que você não veio?",
        "porque isso aconteceu" to "por que isso aconteceu?",
        "você saiu por que" to "você saiu por quê?", "você não veio por que" to "você não veio por quê?",
        "não entendi o porque" to "não entendi o porquê", "qual é o porque" to "qual é o porquê?",
        "não fui por que estava doente" to "não fui porque estava doente",
        "fiquei em casa por que choveu" to "fiquei em casa porque choveu",
        // Common revisions; meaning is preserved and no style changes are imposed.
        "há dois anos atrás" to "há dois anos", "há três dias atrás" to "há três dias",
        "fazem dois anos" to "faz dois anos", "houveram problemas" to "houve problemas",
        "menas pessoas" to "menos pessoas", "menas coisas" to "menos coisas",
        "estou meia cansada" to "estou meio cansada",
        "ela está meia cansada" to "ela está meio cansada"
    )
    private val person = mapOf("eu" to 0, "ele" to 1, "ela" to 1, "você" to 1, "a gente" to 1,
        "nós" to 2, "eles" to 3, "elas" to 3, "vocês" to 3)
    // Only forms of the same tense; never change an infinitive or an omitted subject.
    private val verbFamilies = listOf(
        listOf("venho", "vem", "vimos", "vêm"), listOf("tenho", "tem", "temos", "têm"),
        listOf("fiz", "fez", "fizemos", "fizeram"), listOf("fui", "foi", "fomos", "foram"),
        listOf("estive", "esteve", "estivemos", "estiveram"), listOf("pude", "pôde", "pudemos", "puderam"),
        listOf("disse", "disse", "dissemos", "disseram"), listOf("trouxe", "trouxe", "trouxemos", "trouxeram"),
        listOf("vi", "viu", "vimos", "viram"), listOf("recebi", "recebeu", "recebemos", "receberam")
    )
    private val verbs = verbFamilies.flatMap { family -> family.distinct().map { it to family } }
        .groupBy({ it.first }, { it.second })
    private val nouns = mapOf("arquivos" to false, "aplicativos" to false, "livros" to false, "documentos" to false,
        "bicicletas" to true, "mensagens" to true, "baterias" to true, "tarefas" to true)
    private val adjectives = listOf(listOf("novo", "nova", "novos", "novas"), listOf("antigo", "antiga", "antigos", "antigas"),
        listOf("pequeno", "pequena", "pequenos", "pequenas"), listOf("bonito", "bonita", "bonitos", "bonitas"),
        listOf("caro", "cara", "caros", "caras"), listOf("barato", "barata", "baratos", "baratas"))
    private val adjectiveByForm = adjectives.flatMap { family -> family.map { it to family } }.toMap()
    private val repeatableErrors = setOf("de", "do", "da", "dos", "das", "em", "no", "na", "para", "com", "que", "o", "a", "os", "as")
    private fun agreement(text: String): String? {
        val subject = text.substringBeforeLast(' ', "")
        val verb = text.substringAfterLast(' ')
        val p = person[subject]
        if (p != null) {
            // 'vimos' belongs to ver and vir; 'recebemos' may indicate past or present.
            // A valid form in any matching family wins; otherwise require consensus.
            val targets = verbs[verb].orEmpty().map { it[p] }.distinct()
            return targets.singleOrNull()?.takeUnless { it == verb }?.let { "$subject $it" }
        }
        val t = text.split(' ')
        if (t.size != 3) return null
        val feminine = nouns[t[1]] ?: return null
        if (t[0] !in (if (feminine) setOf("as", "umas", "minhas", "nossas") else setOf("os", "uns", "meus", "nossos"))) return null
        return adjectiveByForm[t[2]]?.get(if (feminine) 3 else 2)?.takeUnless { it == t[2] }?.let { "${t[0]} ${t[1]} $it" }
    }
    private fun repetition(text: String): String? {
        val t = text.split(' ')
        // Require a word on both sides; never remove emphatic repetitions or repeated final prefixes.
        val matches = (1 until t.lastIndex - 1).filter { t[it] == t[it+1] && t[it] in repeatableErrors }
        val index = matches.singleOrNull() ?: return null
        return t.filterIndexed { i, _ -> i != index + 1 }.joinToString(" ")
    }
    internal fun span(before: String, limit: Int = 96): ContextualPunctuation.Span? {
        val start = boundary.findAll(before).lastOrNull()?.range?.last?.plus(1) ?: 0
        if (start == 0 && before.length >= limit) return null
        val raw = before.substring(start)
        if (raw.length !in 4..64 || !prose.matches(raw) || raw.drop(1).any(Char::isUpperCase) || WordForms.allUppercase(raw)) return null
        val text = WordForms.canonical(raw.lowercase(WordForms.locale))
        val replacement = examples[text] ?: agreement(text) ?: repetition(text) ?: return null
        val cased = if (raw.first().isUpperCase()) replacement.replaceFirstChar(Char::uppercaseChar) else replacement
        return ContextualPunctuation.Span(raw, cased, ContextualPunctuation.Kind.GRAMMAR)
    }
    internal fun eligible(span: ContextualPunctuation.Span, personal: PersonalDictionaryLogic.SuggestionIndex?): Boolean {
        // Conservatively honor any explicitly protected word anywhere in this short edit.
        return span.kind == ContextualPunctuation.Kind.GRAMMAR &&
            span.original.split(' ').none { personal?.containsWord(it) == true }
    }
}
