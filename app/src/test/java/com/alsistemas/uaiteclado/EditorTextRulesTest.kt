package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EditorTextRulesTest : LexiconTestBase() {
    private fun predict(text: String) = KeyboardLogic.suggestions(KeyboardLogic.suggestionContext(text)!!)

    @Test fun clausePredictions() {
        assertEquals(listOf("tudo", "como", "bom"), predict("Olá, "))
        assertEquals(predict("Olá, "), predict("Ola, "))
        assertEquals(listOf("então", "vamos", "eu"), predict("Bom, "))
        assertEquals(listOf("mas", "e", "também"), predict("Eu tentei, "))
        assertEquals(listOf("porém", "entretanto", "também"), predict("Eu tentei; "))
        assertEquals(listOf("o", "a", "um"), predict("Atenção: "))
    }
    @Test fun clausePrefixAndAccents() {
        assertEquals("tudo", predict("Olá, tu")[1])
        assertEquals("TUDO", predict("Olá, TU")[1])
        assertEquals("então", predict("Bom, en")[1])
        assertEquals("você", predict("Olá, vc")[1])
        assertEquals("manhã", predict("Olá, café da ma")[1])
    }
    @Test fun sentenceBoundaries() {
        for (text in listOf("Bom. ", "Bom! ", "Bom? ", "Bom… ", "Bom\n", "\"Bom!\" ", "Bom,\n")) {
            assertEquals(listOf("Eu", "Olá", "Tudo"), predict(text))
        }
        assertEquals(listOf("dia", "trabalho", "demais"), predict("Olá! Bom "))
    }
    @Test fun noPredictionWithoutSeparator() {
        for (text in listOf("Olá,", "Bom!", "123", "https://", "3.14", "@", "teste@", "https://site.")) {
            assertNull(KeyboardLogic.suggestionContext(text))
        }
        assertEquals(listOf("Eu", "Olá", "Tudo"), predict(""))
    }
    @Test fun truncatedCueAndContext() {
        val partial = KeyboardLogic.suggestionContext("ola, ", 5)!!
        assertEquals("", partial.clause!!.cue)
        assertEquals(listOf("mas", "e", "também"), KeyboardLogic.suggestions(partial))
        assertEquals(listOf("você"), KeyboardLogic.suggestionContext("Como, você ")!!.previous)
        assertEquals(emptyList<String>(), KeyboardLogic.suggestionContext("Bom. ")!!.previous)
    }
    @Test fun insertionRespectsExistingSeparators() {
        for (after in listOf(" ", "\t", "\n", ",", ".", "!", "?", ";", ":", ")", "]", "}", "…", "”", "\"")) {
            assertEquals("palavra", EditorTextRules.suggestionText("palavra", after))
        }
        assertEquals("palavra ", EditorTextRules.suggestionText("palavra", ""))
        assertEquals("com certeza ", EditorTextRules.suggestionText("com certeza", ""))
    }
}
