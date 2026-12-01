package com.alsistemas.uaiteclados

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransferRulesTest {
    @Test fun fullResponseRestarts() {
        assertEquals(TransferRules.Mode.RESTART, TransferRules.responseMode(200, 0, 100, null))
        assertEquals(TransferRules.Mode.RESTART, TransferRules.responseMode(200, 50, 100, null))
    }
    @Test fun acceptsExactPartial() {
        assertEquals(TransferRules.Mode.APPEND, TransferRules.responseMode(206, 50, 100, "bytes 50-99/100"))
    }
    @Test fun rejectsWrongRangeAndLength() {
        for (range in listOf(null, "bytes 49-99/100", "bytes 50-99/101", "bytes 50-98/100", "bytes 50-99/*")) {
            assertTrue(runCatching { TransferRules.responseMode(206, 50, 100, range) }.isFailure)
        }
        assertTrue(runCatching { TransferRules.responseMode(206, 0, 100, "bytes 0-99/100") }.isFailure)
        assertTrue(runCatching { TransferRules.responseMode(416, 50, 100, null) }.isFailure)
        assertTrue(runCatching { TransferRules.responseMode(200, 100, 100, null) }.isFailure)
    }
}
