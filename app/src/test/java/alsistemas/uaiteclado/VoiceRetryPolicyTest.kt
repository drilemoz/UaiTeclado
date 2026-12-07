package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class VoiceRetryPolicyTest {
    @Test fun boundedBackoff() {
        assertEquals(700L, VoiceRetryPolicy.transientDelay(0) ?: -1L)
        assertEquals(1400L, VoiceRetryPolicy.transientDelay(1) ?: -1L)
        assertNull(VoiceRetryPolicy.transientDelay(2))
        assertNull(VoiceRetryPolicy.transientDelay(-1))
        assertNull(VoiceRetryPolicy.transientDelay(Int.MAX_VALUE))
    }
    @Test fun networkBackoffUsesSameBoundedBudget() {
        assertEquals(1200L, VoiceRetryPolicy.transientDelay(0, network = true) ?: -1L)
        assertEquals(2400L, VoiceRetryPolicy.transientDelay(1, network = true) ?: -1L)
        assertNull(VoiceRetryPolicy.transientDelay(2, network = true))
        assertNull(VoiceRetryPolicy.transientDelay(-1, network = true))
        assertNull(VoiceRetryPolicy.transientDelay(Int.MAX_VALUE, network = true))
    }

    @Test fun partialRecoveryUsesOnlyNonBlankHypotheses() {
        assertNull(VoiceRetryPolicy.usablePartial(""))
        assertNull(VoiceRetryPolicy.usablePartial(" \n\t "))
        assertEquals("Olá mundo", VoiceRetryPolicy.usablePartial("  Olá mundo  "))
        assertEquals("comando apagar última palavra", VoiceRetryPolicy.usablePartial("comando apagar última palavra"))
    }

    @Test fun sessionLimitIsFiveMinutes() {
        assertEquals(300_000L, VoiceRetryPolicy.SESSION_TIMEOUT_MS)
    }

    @Test fun stoppingHasShortBoundedTimeout() {
        assertEquals(5000L, VoiceRetryPolicy.STOP_TIMEOUT_MS)
    }
}
