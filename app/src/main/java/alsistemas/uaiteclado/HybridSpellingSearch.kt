package alsistemas.uaiteclado

import alsistemas.uaiteclado.LexiconIndex.Entry
import alsistemas.uaiteclado.WordForms.fold
import alsistemas.uaiteclado.SuggestionRanking.Correction
import alsistemas.uaiteclado.SuggestionRanking.offerCorrection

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
        SuggestionCancellation.checkpoint()
        val candidates = query(normalized)
        SuggestionCancellation.checkpoint()
        if (candidates.isEmpty()) return SpellingSearch.twoEditWords(dictionary, normalized, limit, excluded)
        val used = excluded.mapTo(HashSet()) { fold(it) }
        val best = ArrayList<Correction>(limit)
        val verifier = SpellingSearch.TwoEditVerifier(normalized)
        for (candidate in candidates.take(24)) {
            if (candidate in used || candidate.length !in (normalized.length - 2)..(normalized.length + 2) ||
                candidate.any { it !in 'a'..'z' }) continue
            used.add(candidate)
            val penalty = verifier.penalty(candidate) ?: continue
            var i = LexiconIndex.lowerBound(dictionary, candidate)
            while (i < dictionary.size && dictionary[i].folded == candidate) {
                offerCorrection(best, dictionary[i++], penalty, limit)
            }
        }
        if (best.size == limit) return best.map { it.entry.word }
        // If the partial index misses candidates, rank both engines together in one pass.
        return SpellingSearch.twoEditWords(dictionary, normalized, limit, excluded, seeds = best)
    }

    companion object {
        fun build(dictionary: List<Entry>, factory: ((List<Entry>) -> ((String) -> List<String>)?)?): HybridSpellingSearch {
            val provider = try { factory?.invoke(dictionary) }
                catch (_: Exception) { null } catch (_: LinkageError) { null }
            return HybridSpellingSearch(provider)
        }
    }
}
