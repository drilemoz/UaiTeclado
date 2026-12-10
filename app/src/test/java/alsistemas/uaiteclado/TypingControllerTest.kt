package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class TypingControllerTest : LexiconTestBase() {
    private class FakeEditor(var text: String, var start: Int = text.length, var end: Int = start) : EditorPort {
        var rejectedCommits = 0
        var throwOnCommit = false
        var throwOnRead = false
        var throwOnDelete = false
        var commitCalls = 0
        var rejectDelete = false
        var codePointSupported = true
        var batches = 0
        var reads = 0
        var hardwareDeletes = 0
        override fun selectedText(): String? { reads++; if (throwOnRead) throw IllegalStateException("editor gone"); return text.substring(minOf(start,end), maxOf(start,end)).ifEmpty { null } }
        override fun before(limit: Int): String { reads++; return text.substring(0, minOf(start,end)).takeLast(limit) }
        override fun after(limit: Int): String { reads++; return text.substring(maxOf(start,end)).take(limit) }
        override fun beginBatch() { batches++ }
        override fun endBatch() { batches-- }
        override fun deleteBefore(units: Int): Boolean {
            if (throwOnDelete) throw IllegalStateException("editor gone")
            if (rejectDelete || start != end || units > start) return false
            text = text.removeRange(start-units,start); start -= units; end = start; return true
        }
        override fun deleteCodePoint(): Boolean {
            if (!codePointSupported) return false
            if (start == 0) return true
            return deleteBefore(Character.charCount(text.codePointBefore(start)))
        }
        override fun commit(text: String): Boolean {
            commitCalls++
            if (throwOnCommit) throw IllegalStateException("editor unavailable")
            if (rejectedCommits > 0) { rejectedCommits--; return false }
            val at = minOf(start,end)
            this.text = this.text.replaceRange(at,maxOf(start,end),text)
            start = at + text.length; end = start; return true
        }
        override fun sendDelete() { hardwareDeletes++ }
    }
    private val options = AutoCorrection.Options()
    private val noSuggestions: (String) -> List<String> = { emptyList() }
    private fun controller(e: FakeEditor) = TypingController().apply { reset(e.start,e.end) }

    @Test fun automaticProseUndoUsesGuardedEditorTransaction() {
        val e = FakeEditor("Euquero"); val c = controller(e)
        val prose = options.copy(automaticProse = true)
        c.commit(e, " ", prose, noSuggestions)
        assertEquals("Eu quero ", e.text)
        var rejected = 0
        c.erase(e, false, true) { rejected++ }
        assertEquals("Euquero", e.text)
        assertEquals(0, rejected)
        c.commit(e, " ", prose, noSuggestions)
        assertEquals("Euquero ", e.text)
        val f = FakeEditor("Quanto custa isso"); val d = controller(f)
        d.commit(f, "\n", prose, noSuggestions)
        assertEquals("Quanto custa isso?\n", f.text)
        d.erase(f, false, true)
        assertEquals("Quanto custa isso", f.text)
    }

    private fun spacingResult(ctx: KeyboardLogic.SuggestionContext, personal: PersonalDictionaryLogic.SuggestionIndex? = null) =
        SuggestionPipeline.compute(SuggestionRequest(ctx, KeyboardLogic.suggestionCacheEpoch(), personal, null, null, null))

    @Test fun contextualFeedbackRequiresLocallyCompletedWordAndIntactEditor() {
        val e = FakeEditor(""); val c = controller(e)
        for (ch in "energia ") c.commit(e, ch.toString(), null, noSuggestions, learn = {}, learnContext = { _, _ -> })
        val context = c.snapshot(e)!!.context
        assertEquals("energia", c.learningPrevious(e, context))
        assertTrue(c.acceptSuggestion(e, context, "solar"))
        c.rememberLearningChoice(e, "solar")
        val next = c.snapshot(e)!!.context
        assertEquals("solar", c.learningPrevious(e, next))
        e.text += "x"
        assertNull(c.learningPrevious(e, next))
        val pasted = FakeEditor("energia "); val other = controller(pasted)
        assertNull(other.learningPrevious(pasted, other.snapshot(pasted)!!.context))
    }

    @Test fun editorialPhraseChoiceReusesValidatedTransaction() {
        val e = FakeEditor("eu pretendo comprar bic"); val c = controller(e)
        assertFalse(spacingResult(c.snapshot(e)!!.context).extra.contains("uma bicicleta"))
        val f = FakeEditor("eu pretendo comprar uma"); val d = controller(f)
        val ctx = d.snapshot(f)!!.context
        assertTrue("uma bicicleta" in spacingResult(ctx).extra)
        assertTrue(d.acceptSuggestion(f, ctx, "uma bicicleta"))
        assertEquals("eu pretendo comprar uma bicicleta ", f.text)
        val g = FakeEditor("vou tomar um cafe"); val h = controller(g)
        val original = h.snapshot(g)!!.context
        assertTrue("café agora" in spacingResult(original).extra)
        g.rejectedCommits = 1
        assertFalse(h.acceptSuggestion(g, original, "café agora")); assertEquals("vou tomar um cafe", g.text)
        g.text = "vou levar um cafe"
        assertFalse(h.acceptSuggestion(g, original, "café agora")); assertEquals("vou levar um cafe", g.text)
    }

    @Test fun contextualGrammarUsesValidatedManualTransactionAndUndo() {
        val raw = "Vou a escola"; val expected = "Vou à escola"
        val e = FakeEditor(raw); val c = controller(e)
        assertNull(c.snapshot(e)!!.context.punctuation)
        val ctx = c.snapshot(e, contextualPunctuation = true)!!.context
        assertEquals(ContextualPunctuation.Kind.GRAMMAR, ctx.punctuation?.kind)
        assertEquals(expected, spacingResult(ctx).punctuationChoice)
        assertNull(c.snapshot(e, search = true, contextualPunctuation = true)?.context?.punctuation)
        assertFalse(c.acceptSuggestion(e, ctx, expected, punctuation = true))
        e.rejectedCommits = 1
        assertFalse(c.acceptSuggestion(e, ctx, expected, punctuation = true, contextualPunctuation = true))
        assertEquals(raw, e.text)
        assertTrue(c.acceptSuggestion(e, ctx, expected, punctuation = true, contextualPunctuation = true))
        assertEquals("$expected ", e.text)
        var rejected = 0
        c.erase(e, false, true) { rejected++ }
        assertEquals(raw, e.text); assertEquals(0, rejected)
        e.text = "Vou a praça"; e.start = e.text.length; e.end = e.start; c.reset(e.start,e.end)
        assertFalse(c.acceptSuggestion(e, ctx, expected, punctuation = true, contextualPunctuation = true))
        assertEquals("Vou a praça", e.text)
    }

    @Test fun contextualPunctuationIsExplicitAndImmediatelyReversible() {
        for ((raw, replacement) in listOf("Olá amigo" to "Olá, amigo", "Como você está" to "Como você está?", "Lembrete" to "Lembrete:", "(bom dia" to "(bom dia)", "Não sei... " to "Não sei…")) {
            val e = FakeEditor(raw); val c = controller(e)
            assertNull(c.snapshot(e)!!.context.punctuation)
            val ctx = c.snapshot(e, contextualPunctuation = true)!!.context
            assertEquals(replacement, spacingResult(ctx).punctuationChoice)
            assertFalse(c.acceptSuggestion(e, ctx, replacement, punctuation = true))
            assertTrue(c.acceptSuggestion(e, ctx, replacement, punctuation = true, contextualPunctuation = true))
            assertEquals("$replacement ", e.text)
            var rejected = 0
            c.erase(e, false, true) { rejected++ }
            assertEquals(raw, e.text); assertEquals(raw.length, c.cursorStart); assertEquals(0, rejected); assertEquals(0, e.batches)
        }
    }
    @Test fun contextualPunctuationRejectsSelectionSearchAndStaleEditors() {
        val e = FakeEditor("Olá amigo"); val c = controller(e)
        val ctx = c.snapshot(e, contextualPunctuation = true)!!.context
        assertNull(c.snapshot(e, search = true, contextualPunctuation = true)?.context?.punctuation)
        assertNull(c.snapshot(e, addressField = true, search = true, contextualPunctuation = true)?.context?.punctuation)
        e.text = "Uai amigo"
        assertFalse(c.acceptSuggestion(e, ctx, "Olá, amigo", punctuation = true, contextualPunctuation = true)); assertEquals("Uai amigo", e.text)
        e.text = "Olá amigo!"
        assertNull(c.snapshot(e, contextualPunctuation = true)?.context?.punctuation)
        e.text = "Olá amigo"; e.start = 4; c.updateSelection(4, e.end)
        assertNull(c.snapshot(e, contextualPunctuation = true))
    }
    @Test fun contextualPunctuationRecoversRejectedCommitAndDoesNotApplyAutomatically() {
        val e = FakeEditor("Olá amigo"); val c = controller(e)
        val ctx = c.snapshot(e, contextualPunctuation = true)!!.context
        e.rejectedCommits = 1
        assertFalse(c.acceptSuggestion(e, ctx, "Olá, amigo", punctuation = true, contextualPunctuation = true)); assertEquals("Olá amigo", e.text)
        e.rejectDelete = true
        assertFalse(c.acceptSuggestion(e, ctx, "Olá, amigo", punctuation = true, contextualPunctuation = true)); assertEquals("Olá amigo", e.text)
        e.rejectDelete = false
        c.commit(e, " ", options, noSuggestions, smartPunctuation = true)
        assertEquals("Olá amigo ", e.text)
    }

    @Test fun spacingChoicesReplaceExactSpanAndKeepPunctuation() {
        for ((original, replacement) in listOf("tele fone" to "telefone", "Estouaqui" to "Estou aqui", "naofunciona" to "não funciona", "bom   dia" to "bom dia", "Com putador" to "Computador")) {
            val e = FakeEditor("Olá, $original!", 5 + original.length); val c = controller(e)
            val ctx = c.snapshot(e)!!.context; val result = spacingResult(ctx)
            assertEquals(original, ctx.spacing?.original)
            assertEquals(replacement, result.spacingChoice)
            assertTrue(replacement in result.words); assertFalse(replacement in result.automatic)
            assertTrue(result.words.size <= 3); assertTrue(result.words.size + result.extra.size <= 13)
            assertTrue(c.acceptSuggestion(e, ctx, replacement, spacing = true))
            assertEquals("Olá, $replacement!", e.text); assertEquals(5 + replacement.length, c.cursorStart); assertEquals(0, e.batches)
        }
    }
    @Test fun contextualSpacingUndoRestoresExactTextWithoutLearning() {
        for ((raw, replacement) in listOf("tele fone" to "telefone", "naofunciona" to "não funciona", "bom   dia" to "bom dia")) {
            for (suffix in listOf("", "!", " texto")) {
                val e = FakeEditor("Antes. $raw$suffix", 7 + raw.length); val c = controller(e)
                val ctx = c.snapshot(e)!!.context
                assertEquals(replacement, spacingResult(ctx).spacingChoice)
                assertTrue(c.acceptSuggestion(e, ctx, replacement, spacing = true))
                assertEquals("Antes. $replacement${if (suffix.isEmpty()) " " else suffix}", e.text)
                var rejected = 0
                c.erase(e, false, true) { rejected++ }
                assertEquals("Antes. $raw$suffix", e.text)
                assertEquals(7 + raw.length, c.cursorStart); assertEquals(0, rejected); assertEquals(0, e.batches)
            }
        }
    }
    @Test fun contextualSpacingUndoDoesNotSurviveSubsequentTypingOrMovedCursor() {
        val e = FakeEditor("tele fone"); val c = controller(e)
        assertTrue(c.acceptSuggestion(e, c.snapshot(e)!!.context, "telefone", spacing = true))
        c.commit(e, "x", null, noSuggestions)
        c.erase(e, false, true); assertEquals("telefone ", e.text)
        val f = FakeEditor("tele fone"); val d = controller(f)
        assertTrue(d.acceptSuggestion(f, d.snapshot(f)!!.context, "telefone", spacing = true))
        f.start = 2; f.end = 2; d.updateSelection(2, 2)
        f.start = f.text.length; f.end = f.start; d.updateSelection(f.start, f.end)
        d.erase(f, false, true); assertEquals("telefone", f.text)
    }
    @Test fun spacingRejectsStaleSpanAndRecoversRefusedCommit() {
        val e = FakeEditor("tele fone"); val c = controller(e); val ctx = c.snapshot(e)!!.context
        e.text = "mega fone"
        assertFalse(c.acceptSuggestion(e, ctx, "telefone", spacing = true)); assertEquals("mega fone", e.text)
        e.text = "tele fone"; e.rejectedCommits = 1
        assertFalse(c.acceptSuggestion(e, ctx, "telefone", spacing = true)); assertEquals("tele fone", e.text); assertEquals(0, e.batches)
        e.rejectDelete = true
        assertFalse(c.acceptSuggestion(e, ctx, "telefone", spacing = true)); assertEquals("tele fone", e.text)
    }
    @Test fun spacingDoesNotChangeOrdinarySingleWordAcceptance() {
        val e = FakeEditor("tele fone"); val c = controller(e); val ctx = c.snapshot(e)!!.context
        assertTrue(c.acceptSuggestion(e, ctx, "fone", spacing = false)); assertEquals("tele fone ", e.text)
    }
    @Test fun spacingProtectsSearchStructuredAndPersonalText() {
        for (text in listOf("https://tele fone", "@tele fone", "123tele fone", "abc_tele fone", "TELE FONE", "tele\tfone", "tele\nfone", "tele          fone", "eu   quero2", "tele fone.com", "tele fone://x")) {
            val e = FakeEditor(text); val ctx = controller(e).snapshot(e)?.context
            assertNull(ctx?.spacing)
        }
        val e = FakeEditor("tele fone"); val c = controller(e)
        assertNull(c.snapshot(e, search = true)?.context?.spacing)
        assertNull(c.snapshot(e, search = true, addressField = true)?.context?.spacing)
        val personal = PersonalDictionaryLogic().apply { add("tele") }.suggestionIndex()
        assertNull(spacingResult(c.snapshot(e)!!.context, personal).spacingChoice)
        val valid = FakeEditor("agente"); val ctx = controller(valid).snapshot(valid)!!.context
        assertNull(spacingResult(ctx).spacingChoice)
        val middle = FakeEditor("tele fonema", 9); assertNull(controller(middle).snapshot(middle))
        val selected = FakeEditor("tele fone", 5, 9); assertNull(controller(selected).snapshot(selected))
        assertNull(KeyboardLogic.suggestionContext("x".repeat(87) + "tele fone", 96)?.spacing)
    }
    @Test fun spacingIsNeverAutomaticAndKeepsExistingDoubleSpaceBehavior() {
        val e = FakeEditor("tele fone"); val c = controller(e)
        c.commit(e, " ", options, noSuggestions)
        assertEquals("tele fone ", e.text)
        val duplicate = FakeEditor("bom   dia"); val d = controller(duplicate)
        d.commit(duplicate, " ", options, noSuggestions)
        assertEquals("bom   dia ", duplicate.text)
        val period = FakeEditor("bom dia"); val p = controller(period)
        p.commit(period, " ", options, noSuggestions, smartPunctuation = true)
        p.commit(period, " ", options, noSuggestions, smartPunctuation = true)
        assertEquals("bom dia. ", period.text)
    }

    @Test fun editorialSpacingSuggestionIntegratesWithRealPipelineAndPunctuation() {
        val e = FakeEditor("bomdia!", 6); val c = controller(e)
        val ctx = c.snapshot(e)!!.context
        val result = SuggestionPipeline.compute(SuggestionRequest(ctx, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null))
        assertTrue("bom dia" in result.words + result.extra)
        assertFalse("bom dia" in result.automatic)
        assertTrue(c.acceptSuggestion(e, ctx, "bom dia"))
        assertEquals("bom dia!", e.text); assertEquals(7, c.cursorStart); assertEquals(0, e.batches)
    }
    @Test fun expandedChoiceRejectsChangedEditorAndPreservesPunctuation() {
        val e = FakeEditor("ca,", 2); val c = controller(e)
        val ctx = c.snapshot(e)!!.context
        val result = SuggestionPipeline.compute(SuggestionRequest(ctx, KeyboardLogic.suggestionCacheEpoch(), null, null, null, null))
        val extra = result.extra.first()
        e.text = "co,"
        assertFalse(c.acceptSuggestion(e, ctx, extra)); assertEquals("co,", e.text)
        e.text = "ca,"
        assertTrue(c.acceptSuggestion(e, ctx, extra)); assertEquals("$extra,", e.text)
        assertEquals(extra.length, c.cursorStart); assertEquals(0, e.batches)
    }
    @Test fun shortcutExpansionPreservesSurroundingText() {
        val e = FakeEditor("Olá bdia"); val c = controller(e)
        assertTrue(c.expandShortcut(e, mapOf("bdia" to "Bom dia!")))
        assertEquals("Olá Bom dia! ", e.text); assertEquals(e.start, c.cursorStart)
        assertEquals(0, e.batches)
    }
    @Test fun shortcutRejectsMiddleOfWordAndRecoversRejectedCommit() {
        val e = FakeEditor("bdiax", 4); val c = controller(e)
        assertFalse(c.expandShortcut(e, mapOf("bdia" to "Bom dia!")))
        val other = FakeEditor("bdia"); val second = controller(other); other.rejectedCommits = 1
        assertTrue(second.expandShortcut(other, mapOf("bdia" to "Bom dia!")))
        assertEquals("bdia ", other.text); assertEquals(other.start, second.cursorStart)
    }
    @Test fun nativePasteDispatchesOnceAndClearsPendingLearning() {
        val e = FakeEditor(""); val c = controller(e)
        for (ch in "tecldo") c.commit(e, ch.toString(), null, noSuggestions, learn = {})
        assertEquals("tecldo", c.learningCandidate(e))
        var requests = 0
        assertTrue(c.pasteCurrent { requests++; e.commit(" texto"); true })
        assertEquals(1, requests); assertEquals(-1, c.cursorStart)
        c.updateSelection(e.start, e.end)
        assertNull(c.learningCandidate(e))
    }
    @Test fun nativePasteRejectionAndExceptionNeverRetry() {
        val c = TypingController().apply { reset(4, 4) }; var requests = 0
        assertFalse(c.pasteCurrent { requests++; false })
        assertEquals(1, requests); assertEquals(-1, c.cursorStart)
        assertFalse(c.pasteCurrent { requests++; throw IllegalStateException("editor gone") })
        assertEquals(2, requests); assertEquals(-1, c.cursorEnd)
    }
    @Test fun nativePasteDisarmsCorrectionUndo() {
        val e = FakeEditor("nao"); val c = controller(e)
        c.commit(e," ",options,noSuggestions)
        assertEquals("não ", e.text)
        assertTrue(c.pasteCurrent { true })
        c.updateSelection(e.start, e.end)
        c.erase(e,false,true)
        assertEquals("não", e.text)
    }
    @Test fun searchSuggestionUsesPrefixAndPreservesExplicitEdit() {
        val e = FakeEditor("modelo caf"); val c = controller(e)
        val ctx = c.snapshot(e, personal = true, search = true)!!.context
        assertEquals("caf", ctx.prefix); assertTrue(ctx.previous.isEmpty())
        assertTrue(c.acceptSuggestion(e, ctx, "café", personal = true, search = true))
        assertEquals("modelo café ", e.text)
        assertNull(c.snapshot(e, search = true))
    }
    @Test fun searchRejectsStaleSuggestionAndUnsafeToken() {
        val e = FakeEditor("redmi"); val c = controller(e)
        val ctx = c.snapshot(e, search = true)!!.context
        e.text = "remax"; assertFalse(c.acceptSuggestion(e, ctx, "redmi", search = true))
        assertEquals("remax", e.text)
        val url = FakeEditor("a.caf"); assertNull(controller(url).snapshot(url, search = true))
    }
    @Test fun browserOmniboxSuggestsWordsWithoutAppendingSpace() {
        val e = FakeEditor("caf"); val c = controller(e)
        val ctx = c.snapshot(e, personal = false, addressField = true, search = true)!!.context
        assertEquals("caf", ctx.prefix)
        assertFalse(ctx.personalOnly)
        assertTrue(c.acceptSuggestion(e, ctx, "café", addressField = true, search = true))
        assertEquals("café", e.text)
    }
    @Test fun browserOmniboxPreservesStructuredAddresses() {
        val e = FakeEditor("exemplo.co"); val c = controller(e)
        assertNull(c.snapshot(e, addressField = true, search = true))
        val ctx = c.snapshot(e, personal = true, addressField = true, search = true)!!.context
        assertTrue(ctx.personalOnly)
        assertTrue(c.acceptSuggestion(e, ctx, "exemplo.com", personal = true, addressField = true, search = true))
        assertEquals("exemplo.com", e.text)
    }
    @Test fun correctionUndoAndOriginalSurvivesNextDelimiter() {
        val e = FakeEditor("Eu nao"); val c = controller(e)
        c.commit(e," ",options,noSuggestions)
        assertEquals("Eu não ",e.text); assertEquals(e.start,c.cursorStart)
        c.updateSelection(e.start,e.end)
        c.erase(e,false,true)
        assertEquals("Eu nao",e.text)
        c.updateSelection(e.start,e.end)
        c.commit(e," ",options,noSuggestions)
        assertEquals("Eu nao ",e.text); assertEquals(0,e.batches)
    }
    @Test fun selectionMoveDisarmsUndo() {
        val e = FakeEditor("nao"); val c = controller(e)
        c.commit(e," ",options,noSuggestions)
        e.start=2; e.end=2; c.updateSelection(2,2)
        c.erase(e,false,true)
        assertEquals("no ",e.text); assertEquals(-1,c.cursorStart)
    }
    @Test fun selectionAndDisabledCorrectionArePreserved() {
        val e = FakeEditor("nao ABC",4,7); val c = controller(e)
        c.commit(e," ",options,noSuggestions)
        assertEquals("nao  ",e.text)
        val f = FakeEditor("nao"); val d = controller(f)
        d.commit(f," ",null,noSuggestions)
        assertEquals("nao ",f.text); assertEquals(0,f.reads)
    }
    @Test fun failedCorrectionCommitRestoresOriginalAndDelimiter() {
        val e = FakeEditor("nao"); val c = controller(e); e.rejectedCommits=1
        c.commit(e," ",options,noSuggestions)
        assertEquals("nao ",e.text); assertEquals(e.start,c.cursorStart); assertEquals(0,e.batches)
        c.erase(e,false,true); assertEquals("nao",e.text)
    }
    @Test fun rejectedDeletionFallsBackToPlainDelimiter() {
        val e = FakeEditor("nao"); val c = controller(e); e.rejectDelete=true
        c.commit(e," ",options,noSuggestions)
        assertEquals("nao ",e.text); assertEquals(0,e.batches)
    }
    @Test fun staleSuggestionNeverEditsNewText() {
        val e = FakeEditor("caf"); val c = controller(e); val ctx = c.snapshot(e)!!.context
        e.text="car"; assertFalse(c.acceptSuggestion(e,ctx,"café")); assertEquals("car",e.text)
        assertEquals(0,e.batches)
    }
    @Test fun acceptsSuggestionAndTracksCursorWithoutExtraSpaceBeforePunctuation() {
        val e = FakeEditor("caf.",3); val c = controller(e); val ctx = c.snapshot(e)!!.context
        assertTrue(c.acceptSuggestion(e,ctx,"café")); assertEquals("café.",e.text)
        assertEquals(4,c.cursorStart); assertEquals(0,e.batches)
    }
    @Test fun rejectedSuggestionRestoresDeletedPrefix() {
        val e = FakeEditor("caf"); val c = controller(e); val ctx = c.snapshot(e)!!.context; e.rejectedCommits=1
        assertFalse(c.acceptSuggestion(e,ctx,"café")); assertEquals("caf",e.text); assertEquals(0,e.batches)
        assertEquals(3,c.cursorStart)
    }
    @Test fun privateDeleteNeverReadsTextAndUnicodeDeleteInvalidatesCursor() {
        val e = FakeEditor("segredo"); val c = controller(e); c.erase(e,true,false)
        assertEquals(0,e.reads); assertEquals(1,e.hardwareDeletes); assertEquals(-1,c.cursorStart)
        val f = FakeEditor("a😀"); val d = controller(f); d.erase(f,false,true)
        assertEquals("a",f.text); assertEquals(-1,d.cursorStart)
    }
    @Test fun longPasteIsSingleCommitAndUnchanged() {
        val e = FakeEditor("abc", 1, 2); val c = controller(e)
        val text = "nao 😀\n".repeat(12000)
        assertTrue(c.paste(e, text)); assertEquals("a" + text + "c", e.text)
        assertEquals(1, e.commitCalls); assertEquals(0, e.reads)
        assertEquals(1 + text.length, c.cursorStart)
    }
    @Test fun failedLongPasteIsNotRetried() {
        val e = FakeEditor("original"); val c = controller(e); e.throwOnCommit = true
        assertFalse(c.paste(e, "x".repeat(ClipboardLogic.MAX_TEXT)))
        assertEquals(1, e.commitCalls); assertEquals("original", e.text); assertEquals(-1, c.cursorStart)
    }
    @Test fun pasteDisarmsCorrectionAndDoesNotReadText() {
        val e = FakeEditor("nao"); val c = controller(e); c.commit(e," ",options,noSuggestions)
        val reads = e.reads; assertTrue(c.paste(e,"nao")); assertEquals(reads,e.reads)
        assertEquals("não nao",e.text); assertEquals(e.start,c.cursorStart)
        c.erase(e,false,true); assertEquals("não na",e.text)
    }
    @Test fun resetPreventsOldEditorUndo() {
        val e = FakeEditor("nao"); val c = controller(e); c.commit(e," ",options,noSuggestions)
        c.reset(e.start,e.end); c.erase(e,false,true); assertEquals("não",e.text)
    }
    @Test fun structuredFragmentsAndSuffixesAreNotReplaceable() {
        for ((text, cursor) in listOf("teste@caf" to 9, "caf.com" to 3, "caf123" to 3,
            "caf:8080" to 3, "#caf" to 4, "caf_aux" to 3, "caf/foo" to 3)) {
            val e = FakeEditor(text, cursor); val c = controller(e)
            assertNull(c.snapshot(e))
            assertFalse(c.acceptSuggestion(e, KeyboardLogic.SuggestionContext("caf", emptyList()), "café"))
            assertEquals(text, e.text)
        }
    }
    @Test fun structuredSuffixAddedAfterSuggestionDisablesOldTap() {
        val e = FakeEditor("caf"); val c = controller(e); val ctx = c.snapshot(e)!!.context
        e.text = "caf.com"
        assertFalse(c.acceptSuggestion(e, ctx, "café")); assertEquals("caf.com", e.text)
    }
    @Test fun selectedTextDoesNotProduceSnapshot() {
        val e = FakeEditor("cafe", 0, 4); val c = controller(e)
        assertNull(c.snapshot(e)); assertEquals(0, e.reads)
    }
    @Test fun punctuationAndQuotesStillAllowSuggestions() {
        for (text in listOf("caf.", "caf: ", "caf!", "caf\"", "caf…")) {
            val e = FakeEditor(text, 3); val c = controller(e)
            val ctx = c.snapshot(e)!!.context
            assertTrue(c.acceptSuggestion(e, ctx, "café")); assertEquals("café" + text.drop(3), e.text)
        }
    }
    @Test fun fallbackDeletionKeepsSurrogatePairsIntact() {
        val e = FakeEditor("a😀"); e.codePointSupported = false
        val c = controller(e); c.erase(e,false,true)
        assertEquals("a",e.text); assertEquals(0,e.hardwareDeletes)
    }
    @Test fun fallbackDeletionUsesKeyEventIfEditorRejects() {
        val e = FakeEditor("abc"); e.codePointSupported = false; e.rejectDelete = true
        controller(e).erase(e,false,true)
        assertEquals("abc",e.text); assertEquals(1,e.hardwareDeletes)
    }
    @Test fun fallbackDeletionAtBeginningDoesNotDeleteFollowingText() {
        val e = FakeEditor("abc",0); e.codePointSupported = false
        controller(e).erase(e,false,true)
        assertEquals("abc",e.text); assertEquals(0,e.hardwareDeletes)
    }
    @Test fun editorReadFailureClearsStateWithoutMutation() {
        val e = FakeEditor("nao"); val c = controller(e)
        e.throwOnRead = true
        assertNull(c.snapshot(e)); assertEquals(-1, c.cursorStart)
        c.reset(e.start, e.end); c.commit(e, " ", options, noSuggestions)
        assertEquals("nao", e.text); assertEquals(0, e.commitCalls); assertEquals(-1, c.cursorStart)
    }
    @Test fun uncertainDeleteOrCommitIsNotRetried() {
        val e = FakeEditor("nao"); val c = controller(e); e.throwOnDelete = true
        c.commit(e, " ", options, noSuggestions)
        assertEquals("nao", e.text); assertEquals(0, e.commitCalls); assertEquals(0, e.batches)
        assertEquals(-1, c.cursorStart)
        val f = FakeEditor("caf"); val d = controller(f); val ctx = d.snapshot(f)!!.context
        f.throwOnCommit = true
        assertFalse(d.acceptSuggestion(f, ctx, "café")); assertEquals(1, f.commitCalls)
        assertEquals(0, f.batches); assertEquals(-1, d.cursorStart)
    }
    @Test fun successfulUndoReportsOriginalButFailedUndoDoesNot() {
        val e = FakeEditor("nao"); val c = controller(e); val rejected = mutableListOf<String>()
        c.commit(e," ",options,noSuggestions)
        c.erase(e,false,true) { rejected.add(it) }
        assertEquals(listOf("nao"),rejected); assertEquals("nao",e.text)
        val f = FakeEditor("nao"); val d = controller(f)
        d.commit(f," ",options,noSuggestions); f.rejectDelete=true
        d.erase(f,false,true) { rejected.add(it) }
        assertEquals(listOf("nao"),rejected)
    }
    @Test fun explicitChoiceOnlyHasEvidenceForTypedToken() {
        val e = FakeEditor(""); val c = controller(e)
        for (char in "tecldo") c.commit(e,char.toString(),null,noSuggestions) {}
        assertEquals("tecldo",c.learningCandidate(e))
        val ctx = c.snapshot(e)!!.context
        assertTrue(c.acceptSuggestion(e,ctx,"teclado")); assertNull(c.learningCandidate(e))
        val f = FakeEditor(""); val d = controller(f)
        assertTrue(d.paste(f,"tecldo")); assertNull(d.learningCandidate(f))
    }
    @Test fun contextLearnsOnlyConsecutiveVerifiedTypedWords() {
        val e = FakeEditor(""); val c = controller(e)
        val pairs = mutableListOf<Pair<String, String>>()
        fun type(text: String) { for (ch in text) c.commit(e, ch.toString(), null, noSuggestions,
            learnContext = { a, b -> pairs.add(a to b) }, learn = {}) }
        type("bom dia "); assertEquals(listOf("bom" to "dia"), pairs)
        type("amigo "); assertEquals(listOf("bom" to "dia", "dia" to "amigo"), pairs)
        assertTrue(c.paste(e, "texto ")); type("novo "); assertEquals(2, pairs.size)
        type("hoje "); assertEquals("novo" to "hoje", pairs.last())
        type("\namanhã "); assertEquals(3, pairs.size)
        c.resetLearning(); type("tarde "); assertEquals(3, pairs.size)
    }
    @Test fun contextDoesNotCrossCorrectionOrExternalCursorMove() {
        val e = FakeEditor(""); val c = controller(e)
        val pairs = mutableListOf<Pair<String, String>>()
        fun type(text: String) { for (ch in text) c.commit(e, ch.toString(), options, noSuggestions,
            learnContext = { a, b -> pairs.add(a to b) }, learn = {}) }
        type("eu nao sei "); assertTrue(pairs.isEmpty())
        c.updateSelection(0, 0); c.updateSelection(e.start, e.end)
        type("hoje "); assertTrue(pairs.isEmpty())
        type("cedo "); assertEquals(listOf("hoje" to "cedo"), pairs)
    }
    @Test fun contextRequiresActualPreviousWordAndAcceptedSpace() {
        val e = FakeEditor(""); val c = controller(e)
        val pairs = mutableListOf<Pair<String, String>>()
        fun type(text: String) { for (ch in text) c.commit(e, ch.toString(), null, noSuggestions,
            learnContext = { a, b -> pairs.add(a to b) }, learn = {}) }
        type("bom "); e.text = "mal "; type("dia "); assertTrue(pairs.isEmpty())
        type("hoje"); e.rejectedCommits = 1; type(" "); assertTrue(pairs.isEmpty())
    }

    @Test fun learnsRepeatedExpressionThroughTypingIncludingNumbers() {
        val memory = PhraseMemory()
        repeat(3) {
            val e = FakeEditor(""); val c = controller(e)
            for (ch in "Uma descrição de 300 caracteres pro GitHub sem falar tecnologia ") {
                c.commit(e, ch.toString(), null, noSuggestions, learnPhrase = { memory.observe(it) })
                c.updateSelection(e.start,e.end)
            }
        }
        val e = FakeEditor("Uma descrição de 300 caracteres pro GitHub "); val c = controller(e)
        val ctx = c.snapshot(e,phrases = true)!!.context
        val result = SuggestionPipeline.compute(SuggestionRequest(ctx,KeyboardLogic.suggestionCacheEpoch(),null,null,null,null,memory.index()))
        assertEquals("sem falar tecnologia",result.words.first())
        assertFalse(result.linguistic.contains("sem falar tecnologia"))
        assertTrue(c.acceptSuggestion(e,ctx,result.words.first(),phrases = true))
        assertEquals("Uma descrição de 300 caracteres pro GitHub sem falar tecnologia ", e.text)
    }
    @Test fun phraseLearningRejectsPasteCursorChangeAndDisabled() {
        val memory = PhraseMemory(); val e = FakeEditor(""); val c = controller(e)
        fun type(text: String, enabled: Boolean = true) {
            for (ch in text) c.commit(e,ch.toString(),null,noSuggestions,learnPhrase = if (enabled) { words -> memory.observe(words); Unit } else null)
        }
        type("uma descrição "); c.paste(e,"de 300 "); type("caracteres ")
        assertTrue(memory.entries().isEmpty())
        c.reset(e.start,e.end); type("outra descrição "); c.updateSelection(e.start-1,e.end-1); c.updateSelection(e.start,e.end); type("curta ")
        assertTrue(memory.entries().isEmpty())
        c.reset(e.start,e.end); type("uma descrição curta ",false)
        assertTrue(memory.entries().isEmpty())
        assertTrue(c.snapshot(FakeEditor("uma descrição 30"), search = true, phrases = true)?.context?.phraseOnly == true)
    }
    @Test fun phraseCompletionChecksActualEditorAndLearnsVerifiedAccent() {
        val memory = PhraseMemory(); val e = FakeEditor(""); val c = controller(e)
        for (ch in "eu quero voce ") c.commit(e,ch.toString(),options,noSuggestions,learnPhrase = { memory.observe(it) })
        assertEquals("eu quero você ", e.text)
        assertTrue(memory.entries().any { it.text == "eu quero você" })
        c.reset(e.start,e.end)
        for (ch in "outra frase final") c.commit(e,ch.toString(),null,noSuggestions,learnPhrase = { memory.observe(it) })
        e.text = e.text.dropLast(1) + "x"
        c.commit(e," ",null,noSuggestions,learnPhrase = { memory.observe(it) })
        assertFalse(memory.entries().any { it.text.startsWith("outra") })
    }
    @Test fun phraseNumericPrefixRevalidatesContextAndRejectsDisabledFeature() {
        val e = FakeEditor("Uma descrição de 30"); val c = controller(e)
        val ctx = c.snapshot(e,personal = true,phrases = true)!!.context
        assertTrue(ctx.phraseOnly)
        assertFalse(c.acceptSuggestion(e,ctx,"300 caracteres pro",personal = true,phrases = false))
        assertTrue(c.acceptSuggestion(e,ctx,"300 caracteres pro",personal = true,phrases = true))
        assertEquals("Uma descrição de 300 caracteres pro ",e.text)
    }

    @Test fun phraseSnapshotSharesOneSurroundingRead() {
        val e = FakeEditor("uma descrição de 300 caracteres pro Git")
        val c = controller(e)
        assertNotNull(c.snapshot(e, phrases = true))
        assertEquals(3, e.reads)
    }
    @Test fun boundaryWithBothLearnersReusesReadsAndVerifiesAfterCommit() {
        val e = FakeEditor(""); val c = controller(e)
        val phrases = mutableListOf<List<String>>()
        val pairs = mutableListOf<Pair<String, String>>()
        fun type(text: String) = text.forEach { ch -> c.commit(e, ch.toString(), options, noSuggestions,
            learnContext = { a, b -> pairs.add(a to b) }, learnPhrase = { phrases.add(it) }, learn = {}) }
        type("bom dia amigo")
        e.reads = 0; type(" ")
        assertEquals("bom dia amigo ", e.text)
        assertEquals(4, e.reads)
        assertEquals(listOf("bom", "dia", "amigo"), phrases.last())
        assertEquals("dia" to "amigo", pairs.last())
    }
    @Test fun emptyLearnersAvoidEditorReadsAtBoundary() {
        val e = FakeEditor("texto externo"); val c = controller(e)
        var observed = 0
        c.commit(e, " ", null, noSuggestions, learn = { observed++ }, learnPhrase = { observed++ })
        assertEquals("texto externo ", e.text)
        assertEquals(0, e.reads)
        assertEquals(0, observed)
        assertNull(c.learningCandidate(e)); assertNull(c.phraseCandidate(e))
        assertEquals(0, e.reads)
        assertNull(c.finishPhraseForAction(e, null, null))
        assertEquals(0, e.reads)
    }
    @Test fun enterSharesReadsAcrossLearnersAndVerifiesCorrectedText() {
        val e = FakeEditor(""); val c = controller(e)
        "nao".forEach { c.commit(e, it.toString(), null, noSuggestions, learn = {}, learnPhrase = {}) }
        val scoped = EditorReadCache.scoped(e)!!
        assertTrue(scoped === EditorReadCache.scoped(scoped))
        val phrase = c.phraseCandidate(scoped)
        assertEquals(listOf("nao"), phrase)
        assertEquals("nao", c.learningCandidate(scoped))
        assertEquals(3, e.reads)
        var replacement: String? = null
        assertTrue(c.correctBoundary(scoped, "", options, noSuggestions) { replacement = it.replacement })
        assertEquals(listOf("não"), c.finishPhraseForAction(scoped, phrase, replacement))
        assertEquals("não", e.text)
        assertEquals(4, e.reads)
    }
    @Test fun shortcutMissSharesSelectionReadWithBoundaryCorrection() {
        val e = FakeEditor("nao"); val c = controller(e)
        val scoped = EditorReadCache.scoped(e)!!
        assertFalse(c.expandShortcut(scoped, mapOf("abc" to "algo")))
        assertEquals(3, e.reads)
        c.commit(scoped, " ", options, noSuggestions)
        assertEquals("não ", e.text)
        assertEquals(5, e.reads)
    }
    @Test fun cachedReadsAreDiscardedEvenWhenAnEditFails() {
        val e = FakeEditor("abc"); val cache = EditorReadCache(e)
        assertEquals("abc", cache.before(96)); assertEquals("bc", cache.before(2))
        assertEquals(1, e.reads)
        e.rejectedCommits = 1
        assertFalse(cache.commit("x"))
        e.text = "xyz"
        assertEquals("xyz", cache.before(96)); assertEquals(2, e.reads)
        assertTrue(cache.commit("!")); assertEquals("xyz!", cache.before(96))
    }

    @Test fun smartPunctuationRemovesSpacesAndAddsCommaSpace() {
        val e = FakeEditor("Olá "); val c = controller(e)
        c.commit(e, ",", options, noSuggestions, smartPunctuation = true)
        assertEquals("Olá,", e.text)
        c.updateSelection(e.start,e.end)
        c.commit(e, "t", options, noSuggestions, smartPunctuation = true, learn = {})
        assertEquals("Olá, t", e.text)
        assertEquals(e.start,c.cursorStart)
        assertEquals(0,e.batches)
    }
    @Test fun smartDoubleSpaceCanBeUndoneWithoutRejectingWord() {
        var now = 10L
        val e = FakeEditor("Bom dia"); val c = TypingController { now }.apply { reset(e.start,e.end) }
        c.commit(e," ",options,noSuggestions,smartPunctuation=true)
        now += 100
        c.commit(e," ",options,noSuggestions,smartPunctuation=true)
        assertEquals("Bom dia. ",e.text)
        var rejected = false
        c.erase(e,false,true) { rejected = true }
        assertEquals("Bom dia ",e.text); assertFalse(rejected); assertEquals(0,e.batches)
    }
    @Test fun smartPunctuationRespectsDisabledOptionsAndSelection() {
        val e = FakeEditor("Olá "); val c = controller(e)
        c.commit(e,",",options,noSuggestions,smartPunctuation=false)
        assertEquals("Olá ,",e.text)
        val f = FakeEditor("Olá texto",4,9); val d = controller(f)
        d.commit(f,"!",null,noSuggestions,smartPunctuation=true)
        assertEquals("Olá !",f.text)
    }
    @Test fun smartPunctuationRestoresSpaceWhenCommitRejected() {
        val e = FakeEditor("Olá "); val c = controller(e); e.rejectedCommits=1
        c.commit(e,",",null,noSuggestions,smartPunctuation=true)
        assertEquals("Olá ",e.text); assertEquals(-1,c.cursorStart); assertEquals(0,e.batches)
    }
    @Test fun smartPunctuationNeverAddsSpaceToDomainsOrDecimals() {
        val e = FakeEditor("github"); val c = controller(e)
        for (ch in ".com") c.commit(e,ch.toString(),null,noSuggestions,smartPunctuation=true)
        assertEquals("github.com",e.text)
        val f = FakeEditor("3"); val d = controller(f)
        for (ch in ",14") d.commit(f,ch.toString(),null,noSuggestions,smartPunctuation=true)
        assertEquals("3,14",f.text)
    }
    @Test fun smartPunctuationDoesNotReadEditorOnOrdinaryLetters() {
        val e = FakeEditor(""); val c = controller(e)
        for (ch in "teclado") c.commit(e,ch.toString(),null,noSuggestions,smartPunctuation=true)
        assertEquals(0,e.reads); assertEquals("teclado",e.text)
    }
    @Test fun beta40PunctuationTracksCursorAndPreservesExplicitSpace() {
        for (mark in ";!?") {
            val e = FakeEditor("Olá "); val c = controller(e)
            c.commit(e,mark.toString(),options,noSuggestions,smartPunctuation=true)
            c.updateSelection(e.start,e.end)
            c.commit(e,"T",options,noSuggestions,smartPunctuation=true)
            assertEquals("Olá$mark T",e.text); assertEquals(e.start,c.cursorStart)
            assertEquals(0,e.batches)
            val f = FakeEditor("Olá"); val d = controller(f)
            for (ch in "$mark t") d.commit(f,ch.toString(),null,noSuggestions,smartPunctuation=true)
            assertEquals("Olá$mark t",f.text)
        }
    }
    @Test fun smartPunctuationSpacingAfterSequencesAndColon() {
        for ((typed,expected) in listOf("Olá...t" to "Olá... t", "Olá!?t" to "Olá!? t",
            "Olá…t" to "Olá… t", "Exemplo:t" to "Exemplo: t", "mailto:teste" to "mailto:teste",
            "versao.com" to "versao.com")) {
            val e = FakeEditor(""); val c = controller(e)
            for (ch in typed) {
                c.commit(e,ch.toString(),null,noSuggestions,smartPunctuation=true)
                c.updateSelection(e.start,e.end)
            }
            assertEquals(expected,e.text); assertEquals(e.start,c.cursorStart); assertEquals(0,e.batches)
        }
    }
    @Test fun punctuationTrimUndoRestoresOriginalSpaceWithoutLearningRejection() {
        val e = FakeEditor("Olá  "); val c = controller(e)
        c.commit(e,"!",options,noSuggestions,smartPunctuation=true)
        assertEquals("Olá!",e.text)
        c.updateSelection(e.start,e.end)
        var rejected = false
        c.erase(e,false,true) { rejected = true }
        assertEquals("Olá  ",e.text); assertFalse(rejected); assertEquals(e.start,c.cursorStart)
    }
    @Test fun punctuationStillRunsAutocorrectionAtWordBoundary() {
        for (mark in listOf(",", "!", "?", "…")) {
            val e = FakeEditor("nao"); val c = controller(e)
            c.commit(e,mark,options,noSuggestions,smartPunctuation=true)
            assertEquals("não$mark",e.text)
            c.erase(e,false,true)
            assertEquals("nao",e.text)
        }
    }
    @Test fun punctuationTracksEvenWhenAutocorrectionShortensWord() {
        val e = FakeEditor("corrigirir"); val c = controller(e)
        c.commit(e,",",options,noSuggestions,smartPunctuation=true)
        assertEquals("corrigir,",e.text)
        c.updateSelection(e.start,e.end)
        c.commit(e,"t",options,noSuggestions,smartPunctuation=true)
        assertEquals("corrigir, t",e.text)
    }
    @Test fun preliminaryLearningSharesReadsButEditRevalidatesFreshText() {
        val e = FakeEditor(""); val c = controller(e)
        for (ch in "energia sol") c.commit(e, ch.toString(), null, noSuggestions, learn = {}, learnContext = { _, _ -> })
        val ctx = c.snapshot(e)!!.context
        e.reads = 0
        val learningEditor = EditorReadCache.scoped(e)
        assertEquals("sol", c.learningCandidate(learningEditor))
        assertEquals("energia", c.learningPrevious(learningEditor, ctx))
        assertEquals(3, e.reads)
        e.text = "energia sal"
        assertFalse(c.acceptSuggestion(e, ctx, "solar"))
        assertEquals("energia sal", e.text)
        assertEquals(6, e.reads)
        assertEquals(11, e.commitCalls)
    }
    @Test fun correctionWithoutEditableTokenAvoidsRightRead() {
        for (raw in listOf("", "Olá ", "Olá!", "12")) {
            val e = FakeEditor(raw); val c = controller(e)
            var queries = 0
            c.commit(e, " ", options, { queries++; emptyList() })
            assertEquals(raw + " ", e.text)
            assertEquals(2, e.reads)
            assertEquals(0, queries)
            assertEquals(1, e.commitCalls)
        }
        val e = FakeEditor("nao"); val c = controller(e)
        c.commit(e, " ", options, noSuggestions)
        assertEquals("não ", e.text)
        assertEquals(3, e.reads)
    }
}
