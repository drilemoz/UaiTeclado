package alsistemas.uaiteclado

import java.text.Normalizer
import java.util.Locale

/** Small curated agreement rules. Never infers an omitted subject or rewrites earlier text. */
internal object AgreementCorrection {
    private val first = mapOf("vai" to "vou", "está" to "estou", "estão" to "estou", "estao" to "estou", "precisa" to "preciso", "precisam" to "preciso", "faz" to "faço", "fazem" to "faço", "pode" to "posso", "podem" to "posso", "quer" to "quero", "querem" to "quero", "tem" to "tenho", "têm" to "tenho", "somos" to "sou", "são" to "sou", "trabalha" to "trabalho", "trabalham" to "trabalho")
    private val singular = mapOf("vou" to "vai", "vamos" to "vai", "vão" to "vai", "estou" to "está", "estão" to "está", "estao" to "está", "preciso" to "precisa", "precisam" to "precisa", "faço" to "faz", "fazem" to "faz", "posso" to "pode", "podem" to "pode", "quero" to "quer", "querem" to "quer", "tenho" to "tem", "têm" to "tem", "sou" to "é", "somos" to "é", "são" to "é")
    private val plural = mapOf("vai" to "vão", "vou" to "vão", "está" to "estão", "estou" to "estão", "precisa" to "precisam", "preciso" to "precisam", "faz" to "fazem", "faço" to "fazem", "pode" to "podem", "posso" to "podem", "quer" to "querem", "quero" to "querem", "tenho" to "têm", "sou" to "são", "somos" to "são", "trabalha" to "trabalham")
    private val we = mapOf("vai" to "vamos", "vou" to "vamos", "vão" to "vamos", "está" to "estamos", "estão" to "estamos", "estao" to "estamos", "estou" to "estamos", "precisa" to "precisamos", "preciso" to "precisamos", "precisam" to "precisamos", "faz" to "fazemos", "fazem" to "fazemos", "pode" to "podemos", "podem" to "podemos", "quer" to "queremos", "querem" to "queremos", "tem" to "temos", "têm" to "temos", "tenho" to "temos", "sou" to "somos", "são" to "somos")
    // Closed forms of the first-person plural, only for an explicit singular subject.
    private val singularFromWe = mapOf("estamos" to "está", "precisamos" to "precisa",
        "podemos" to "pode", "queremos" to "quer", "temos" to "tem",
        "fazemos" to "faz", "trabalhamos" to "trabalha")
    // Recognize the entire subject at a visible sentence boundary, not any occurrence of 'gente'.
    private val aGente = Regex("""(?:^|[.!?][ \t]+|\n[ \t]*)[ \t]*a[ \t]+gente(?:[ \t]+(?:não|nao|já|ja|ainda|nunca|sempre|também|tambem|realmente|apenas|só|so))*[ \t]+\z""")
    private fun initialAGente(left: String, truncated: Boolean): Boolean {
        val normalized = Normalizer.normalize(left.lowercase(Locale.ROOT), Normalizer.Form.NFC)
        return aGente.find(normalized)?.let { !truncated || it.range.first > 0 } == true
    }
    private val masculine = mapOf("arquivo" to "arquivos", "aplicativo" to "aplicativos", "erro" to "erros", "problema" to "problemas", "sistema" to "sistemas", "documento" to "documentos", "teste" to "testes", "livro" to "livros", "celular" to "celulares", "computador" to "computadores", "recurso" to "recursos")
    private val feminine = mapOf("palavra" to "palavras", "coisa" to "coisas", "mensagem" to "mensagens", "pessoa" to "pessoas", "versão" to "versões", "versao" to "versões", "opção" to "opções", "opcao" to "opções", "sugestão" to "sugestões", "sugestao" to "sugestões", "correção" to "correções", "correcao" to "correções", "bicicleta" to "bicicletas", "ferramenta" to "ferramentas", "atualização" to "atualizações", "atualizacao" to "atualizações")
    private val mascCues = setOf("os", "uns", "muitos", "poucos", "vários", "varios", "todos", "meus", "seus", "nossos")
    private val femCues = setOf("as", "umas", "muitas", "poucas", "várias", "varias", "todas", "minhas", "suas", "nossas")
    private val subjects = setOf("eu", "ele", "ela", "você", "voce", "eles", "elas", "vocês", "voces", "nós", "ambos", "ambas")
    fun correct(raw: String, left: String, truncated: Boolean): String? {
        val words = CorrectionContext.grammarWords(left, truncated)
        val cue = words.lastOrNull() ?: return null
        val subjectWords = CorrectionContext.verbSubjectWords(words)
        val subject = subjectWords.lastOrNull()
        // Avoid interpreting object pronouns or coordinated subjects as agreement cues.
        if (subject in subjects && CorrectionContext.unsafeSubject(subjectWords)) return null
        if (CorrectionContext.objectPronoun(words)) return null
        if (initialAGente(left, truncated)) return singular[raw] ?: singularFromWe[raw]
        return when (subject) {
            "eu" -> first[raw]
            "ele", "ela", "você", "voce" -> singular[raw] ?: singularFromWe[raw]
            "eles", "elas", "vocês", "voces", "ambos", "ambas" -> plural[raw]
            "nós" -> we[raw] // 'nos' can be an object pronoun; do not infer 'nós'.
            else -> when (cue) {
                in mascCues -> masculine[raw]
                in femCues -> feminine[raw]
                else -> null
            }
        }
    }
}
