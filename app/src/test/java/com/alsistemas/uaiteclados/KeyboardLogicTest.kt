package com.alsistemas.uaiteclados
import org.junit.Assert.*
import org.junit.Test
class KeyboardLogicTest {
    @Test fun versionOrdering() { assertTrue(KeyboardLogic.isNewer("0.1.0-alpha.10","0.1.0-alpha.9")); assertTrue(KeyboardLogic.isNewer("0.1.0","0.1.0-alpha.10")); assertFalse(KeyboardLogic.isNewer("0.1.0-alpha.1","0.1.0-alpha.1")); assertFalse(KeyboardLogic.isNewer("invalid","0.1.0-alpha.1")); assertFalse(KeyboardLogic.isNewer("0.0.9","0.1.0-alpha.1")) }
    @Test fun localSuggestions() { assertEquals(listOf("Eu","Olá","Tudo"),KeyboardLogic.suggestions("")); assertTrue(KeyboardLogic.suggestions("vo").contains("você")); assertTrue(KeyboardLogic.accents['c']!!.contains('ç')); assertEquals("XYZ",KeyboardLogic.suggestions("XYZ").first()) }
    @Test fun accentSuggestions() {
        assertEquals("voce", KeyboardLogic.suggestions("voce").first())
        assertTrue(KeyboardLogic.suggestions("voce").contains("você"))
        assertTrue(KeyboardLogic.suggestions("nao").contains("não"))
        assertTrue(KeyboardLogic.suggestions("CAFE").contains("CAFÉ"))
        assertTrue(KeyboardLogic.suggestions("Voce").contains("Você"))
        assertTrue(KeyboardLogic.suggestions("coracao").contains("coração"))
        assertTrue(KeyboardLogic.suggestions("onibus").contains("ônibus"))
        assertTrue(KeyboardLogic.suggestions("atualiz").any { it.startsWith("atualiz") && it != "atualiz" })
        assertEquals(listOf("zzzz"), KeyboardLogic.suggestions("zzzz"))
    }
    @Test fun indexedRankingAndCache() {
        val samples = listOf("a", "atualiz", "voce", "Voce", "CAFE", "coracao", "zzzz")
        val first = samples.associateWith { KeyboardLogic.suggestions(it) }
        assertTrue(first.getValue("voce").contains("você"))
        assertTrue(first.getValue("CAFE").contains("CAFÉ"))
        assertTrue(first.values.all { it.size <= 3 })
        repeat(200) { KeyboardLogic.suggestions("teste$it") }
        samples.forEach { assertEquals(first[it], KeyboardLogic.suggestions(it)) }
        KeyboardLogic.clearSuggestionCache()
        samples.forEach { assertEquals(first[it], KeyboardLogic.suggestions(it)) }
        assertEquals(listOf("x".repeat(33)), KeyboardLogic.suggestions("x".repeat(33)))
    }
    @Test fun frequencyRankingAndFallback() {
        try {
            val before = KeyboardLogic.suggestions("car")
            val fixture = "carambola\t1\ncarteira\t20\ncarro\t50\ncarteira\t10\ncaractere\t0\ncafé\t40\ninvalid!\t90\n"
            assertEquals(0, KeyboardLogic.installFrequencyDictionary(fixture.reader()))
            assertEquals(before, KeyboardLogic.suggestions("car"))
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), minimumEntries = 4) > 0)
            assertEquals(listOf("car", "carro", "carteira"), KeyboardLogic.suggestions("car"))
            assertEquals(listOf("CAR", "CARRO", "CARTEIRA"), KeyboardLogic.suggestions("CAR"))
            assertTrue(KeyboardLogic.suggestions("cafe").contains("café"))
            assertTrue(KeyboardLogic.suggestions("voce").contains("você"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun largeDictionaryIndex() {
        val fixture = buildString {
            repeat(49919) { index ->
                var n = index
                val suffix = CharArray(4) { val c = 'a' + n % 26; n /= 26; c }
                append("test").append(suffix.concatToString()).append('\t').append(50000 - index).append('\n')
            }
        }
        try {
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader()) >= 49919)
            assertEquals(listOf("test", "testaaaa", "testbaaa"), KeyboardLogic.suggestions("test"))
            KeyboardLogic.clearSuggestionCache()
            assertEquals(listOf("test", "testaaaa", "testbaaa"), KeyboardLogic.suggestions("test"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun safeReplacement() {
        assertEquals("voce", KeyboardLogic.editablePrefix("Olá, voce"))
        assertEquals("", KeyboardLogic.editablePrefix("Olá, "))
        assertEquals("cafe\u0301", KeyboardLogic.editablePrefix("cafe\u0301"))
        assertNull(KeyboardLogic.editablePrefix("a".repeat(48)))
        assertNull(KeyboardLogic.editablePrefix("a".repeat(33)))
        assertTrue(KeyboardLogic.canReplaceSuggestion("vo", "vo", false))
        assertFalse(KeyboardLogic.canReplaceSuggestion("vo", "na", false))
        assertFalse(KeyboardLogic.canReplaceSuggestion("vo", null, false))
        assertFalse(KeyboardLogic.canReplaceSuggestion("vo", "vo", true))
        assertTrue(KeyboardLogic.isInsideWord("c"))
        assertTrue(KeyboardLogic.isInsideWord("\u0301"))
        assertFalse(KeyboardLogic.isInsideWord(" "))
        assertFalse(KeyboardLogic.isInsideWord(""))
    }
}
