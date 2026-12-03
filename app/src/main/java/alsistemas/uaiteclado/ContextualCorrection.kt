package alsistemas.uaiteclado

import java.text.Normalizer
import java.util.Locale

/** Small, explicit Portuguese rules. Only the word at the cursor is changed. */
internal object ContextualCorrection {
    private val mark = Regex("\\p{M}+")
    private val initialWord = Regex("^[ \\t]+([\\p{L}\\p{M}]+)(?=[ \\t.,;:!?\\r\\n)]|$)")
    private val subjects = setOf("eu", "voce", "ele", "ela", "isso", "isto", "aquilo")
    private val thirdPerson = subjects - "eu"
    private val plural = setOf("eles", "elas", "voces", "ambos", "ambas")
    private val masculine = setOf("o", "um", "meu", "seu", "nosso", "teu", "ao", "do", "no", "pelo")
    private val feminine = setOf("a", "uma", "minha", "sua", "nossa", "tua", "da", "na", "pela")
    private val predicates = setOf("bem", "mal", "aqui", "ali", "la", "pronto", "pronta", "certo", "certa", "errado", "errada", "disponivel", "funcionando", "chegando", "fazendo", "trabalhando", "estudando", "cansado", "cansada", "ocupado", "ocupada", "com", "em", "no", "na")
    private val copulaPredicates = setOf("importante", "necessario", "necessaria", "possivel", "impossivel", "verdade", "mentira", "facil", "dificil", "obrigatorio", "obrigatoria", "correto", "correta")
    private val copulaSubjects = setOf("isso", "isto", "aquilo", "tudo", "nada", "problema", "motivo", "objetivo", "resultado")
    private val masculineNouns = mapOf("publico" to "público", "medico" to "médico", "critico" to "crítico", "numero" to "número", "inicio" to "início", "historico" to "histórico", "pais" to "país")
    private val feminineNouns = mapOf("medica" to "médica", "critica" to "crítica", "pratica" to "prática", "fabrica" to "fábrica", "duvida" to "dúvida", "musica" to "música", "noticia" to "notícia", "memoria" to "memória", "copia" to "cópia")
    // Closed lists of editorial cues, not statistical estimates.
    private val movementCues = setOf("vou", "vamos", "fui", "foi", "foram", "irei", "iremos", "cheguei", "chegamos", "chegou", "caminhei", "caminhamos")
    private val waterCues = setOf("beber", "bebendo", "bebi", "bebeu", "beba", "tomar", "tomando", "tomei", "tomou")
    private fun fold(value: String) = mark.replace(Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD), "")

    fun accent(raw: String, left: String, right: String, separator: String, truncated: Boolean): String? {
        val words = CorrectionContext.words(left, truncated).map(::fold)
        val previous = words.lastOrNull() ?: return null
        val earlier = words.getOrNull(words.lastIndex - 1)
        val next = initialWord.find(right)?.groupValues?.get(1)?.let(::fold)
        val subjectWords = CorrectionContext.verbSubjectWords(words)
        val subject = subjectWords.lastOrNull()
        val subjectEarlier = subjectWords.getOrNull(subjectWords.lastIndex - 1)
        val hasRightText = right.any { !it.isWhitespace() }
        fun question() = separator == "?" && !hasRightText
        if (raw in setOf("esta", "tem", "vem") && CorrectionContext.unsafeSubject(subjectWords)) return null
        return when (raw) {
            // Atar, aguar e experienciar admit valid unaccented forms. Do not
            // guess the intended word from a dictionary or an unfinished sentence.
            "ate" -> "até".takeIf { previous in movementCues }
            "agua" -> "água".takeIf {
                !CorrectionContext.objectPronoun(words) && (previous in feminine || previous in waterCues)
            }
            "experiencia" -> "experiência".takeIf {
                !CorrectionContext.objectPronoun(words) && previous in feminine
            }
            // When right-hand text already exists, require a known predicate.
            // While typing a new sentence, explicit subject cues may still be ambiguous.
            "esta" -> "está".takeIf { subject in thirdPerson &&
                (next in predicates || (!hasRightText && (question() || subjectEarlier in setOf("como", "onde", "ja") || subject in setOf("voce", "ele", "ela")))) }
            "tem" -> "têm".takeIf { subject in plural }
            "vem" -> "vêm".takeIf { subject in plural }
            "e" -> "é".takeIf {
                (question() && (previous == "como" || (previous == "que" && earlier == "o"))) ||
                    (subject in copulaSubjects && next in copulaPredicates)
            }
            // A final interrogative 'quê' is stressed; do not guess before a space.
            "que" -> "quê".takeIf { question() && previous in setOf("por", "para", "pra", "o") }
            "avo" -> when (previous) { "meu", "seu", "nosso" -> "avô"; "minha", "sua", "nossa" -> "avó"; else -> null }
            "duvida" -> "dúvida".takeIf { !CorrectionContext.objectPronoun(words) && (previous in feminine || previous in setOf("sem", "em")) }
            "publico" -> "público".takeIf {
                !CorrectionContext.objectPronoun(words) && (previous in masculine || previous == "em")
            }
            "la" -> "lá".takeIf { previous in movementCues || previous in setOf("para", "pra") }
            "pais" -> "país".takeIf { previous in setOf("nosso", "meu", "seu", "neste", "nesse", "naquele", "cada") }
            // A/O may be object pronouns rather than articles: "ela a fabrica", "eu o publico".
            else -> when {
                CorrectionContext.objectPronoun(words) -> null
                previous in masculine -> masculineNouns[raw]
                previous in feminine -> feminineNouns[raw]
                else -> null
            }
        }
    }
}
