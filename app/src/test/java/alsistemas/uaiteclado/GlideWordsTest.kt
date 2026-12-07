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
    @Test fun toleratesOneExtraInteriorKey() {
        val index = GlideWords.Index(listOf("casa", "pássaro", "não"))
        assertEquals("casa", index.decode("caxsa"))
        assertEquals("pássaro", index.decode("pasxaro"))
        assertNull(index.decode("xcasa")); assertNull(index.decode("casax"))
        assertNull(index.decode("caxy sa")); assertNull(index.decode("caxysa"))
        assertNull(index.decode("naxo"))
    }
    @Test fun exactWinsAndApproximateAmbiguityIsRejected() {
        assertEquals("canto", GlideWords.Index(listOf("cato", "cano", "canto")).decode("canto"))
        assertNull(GlideWords.Index(listOf("cato", "cano")).decode("canto"))
        assertNull(GlideWords.Index(listOf("esta", "está")).decode("esxta"))
    }
    @Test fun duplicateWordsDoNotCreateAmbiguity() {
        assertEquals("casa", GlideWords.Index(listOf("casa", "casa")).decode("caxsa"))
        assertEquals("casa", GlideWords.Index(listOf("casa")).decode("casxa"))
        assertEquals("casa", GlideWords.Index(listOf("casa")).decode("caxasa"))
    }
    @Test fun spacing() {
        assertEquals("casa ", GlideWords.insertion("casa", "", ""))
        assertEquals(" casa ", GlideWords.insertion("casa", "a", ""))
        assertEquals("casa", GlideWords.insertion("casa", " ", ","))
    }
}
