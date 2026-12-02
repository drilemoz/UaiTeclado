package com.alsistemas.uaiteclado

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
}
