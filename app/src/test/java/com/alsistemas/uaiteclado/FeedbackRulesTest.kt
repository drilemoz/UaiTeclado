package com.alsistemas.uaiteclado

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedbackRulesTest {
    @Test fun volumeIsBounded() {
        assertEquals(0f, FeedbackRules.volume(-1))
        assertEquals(1f, FeedbackRules.volume(101))
        assertEquals(.55f, FeedbackRules.volume(55))
    }
    @Test fun legacyModesMigrateWithoutResetting() {
        assertEquals(25, FeedbackRules.legacyStrength(null))
        assertEquals(25, FeedbackRules.legacyStrength("light"))
        assertEquals(50, FeedbackRules.legacyStrength("normal"))
        assertEquals(75, FeedbackRules.legacyStrength("firm"))
    }
    @Test fun pulsesAreBoundedAndShort() {
        assertEquals(10L, FeedbackRules.duration(-100))
        assertEquals(24L, FeedbackRules.duration(200))
        assertEquals(60, FeedbackRules.amplitude(-100))
        assertEquals(220, FeedbackRules.amplitude(200))
    }
    @Test fun strengthMonotonicallyIncreases() {
        for (i in 1..100) {
            assertTrue(FeedbackRules.duration(i) >= FeedbackRules.duration(i-1))
            assertTrue(FeedbackRules.amplitude(i) >= FeedbackRules.amplitude(i-1))
        }
    }
    @Test fun modeMigrationPreservesZeroAndExplicitChoice() {
        assertEquals("system", FeedbackRules.hapticMode(null, 25))
        assertEquals("custom", FeedbackRules.hapticMode(null, 0))
        assertEquals("custom", FeedbackRules.hapticMode("custom", 50))
        assertEquals("system", FeedbackRules.hapticMode("system", 0))
    }
    @Test fun explicitDisableBlocksButUnknownSystemSettingDoesNot() {
        assertEquals(FeedbackRules.HapticResult.APP_DISABLED, FeedbackRules.blocked(false, 50, 1))
        assertEquals(FeedbackRules.HapticResult.ZERO, FeedbackRules.blocked(true, 0, 1))
        assertEquals(FeedbackRules.HapticResult.SYSTEM_DISABLED, FeedbackRules.blocked(true, 50, 0))
        assertEquals(null, FeedbackRules.blocked(true, 50, -1))
        assertEquals(null, FeedbackRules.blocked(true, 50, 1))
    }
    @Test fun motorsWithoutAmplitudeControlGetBoundedLongerPulses() {
        assertEquals(15L, FeedbackRules.duration(0, false))
        assertEquals(30L, FeedbackRules.duration(100, false))
        for (i in 1..100) assertTrue(FeedbackRules.duration(i, false) >= FeedbackRules.duration(i, true))
    }
}
