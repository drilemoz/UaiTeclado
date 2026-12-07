package alsistemas.uaiteclado

import alsistemas.uaiteclado.LexiconIndex.Entry
import alsistemas.uaiteclado.LexiconIndex.lowerBound
import alsistemas.uaiteclado.WordForms.preservesTypedAccents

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

    // Retain a small ranked shortlist independently of the visible strip.
    const val CANDIDATE_LIMIT = 12
    data class PrefixMatches(val candidates: List<Entry>, val knownWord: Boolean,
        val highestFrequency: Long, val trustedMatch: Boolean, val measuredMatch: Boolean)

    fun prefixes(dictionary: List<Entry>, p: String, normalized: String): PrefixMatches {
        val best = ArrayList<Entry>(CANDIDATE_LIMIT)
        var knownWord = false
        var highestFrequency = 0L
        var trustedMatch = false
        var measuredMatch = false
        fun score(e: Entry): Int = when {
            e.folded == normalized -> 0
            e.word.startsWith(p) -> 1
            else -> 2
        }
        fun better(e: Entry, other: Entry): Boolean =
            score(e) < score(other) || (score(e) == score(other) && e.rank < other.rank)
        var i = lowerBound(dictionary, normalized)
        while (i < dictionary.size) {
            val entry = dictionary[i++]
            if (!entry.folded.startsWith(normalized)) break
            if (entry.folded == normalized) knownWord = true
            if (!preservesTypedAccents(entry.word, p, normalized)) continue
            // An attested corpus typo is not a useful completion or frequency signal.
            if (entry.word in CorrectionLexicon.typos) continue
            if (entry.frequency != null) {
                measuredMatch = true
                highestFrequency = maxOf(highestFrequency, entry.frequency)
            }
            if (entry.word in LexiconIndex.editorialWords) trustedMatch = true
            if (entry.word == p) continue
            if (best.size == CANDIDATE_LIMIT && !better(entry, best.last())) continue
            val insertion = best.indexOfFirst { better(entry, it) }.let { if (it < 0) best.size else it }
            best.add(insertion, entry)
            if (best.size > CANDIDATE_LIMIT) best.removeAt(best.lastIndex)
        }
        return PrefixMatches(best, knownWord, highestFrequency, trustedMatch, measuredMatch)
    }
}
