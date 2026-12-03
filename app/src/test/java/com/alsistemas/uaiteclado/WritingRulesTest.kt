package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class WritingRulesTest {
    private fun snapshot(text: String, start: Int, end: Int = start) = WritingSnapshot(text,WritingSpan(start,end))
    @Test fun completedResultOnlyRetainedWhenExplicitlyRequestedAndAuthorized() {
        assertEquals("revisado",WritingRules.copyOnlyResult("revisado",true,true))
        assertNull(WritingRules.copyOnlyResult("revisado",false,true))
        assertNull(WritingRules.copyOnlyResult("revisado",true,false))
        assertNull(WritingRules.copyOnlyResult(null,true,true))
    }
    @Test fun selectedTextAlwaysHasPriority() {
        val s = snapshot("Texto um. Texto dois.",10,20)
        assertEquals(WritingSpan(10,20),WritingRules.span(s,WritingScope.SELECTION))
        assertNull(WritingRules.span(s,WritingScope.PARAGRAPH))
    }
    @Test fun sentenceDoesNotSendAdjacentSentences() {
        val text = "Primeiro texto. Segundo texto. Terceiro texto."
        val span = WritingRules.span(snapshot(text,20),WritingScope.SENTENCE)!!
        assertEquals("Segundo texto.",text.substring(span.start,span.end))
    }
    @Test fun paragraphDoesNotCrossNewlines() {
        val text = "Primeira linha\n  Outra linha.   \nFinal"
        val span = WritingRules.span(snapshot(text,20),WritingScope.PARAGRAPH)!!
        assertEquals("Outra linha.",text.substring(span.start,span.end))
    }
    @Test fun refusesOversizeEmptyAndSplitSurrogate() {
        assertNull(WritingRules.span(snapshot("a".repeat(4001),0,4001),WritingScope.SELECTION))
        assertNull(WritingRules.span(snapshot("a😀b",2,3),WritingScope.SELECTION))
        assertNull(WritingRules.span(snapshot("   ",1),WritingScope.PARAGRAPH))
        assertNull(WritingRules.span(snapshot("a".repeat(24001),1),WritingScope.SENTENCE))
    }
    @Test fun replacementAndUndoPreserveSurroundingText() {
        val original = snapshot("A errado Z",3)
        val span = WritingSpan(2,8)
        val replaced = WritingRules.expected(original,span,"correto")!!
        assertEquals(snapshot("A correto Z",9),replaced)
        assertEquals(original.text,WritingRules.expected(replaced,WritingSpan(2,9),"errado")!!.text)
        assertNull(WritingRules.expected(original,span,"a".repeat(8001)))
    }
    @Test fun translationAndCustomRequireExplicitParameters() {
        assertNull(WritingRules.command(WritingCommand.TRANSLATE,"desconhecido"))
        assertTrue(WritingRules.command(WritingCommand.TRANSLATE,"Inglês")!!.contains("Inglês"))
        assertNull(WritingRules.command(WritingCommand.CUSTOM," "))
        assertNull(WritingRules.command(WritingCommand.CUSTOM,"a".repeat(501)))
        assertTrue(WritingRules.command(WritingCommand.CUSTOM,"Sem gírias")!!.contains("Sem gírias"))
    }
    @Test fun translationDetectsOriginAndPreservesMeaningForEverySavedLanguage() {
        for (language in WritingRules.languages) {
            val prompt = WritingRules.command(WritingCommand.TRANSLATE, language)!!
            assertTrue(prompt.contains("Detecte automaticamente o idioma de origem"))
            assertTrue(prompt.contains("Idioma de destino: $language"))
            assertTrue(prompt.contains("mantenha o texto"))
        }
    }
    @Test fun cursorAtEndUsesLastSentence() {
        val text = "Um. Dois."
        val span = WritingRules.span(snapshot(text,text.length),WritingScope.SENTENCE)!!
        assertEquals("Dois.",text.substring(span.start,span.end))
    }
    @Test fun comparisonHandlesIdenticalInsertionAndDeletion() {
        assertNull(WritingRules.changedRegions("igual","igual"))
        assertEquals(WritingSpan(1,1) to WritingSpan(1,2),WritingRules.changedRegions("ac","abc"))
        assertEquals(WritingSpan(1,2) to WritingSpan(1,1),WritingRules.changedRegions("abc","ac"))
    }
    @Test fun comparisonNeverSplitsEmoji() {
        assertEquals(WritingSpan(1,3) to WritingSpan(1,3),WritingRules.changedRegions("a😀z","a😁z"))
    }
    @Test fun defaultsToGrammarAndValidSavedChoices() {
        assertEquals(WritingCommand.GRAMMAR, WritingRules.savedCommand(null))
        assertEquals(WritingCommand.GRAMMAR, WritingRules.savedCommand("INVALID"))
        assertEquals(WritingCommand.GRAMMAR, WritingRules.savedCommand("CUSTOM"))
        assertEquals(WritingCommand.GRAMMAR, WritingRules.savedCommand("TRANSLATE"))
        assertEquals(WritingCommand.IMPROVE, WritingRules.savedCommand("IMPROVE"))
    }
    @Test fun defaultsToEnglishAndRejectsUnknownLanguage() {
        assertEquals("Inglês", WritingRules.savedLanguage(null))
        assertEquals("Inglês", WritingRules.savedLanguage("invalid"))
        assertEquals("Espanhol", WritingRules.savedLanguage("Espanhol"))
    }
    @Test fun defaultScopePrioritizesSelectionAndNeverExpandsToParagraph() {
        assertEquals(WritingScope.SENTENCE, WritingRules.defaultScope(null))
        assertEquals(WritingScope.SENTENCE, WritingRules.defaultScope(snapshot("Um. Dois.", 5)))
        val selected = snapshot("Um. Dois.", 0, 3)
        assertEquals(WritingScope.SELECTION, WritingRules.defaultScope(selected))
        val oversized = snapshot("a".repeat(4001), 0, 4001)
        assertEquals(WritingScope.SELECTION, WritingRules.defaultScope(oversized))
        assertNull(WritingRules.span(oversized, WritingRules.defaultScope(oversized)))
    }
    @Test fun fullSurroundingSnapshotUsesLiveSelection() {
        val text = "Oi 😀 mundo"
        assertEquals(WritingSnapshot(text,WritingSpan(3,5)),WritingRules.snapshotFromSurrounding(text,text,0,5,3))
        assertNull(WritingRules.snapshotFromSurrounding(text,text,1,3,5))
        assertNull(WritingRules.snapshotFromSurrounding(text,"Oi",0,0,2))
        assertNull(WritingRules.snapshotFromSurrounding(text,text,0,-1,5))
    }
    @Test fun exactFragmentsRecoverSelectionWithoutTrustingExtractedOffsets() {
        val text = "Oi 😀 mundo"
        assertEquals(WritingSnapshot(text,WritingSpan(3,5)),WritingRules.snapshotFromFragments(text,"Oi ","😀"," mundo"))
        assertEquals(WritingSnapshot(text,WritingSpan(5,5)),WritingRules.snapshotFromFragments(text,"Oi 😀",""," mundo"))
        assertNull(WritingRules.snapshotFromFragments(text,"Oi ",""," mundo"))
        assertNull(WritingRules.snapshotFromFragments(text,"Oi ","xx"," mundo"))
    }

    @Test fun automaticScopesStopAtEmbeddedObjectAndManualSelectionRefusesIt() {
        val text = "antes\uFFFC texto erado."
        for (scope in listOf(WritingScope.SENTENCE,WritingScope.PARAGRAPH)) {
            val span = WritingRules.span(snapshot(text,text.length),scope)!!
            assertEquals("texto erado.",text.substring(span.start,span.end))
        }
        assertNull(WritingRules.span(snapshot(text,0,text.length),WritingScope.SELECTION))
    }
    @Test fun translatorDefaultsToParagraphAndAcceptsSentencePreference() {
        assertEquals(WritingScope.PARAGRAPH, WritingRules.savedTranslationScope(null))
        assertEquals(WritingScope.PARAGRAPH, WritingRules.savedTranslationScope("invalid"))
        assertEquals(WritingScope.PARAGRAPH, WritingRules.savedTranslationScope("SELECTION"))
        assertEquals(WritingScope.SENTENCE, WritingRules.savedTranslationScope("SENTENCE"))
    }
    @Test fun translationScopeCoversAllSentencesInCurrentParagraph() {
        val text = "Primeira frase. Segunda frase.\nOutro parágrafo."
        val cursor = text.indexOf('\n')
        val snap = WritingSnapshot(text, WritingSpan(cursor,cursor))
        val scope = WritingRules.defaultScope(snap, WritingRules.savedTranslationScope(null))
        val span = WritingRules.span(snap, scope)!!
        assertEquals("Primeira frase. Segunda frase.", text.substring(span.start,span.end))
        val sentence = WritingRules.span(snap, WritingRules.defaultScope(snap, WritingScope.SENTENCE))!!
        assertEquals("Segunda frase.", text.substring(sentence.start,sentence.end))
    }
    @Test fun explicitSelectionOverridesTranslationScope() {
        val snap = WritingSnapshot("Um. Dois.", WritingSpan(0,3))
        assertEquals(WritingScope.SELECTION, WritingRules.defaultScope(snap, WritingScope.PARAGRAPH))
        assertEquals(snap.selection, WritingRules.span(snap, WritingRules.defaultScope(snap, WritingScope.PARAGRAPH)))
        assertEquals(WritingScope.SENTENCE, WritingRules.defaultScope(null))
    }
}
