package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class TypingTouchCorrection040Test : LexiconTestBase() {
    @Test fun boundaryUsesTouchFallbackAndPreservesUndo() {
        val opts = AutoCorrection.Options(touchWord = { if (it == "tesye") "teste" else null })
        val change = AutoCorrection.decide("eu fiz um tesye", "", opts, separator = " ")!!
        assertEquals("tesye", change.original)
        assertEquals("teste", change.replacement)
        assertTrue(change.undo(" ").matches("eu fiz um teste ", "", false))
    }
    @Test fun boundaryProtectsOriginalsAndRespectsSettings() {
        var calls = 0
        val opts = AutoCorrection.Options(touchWord = { calls++; "teste" })
        assertNull(AutoCorrection.decide("casa", "", opts))
        assertNull(AutoCorrection.decide("tesye", "", opts.copy(level = "safe")))
        assertNull(AutoCorrection.decide("tesye", "", opts.copy(spelling = false)))
        assertNull(AutoCorrection.decide("tesye", "", opts.copy(enabled = false)))
        assertNull(AutoCorrection.decide("tesye", "", opts.copy(protectedWord = { true })))
        assertNull(AutoCorrection.decide("tesye", "xyz", opts))
        assertNull(AutoCorrection.decide("https://tesye", "", opts))
        assertEquals(0, calls)
        assertEquals("não", AutoCorrection.decide("nao", "", opts)?.replacement)
        assertEquals(0, calls)
    }
}
