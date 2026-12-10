package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class AutomaticProseTest : LexiconTestBase() {
    private val options = AutoCorrection.Options(automaticProse = true)
    private fun change(raw: String, separator: String = " ", after: String = "", opts: AutoCorrection.Options = options) =
        AutoCorrection.decide(raw, after, opts, separator = separator)?.replacement
    @Test fun spacingAndAccents() {
        assertEquals("Eu quero", change("Euquero"))
        assertEquals("Eu preciso", change("Eu  preciso"))
        assertEquals("álcool", change("alcool"))
        assertEquals("com certeza", change("concerteza"))
        assertEquals("Olá, tudo", change("Olá tudo"))
        assertEquals("Obrigado, amigo", change("Obrigado amigo"))
    }
    @Test fun contextAndExplicitNewline() {
        assertEquals("quero mais um pouco", change("quero mas um pouco"))
        assertEquals("Vou à escola", change("Vou a escola"))
        assertEquals("Quanto custa isso?", change("Quanto custa isso", "\n"))
        assertNull(change("Quanto custa isso"))
        assertNull(change("Quanto custa isso", ""))
        assertNull(change("o agente de saúde"))
        assertNull(change("quero mais"))
    }
    @Test fun safetyAndPreferences() {
        assertNull(change("Euquero", opts = options.copy(automaticProse = false)))
        assertNull(change("Euquero", opts = options.copy(level = "safe")))
        assertNull(change("Euquero", opts = options.copy(spelling = false)))
        assertNull(change("alcool", opts = options.copy(accents = false)))
        assertNull(change("Euquero", opts = options.copy(protectedWord = { true })))
        assertNull(change("Euquero", after = " texto"))
        for (raw in listOf("https://euquero", "abc_euquero", "v1.2", "EUQUERO")) assertNull(change(raw))
    }
    @Test fun optionalPeriodSpacing() {
        assertEquals(SmartPunctuation.Edit(0, " T"), SmartPunctuation.decide("Olá.", "", "T", ".", 100, true, true))
        for (raw in listOf("site.", "1.", "v1.2.", "www.site.", "abc_def."))
            assertNull(SmartPunctuation.decide(raw, "", "C", ".", 100, true, true))
        assertNull(SmartPunctuation.decide("Olá.", "", "T", ".", 100, true, false))
    }
}
