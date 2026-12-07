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
        var computations = 0
        var extra = emptyList<String>()
        val controller = ImeSuggestionController(
            executor = Executor { background.add(it) }, post = { ui.add(it) },
            schedule = { task, ms -> delays.add(task to ms) },
            unschedule = { task -> delays.removeAll { it.first == task } },
            canSchedule = { visible }, canRead = { visible }, canSuggest = { enabled },
            lexiconReady = { ready }, readContext = { current },
            buildRequest = { SuggestionRequest(it, epoch, null, null, null, null) },
            cacheEpoch = { epoch }, clearCache = { epoch++ }, onContext = { contexts.add(it) },
            compute = { req -> computations++; SuggestionResult(listOf(req.context.prefix, "testes"), listOf("ignored"), req.context.prefix, listOf("testes"), extra) }
        )
        init { controller.attach { words, _ -> rendered.add(words) } }
        fun tick() { delays.removeAt(0).first.run() }
        fun work() { while (background.isNotEmpty()) background.removeFirst().run() }
        fun deliver() { while (ui.isNotEmpty()) ui.removeFirst()() }
        fun refresh() { controller.refresh(); tick(); work(); deliver() }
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
}
