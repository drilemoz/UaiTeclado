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
    @Test fun explicitPunctuationOverridesAdjacentAutomaticPunctuation() {
        assertEquals("Olá, tudo bem?", VoiceTextRules.convert("Olá, comando vírgula tudo bem. comando ponto de interrogação.", true, true))
        assertEquals("Preço 3,5; amanhã", VoiceTextRules.convert("Preço 3,5, comando ponto e vírgula amanhã", true, true))
        assertEquals("Olá!\nMundo", VoiceTextRules.convert("Olá! comando nova linha Mundo", true, true))
        assertEquals("Olá, comando vírgula", VoiceTextRules.convert("Olá, comando vírgula", true, false))
    }
    @Test fun explicitCommands() {
        assertEquals("Olá, tudo bem?", VoiceTextRules.convert("Olá comando vírgula tudo bem comando ponto de interrogação", false, true))
        assertEquals("\n", VoiceTextRules.convert("comando nova linha", false, true))
        assertEquals("\n\n", VoiceTextRules.convert("comando novo parágrafo", false, true))
        assertEquals("eu disse vírgula", VoiceTextRules.convert("eu disse vírgula", false, true))
        assertEquals("comando vírgula", VoiceTextRules.convert("comando vírgula", false, false))
        assertEquals("Olá mundo.", VoiceTextRules.convert("Olá, mundo comando ponto final.", false, true))
        assertEquals(",", VoiceTextRules.chunk(",", true, "a", null))
        assertEquals("\n", VoiceTextRules.chunk("\n", true, "a", null))
        assertEquals(true, VoiceTextRules.deleteCommand("Comando apagar última palavra.", true))
        assertEquals(false, VoiceTextRules.deleteCommand("Comando apagar última palavra.", false))
        assertEquals(13, VoiceTextRules.deleteLength("Olá guarda-chuva "))
        assertEquals(0, VoiceTextRules.deleteLength("Olá!"))
    }
}
