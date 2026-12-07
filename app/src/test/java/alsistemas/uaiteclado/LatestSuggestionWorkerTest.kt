package alsistemas.uaiteclado

import java.util.ArrayDeque
import java.util.concurrent.Executor
import org.junit.Assert.*
import org.junit.Test

class LatestSuggestionWorkerTest : LexiconTestBase() {
    private class ManualExecutor : Executor {
        val queue = ArrayDeque<Runnable>()
        override fun execute(command: Runnable) { queue.addLast(command) }
        fun drain() { while (queue.isNotEmpty()) queue.removeFirst().run() }
    }

    @Test fun burstKeepsOnlyNewestPendingQuery() {
        val work = ManualExecutor(); val ui = ManualExecutor()
        val computed = mutableListOf<Int>(); val shown = mutableListOf<Int>()
        val worker = LatestSuggestionWorker<Int, Int>(work, { ui.execute { it() } }, { computed.add(it); it })
        repeat(1000) { worker.submit(it) { shown.add(it) } }
        assertEquals(1, work.queue.size)
        work.drain(); ui.drain()
        assertEquals(listOf(999), computed); assertEquals(listOf(999), shown)
    }

    @Test fun inFlightResultIsDiscardedWhenNewerQueryArrives() {
        val work = ManualExecutor(); val ui = ManualExecutor()
        val shown = mutableListOf<String>(); val computed = mutableListOf<String>()
        lateinit var worker: LatestSuggestionWorker<String, String>
        worker = LatestSuggestionWorker(work, { ui.execute { it() } }, { query ->
            computed.add(query)
            if (query == "old") {
                worker.submit("intermediate") { shown.add(it) }
                worker.submit("latest") { shown.add(it) }
            }
            query
        })
        worker.submit("old") { shown.add(it) }
        work.drain(); ui.drain()
        assertEquals(listOf("old", "latest"), computed)
        assertEquals(listOf("latest"), shown)
    }

    @Test fun postedResultIsRejectedAfterFieldChange() {
        val work = ManualExecutor(); val ui = ManualExecutor(); val shown = mutableListOf<String>()
        val worker = LatestSuggestionWorker<String, String>(work, { ui.execute { it() } }, { it })
        worker.submit("old editor") { shown.add(it) }; work.drain()
        assertEquals(1, ui.queue.size)
        worker.invalidate(); ui.drain()
        assertTrue(shown.isEmpty())
        worker.submit("new editor") { shown.add(it) }; work.drain(); ui.drain()
        assertEquals(listOf("new editor"), shown)
    }

    @Test fun invalidationDropsPendingAndClosePreventsNewWork() {
        val work = ManualExecutor(); val ui = ManualExecutor(); val computed = mutableListOf<Int>()
        val worker = LatestSuggestionWorker<Int, Int>(work, { ui.execute { it() } }, { computed.add(it); it })
        worker.submit(1) { throw AssertionError("stale result") }
        worker.invalidate(); work.drain(); ui.drain(); assertTrue(computed.isEmpty())
        worker.submit(2) { throw AssertionError("closed result") }; worker.close()
        worker.submit(3) { throw AssertionError("new result after close") }
        work.drain(); ui.drain(); assertTrue(computed.isEmpty())
    }

    @Test fun workerRecoversFromComputeFailure() {
        val work = ManualExecutor(); val ui = ManualExecutor(); val shown = mutableListOf<Int>()
        val worker = LatestSuggestionWorker<Int, Int>(work, { ui.execute { it() } }, { if (it == 1) error("test failure") else it })
        worker.submit(1) { shown.add(it) }; work.drain(); ui.drain()
        worker.submit(2) { shown.add(it) }; work.drain(); ui.drain()
        assertEquals(listOf(2), shown)
    }

    @Test fun staleCacheEpochCannotRestoreClearedEntries() {
        KeyboardLogic.clearSuggestionCache()
        val stale = KeyboardLogic.suggestionCacheEpoch()
        KeyboardLogic.clearSuggestionCache()
        val current = KeyboardLogic.suggestionCacheEpoch()
        assertTrue(stale != current)
        val context = KeyboardLogic.SuggestionContext("bicic", emptyList())
        val staleResult = KeyboardLogic.suggestions(context, stale)
        val cache = KeyboardLogic.javaClass.getDeclaredField("cache").apply { isAccessible = true }
            .get(KeyboardLogic) as Map<*, *>
        assertTrue(cache.isEmpty())
        assertEquals(staleResult, KeyboardLogic.suggestions(context, current))
        assertTrue(cache.containsKey("bicic"))
        KeyboardLogic.clearSuggestionCache()
    }
    @Test fun stalledUiKeepsOnlyOneDeliveryAndNewestResult() {
        val work = ManualExecutor(); val ui = ManualExecutor(); val shown = mutableListOf<Int>()
        val worker = LatestSuggestionWorker<Int, Int>(work, { ui.execute { it() } }, { it })
        repeat(1000) { worker.submit(it) { shown.add(it) }; work.drain() }
        assertEquals(1, ui.queue.size)
        ui.drain(); assertEquals(listOf(999), shown)
    }
    @Test fun invalidationDoesNotStrandFutureDelivery() {
        val work = ManualExecutor(); val ui = ManualExecutor(); val shown = mutableListOf<Int>()
        val worker = LatestSuggestionWorker<Int, Int>(work, { ui.execute { it() } }, { it })
        worker.submit(1) { shown.add(it) }; work.drain(); worker.invalidate()
        worker.submit(2) { shown.add(it) }; work.drain(); ui.drain()
        assertEquals(listOf(2), shown)
    }
    @Test fun obsoleteComputationStopsAtCheckpointAndScopeIsRemoved() {
        val work = ManualExecutor(); val ui = ManualExecutor(); val shown = mutableListOf<Int>()
        lateinit var worker: LatestSuggestionWorker<Int, Int>
        var steps = 0
        worker = LatestSuggestionWorker(work, { ui.execute { it() } }, { query ->
            if (query == 1) repeat(1000) {
                steps++
                if (it == 5) worker.submit(2) { shown.add(it) }
                SuggestionCancellation.checkpoint()
            }
            query
        })
        worker.submit(1) { shown.add(it) }; work.drain(); ui.drain()
        assertEquals(6, steps); assertEquals(listOf(2), shown)
        SuggestionCancellation.checkpoint()
        assertEquals(7, SuggestionCancellation.scoped({ false }) { 7 })
    }
    @Test fun cancelledPrefixSearchCannotPopulateCache() {
        KeyboardLogic.clearSuggestionCache()
        val epoch = KeyboardLogic.suggestionCacheEpoch()
        var checkpoints = 0
        try {
            SuggestionCancellation.scoped({ ++checkpoints >= 3 }) {
                KeyboardLogic.expandedSuggestions(KeyboardLogic.SuggestionContext("a", emptyList()), epoch)
            }
            fail("expected cancellation")
        } catch (_: RuntimeException) { }
        val cache = KeyboardLogic.javaClass.getDeclaredField("cache").apply { isAccessible = true }
            .get(KeyboardLogic) as Map<*, *>
        assertFalse(cache.containsKey("a"))
        assertTrue(KeyboardLogic.suggestions("a").isNotEmpty())
        assertTrue(cache.containsKey("a"))
    }
    @Test fun queueAndDeliveryMeasureOnlyStartedAndCurrentJobs() {
        val work = ManualExecutor(); val ui = ManualExecutor(); var now = 0L
        val counters = KeyboardDiagnosticCounters { now }
        val shown = mutableListOf<Int>()
        val worker = LatestSuggestionWorker<Int, Int>(work, { ui.execute { it() } }, { now += 3; it }, counters)
        worker.submit(1) { shown.add(it) }
        now = 10; worker.submit(2) { shown.add(it) }
        now = 14; work.drain()
        now = 34; ui.drain()
        assertEquals(listOf(2), shown)
        assertEquals(KeyboardDiagnosticCounters.UiTiming(1,4,4,0), counters.snapshot().ui[UiDiagnosticOperation.SUGGESTION_QUEUE])
        assertEquals(KeyboardDiagnosticCounters.UiTiming(1,17,17,1), counters.snapshot().ui[UiDiagnosticOperation.SUGGESTION_DELIVERY])
        worker.submit(3) { shown.add(it) }; work.drain(); worker.invalidate(); ui.drain()
        assertEquals(2L, counters.snapshot().ui[UiDiagnosticOperation.SUGGESTION_QUEUE]?.count)
        assertEquals(1L, counters.snapshot().ui[UiDiagnosticOperation.SUGGESTION_DELIVERY]?.count)
        worker.submit(4) { shown.add(it) }; counters.reset(); work.drain(); ui.drain()
        assertNull(counters.snapshot().ui[UiDiagnosticOperation.SUGGESTION_QUEUE])
        assertEquals(listOf(2,4), shown)
    }

}
