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
        assertEquals(5L, FeedbackRules.duration(-100))
        assertEquals(18L, FeedbackRules.duration(200))
        assertEquals(25, FeedbackRules.amplitude(-100))
        assertEquals(150, FeedbackRules.amplitude(200))
    }
    @Test fun strengthMonotonicallyIncreases() {
        for (i in 1..100) {
            assertTrue(FeedbackRules.duration(i) >= FeedbackRules.duration(i-1))
            assertTrue(FeedbackRules.amplitude(i) >= FeedbackRules.amplitude(i-1))
        }
    }
}
