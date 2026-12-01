package com.alsistemas.uaiteclados

import java.text.Normalizer
import java.util.Locale

/** Curated omission rules. Only replace the final token, never earlier editor text. */
internal object PhraseCorrection {
    private val sentenceStart = Regex("(?:^|[.!?\\n])\\s*preciso[ \\t]+\\z")
    private val sentenceSubject = Regex("(?:^|[.!?\\n])\\s*(isso|isto|aquilo)[ \\t]+\\z")
    private val need = setOf("ajuda", "tempo", "dinheiro", "apoio", "atenção", "atencao", "informações", "informacoes")
    private val like = setOf("você", "voce", "vocês", "voces", "música", "musica", "cinema", "futebol", "tecnologia")
    private val refer = setOf("isso", "isto", "aquilo")
    private val predicates = setOf("importante", "necessário", "necessario", "necessária", "necessaria", "possível", "possivel", "verdade", "mentira", "fácil", "facil", "difícil", "dificil")
    private val accentForms = mapOf("voce" to "você", "voces" to "vocês", "musica" to "música", "atencao" to "atenção", "informacoes" to "informações", "necessario" to "necessário", "necessaria" to "necessária", "possivel" to "possível", "facil" to "fácil", "dificil" to "difícil")

    fun correct(raw: String, left: String, after: String, separator: String, truncated: Boolean, accents: Boolean): String? {
        val normalized = Normalizer.normalize(left.lowercase(Locale.ROOT), Normalizer.Form.NFC)
        val previous = CorrectionContext.words(left, truncated)
        if (previous.isEmpty()) return null
        val pair = previous.takeLast(2).joinToString(" ")
        val atStart = sentenceStart.find(normalized)?.let { !truncated || it.range.first > 0 } == true
        val subjectAtStart = sentenceSubject.find(normalized)?.let { !truncated || it.range.first > 0 } == true
        val prefix = when {
            raw in need && (pair == "eu preciso" || pair == "nós precisamos" || atStart) -> "de"
            raw in like && pair == "eu gosto" -> "de"
            raw == "que" && pair in setOf("tenho certeza", "temos certeza", "tinha certeza", "tenho impressão", "tenho impressao") -> "de"
            raw in refer && pair in setOf("em relação", "em relacao") -> "a"
            raw in refer && pair == "de acordo" -> "com"
            // Only insert a copula at a recognized sentence end; don't guess future words.
            accents && raw in predicates && subjectAtStart && after.isBlank() && separator in listOf(".", "!", "?", "\n") -> "é"
            else -> return null
        }
        return "$prefix ${if (accents) accentForms[raw] ?: raw else raw}"
    }
}
