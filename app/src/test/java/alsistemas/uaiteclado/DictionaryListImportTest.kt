package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class DictionaryListImportTest {
    private val logic = PersonalDictionaryLogic()

    @Test fun keepsSpellingSkipsDuplicatesAndReportsRejected() {
        logic.add("Pequi")
        val result = logic.importList("\uFEFFpequi\r\nLagoa da Prata\nR. R. Soares\n4G\nWi-Fi\nlagoa da prata\n@@@\n\n")
        assertEquals(4, result.added)
        assertEquals(listOf("pequi", "lagoa da prata"), result.duplicates)
        assertEquals(listOf("@@@"), result.rejected.map { it.first })
        assertEquals(listOf("Pequi", "Lagoa da Prata", "R. R. Soares", "4G", "Wi-Fi"), logic.entries().map { it.text })
        assertEquals(listOf("Lagoa da Prata"), logic.suggestionIndex().suggest("Lag", false))
    }
    @Test fun phrasesAreNeverLearnedAutomatically() {
        repeat(5) { logic.observe("abc123", allowAddresses = true, knownWord = false) }
        assertTrue(logic.entries().isEmpty())
    }
}
