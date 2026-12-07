package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class KeyboardDiagnosticsTest {
    @Test fun aggregatesOnlySuccessfulTimingsAndCountsFailures() {
        var now = 0L
        val c = KeyboardDiagnosticCounters { now }
        assertNull(c.snapshot().averageMs)
        assertEquals("result", c.measureSuggestion { now += 5; "result" })
        c.measureSuggestion { now += 15 }
        assertTrue(runCatching { c.measureSuggestion { now += 50; error("synthetic") } }.isFailure)
        c.lexiconFailed(); c.captureFinished(true); c.captureFinished(false)
        val s = c.snapshot()
        assertEquals(2L, s.samples); assertEquals(1L, s.failures)
        assertEquals(20L, s.totalMs); assertEquals(15L, s.maxMs)
        assertEquals(10.0, s.averageMs!!, 0.0)
        assertEquals(1L, s.lexiconFailures); assertEquals(1L, s.captureSuccess); assertEquals(1L, s.captureFailures)
    }
    @Test fun resetDiscardsInFlightSuggestionAndResetsAllCounters() {
        var now = 0L
        val c = KeyboardDiagnosticCounters { now }
        c.lexiconFailed(); c.captureFinished(true); c.captureFinished(false)
        c.measureSuggestion { now += 10; c.reset(); now += 10 }
        assertEquals(KeyboardDiagnosticCounters.Snapshot(0,0,0,0,0,0,0), c.snapshot())
        c.measureSuggestion { now += 3 }
        assertEquals(3L, c.snapshot().totalMs)
    }
    @Test fun concurrentCountsRemainConsistent() {
        val c = KeyboardDiagnosticCounters { 0L }
        val workers = List(4) { Thread { repeat(500) { c.measureSuggestion { Unit }; c.captureFinished(true) } } }
        workers.forEach { it.start() }; workers.forEach { it.join() }
        assertEquals(2000L, c.snapshot().samples); assertEquals(2000L, c.snapshot().captureSuccess)
    }
}
