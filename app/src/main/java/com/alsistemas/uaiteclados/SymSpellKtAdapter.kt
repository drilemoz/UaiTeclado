package com.alsistemas.uaiteclados

import com.darkrockstudios.symspellkt.common.SpellCheckSettings
import com.darkrockstudios.symspellkt.common.Verbosity
import com.darkrockstudios.symspellkt.impl.SymSpell

/** Auxiliary index from the bundled pt-BR corpus, never from user input. */
internal object SymSpellKtAdapter {
    fun build(dictionary: List<LexiconIndex.Entry>, maxTerms: Int = AuxiliaryIndexPolicy.MAX_TERMS): ((String) -> List<String>)? {
        val terms = AuxiliaryIndexPolicy.selectTerms(dictionary, maxTerms)
        if (terms.isEmpty()) return null
        val checker = SymSpell(SpellCheckSettings(topK = 24, maxEditDistance = 2.0,
            prefixLength = 5, lowerCaseTerms = false, ignoreUnknown = false))
        for ((word, frequency) in terms) checker.createDictionaryEntry(word, frequency.toDouble())
        return { word -> checker.lookup(word, Verbosity.All, 2.0)
            .asSequence().map { it.term }.take(24).toList() }
    }
}
