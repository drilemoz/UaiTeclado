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
    @Test fun resumeIdentityIncludesVariantAndSize() {
        fun same(v: String = "1", url: String = "arm64", size: Long = 100, digest: String = "ABC") =
            TransferRules.sameAsset("1", "arm64", 100, "abc", v, url, size, digest)
        assertTrue(same()); assertTrue(!same(v = "2")); assertTrue(!same(url = "universal"))
        assertTrue(!same(size = 101)); assertTrue(!same(digest = "def"))
    }
    @Test fun pauseWinsBeforeVerificationEvenWithCompleteFile() {
        assertEquals(TransferRules.Completion.PAUSE, TransferRules.completion(true, 100, 100))
        assertEquals(TransferRules.Completion.PAUSE, TransferRules.completion(true, 50, 100))
        assertEquals(TransferRules.Completion.VERIFY, TransferRules.completion(false, 100, 100))
        for (bytes in listOf(0L, 50L, 101L)) assertEquals(TransferRules.Completion.INCOMPLETE, TransferRules.completion(false, bytes, 100))
        assertEquals(TransferRules.Completion.INCOMPLETE, TransferRules.completion(false, 0, 0))
    }
}
