package alsistemas.uaiteclado

import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceTextRulesTest {
    @Test fun joinsContinuousSegments() {
        assertEquals(" novo", VoiceTextRules.chunk("novo", true, "a", null))
        assertEquals("novo", VoiceTextRules.chunk("novo", true, " ", null))
        assertEquals("novo", VoiceTextRules.chunk("novo", false, "a", null))
        assertEquals(" novo texto", VoiceTextRules.chunk("novo texto", true, null, " novo"))
        assertEquals("texto", VoiceTextRules.chunk("texto", false, null, "tex"))
        assertEquals("", VoiceTextRules.chunk("", true, "a", null))
    }
    @Test fun removesSentencePunctuation() {
        assertEquals("Olá tudo bem", VoiceTextRules.normalize("Olá, tudo bem?", false))
        assertEquals("Olá mundo", VoiceTextRules.normalize("Olá,mundo!", false))
    }
    @Test fun preservesMeaningfulSeparators() {
        assertEquals("3,5 litros de água e guarda-chuva", VoiceTextRules.normalize("3,5 litros de água e guarda-chuva.", false))
        assertEquals("Tudo bem?", VoiceTextRules.normalize("Tudo bem?", true))
    }
}
