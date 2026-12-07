package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class AutomaticEvidenceTest : LexiconTestBase() {
    @Test fun explicitCorrectionsAppearBeforeCompletionsAndWorkAtBoundary() {
        val examples = mapOf("tambho" to "tamanho", "nelhorar" to "melhorar", "configruacao" to "configuração", "analose" to "análise", "ortogafia" to "ortografia", "vibarcao" to "vibração")
        for ((raw, expected) in examples) {
            assertEquals(expected, KeyboardLogic.suggestions(raw)[1])
            assertEquals(expected, AutoCorrection.decide(raw, "", AutoCorrection.Options())?.replacement)
            assertNull(AutoCorrection.decide(raw, "", AutoCorrection.Options(spelling = false)))
            assertNull(AutoCorrection.decide("#" + raw, "", AutoCorrection.Options()))
            assertNull(AutoCorrection.decide(raw, "", AutoCorrection.Options(protectedWord = { true })))
        }
        assertEquals("Melhorar", KeyboardLogic.suggestions("Nelhorar")[1])
    }
    @Test fun hiddenCompetitorBlocksConfidentReplacement() {
        try {
            KeyboardLogic.installFrequencyDictionary("abacate\t90000\nabacste\t80000\n".reader(), 2)
            val visible = listOf("abacwte", "abacate")
            assertEquals("abacate", KeyboardLogic.confidentAutomaticTypo("abacwte", visible, false))
            val evidence = KeyboardLogic.verifiedAutomaticEvidence("abacwte", visible)
            assertEquals(listOf("abacate", "abacste"), evidence)
            assertNull(KeyboardLogic.confidentAutomaticTypo("abacwte", evidence, true))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun hiddenStrongerCandidateDoesNotSilentlyReplaceVisibleOne() {
        try {
            KeyboardLogic.installFrequencyDictionary("abacate\t80000\nabacste\t90000\n".reader(), 2)
            assertTrue(KeyboardLogic.verifiedAutomaticEvidence("abacwte", listOf("abacwte", "abacate")).isEmpty())
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun uniqueMeasuredCandidateStillWorks() {
        try {
            KeyboardLogic.installFrequencyDictionary("abacate\t90000\n".reader(), 1)
            val evidence = KeyboardLogic.verifiedAutomaticEvidence("abacste", listOf("abacste", "abacate"))
            assertEquals(listOf("abacate"), evidence)
            assertEquals("abacate", AutoCorrection.decide("abacste", "", AutoCorrection.Options(), evidence)?.replacement)
            assertTrue(KeyboardLogic.verifiedAutomaticEvidence("abacat", listOf("abacate")).isEmpty())
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun existingFoldedFormAndCuratedWordsAreNotFuzzyReplaced() {
        try {
            KeyboardLogic.installFrequencyDictionary("abácste\t1\nabacate\t90000\n".reader(), 2)
            assertNull(KeyboardLogic.confidentAutomaticTypo("abacste", listOf("abacate"), true))
            assertTrue(KeyboardLogic.verifiedAutomaticEvidence("abacste", listOf("abacate")).isEmpty())
            assertNull(AutoCorrection.decide("iguatama", "", AutoCorrection.Options(learnedWord = { "iguana" })))
            assertNull(AutoCorrection.decide("github", "", AutoCorrection.Options(learnedWord = { "guitarra" })))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun pipelineDoesNotMixPersonalCandidatesIntoAutomaticEvidence() {
        try {
            KeyboardLogic.installFrequencyDictionary("abacate\t90000\n".reader(), 1)
            val personal = PersonalDictionaryLogic().apply { add("abacstex") }.suggestionIndex()
            val context = KeyboardLogic.SuggestionContext("abacste", emptyList())
            val result = SuggestionPipeline.compute(SuggestionRequest(context, KeyboardLogic.suggestionCacheEpoch(), personal, null, null, null))
            assertTrue(result.words.contains("abacstex"))
            assertEquals(listOf("abacate"), result.automatic)
            assertFalse(result.automatic.contains("abacstex"))
            val address = SuggestionPipeline.compute(SuggestionRequest(context.copy(personalOnly = true), KeyboardLogic.suggestionCacheEpoch(), personal, null, null, null))
            assertTrue(address.automatic.isEmpty())
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun hiddenLeadingCandidateSkipsEnumerationWithoutChangingVisibleEvidence() {
        try {
            KeyboardLogic.installFrequencyDictionary("abacate\t90000\nabacste\t80000\n".reader(), 2)
            val raw = "abacwte"; val linguistic = listOf(raw, "abacate")
            var checks = 0
            val hidden = SuggestionCancellation.scoped({ checks++; false }) {
                KeyboardLogic.verifiedAutomaticEvidence(raw, linguistic, listOf(raw, "outra"))
            }
            val hiddenChecks = checks; checks = 0
            val shown = SuggestionCancellation.scoped({ checks++; false }) {
                KeyboardLogic.verifiedAutomaticEvidence(raw, linguistic, linguistic)
            }
            assertTrue(hidden.isEmpty())
            assertEquals(listOf("abacate", "abacste"), shown)
            assertTrue(checks > hiddenChecks)
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }

}
