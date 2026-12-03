package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class SmartPunctuationTest {
    private fun edit(before: String, input: String, after: String = "", previous: String? = null,
                     ms: Long = 100, doubleSpace: Boolean = true) =
        SmartPunctuation.decide(before, after, input, previous, ms, doubleSpace)
    @Test fun trimsOnlyProseSpacesBeforeSigns() {
        for (mark in ",.;:!?") assertEquals(SmartPunctuation.Edit(1,mark.toString()),edit("Olá ",mark.toString()))
        assertNull(edit("3 ",",")); assertNull(edit("site.com ","!")); assertNull(edit("abc_def ","?"))
        assertNull(edit("Olá    ","!")); assertNull(edit("Olá\t",","))
    }
    @Test fun preservesTextAfterCursor() {
        assertNull(edit("Olá ",",",after="mundo")); assertNull(edit("Olá,","t",after="udo",previous=","))
    }
    @Test fun doubleSpaceNeedsRecentExplicitFirstSpace() {
        assertEquals(SmartPunctuation.Edit(1,". ",true),edit("Bom dia "," ",previous=" "))
        assertNull(edit("Bom dia "," ")); assertNull(edit("Bom dia "," ",previous=" ",ms=701))
        assertNull(edit("Bom dia "," ",previous=" ",doubleSpace=false)); assertNull(edit("1.0 "," ",previous=" "))
    }
    @Test fun commaSpacingOnlyForPlainWordsAndLetters() {
        assertEquals(SmartPunctuation.Edit(0," t"),edit("Olá,","t",previous=","))
        assertNull(edit("Olá,","t")); assertNull(edit("3,","1",previous=",")); assertNull(edit("Olá,"," ",previous=","))
        assertNull(edit("github.","c",previous=".")); assertNull(edit("abc@xyz,","a",previous=","))
    }
    @Test fun beta40SpacingAfterExplicitMarks() {
        for (mark in ",;!?") {
            val m = mark.toString()
            assertEquals(SmartPunctuation.Edit(0, " t"), edit("Olá$m", "t", previous=m))
            assertNull(edit("site.com$m", "t", previous=m))
            assertNull(edit("Olá$m", "t", previous=m, after="exto"))
            assertNull(edit("Olá$m", "t"))
            assertNull(edit("Olá$m", "3", previous=m))
            assertNull(edit("Olá$m", "!", previous=m))
        }
        for (mark in ".:") assertNull(edit("Olá$mark", "t", previous=mark.toString()))
    }
}
