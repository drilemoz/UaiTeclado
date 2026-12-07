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
}
