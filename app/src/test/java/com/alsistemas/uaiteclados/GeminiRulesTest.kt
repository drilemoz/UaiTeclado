package com.alsistemas.uaiteclados

import org.junit.Assert.*
import org.junit.Test

class GeminiRulesTest {
    private val key = "test-credential-not-a-real-key"
    @Test fun acceptsNonLegacyCredentialFormat() {
        assertTrue(GeminiRules.validKey("AQ.example_authorization_key")); assertFalse(GeminiRules.validKey("bad key")); assertFalse(GeminiRules.validKey("short"))
    }
    @Test fun rejectsUnsafeAndSpecializedModels() {
        for (model in listOf("../models/gemini", "gemini-3.8-flash-tts", "gemini-3.1-flash-lite-image", "gemini-3.5-transcribe", "gemini-3.1-pro-preview", "gemini-flash-latest", "gemini-3.5-flash-lite?key=x")) assertFalse(model, GeminiRules.validModel(model))
        assertTrue(GeminiRules.validModel(GeminiRules.recommended))
    }
    @Test fun ordersEconomicAndDeduplicates() {
        val models = listOf(GeminiModel("gemini-3.8-flash", "Flash"), GeminiModel(GeminiRules.recommended, "Lite"), GeminiModel("gemini-3.8-flash-tts", "TTS"), GeminiModel(GeminiRules.recommended, "Lite duplicate"))
        assertEquals(listOf(GeminiRules.recommended, "gemini-3.8-flash"), GeminiRules.order(models).map { it.id })
    }
    @Test fun saveRequiresExactTestedPair() {
        val model = GeminiRules.recommended
        assertTrue(GeminiRules.canSave(key, model, key, model))
        assertFalse(GeminiRules.canSave(key + "x", model, key, model))
        assertFalse(GeminiRules.canSave(key, "gemini-3.8-flash", key, model))
        assertFalse(GeminiRules.canSave(key, model, null, null))
    }
    @Test fun distinguishesQuotaBillingAndOutage() {
        assertTrue(GeminiRules.failure(429).contains("Limite")); assertTrue(GeminiRules.failure(402).contains("Créditos")); assertTrue(GeminiRules.failure(503).contains("temporariamente")); assertTrue(GeminiRules.failure(403).contains("autorização"))
    }
}
