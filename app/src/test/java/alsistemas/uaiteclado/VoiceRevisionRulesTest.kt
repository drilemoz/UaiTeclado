package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class VoiceRevisionRulesTest {
    @Test fun modeDefaultsToNatural() {
        assertEquals(VoiceRevisionMode.NATURAL, VoiceRevisionMode.from(null))
        assertEquals(VoiceRevisionMode.NATURAL, VoiceRevisionMode.from("unknown"))
        assertEquals(VoiceRevisionMode.SMART, VoiceRevisionMode.from("SMART"))
    }
    @Test fun eligibility() {
        assertFalse(VoiceRevisionRules.eligible(VoiceRevisionMode.NATURAL, "Olá", false))
        assertTrue(VoiceRevisionRules.eligible(VoiceRevisionMode.CORRECTED, "Olá", true))
        assertFalse(VoiceRevisionRules.eligible(VoiceRevisionMode.SMART, "Olá comando vírgula", true))
        assertFalse(VoiceRevisionRules.eligible(VoiceRevisionMode.SMART, "a".repeat(1201), false))
    }
    @Test fun fallback() {
        assertEquals("olá", VoiceRevisionRules.output("olá", null))
        assertEquals("olá", VoiceRevisionRules.output("olá", "  "))
        assertEquals("olá", VoiceRevisionRules.output("olá", "a".repeat(100)))
        assertEquals("olá", VoiceRevisionRules.output("olá", "a\u0000"))
        assertEquals("Olá!", VoiceRevisionRules.output("olá", " Olá! "))
    }
}
