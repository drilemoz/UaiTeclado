package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class GlideWordsTest {
    @Test fun accentsAndRepeats() { assertEquals("pasaro", GlideWords.signature("pássaro")) }
    @Test fun exactOnly() {
        val index = GlideWords.Index(listOf("casa", "pássaro", "não", "bom dia"))
        assertEquals("casa", index.decode("casa")); assertEquals("pássaro", index.decode("pasaro"))
        assertEquals("não", index.decode("nao")); assertNull(index.decode("cas")); assertNull(index.decode("bomdia"))
    }
    @Test fun deterministicCollision() { assertEquals("esta", GlideWords.Index(listOf("esta", "está")).decode("esta")) }
    @Test fun spacing() {
        assertEquals("casa ", GlideWords.insertion("casa", "", ""))
        assertEquals(" casa ", GlideWords.insertion("casa", "a", ""))
        assertEquals("casa", GlideWords.insertion("casa", " ", ","))
    }
}
