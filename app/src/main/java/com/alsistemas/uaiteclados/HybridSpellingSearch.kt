package com.alsistemas.uaiteclados

import com.alsistemas.uaiteclados.LexiconIndex.Entry
import com.alsistemas.uaiteclados.WordForms.fold
import com.alsistemas.uaiteclados.SuggestionRanking.Correction
import com.alsistemas.uaiteclados.SuggestionRanking.offerCorrection

/** Optional accelerator for the two-edit pass; the Uai index remains authoritative. */
internal class HybridSpellingSearch(private var lookup: ((String) -> List<String>)?) {
    @Synchronized private fun query(word: String): List<String> = try {
        lookup?.invoke(word).orEmpty()
    } catch (_: Exception) {
        lookup = null; emptyList()
    } catch (_: LinkageError) {
        lookup = null; emptyList()
    }

    fun twoEdits(dictionary: List<Entry>, typed: String, normalized: String, limit: Int,
        excluded: Set<String>): List<String> {
        if (limit <= 0) return emptyList()
        if (typed != normalized || normalized.length !in 6..16 || normalized.any { it !in 'a'..'z' }) {
            return SpellingSearch.twoEditWords(dictionary, normalized, limit, excluded)
        }
        val used = excluded.mapTo(HashSet()) { fold(it) }
        val best = ArrayList<Correction>(limit)
        for (candidate in query(normalized).take(24).distinct()) {
            if (candidate in used || candidate.length !in (normalized.length - 2)..(normalized.length + 2) ||
                candidate.any { it !in 'a'..'z' }) continue
            val penalty = twoEditPenalty(normalized, candidate) ?: continue
            var i = LexiconIndex.lowerBound(dictionary, candidate)
            while (i < dictionary.size && dictionary[i].folded == candidate) {
                offerCorrection(best, dictionary[i++], penalty, limit)
            }
        }
        val result = best.map { it.entry.word }
        if (result.size == limit) return result
        return result + SpellingSearch.twoEditWords(dictionary, normalized, limit - result.size, excluded + result)
    }

    // Match the optimal-string-alignment distance and keyboard geometry of the Uai trie.
    private fun twoEditPenalty(typed: String, candidate: String): Int? {
        val unit = 128
        val rows = Array(candidate.length + 1) { IntArray(typed.length + 1) }
        for (j in 0..typed.length) rows[0][j] = j * (unit + 1)
        for (i in 1..candidate.length) {
            val c = candidate[i - 1]
            rows[i][0] = i * (unit + 1)
            for (j in 1..typed.length) {
                val t = typed[j - 1]
                val sub = if (c == t) 0 else unit + SpellingSearch.substitutionPenalty(t, c)
                var cost = minOf(rows[i - 1][j] + unit + 1, rows[i][j - 1] + unit + 1, rows[i - 1][j - 1] + sub)
                if (i > 1 && j > 1 && c == typed[j - 2] && candidate[i - 2] == t) {
                    cost = minOf(cost, rows[i - 2][j - 2] + unit)
                }
                rows[i][j] = cost
            }
        }
        val cost = rows[candidate.length][typed.length]
        return if (cost / unit == 2) cost % unit else null
    }

    companion object {
        fun build(dictionary: List<Entry>, factory: ((List<Entry>) -> ((String) -> List<String>)?)?): HybridSpellingSearch {
            val provider = try { factory?.invoke(dictionary) }
                catch (_: Exception) { null } catch (_: LinkageError) { null }
            return HybridSpellingSearch(provider)
        }
    }
}
