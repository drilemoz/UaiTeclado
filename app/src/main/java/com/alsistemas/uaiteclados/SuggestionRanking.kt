package com.alsistemas.uaiteclados

import com.alsistemas.uaiteclados.LexiconIndex.Entry
import com.alsistemas.uaiteclados.LexiconIndex.lowerBound
import com.alsistemas.uaiteclados.WordForms.preservesTypedAccents

internal object SuggestionRanking {
    data class Correction(val entry: Entry, val penalty: Int) {
        // Frequency remains important: a very common word can beat a rare neighbor.
        val score: Long get() = (entry.rank.toLong() + 1) * (4 + penalty * 2)
    }
    private fun betterCorrection(a: Correction, b: Correction): Boolean =
        a.score < b.score || (a.score == b.score && (a.penalty < b.penalty ||
            (a.penalty == b.penalty && a.entry.rank < b.entry.rank)))
    fun offerCorrection(best: MutableList<Correction>, entry: Entry, penalty: Int, limit: Int) {
        val candidate = Correction(entry, penalty)
        val duplicate = best.indexOfFirst { it.entry.folded == entry.folded }
        if (duplicate >= 0) {
            if (!betterCorrection(candidate, best[duplicate])) return
            best.removeAt(duplicate)
        }
        val insertion = best.indexOfFirst { betterCorrection(candidate, it) }.let { if (it < 0) best.size else it }
        if (insertion < limit) {
            best.add(insertion, candidate)
            if (best.size > limit) best.removeAt(best.lastIndex)
        }
    }

    data class PrefixMatches(val first: Entry?, val second: Entry?, val knownWord: Boolean,
        val highestFrequency: Long, val trustedMatch: Boolean, val measuredMatch: Boolean)

    fun prefixes(dictionary: List<Entry>, p: String, normalized: String): PrefixMatches {
        var first: Entry? = null
        var second: Entry? = null
        var knownWord = false
        var highestFrequency = 0L
        var trustedMatch = false
        var measuredMatch = false
        fun score(e: Entry): Int = when {
            e.folded == normalized -> 0
            e.word.startsWith(p) -> 1
            else -> 2
        }
        fun better(e: Entry, other: Entry?): Boolean = other == null ||
            score(e) < score(other) || (score(e) == score(other) && e.rank < other.rank)
        var i = lowerBound(dictionary, normalized)
        while (i < dictionary.size) {
            val entry = dictionary[i++]
            if (!entry.folded.startsWith(normalized)) break
            if (entry.folded == normalized) knownWord = true
            if (!preservesTypedAccents(entry.word, p, normalized)) continue
            if (entry.frequency != null) {
                measuredMatch = true
                highestFrequency = maxOf(highestFrequency, entry.frequency)
            }
            if (entry.word in LexiconIndex.editorialWords) trustedMatch = true
            if (entry.word == p) continue
            if (better(entry, first)) { second = first; first = entry }
            else if (better(entry, second)) second = entry
        }
        return PrefixMatches(first, second, knownWord, highestFrequency, trustedMatch, measuredMatch)
    }
}
