package alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.pow
class KeyboardPaletteTest {
    private fun luminance(c: Int): Double {
        fun linear(s: Int): Double { val v=((c ushr s) and 255)/255.0; return if(v<=0.04045) v/12.92 else ((v+0.055)/1.055).pow(2.4) }
        return 0.2126*linear(16)+0.7152*linear(8)+0.0722*linear(0)
    }
    private fun contrast(a: Int,b: Int): Double { val x=luminance(a); val y=luminance(b); return (maxOf(x,y)+0.05)/(minOf(x,y)+0.05) }
    @Test fun fixedThemesHaveReadableLabels() {
        for(mode in listOf("light","dark","amoled","blue")) {
            val p=KeyboardPaletteDefaults.resolve(mode,false)
            for(bg in listOf(p.board,p.key,p.special,p.pressed)) assertTrue(contrast(p.ink,bg)>=4.5)
            assertTrue(contrast(p.accent,p.board)>=4.5); assertTrue(contrast(p.onAccent,p.accent)>=4.5)
            assertEquals(p,KeyboardPaletteDefaults.resolve(mode,true))
        }
    }
    @Test fun automaticAndFallback() {
        assertEquals(KeyboardPaletteDefaults.light(),KeyboardPaletteDefaults.resolve("auto",false))
        assertEquals(KeyboardPaletteDefaults.graphite(),KeyboardPaletteDefaults.resolve("auto",true))
        assertEquals(KeyboardPaletteDefaults.graphite(),KeyboardPaletteDefaults.resolve("invalid",true))
        assertEquals(KeyboardPaletteDefaults.blue(),KeyboardPaletteDefaults.resolve("auto",false,KeyboardPaletteDefaults.blue()))
        assertEquals(0xFF000000.toInt(),KeyboardPaletteDefaults.amoled().board)
    }
}
