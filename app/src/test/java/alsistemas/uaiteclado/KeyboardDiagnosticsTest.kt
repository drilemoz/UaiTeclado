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
        c.lexiconFailed(c.generation()); c.captureFinished(c.generation(), true); c.captureFinished(c.generation(), false)
        val s = c.snapshot()
        assertEquals(2L, s.samples); assertEquals(1L, s.failures)
        assertEquals(20L, s.totalMs); assertEquals(15L, s.maxMs)
        assertEquals(10.0, s.averageMs!!, 0.0)
        assertEquals(1L, s.lexiconFailures); assertEquals(1L, s.captureSuccess); assertEquals(1L, s.captureFailures)
    }
    @Test fun resetDiscardsInFlightSuggestionAndResetsAllCounters() {
        var now = 0L
        val c = KeyboardDiagnosticCounters { now }
        c.lexiconFailed(c.generation()); c.captureFinished(c.generation(), true); c.captureFinished(c.generation(), false)
        c.measureSuggestion { now += 10; c.reset(); now += 10 }
        assertEquals(KeyboardDiagnosticCounters.Snapshot(0,0,0,0,0,0,0,0,0), c.snapshot())
        c.measureSuggestion { now += 3 }
        assertEquals(3L, c.snapshot().totalMs)
    }
    @Test fun oldCaptureAndLexiconEventsAreIgnoredAfterReset() {
        val c = KeyboardDiagnosticCounters { 0L }
        val old = c.generation()
        c.captureDenied(old); c.captureDiscarded(old)
        c.reset()
        c.lexiconFailed(old); c.captureFinished(old, true); c.captureFinished(old, false)
        c.captureDenied(old); c.captureDiscarded(old)
        assertEquals(KeyboardDiagnosticCounters.Snapshot(0,0,0,0,0,0,0,0,0), c.snapshot())
        val current = c.generation()
        c.lexiconFailed(current); c.captureFinished(current, true); c.captureFinished(current, false)
        c.captureDenied(current); c.captureDiscarded(current)
        assertEquals(KeyboardDiagnosticCounters.Snapshot(0,0,0,0,1,1,1,1,1), c.snapshot())
    }
    @Test fun voiceEventsAreSeparateAndResetBySessionGeneration() {
        val c = KeyboardDiagnosticCounters { 0L }
        val old = c.generation()
        VoiceDiagnosticEvent.values().forEach { c.voiceEvent(old, it) }
        c.voiceEvent(old, VoiceDiagnosticEvent.RETRY)
        val before = c.snapshot()
        assertEquals(2L, before.voiceCount(VoiceDiagnosticEvent.RETRY))
        assertEquals(1L, before.voiceCount(VoiceDiagnosticEvent.PARTIAL_RECOVERED))
        assertEquals(1L, before.voiceCount(VoiceDiagnosticEvent.SESSION_TIMEOUT))
        assertEquals(0L, before.captureFailures)
        c.reset()
        VoiceDiagnosticEvent.values().forEach { c.voiceEvent(old, it) }
        assertTrue(c.snapshot().voice.isEmpty())
        assertEquals(2L, before.voiceCount(VoiceDiagnosticEvent.RETRY))
        c.voiceEvent(c.generation(), VoiceDiagnosticEvent.SESSION)
        assertEquals(1L, c.snapshot().voiceCount(VoiceDiagnosticEvent.SESSION))
        assertEquals(0L, c.snapshot().voiceCount(VoiceDiagnosticEvent.RETRY))
        assertEquals(0L, c.snapshot().voiceCount(VoiceDiagnosticEvent.SESSION_TIMEOUT))
    }
    @Test fun concurrentCountsRemainConsistent() {
        val c = KeyboardDiagnosticCounters { 0L }
        val workers = List(4) { Thread { repeat(500) { c.measureSuggestion { Unit }; c.captureFinished(c.generation(), true) } } }
        workers.forEach { it.start() }; workers.forEach { it.join() }
        assertEquals(2000L, c.snapshot().samples); assertEquals(2000L, c.snapshot().captureSuccess)
    }
    @Test fun uiTimingsAreIndependentAndResetSafe() {
        var now = 0L
        val c = KeyboardDiagnosticCounters { now }
        c.measureUi(UiDiagnosticOperation.COMMIT) { now += 4 }
        c.measureUi(UiDiagnosticOperation.COMMIT) { now += 20 }
        c.measureUi(UiDiagnosticOperation.SNAPSHOT) { now += 16 }
        assertEquals(KeyboardDiagnosticCounters.UiTiming(2,24,20,1), c.snapshot().ui[UiDiagnosticOperation.COMMIT])
        assertEquals(KeyboardDiagnosticCounters.UiTiming(1,16,16,1), c.snapshot().ui[UiDiagnosticOperation.SNAPSHOT])
        assertEquals(0L, c.snapshot().samples)
        c.measureUi(UiDiagnosticOperation.COMMIT) { c.reset(); now += 10 }
        assertTrue(c.snapshot().ui.isEmpty())
    }
    @Test fun feedbackReportsStayImmutableDuringLaterSamples() {
        var now = 0L
        val c = KeyboardDiagnosticCounters { now }
        c.measureUi(UiDiagnosticOperation.KEY_FEEDBACK) { now += 17 }
        val before = c.snapshot()
        repeat(1000) { c.measureUi(UiDiagnosticOperation.KEY_FEEDBACK) { now++ } }
        assertEquals(KeyboardDiagnosticCounters.UiTiming(1,17,17,1), before.ui[UiDiagnosticOperation.KEY_FEEDBACK])
        assertEquals(KeyboardDiagnosticCounters.UiTiming(1001,1017,17,1), c.snapshot().ui[UiDiagnosticOperation.KEY_FEEDBACK])
        c.reset()
        assertTrue(c.snapshot().ui.isEmpty())
        assertEquals(1L, before.ui[UiDiagnosticOperation.KEY_FEEDBACK]?.count)
    }
    @Test fun cooperativeCancellationIsNotAProcessingFailure() {
        val c = KeyboardDiagnosticCounters { 0L }
        var obsolete = false
        assertTrue(runCatching { SuggestionCancellation.scoped({ obsolete }) {
            c.measureSuggestion { obsolete = true; SuggestionCancellation.checkpoint() }
        } }.isFailure)
        assertEquals(1L, c.snapshot().suggestionCancelled)
        assertEquals(0L, c.snapshot().failures)
        assertEquals(0L, c.snapshot().samples)
        c.measureSuggestion { Unit }
        assertEquals(1L, c.snapshot().samples)
        c.reset(); assertEquals(0L, c.snapshot().suggestionCancelled)
    }
    @Test fun releaseAgeUsesUptimeAndRejectsInvalidSamples() {
        val c = KeyboardDiagnosticCounters { 0L }
        c.releaseAge(100, 104); c.releaseAge(100, 116); c.releaseAge(100, 99); c.releaseAge(-1, 10)
        assertEquals(KeyboardDiagnosticCounters.UiTiming(2,20,16,1), c.snapshot().ui[UiDiagnosticOperation.TOUCH_RELEASE_AGE])
        c.reset(); assertTrue(c.snapshot().ui.isEmpty())
    }
    @Test fun editorCommitCountsWithoutRetryAndRespectsReset() {
        val c = KeyboardDiagnosticCounters { 0L }
        var calls = 0
        assertTrue(c.measureEditorCommit { calls++; true })
        assertFalse(c.measureEditorCommit { calls++; false })
        assertTrue(runCatching { c.measureEditorCommit { calls++; error("editor") } }.isFailure)
        assertEquals(3, calls)
        assertEquals(3L, c.snapshot().editorCommits)
        assertEquals(1L, c.snapshot().editorRefused)
        assertEquals(1L, c.snapshot().editorExceptions)
        c.measureEditorCommit { c.reset(); true }
        assertEquals(0L, c.snapshot().editorCommits)
        assertEquals(0L, c.snapshot().editorRefused)
        assertEquals(0L, c.snapshot().editorExceptions)
    }
    @Test fun editorIpcTimingsIncludeRefusalsExceptionsAndNullReadsWithoutRetry() {
        var now = 0L
        val c = KeyboardDiagnosticCounters { now }
        assertFalse(c.measureEditorCommit { now += 17; false })
        assertTrue(runCatching { c.measureEditorCommit { now += 3; error("editor") } }.isFailure)
        assertTrue(c.measureEditorCommit { now += 2; true })
        assertNull(c.measureUi(UiDiagnosticOperation.EDITOR_SELECTION_READ) { now += 5; null as String? })
        c.measureUi(UiDiagnosticOperation.EDITOR_BEFORE_READ) { now += 6; "synthetic" }
        c.measureUi(UiDiagnosticOperation.EDITOR_AFTER_READ) { now += 18; "" }
        val s = c.snapshot()
        assertEquals(KeyboardDiagnosticCounters.UiTiming(3,22,17,1), s.ui[UiDiagnosticOperation.EDITOR_COMMIT])
        assertEquals(KeyboardDiagnosticCounters.UiTiming(1,5,5,0), s.ui[UiDiagnosticOperation.EDITOR_SELECTION_READ])
        assertEquals(KeyboardDiagnosticCounters.UiTiming(1,6,6,0), s.ui[UiDiagnosticOperation.EDITOR_BEFORE_READ])
        assertEquals(KeyboardDiagnosticCounters.UiTiming(1,18,18,1), s.ui[UiDiagnosticOperation.EDITOR_AFTER_READ])
        assertEquals(1L, s.editorRefused); assertEquals(1L, s.editorExceptions)
        c.measureEditorCommit { c.reset(); now += 20; true }
        assertTrue(c.snapshot().ui.isEmpty()); assertEquals(0L, c.snapshot().editorCommits)
    }
    @Test fun obsoleteAtEndOfCalculationIsCancellationAndTimingDoesNotSurviveReset() {
        var now = 0L; var obsolete = false
        val counters = KeyboardDiagnosticCounters { now }
        assertTrue(runCatching { SuggestionCancellation.scoped({ obsolete }) {
            counters.measureSuggestion { obsolete = true; now += 5 }
        } }.isFailure)
        assertEquals(1L, counters.snapshot().suggestionCancelled)
        assertEquals(0L, counters.snapshot().samples)
        val token = counters.startTiming(); counters.reset(); now += 20
        counters.finishTiming(UiDiagnosticOperation.SUGGESTION_DELIVERY, token)
        assertTrue(counters.snapshot().ui.isEmpty())
    }

    @Test fun previewOpenAndDismissHaveSeparateTimings() {
        var now = 0L
        val c = KeyboardDiagnosticCounters { now }
        c.measureUi(UiDiagnosticOperation.KEY_PREVIEW_SHOW) { now += 18 }
        c.measureUi(UiDiagnosticOperation.KEY_PREVIEW_DISMISS) { now += 4 }
        c.measureUi(UiDiagnosticOperation.KEY_PREVIEW_SHOW) { now += 2 }
        assertEquals(KeyboardDiagnosticCounters.UiTiming(2,20,18,1), c.snapshot().ui[UiDiagnosticOperation.KEY_PREVIEW_SHOW])
        assertEquals(KeyboardDiagnosticCounters.UiTiming(1,4,4,0), c.snapshot().ui[UiDiagnosticOperation.KEY_PREVIEW_DISMISS])
        c.measureUi(UiDiagnosticOperation.KEY_PREVIEW_DISMISS) { c.reset(); now += 1 }
        assertTrue(c.snapshot().ui.isEmpty())
    }
    @Test fun releasePercentileIsNearestRankAndDoesNotIncludeOtherOperations() {
        val c = KeyboardDiagnosticCounters { 0L }
        assertNull(c.snapshot().releaseP95)
        repeat(94) { c.releaseAge(100, 108) }
        c.releaseAge(100, 116)
        repeat(5) { c.releaseAge(100, 300) }
        c.releaseAge(100, 99)
        c.measureUi(UiDiagnosticOperation.COMMIT) { Unit }
        val before = c.snapshot()
        assertEquals(100L, before.ui[UiDiagnosticOperation.TOUCH_RELEASE_AGE]?.count)
        assertEquals(KeyboardDiagnosticCounters.LatencyPercentile(16, 16), before.releaseP95)
        c.releaseAge(100, 500)
        assertEquals(KeyboardDiagnosticCounters.LatencyPercentile(65, 400), c.snapshot().releaseP95)
        assertEquals(KeyboardDiagnosticCounters.LatencyPercentile(16, 16), before.releaseP95)
        c.reset()
        assertNull(c.snapshot().releaseP95)
        c.releaseAge(100, 100)
        assertEquals(KeyboardDiagnosticCounters.LatencyPercentile(0, 0), c.snapshot().releaseP95)
    }
    @Test fun releasePercentileHandlesBoundariesAndSmallSamples() {
        val c = KeyboardDiagnosticCounters { 0L }
        for (ms in 0L..65L) {
            c.reset(); c.releaseAge(0, ms)
            assertEquals(KeyboardDiagnosticCounters.LatencyPercentile(ms, ms), c.snapshot().releaseP95)
        }
        c.reset()
        repeat(19) { c.releaseAge(0, 3) }; c.releaseAge(0, 64)
        assertEquals(KeyboardDiagnosticCounters.LatencyPercentile(3, 3), c.snapshot().releaseP95)
    }
}
