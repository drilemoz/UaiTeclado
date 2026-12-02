package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class LearningWriteBatchTest {
    private class Fixture {
        var scheduled: Runnable? = null
        var schedules = 0
        var delay = 0L
        val writes = mutableListOf<Map<String, String>>()
        val batch = LearningWriteBatch({ task, ms -> scheduled = task; schedules++; delay = ms },
            { task -> if (scheduled === task) scheduled = null }, { writes.add(it) })
        fun fire() { val task = scheduled; scheduled = null; task?.run() }
    }
    @Test fun rapidUpdatesCoalesceAtFixedDeadline() {
        val f = Fixture(); var encodes = 0
        for (i in 1..20) {
            f.batch.mark("words") { encodes++; i.toString() }
            f.batch.mark("phrases") { encodes++; "phrase$i" }
        }
        assertEquals(1, f.schedules); assertEquals(750L, f.delay); assertEquals(0, encodes)
        f.fire()
        assertEquals(2, encodes)
        assertEquals(listOf(mapOf("words" to "20", "phrases" to "phrase20")), f.writes)
        assertNull(f.scheduled)
    }
    @Test fun readsLatestStateAndCanScheduleAnotherBatch() {
        val f = Fixture(); var value = "old"
        f.batch.mark("words") { value }; value = "new"; f.fire()
        f.batch.mark("words") { "next" }; f.fire()
        assertEquals(listOf(mapOf("words" to "new"), mapOf("words" to "next")), f.writes)
        assertEquals(2, f.schedules)
    }
    @Test fun clearingOneMemoryDoesNotResurrectItOrLoseOtherMemory() {
        val f = Fixture()
        f.batch.mark("phrases") { "old" }; f.batch.mark("words") { "kept" }
        f.batch.discard("phrases"); f.fire()
        assertEquals(listOf(mapOf("words" to "kept")), f.writes)
    }
    @Test fun clearingEverythingCancelsPendingWrite() {
        val f = Fixture(); f.batch.mark("words") { error("Must not serialize deleted data") }
        f.batch.discard("words"); assertNull(f.scheduled); f.batch.flush()
        assertTrue(f.writes.isEmpty())
    }
    @Test fun lifecycleFlushPublishesOnceAndCancelsTimer() {
        val f = Fixture(); f.batch.mark("words") { "saved" }; val old = f.scheduled!!
        f.batch.flush(); old.run(); f.batch.flush()
        assertEquals(1, f.writes.size); assertNull(f.scheduled)
    }
    @Test fun onlyAutomaticNotificationsAreMarkedDuringPublish() {
        lateinit var batch: LearningWriteBatch
        batch = LearningWriteBatch({ _, _ -> }, { _ -> }, {
            assertTrue(batch.isPublishing("words")); assertFalse(batch.isPublishing("manual")); assertFalse(batch.isPublishing(null))
        })
        batch.mark("words") { "x" }; assertFalse(batch.isPublishing("words")); batch.flush(); assertFalse(batch.isPublishing("words"))
    }
}
