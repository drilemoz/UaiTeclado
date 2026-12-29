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
        // Typed accents are already enforced by preservesTypedAccents. A missing accent
        // must not demote a completion: "musi" has to reach "música" by frequency.
        fun score(e: Entry): Int = if (e.folded == normalized) 0 else 1
        // Cache scores for the tiny shortlist; do not rescan startsWith for each comparison.
        val scores = IntArray(CANDIDATE_LIMIT)
        fun better(score: Int, rank: Int, at: Int): Boolean =
            score < scores[at] || (score == scores[at] && rank < best[at].rank)
        var i = lowerBound(dictionary, normalized)
        while (i < dictionary.size) {
            if ((i and 63) == 0) SuggestionCancellation.checkpoint()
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
            if (entry.word == p || entry.shadowed) continue
            val candidateScore = score(entry)
            if (best.size == CANDIDATE_LIMIT && !better(candidateScore, entry.rank, best.lastIndex)) continue
            var insertion = 0
            while (insertion < best.size && !better(candidateScore, entry.rank, insertion)) insertion++
            val last = minOf(best.size, CANDIDATE_LIMIT - 1)
            for (j in last downTo insertion + 1) scores[j] = scores[j - 1]
            scores[insertion] = candidateScore
            best.add(insertion, entry)
            if (best.size > CANDIDATE_LIMIT) best.removeAt(best.lastIndex)
        }
        return PrefixMatches(best, knownWord, highestFrequency, trustedMatch, measuredMatch)
    }
}
