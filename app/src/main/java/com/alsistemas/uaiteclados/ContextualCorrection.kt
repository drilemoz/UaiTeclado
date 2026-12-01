package com.alsistemas.uaiteclados

import java.text.Normalizer
import java.util.Locale

/** Small, explicit Portuguese rules. Only the word at the cursor is changed. */
internal object ContextualCorrection {
    private val mark = Regex("\\p{M}+")
    private val trailingWords = Regex("(?:[\\p{L}\\p{M}]+[ \\t]+){1,4}$")
    private val initialWord = Regex("^[ \\t]+([\\p{L}\\p{M}]+)(?=[ \\t.,;:!?\\r\\n)]|$)")
    private val space = Regex("[ \\t]+")
    private val subjects = setOf("eu", "voce", "ele", "ela", "isso", "isto", "aquilo")
    private val thirdPerson = subjects - "eu"
    private val plural = setOf("eles", "elas", "voces", "ambos", "ambas")
    private val personalSubjects = subjects + plural + setOf("nos", "tu", "vos")
    private val masculine = setOf("o", "um", "meu", "seu", "nosso", "teu", "ao", "do", "no", "pelo")
    private val feminine = setOf("a", "uma", "minha", "sua", "nossa", "tua", "da", "na", "pela")
    private val predicates = setOf("bem", "mal", "aqui", "ali", "la", "pronto", "pronta", "certo", "certa", "errado", "errada", "disponivel", "funcionando", "chegando", "fazendo", "trabalhando", "estudando", "cansado", "cansada", "ocupado", "ocupada", "com", "em", "no", "na")
    private val copulaPredicates = setOf("importante", "necessario", "necessaria", "possivel", "impossivel", "verdade", "mentira", "facil", "dificil", "obrigatorio", "obrigatoria", "correto", "correta")
    private val copulaSubjects = setOf("isso", "isto", "aquilo", "tudo", "nada", "problema", "motivo", "objetivo", "resultado")
    private val masculineNouns = mapOf("publico" to "público", "medico" to "médico", "critico" to "crítico", "numero" to "número", "inicio" to "início", "historico" to "histórico", "pais" to "país")
    private val feminineNouns = mapOf("medica" to "médica", "critica" to "crítica", "pratica" to "prática", "fabrica" to "fábrica", "duvida" to "dúvida", "musica" to "música", "noticia" to "notícia", "memoria" to "memória", "copia" to "cópia")
    private fun fold(value: String) = mark.replace(Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD), "")

    fun accent(raw: String, left: String, right: String, separator: String, truncated: Boolean): String? {
        // Avoid interpreting a partial word at the left limit as a grammatical cue.
        val span = trailingWords.find(left)?.value ?: return null
        val words = space.split(fold(span).trim()).let {
            if (truncated && span.length == left.length) it.drop(1) else it
        }
        val previous = words.lastOrNull() ?: return null
        val earlier = words.getOrNull(words.lastIndex - 1)
        val next = initialWord.find(right)?.groupValues?.get(1)?.let(::fold)
        val hasRightText = right.any { !it.isWhitespace() }
        fun question() = separator == "?" && !hasRightText
        return when (raw) {
            // When right-hand text already exists, require a known predicate.
            // While typing a new sentence, explicit subject cues may still be ambiguous.
            "esta" -> "está".takeIf { previous in thirdPerson &&
                (next in predicates || (!hasRightText && (question() || earlier in setOf("como", "onde", "ja") || previous in setOf("voce", "ele", "ela")))) }
            "tem" -> "têm".takeIf { previous in plural }
            "vem" -> "vêm".takeIf { previous in plural }
            "e" -> "é".takeIf {
                (question() && (previous == "como" || (previous == "que" && earlier == "o"))) ||
                    (previous in copulaSubjects && next in copulaPredicates)
            }
            "avo" -> when (previous) { "meu", "seu", "nosso" -> "avô"; "minha", "sua", "nossa" -> "avó"; else -> null }
            "pais" -> "país".takeIf { previous in setOf("nosso", "meu", "seu", "neste", "nesse", "naquele", "cada") }
            // A/O may be object pronouns rather than articles: "ela a fabrica", "eu o publico".
            else -> when {
                previous in setOf("a", "o") && earlier in personalSubjects -> null
                previous in masculine -> masculineNouns[raw]
                previous in feminine -> feminineNouns[raw]
                else -> null
            }
        }
    }
}
