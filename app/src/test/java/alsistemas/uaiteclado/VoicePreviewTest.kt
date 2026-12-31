package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class VoicePreviewTest {
    @Test fun previewKeepsTheNewestWords() {
        val spoken = "primeira " + "palavra ".repeat(20) + "final"
        val shown = VoiceTextRules.tail(spoken)
        assertTrue(shown.startsWith("…palavra"))
        assertTrue(shown.endsWith("final"))
        assertTrue(shown.length <= 65)
        assertEquals("curto", VoiceTextRules.tail("curto"))
    }
}
