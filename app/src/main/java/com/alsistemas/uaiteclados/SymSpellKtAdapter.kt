package com.alsistemas.uaiteclados

import com.darkrockstudios.symspellkt.common.SpellCheckSettings
import com.darkrockstudios.symspellkt.common.Verbosity
import com.darkrockstudios.symspellkt.impl.SymSpell

/** Auxiliary index from the bundled pt-BR corpus, never from user input. */
internal object SymSpellKtAdapter {
    const val MAX_TERMS = 12000
    fun build(dictionary: List<LexiconIndex.Entry>): ((String) -> List<String>)? {
        val terms = LinkedHashMap<String, Long>()
        for (entry in dictionary.sortedBy { it.rank }) {
            val frequency = entry.frequency ?: continue
            if (frequency <= 0 || entry.folded.length !in 4..18 || entry.folded.any { it !in 'a'..'z' }) continue
            val old = terms[entry.folded]
            if (old != null) { if (frequency > old) terms[entry.folded] = frequency; continue }
            if (terms.size == MAX_TERMS) break
            terms[entry.folded] = frequency
        }
        if (terms.isEmpty()) return null
        val checker = SymSpell(SpellCheckSettings(topK = 24, maxEditDistance = 2.0,
            prefixLength = 5, lowerCaseTerms = false, ignoreUnknown = false))
        for ((word, frequency) in terms) checker.createDictionaryEntry(word, frequency.toDouble())
        return { word -> checker.lookup(word, Verbosity.All, 2.0)
            .asSequence().filter { it.distance == 2.0 }.map { it.term }.take(24).toList() }
    }
}
