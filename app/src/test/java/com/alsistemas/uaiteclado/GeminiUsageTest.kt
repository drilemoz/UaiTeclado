package com.alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
class GeminiUsageTest {
    @Test fun recordsActualTotalWithoutDoubleCountingComponents() {
        val result = GeminiUsageTotals().attempt().record(0, GeminiTokenUsage(120, 80, 20, 20, 40))
        assertEquals(120L, result.total); assertEquals(80L, result.input); assertEquals(20L, result.output)
        assertEquals(20L, result.thoughts); assertEquals(40L, result.cachedInput)
        assertEquals(1L, result.measured); assertEquals(0L, result.unmeasured)
    }
    @Test fun accumulatesAllGenerations() {
        val result = GeminiUsageTotals().attempt().record(0, GeminiTokenUsage(15, 10, 5, null, null))
            .attempt().record(0, GeminiTokenUsage(30, 20, 5, 5, null))
        assertEquals(45L, result.total); assertEquals(30L, result.input); assertEquals(10L, result.output)
        assertEquals(5L, result.thoughts); assertEquals(2L, result.measured)
    }
    @Test fun noMetadataDoesNotInventTokens() {
        val result = GeminiUsageTotals().attempt().attempt().record(0, GeminiTokenUsage(null, null, null, null, null))
        assertEquals(0L, result.total); assertEquals(2L, result.unmeasured); assertEquals(0L, result.measured)
    }
    @Test fun partialMetadataDoesNotInventTotal() {
        val result = GeminiUsageTotals().attempt().record(0, GeminiTokenUsage(null, 20, null, null, null))
        assertEquals(20L, result.input); assertEquals(0L, result.total); assertEquals(1L, result.unmeasured)
    }
    @Test fun cacheHitNeverCountsAsGenerationOrTokens() {
        val result = GeminiUsageTotals().reuse().reuse()
        assertEquals(2L, result.reused); assertEquals(0L, result.total); assertEquals(0L, result.attempts)
    }
    @Test fun resetRejectsLateResponses() {
        val old = GeminiUsageTotals().attempt().reuse(); val reset = old.reset()
        val after = reset.attempt().record(old.epoch, GeminiTokenUsage(99, 99, null, null, null))
        assertEquals(0L, after.total); assertEquals(0L, after.reused); assertEquals(1L, after.unmeasured)
        val fresh = after.record(reset.epoch, GeminiTokenUsage(12, 10, 2, null, null))
        assertEquals(12L, fresh.total); assertEquals(1L, fresh.measured)
    }
    @Test fun negativeAndOverflowValuesCannotCorruptCounters() {
        val result = GeminiUsageTotals(total = Long.MAX_VALUE - 1).attempt().record(0, GeminiTokenUsage(10, -1, null, -2, null))
        assertEquals(Long.MAX_VALUE, result.total); assertEquals(0L, result.input); assertEquals(0L, result.thoughts)
    }
}
