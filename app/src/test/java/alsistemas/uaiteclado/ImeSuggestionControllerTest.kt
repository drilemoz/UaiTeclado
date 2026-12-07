package alsistemas.uaiteclado

import java.util.ArrayDeque
import java.util.concurrent.Executor
import org.junit.Assert.*
import org.junit.Test

class ImeSuggestionControllerTest {
    private class Harness {
        val background = ArrayDeque<Runnable>()
        val ui = ArrayDeque<() -> Unit>()
        val delays = mutableListOf<Pair<Runnable, Long>>()
        val rendered = mutableListOf<List<String>>()
        val contexts = mutableListOf<KeyboardLogic.SuggestionContext?>()
        var current = KeyboardLogic.SuggestionContext("teste", emptyList())
        var visible = true
        var enabled = true
        var ready = true
        var epoch = 0L
        var touchRevision = 0L
        var computations = 0
        var extra = emptyList<String>()
        var allowAdd = true
        var spacing: String? = null
        var punctuation: String? = null
        val controller = ImeSuggestionController(
            executor = Executor { background.add(it) }, post = { ui.add(it) },
            schedule = { task, ms -> delays.add(task to ms) },
            unschedule = { task -> delays.removeAll { it.first == task } },
            canSchedule = { visible }, canRead = { visible }, canSuggest = { enabled },
            lexiconReady = { ready }, readContext = { current },
            buildRequest = { SuggestionRequest(it, epoch, null, null, null, null) },
            cacheEpoch = { epoch }, clearCache = { epoch++ }, onContext = { contexts.add(it) },
            compute = { req -> computations++; SuggestionResult(listOf(req.context.prefix, "testes"), listOf("ignored"), req.context.prefix.takeIf { allowAdd }, listOf("testes"), extra, spacing, punctuation) },
            touchRevision = { touchRevision }
        )
        init { controller.attach { words, _ -> rendered.add(words) } }
        fun tick() { delays.removeAt(0).first.run() }
        fun work() { while (background.isNotEmpty()) background.removeFirst().run() }
        fun deliver() { while (ui.isNotEmpty()) ui.removeFirst()() }
        fun refresh() { controller.refresh(); tick(); work(); deliver() }
    }
    @Test fun punctuationChoiceIsExplicitAndEvidenceStillUsesWordContext() {
        val h = Harness(); h.extra = listOf("Olá, amigo"); h.punctuation = "Olá, amigo"
        h.current = KeyboardLogic.suggestionContext("Olá amigo")!!.copy(punctuation = ContextualPunctuation.span("Olá amigo"))
        h.refresh()
        assertTrue(h.controller.choice(2)!!.punctuation)
        assertFalse(h.controller.choice(1)!!.punctuation)
        assertEquals(listOf("testes"), h.controller.readySuggestions("Olá amigo"))
        h.epoch++; assertNull(h.controller.choice(2))
    }
    @Test fun spacingChoiceMetadataIsManualAndInvalidatedWithEpoch() {
        val h = Harness(); h.extra = listOf("telefone"); h.spacing = "telefone"
        h.current = KeyboardLogic.suggestionContext("tele fone")!!; h.refresh()
        assertTrue(h.controller.choice(2)!!.spacing)
        assertFalse(h.controller.choice(1)!!.spacing)
        assertEquals(listOf("testes"), h.controller.readySuggestions("tele fone"))
        h.epoch++; assertNull(h.controller.choice(2))
        h.spacing = null; h.refresh(); assertFalse(h.controller.choice(2)!!.spacing)
    }
    @Test fun expandedChoicesDisappearWithInvalidation() {
        val h = Harness(); h.extra = listOf("testando", "testado")
        val rendered = mutableListOf<List<String>>()
        h.controller.attachExpanded { _, _, extra -> rendered.add(extra) }
        h.refresh()
        assertEquals(h.extra, rendered.last())
        assertEquals("testando", h.controller.choice(2)?.word)
        assertEquals("testado", h.controller.choice(3)?.word)
        assertNull(h.controller.choice(4))
        assertFalse(h.controller.choice(2)!!.addToDictionary)
        h.controller.invalidateVisible()
        assertTrue(rendered.last().isEmpty()); assertNull(h.controller.choice(2))
    }
    @Test fun burstRetainsFixedWindowAndUsesLatestContext() {
        val h = Harness()
        repeat(1000) { h.current = h.current.copy(prefix = "termo$it"); h.controller.refresh() }
        assertEquals(1, h.delays.size); assertEquals(40L, h.delays.single().second)
        h.tick(); h.work(); h.deliver()
        assertEquals(1, h.computations); assertEquals("termo999", h.controller.choice(0)?.word)
    }
    @Test fun queuedResultCannotReachReplacementStrip() {
        val h = Harness(); h.controller.refresh(); h.tick(); h.work()
        h.controller.attach { _, _ -> throw AssertionError("stale result") }; h.deliver()
        assertTrue(h.rendered.isEmpty()); assertNull(h.controller.choice(0))
    }
    @Test fun newerRefreshDiscardsPostedResult() {
        val h = Harness(); h.controller.refresh(); h.tick(); h.work()
        h.current = h.current.copy(prefix = "novo"); h.controller.refresh(); h.deliver()
        assertTrue(h.rendered.isEmpty()); h.tick(); h.work(); h.deliver()
        assertEquals("novo", h.controller.choice(0)?.word)
    }
    @Test fun editorInvalidationClearsResultAndCache() {
        val h = Harness(); h.refresh(); h.controller.invalidateEditor()
        assertEquals(1L, h.epoch); assertTrue(h.rendered.last().isEmpty()); assertNull(h.controller.choice(0))
    }
    @Test fun staleEpochRejectsDelivery() {
        val h = Harness(); h.controller.refresh(); h.tick(); h.work(); h.epoch++; h.deliver()
        assertTrue(h.rendered.isEmpty())
    }
    @Test fun hiddenOrDisabledEditorRejectsDeliveryAndChoice() {
        val h = Harness(); h.refresh(); h.enabled = false
        assertNull(h.controller.choice(0)); h.controller.invalidateVisible()
        h.enabled = true; h.controller.refresh(); h.tick(); h.work(); h.visible = false; h.deliver()
        assertTrue(h.rendered.last().isEmpty()); assertNull(h.controller.choice(0))
    }
    @Test fun publishedEpochChangeInvalidatesChoicesAndEvidenceEvenWithSameContext() {
        val h = Harness(); h.current = KeyboardLogic.suggestionContext("teste")!!
        h.extra = listOf("testando"); h.refresh()
        assertEquals("testando", h.controller.choice(2)?.word)
        assertEquals(listOf("testes"), h.controller.readySuggestions("teste"))
        h.epoch++
        assertNull(h.controller.choice(0)); assertNull(h.controller.choice(2))
        assertTrue(h.controller.readySuggestions("teste").isEmpty())
        h.extra = listOf("testado"); h.refresh()
        assertEquals(2, h.computations)
        assertEquals("testado", h.controller.choice(2)?.word)
        assertEquals(listOf("testes"), h.controller.readySuggestions("teste"))
    }
    @Test fun hiddenEditorCannotSupplyPreviouslyRenderedEvidence() {
        val h = Harness(); h.current = KeyboardLogic.suggestionContext("teste")!!; h.refresh()
        assertEquals(listOf("testes"), h.controller.readySuggestions("teste"))
        h.visible = false
        assertTrue(h.controller.readySuggestions("teste").isEmpty())
        assertNull(h.controller.choice(1))
    }
    @Test fun changedTouchRevisionInvalidatesManualChoiceWithoutRemovingAutomaticEvidence() {
        val h = Harness(); h.refresh()
        assertNotNull(h.controller.choice(1))
        h.touchRevision++
        assertNull(h.controller.choice(1))
        assertEquals(listOf("testes"), h.controller.readySuggestions("teste"))
        h.controller.refresh(); h.tick(); h.work(); h.touchRevision++; h.deliver()
        assertNull(h.controller.choice(1))
        h.refresh()
        assertEquals(3, h.computations)
        assertNotNull(h.controller.choice(1))
    }
    @Test fun sameContextDoesNotRecomputeOrRepaint() {
        val h = Harness(); h.refresh(); h.refresh()
        assertEquals(1, h.computations); assertEquals(1, h.rendered.size); assertEquals(2, h.contexts.size)
    }
    @Test fun choicePreservesExplicitAddFlagAndEvidenceRemainsSeparate() {
        val h = Harness(); h.current = KeyboardLogic.suggestionContext("teste")!!; h.refresh()
        assertTrue(h.controller.choice(0)!!.addToDictionary); assertFalse(h.controller.choice(1)!!.addToDictionary)
        assertNull(h.controller.choice(3)); assertEquals(listOf("testes"), h.controller.readySuggestions("teste"))
        assertTrue(h.controller.readySuggestions("outro").isEmpty()); h.controller.invalidateVisible()
        assertTrue(h.controller.readySuggestions("teste").isEmpty())
    }
    @Test fun closeCancelsPendingAndCannotReattach() {
        val h = Harness(); h.controller.refresh(); h.controller.close(); h.controller.close()
        h.controller.attach { _, _ -> throw AssertionError("closed") }; h.controller.refresh()
        assertTrue(h.delays.isEmpty()); assertTrue(h.background.isEmpty()); assertNull(h.controller.choice(0))
    }
    @Test fun unavailableLexiconDoesNotReadEditor() {
        val h = Harness(); h.ready = false; h.refresh()
        assertTrue(h.contexts.isEmpty()); assertEquals(0, h.computations)
    }
    @Test fun ordinaryWordExtensionKeepsPixelsUntilFreshResultButBlocksChoice() {
        val h = Harness(); h.allowAdd = false; h.refresh()
        h.current = h.current.copy(prefix = "testes")
        h.controller.refresh(); assertNull(h.controller.choice(0)); h.tick()
        assertEquals(1, h.rendered.size)
        assertEquals(90L, h.delays.single().second)
        assertNull(h.controller.choice(0))
        assertTrue(h.controller.readySuggestions("teste").isEmpty())
        h.work(); h.deliver()
        assertEquals(2, h.rendered.size); assertEquals("testes", h.controller.choice(0)?.word)
        assertTrue(h.delays.isEmpty())
    }
    @Test fun holdExpiresIfWorkerIsSlowAndNeverSurvivesEditorInvalidation() {
        val h = Harness(); h.allowAdd = false; h.refresh()
        h.current = h.current.copy(prefix = "testes"); h.controller.refresh(); h.tick(); h.tick()
        assertTrue(h.rendered.last().isEmpty()); assertNull(h.controller.choice(0))
        h.work(); h.deliver(); assertEquals("testes", h.controller.choice(0)?.word)
        h.current = h.current.copy(prefix = "testesse"); h.controller.refresh(); h.tick()
        h.controller.invalidateEditor(); h.work(); h.deliver()
        assertTrue(h.delays.isEmpty()); assertTrue(h.rendered.last().isEmpty()); assertNull(h.controller.choice(0))
    }
    @Test fun holdClearsWhenContextualEditAppearsOrCacheChanges() {
        for (change in listOf<(Harness) -> Unit>(
            { h -> h.current = h.current.copy(punctuation = ContextualPunctuation.Span("testes", "testes?", ContextualPunctuation.Kind.QUESTION)) },
            { h -> h.current = h.current.copy(spacing = SpacingCorrection.Span("testes", "tes tes", SpacingCorrection.Kind.SPLIT)) },
            { h -> h.epoch++ },
            { h -> h.current = h.current.copy(prefix = "teste") }
        )) {
            val h = Harness(); h.allowAdd = false; h.refresh()
            h.current = h.current.copy(prefix = "testes"); h.controller.refresh(); h.tick()
            assertEquals(90L, h.delays.single().second)
            change(h); h.controller.refresh()
            val refresh = h.delays.single { it.second == 40L }; h.delays.remove(refresh); refresh.first.run()
            assertTrue(h.rendered.last().isEmpty()); assertTrue(h.delays.isEmpty())
            assertNull(h.controller.choice(0)); assertTrue(h.controller.readySuggestions("teste").isEmpty())
            h.work(); h.deliver(); assertNotNull(h.controller.choice(0))
        }
    }
    @Test fun repeatedCompatibleRefreshDoesNotExtendHold() {
        val h = Harness(); h.allowAdd = false; h.refresh()
        h.current = h.current.copy(prefix = "testes"); h.controller.refresh(); h.tick()
        val timeout = h.delays.single()
        h.current = h.current.copy(prefix = "testesse"); h.controller.refresh()
        val refresh = h.delays.single { it.second == 40L }; h.delays.remove(refresh); refresh.first.run()
        assertEquals(listOf(timeout), h.delays); assertEquals(1, h.rendered.size)
        h.tick(); assertTrue(h.rendered.last().isEmpty()); assertNull(h.controller.choice(0))
        h.work(); h.deliver(); assertEquals("testesse", h.controller.choice(0)?.word)
    }
    @Test fun cancellationRevokesRenderedAuthorityEvenWithUnchangedContext() {
        val h = Harness(); h.refresh()
        assertNotNull(h.controller.choice(0)); assertFalse(h.controller.readySuggestions("teste").isEmpty())
        h.controller.cancel()
        assertNull(h.controller.choice(0)); assertTrue(h.controller.readySuggestions("teste").isEmpty())
        h.refresh()
        assertEquals(2, h.computations); assertNotNull(h.controller.choice(0))
    }
    @Test fun typingBurstUsesBounded65msWindowAndGeneralRefreshKeeps40ms() {
        val h = Harness()
        repeat(100) { h.current = h.current.copy(prefix = "termo$it"); h.controller.refresh(typing = true) }
        h.controller.refresh()
        assertEquals(1, h.delays.size); assertEquals(65L, h.delays.single().second)
        h.tick(); h.work(); h.deliver()
        assertEquals(1, h.computations); assertEquals("termo99", h.controller.choice(0)?.word)
        h.controller.refresh(); assertEquals(40L, h.delays.single().second)
        h.controller.cancel(); assertTrue(h.delays.isEmpty())
    }
    @Test fun choicesKeepVisibleAndExpandedIndicesWithoutConcatenation() {
        val h = Harness(); h.extra = listOf("testando", "testado"); h.refresh()
        assertNull(h.controller.choice(Int.MIN_VALUE)); assertNull(h.controller.choice(-1))
        assertEquals("teste", h.controller.choice(0)?.word)
        assertEquals("testes", h.controller.choice(1)?.word)
        assertEquals("testando", h.controller.choice(2)?.word)
        assertEquals("testado", h.controller.choice(3)?.word)
        assertNull(h.controller.choice(4)); assertNull(h.controller.choice(Int.MAX_VALUE))
    }
}
