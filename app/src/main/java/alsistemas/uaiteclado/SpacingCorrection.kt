package alsistemas.uaiteclado

/** Bounded, manual-only edits. No sentence rewriting, no storage, no network. */
object SpacingCorrection {
    enum class Kind { SPLIT, JOIN, DUPLICATE }
    data class Span(val original: String, val replacement: String, val kind: Kind)

    // Deliberately narrow: arbitrary concatenation of known words is ambiguous.
    private val joins = listOf(
        "tele fone", "tele visão", "com putador",
        "comu nicação", "infor mação", "infor mática", "tecno logia", "progra mação",
        "apli cativo", "dicio nário", "cor reção", "auto correção", "reini ciar", "atua lizar",
        "con figurar", "con figuração", "inter net", "foto grafia", "ener gia", "bate ria",
        "carre gador", "con versar", "con versa", "traba lho", "esta cionamento", "trans porte",
        "super mercado", "restau rante", "ani versário", "obri gado", "obri gada", "ama nhã",
        "pre ciso", "con seguir", "con hecer", "res ponder", "re solver",
        "orga nizar", "plane jar", "des canso", "saú de", "cora ção", "jabu ticaba",
        "bi cicleta", "cami nhada", "via gem", "cacho rro", "pas sarinho",
        "conhe cimento", "docu mento", "ende reço", "en comenda"
    ).associateWith { it.replace(" ", "") }
    private val splits = listOf(
        "eu quero", "eu posso", "eu preciso", "eu tenho", "eu gosto", "eu acho", "eu vou",
        "ele quer", "ela quer", "ele pode", "ela pode", "nós vamos", "você pode", "você quer",
        "você sabe", "não sei", "não posso", "não quero", "não tenho", "não consigo", "não funciona",
        "já estou", "já fiz", "já sei", "estou aqui", "estou bem", "estou indo", "estou fazendo",
        "tudo certo", "tudo bem", "muito bom", "muito boa", "boa noite", "boa tarde", "bom dia",
        "me ajuda", "me avisa", "me fala", "me explica", "me manda", "me mostra", "me diga",
        "por favor", "por isso", "por aqui", "para você", "para mim", "para casa", "com você",
        "com calma", "sem pressa", "de novo", "de manhã", "de noite", "até amanhã", "até logo",
        "em casa", "na cidade", "no trabalho", "no celular", "o que", "a partir",
        "mais tarde", "menos mal", "faz sentido", "faz tempo", "vai dar", "vai ficar",
        "quero saber", "quero ver", "pode ser", "pode fazer", "vamos lá", "vamos ver"
    ).groupBy { it.replace(" ", "") }
        .filterValues { it.size == 1 }.mapValues { it.value.single() }
    private val splitAliases = splits.entries.groupBy { WordForms.fold(it.key) }
        .filterValues { it.size == 1 }.mapValues { it.value.single().value }
    private val pair = Regex("([\\p{L}\\p{M}]{1,32})( {1,8})([\\p{L}\\p{M}]{1,32})\\z")
    private val token = Regex("[\\p{L}\\p{M}]{2,32}")
    private fun ordinaryCase(word: String) = word.drop(1).none(Char::isUpperCase) && !WordForms.allUppercase(word)
    private fun lower(word: String) = WordForms.canonical(word.lowercase(WordForms.locale))
    private fun cased(word: String, original: String) = if (original.first().isUpperCase()) word.replaceFirstChar(Char::uppercaseChar) else word
    private fun boundary(before: String, start: Int, limit: Int): Boolean =
        !(start == 0 && before.length >= limit) && EditorTextRules.safePrefixLeft(before.substring(0, start))

    internal fun span(before: String, prefix: String, limit: Int): Span? {
        if (!token.matches(prefix) || !ordinaryCase(prefix)) return null
        val match = pair.find(before)
        if (match != null && boundary(before, match.range.first, limit)) {
            val (first, spaces, last) = match.destructured
            if (last == prefix && ordinaryCase(first) && last.first().isLowerCase()) {
                val original = match.value
                if (spaces.length > 1) return Span(original, "$first $last", Kind.DUPLICATE)
                val joined = joins[lower(first) + " " + lower(last)]
                if (joined != null) return Span(original, cased(joined, first), Kind.JOIN)
            }
        }
        if (!boundary(before, before.length - prefix.length, limit)) return null
        val raw = lower(prefix)
        val split = splits[raw] ?: (if (raw == WordForms.fold(raw)) splitAliases[raw] else null) ?: return null
        return Span(prefix, cased(split, prefix), Kind.SPLIT)
    }

    internal fun eligible(span: Span, personal: PersonalDictionaryLogic.SuggestionIndex?): Boolean {
        val parts = span.original.split(' ').filter(String::isNotEmpty)
        fun protected(word: String) = personal?.containsWord(word) == true ||
            CityLexicon.contains(word) || VocabularyLexicon.recognizes(word)
        if (parts.any(::protected)) return false
        return when (span.kind) {
            Kind.SPLIT -> !KeyboardLogic.hasKnownFoldedWord(span.original) &&
                span.replacement.split(' ').all(KeyboardLogic::isKnownWord)
            Kind.JOIN -> KeyboardLogic.isKnownWord(span.replacement) &&
                parts.any { !KeyboardLogic.hasKnownFoldedWord(it) }
            Kind.DUPLICATE -> parts.all(KeyboardLogic::isKnownWord)
        }
    }
}
