package com.alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class UpdateCheckPolicyTest {
    private val now = 1_800_000_000_000L
    @Test fun publishedWithoutCompatibleAssetIsNotReportedAsNoUpdate() {
        val msg = UpdateCheckPolicy.resultMessage(null, null, "0.1.0-beta.20")
        assertTrue(msg.contains("0.1.0-beta.20"))
        assertTrue(msg.contains("sem APK"))
    }
    @Test fun compatibleFallbackAndUnavailableNewerAreBothReported() {
        val msg = UpdateCheckPolicy.resultMessage("0.1.0-beta.20", null, "0.1.0-beta.21")
        assertTrue(msg.contains("0.1.0-beta.20"))
        assertTrue(msg.contains("0.1.0-beta.21"))
    }
    @Test fun normalCheckMessagesDistinguishAvailableAndAbsent() {
        assertEquals("Nenhuma atualização disponível.", UpdateCheckPolicy.resultMessage(null, null, null))
        assertEquals("Nova versão encontrada: 0.1.0-beta.20.", UpdateCheckPolicy.resultMessage("0.1.0-beta.20", null, null))
        assertTrue(UpdateCheckPolicy.resultMessage(null, "0.1.0-beta.20", null).contains("acompanhamento"))
    }
    @Test fun automaticAndManualIntervals() {
        assertEquals(now + 900_000L, UpdateCheckPolicy.nextAllowed(now, now, 0L, false))
        assertEquals(now + 60_000L, UpdateCheckPolicy.nextAllowed(now, now, 0L, true))
        assertEquals(0L, UpdateCheckPolicy.nextAllowed(now, 0L, 0L, true))
    }
    @Test fun reopeningAndManualCheckCannotBypassServerDeadline() {
        val blocked = now + 3_600_000L
        for (manual in listOf(false, true)) assertEquals(blocked, UpdateCheckPolicy.nextAllowed(now, 0L, blocked, manual))
    }
    @Test fun exhaustedQuotaUsesResetEpoch() {
        val reset = now + 3_600_000L
        val f = UpdateCheckPolicy.failure(now, 403, "0", (reset / 1000).toString(), null, 1)
        assertEquals(reset, f.until)
        assertTrue(f.message.contains("Limite"))
    }
    @Test fun retryAfterAndResetUseLaterDeadline() {
        assertEquals(now + 7_200_000L, UpdateCheckPolicy.serverDeadline(now, "0", ((now + 3600_000L) / 1000).toString(), "7200"))
        assertEquals(now + 3_600_000L, UpdateCheckPolicy.serverDeadline(now, "0", ((now + 3600_000L) / 1000).toString(), "60"))
    }
    @Test fun retryAfterHttpDate() {
        val date = java.time.Instant.ofEpochMilli(now + 3600_000L).atZone(java.time.ZoneOffset.UTC).format(java.time.format.DateTimeFormatter.RFC_1123_DATE_TIME)
        assertEquals(now + 3600_000L, UpdateCheckPolicy.serverDeadline(now, null, null, date))
    }
    @Test fun ambiguous403DoesNotClaimQuotaConfirmed() {
        val f = UpdateCheckPolicy.failure(now, 403, null, null, null, 1)
        assertEquals(now + 900_000L, f.until)
        assertTrue(f.message.contains("recusou"))
    }
    @Test fun repeatedFailuresBackOffAndCapLocalDelay() {
        assertEquals(now + 900_000L, UpdateCheckPolicy.failure(now, 429, null, null, null, 1).until)
        assertEquals(now + 1800_000L, UpdateCheckPolicy.failure(now, 429, null, null, null, 2).until)
        assertEquals(now + 6 * 3600_000L, UpdateCheckPolicy.failure(now, 429, null, null, null, 7).until)
    }
    @Test fun invalidHeadersAndNetworkErrorsAreHandled() {
        assertEquals(0L, UpdateCheckPolicy.serverDeadline(now, "0", "invalid", "-1"))
        assertEquals(0L, UpdateCheckPolicy.serverDeadline(now, "4", "1800009000", null))
        assertEquals(now + 300_000L, UpdateCheckPolicy.failure(now, null, null, null, null, 1).until)
        assertEquals(now + 3600_000L, UpdateCheckPolicy.failure(now, 404, null, null, null, 1).until)
    }
}
