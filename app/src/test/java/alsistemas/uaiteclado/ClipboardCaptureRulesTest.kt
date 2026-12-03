package alsistemas.uaiteclado

import org.junit.Test
import org.junit.Assert.*

class ClipboardCaptureRulesTest {
    @Test fun captureDecisionSeparatesMetadataFromPayload() {
        val ignore = ClipboardCaptureRules.Decision.IGNORE
        val skip = ClipboardCaptureRules.Decision.SKIP_METADATA
        val capture = ClipboardCaptureRules.Decision.CAPTURE
        for (enabled in listOf(false, true)) for (shortcut in listOf(false, true))
            for (defaultIme in listOf(false, true)) for (destroyed in listOf(false, true))
                for (privateEditor in listOf(null, false, true)) {
                    val expected = if (!enabled || !shortcut || !defaultIme || destroyed) ignore
                        else if (privateEditor != false) skip else capture
                    assertEquals(expected, ClipboardCaptureRules.decision(enabled, shortcut, defaultIme, privateEditor, destroyed))
                }
    }
    @Test fun captureDoesNotRequireVisibleKeyboard() {
        assertTrue(ClipboardCaptureRules.allowed(true,true,true,false,false))
        assertFalse(ClipboardCaptureRules.allowed(false,true,true,false,false))
        assertFalse(ClipboardCaptureRules.allowed(true,false,true,false,false))
        assertFalse(ClipboardCaptureRules.allowed(true,true,false,false,false))
        assertFalse(ClipboardCaptureRules.allowed(true,true,true,true,false))
        assertFalse(ClipboardCaptureRules.allowed(true,true,true,false,true))
    }
    @Test fun unknownEditorNeverAllowsCapture() {
        assertFalse(ClipboardCaptureRules.allowed(true,true,true,null,false))
        assertTrue(ClipboardCaptureRules.allowed(true,true,true,false,false))
    }
    @Test fun clipObservedInBlockedEditorDoesNotReturnLater() {
        val rules = ClipboardCaptureRules()
        rules.skip(1000L,1100L)
        assertNull(rules.ageIfNew(1000L,1200L))
        rules.skip(2000L,1200L) // invalid future timestamp must not clear the skip
        assertNull(rules.ageIfNew(1000L,1300L))
        assertEquals(10L,rules.ageIfNew(1400L,1410L))
    }
    @Test fun reopeningDoesNotReimportSameClip() {
        val rules = ClipboardCaptureRules()
        assertEquals(100L, rules.ageIfNew(1000L,1100L))
        assertNull(rules.ageIfNew(1000L,1200L))
        assertEquals(10L, rules.ageIfNew(1300L,1310L))
    }
    @Test fun oldOrInvalidClipIsNotImported() {
        val rules = ClipboardCaptureRules()
        assertNull(rules.ageIfNew(0, 1000))
        assertNull(rules.ageIfNew(2000,1000))
        assertNull(rules.ageIfNew(1000,1000 + ClipboardLogic.TTL_MS))
        assertNull(rules.ageIfNew(1000,2000)) // expired item cannot return on clock rollback
    }
    @Test fun recoveredClipUsesOriginalAge() {
        var elapsed = 500000L
        val history = ClipboardLogic { elapsed }
        val rules = ClipboardCaptureRules()
        val age = rules.ageIfNew(1000,1000 + ClipboardLogic.TTL_MS - 100)!!
        assertTrue(history.record("copiado com teclado fechado", age))
        assertEquals(100L, history.nextExpiry())
        elapsed += 100; assertTrue(history.entries().isEmpty())
        assertNull(rules.ageIfNew(1000,1000 + ClipboardLogic.TTL_MS))
    }
    @Test fun clearingHistoryDoesNotResurrectLastClip() {
        val rules = ClipboardCaptureRules(); val history = ClipboardLogic { 2000L }
        history.record("texto", rules.ageIfNew(1000,2000)!!)
        history.clear(); assertNull(rules.ageIfNew(1000,3000)); assertTrue(history.entries().isEmpty())
        assertTrue(history.record("texto", rules.ageIfNew(3000,3000)!!))
    }
}
