package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class AdaptiveChoice0830Test : LexiconTestBase() {
    @Test fun explicitChoiceReinforcesAndWeakensOnlyMatchingLearnedCompletions() {
        val f = PersonalFrequency()
        repeat(3) { f.observe("bicudo") { true }; f.observe("casa") { true } }
        val old = f.index()
        assertTrue(f.observeChoice("bic", "bicicleta", listOf("bic", "bicudo", "casa")) { true })
        assertTrue(f.encode().contains("bicudo\t2"))
        assertTrue(f.encode().contains("casa\t3"))
        assertTrue(f.encode().contains("bicicleta\t1"))
        assertFalse(old === f.index())
        val copy = PersonalFrequency().apply { restore(f.encode()) }
        assertEquals(f.encode(), copy.encode())
    }
    @Test fun correctionDoesNotPenalizeCompletionsAndUnknownChoiceDoesNotLearn() {
        val f = PersonalFrequency(); repeat(3) { f.observe("bicudo") { true } }
        assertTrue(f.observeChoice("bic", "boca", listOf("bicudo")) { true })
        assertTrue(f.encode().contains("bicudo\t3"))
        assertFalse(f.observeChoice("bic", "bicicleta", listOf("bicudo")) { false })
    }
    @Test fun appFeedbackDoesNotChangeAnotherProfile() {
        val m = AppLearning(); val a = "app.one"; val b = "app.two"
        for (id in listOf(a,b)) repeat(3) { m.observeWord(id,"bicudo") { true }; m.observePair(id,"meu","pedal") { true } }
        assertTrue(m.wordChoice(a,"bic","bicicleta",listOf("bicudo")) { true })
        assertTrue(m.pairChoice(a,"meu","trabalho",listOf("pedal")) { true })
        assertTrue(m.encode().contains("$a\tw\tbicudo\t2")); assertTrue(m.encode().contains("$b\tw\tbicudo\t3"))
        assertTrue(m.encode().contains("$a\tc\tmeu\tpedal\t2")); assertTrue(m.encode().contains("$b\tc\tmeu\tpedal\t3"))
    }
    @Test fun acronymRequiresFiveObservationsAndOptIn() {
        val d = PersonalDictionaryLogic()
        repeat(6) { assertFalse(d.observe("ZX",false,false)) }
        repeat(4) { assertFalse(d.observe("ZX",false,false,learnAbbreviations=true)) }
        assertTrue(d.observe("ZX",false,false,learnAbbreviations=true)); assertTrue(d.protects("ZX"))
        repeat(6) { assertFalse(d.observe("zz",false,false,learnAbbreviations=true)); assertFalse(d.observe("abc123",false,false,learnAbbreviations=true)) }
    }
    @Test fun intentionalAbbreviationNeedsExplicitChoicesAndSurvivesRestore() {
        val d = PersonalDictionaryLogic()
        repeat(6) { assertFalse(d.observe("vc",false,false,learnAbbreviations=true)) }
        repeat(2) { assertFalse(d.observeKeptAbbreviation("vc")) }
        assertTrue(d.observeKeptAbbreviation("vc")); assertTrue(d.protects("vc")); assertTrue(d.entries().single().intentional)
        val copy = PersonalDictionaryLogic().apply { restore(d.entries()) }
        assertFalse(copy.removeAutomaticErrors()); assertTrue(copy.protects("vc")); assertTrue(copy.removeAutomatic()); assertFalse(copy.protects("vc"))
    }
    @Test fun personalTermsRankByUsageAndKeepManualPriority() {
        val d = PersonalDictionaryLogic(); d.add("Iguatama"); d.add("Iguaçu")
        val old = d.suggestionIndex(); repeat(4) { assertTrue(d.reinforce("Iguatama")) }
        assertEquals(listOf("Iguaçu","Iguatama"),old.suggest("igua",false))
        assertEquals(listOf("Iguatama","Iguaçu"),d.suggestionIndex().suggest("igua",false))
        val copy = PersonalDictionaryLogic().apply { restore(d.entries()) }
        assertEquals(d.entries(),copy.entries()); assertTrue(copy.remove("Iguatama"))
    }
}
