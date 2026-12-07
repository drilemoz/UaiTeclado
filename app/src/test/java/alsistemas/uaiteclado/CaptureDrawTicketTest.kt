package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class CaptureDrawTicketTest {
    @Test fun drawTimeoutAndCancellationCannotSettleTheSameRequestTwice() {
        for (first in listOf("draw", "timeout", "cancel")) {
            val ticket = CaptureDrawTicket()
            val outcomes = mutableListOf<String>()
            for (event in listOf(first, "draw", "timeout", "cancel")) {
                if (ticket.claim()) outcomes.add(event)
            }
            assertEquals(listOf(first), outcomes)
        }
    }
    @Test fun freshRequestsAreIndependent() {
        val previous = CaptureDrawTicket()
        val next = CaptureDrawTicket()
        assertTrue(previous.claim())
        assertFalse(previous.claim())
        assertTrue(next.claim())
        assertEquals(2_000L, CaptureDrawTicket.TIMEOUT_MS)
    }
}
