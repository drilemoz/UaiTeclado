package alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test
class KeyboardLogicTest : LexiconTestBase() {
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
    @Test fun editorialCorrections() {
        val examples = mapOf("vc" to "você", "tbm" to "também", "presiso" to "preciso",
            "concerteza" to "com certeza", "derrepente" to "de repente", "obrgado" to "obrigado",
            "PFV" to "POR FAVOR", "Denovo" to "De novo", "excessao" to "exceção")
        examples.forEach { (input, expected) ->
            val suggestions = KeyboardLogic.suggestions(input)
            assertEquals(input, suggestions.first())
            assertEquals(expected, suggestions[1])
            assertTrue(suggestions.size <= 3)
            assertEquals(suggestions.distinct(), suggestions)
        }
    }
    @Test fun oneEditCorrections() {
        val examples = mapOf("bicicleta" to listOf("biccleta", "biciicleta", "bicicelta", "biciclrta"),
            "mensagem" to listOf("menssagem", "mensgem", "mensgaem", "mensagwm"),
            "coração" to listOf("coracoa", "coraacao"), "teclado" to listOf("tecllado", "tecldao"))
        examples.forEach { (expected, variants) -> variants.forEach { input ->
            val suggestions = KeyboardLogic.suggestions(input)
            assertEquals(input, suggestions.first())
            assertTrue("$input -> $suggestions; esperado $expected", expected in suggestions)
        } }
        assertTrue("MENSAGEM" in KeyboardLogic.suggestions("MENSSAGEM"))
        assertTrue("Mensagem" in KeyboardLogic.suggestions("Menssagem"))
        assertEquals(listOf("zzz"), KeyboardLogic.suggestions("zzz"))
        assertEquals(listOf("x".repeat(21)), KeyboardLogic.suggestions("x".repeat(21)))
    }
    @Test fun knownWordsAndFrequencyCorrections() {
        try {
            val fixture = "casa\t100\ncaso\t90\ncasas\t80\ncausa\t70\ncassa\t60\ncarro\t50\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 6) > 0)
            // Editorial expansion supplies casaco as the second completion, after measured casas.
            assertEquals(listOf("casa", "casas", "casaco"), KeyboardLogic.suggestions("casa"))
            assertEquals(listOf("casx", "casa", "caso"), KeyboardLogic.suggestions("casx"))
            assertEquals(listOf("casx", "casa", "caso"), KeyboardLogic.suggestions("casx"))
            KeyboardLogic.clearSuggestionCache()
            assertEquals(listOf("casx", "casa", "caso"), KeyboardLogic.suggestions("casx"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun twoEditCorrections() {
        val examples = mapOf("bicicleta" to listOf("biccletx", "bicicelat"),
            "mensagem" to listOf("mensgme", "menssagme"),
            "atualização" to listOf("atualizcxo"), "computador" to listOf("computdorx"),
            "coração" to listOf("coraacox"), "obrigado" to listOf("obrigdox"))
        examples.forEach { (expected, inputs) -> inputs.forEach { input ->
            val suggestions = KeyboardLogic.suggestions(input)
            assertEquals(input, suggestions.first())
            assertTrue("$input -> $suggestions; esperado $expected", expected in suggestions)
            assertTrue(suggestions.size <= 3)
            assertEquals(suggestions.distinct(), suggestions)
        } }
        assertTrue("COMPUTADOR" in KeyboardLogic.suggestions("COMPUATDOR"))
        assertTrue("Coração" in KeyboardLogic.suggestions("Coraacox"))
        assertEquals(listOf("zzzzzzzz"), KeyboardLogic.suggestions("zzzzzzzz"))
    }
    @Test fun twoEditPriorityAndFrequency() {
        try {
            val fixture = "abacaxi\t400\nabacate\t200\nabacaxu\t10\nabacayu\t1\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 4) > 0)
            assertEquals(listOf("abacayz", "abacayu", "abacaxi"), KeyboardLogic.suggestions("abacayz"))
            assertTrue(KeyboardLogic.suggestions("abacaxi").size <= 3)
            KeyboardLogic.clearSuggestionCache()
            assertEquals(listOf("abacayz", "abacayu", "abacaxi"), KeyboardLogic.suggestions("abacayz"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun twoEditsLargeDictionary() {
        // Deterministic diverse synthetic lexicon, including the intended spelling.
        val random = java.util.Random(13)
        val words = LinkedHashSet<String>()
        while (words.size < 49918) words.add(CharArray(6 + random.nextInt(7)) { 'a' + random.nextInt(26) }.concatToString())
        val fixture = buildString {
            append("computador\t1000000\n")
            words.forEach { append(it).append("\t1\n") }
        }
        try {
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader()) >= 49919)
            assertTrue("computador" in KeyboardLogic.suggestions("computdorx"))
            val result = KeyboardLogic.suggestions("zzzzzzzzzz")
            assertEquals("zzzzzzzzzz", result.first())
            assertTrue(result.size <= 3)
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun qwertyGeometry() {
        assertEquals(0, KeyboardLogic.substitutionPenalty('s', 'd'))
        assertEquals(0, KeyboardLogic.substitutionPenalty('x', 'c'))
        assertEquals(0, KeyboardLogic.substitutionPenalty('e', 'd'))
        assertEquals(0, KeyboardLogic.substitutionPenalty('d', 'e'))
        assertEquals(2, KeyboardLogic.substitutionPenalty('s', 'p'))
        assertEquals(2, KeyboardLogic.substitutionPenalty('q', 'm'))
    }
    @Test fun neighborsImproveOneEditRanking() {
        try {
            val fixture = "teclapo\t1000\nteclado\t900\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 2) > 0)
            assertEquals(listOf("teclaro", "teclado", "teclapo"), KeyboardLogic.suggestions("teclaro"))
            assertEquals(listOf("TECLARO", "TECLADO", "TECLAPO"), KeyboardLogic.suggestions("TECLARO"))
            assertEquals("teclado", KeyboardLogic.suggestions("teclado").first())
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun neighborsImproveTwoEditRanking() {
        try {
            val fixture = "teplapo\t1000\nteclado\t900\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 2) > 0)
            assertEquals(listOf("texlaso", "teclado", "teplapo"), KeyboardLogic.suggestions("texlaso"))
            KeyboardLogic.clearSuggestionCache()
            assertEquals(listOf("Texlaso", "Teclado", "Teplapo"), KeyboardLogic.suggestions("Texlaso"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun commonDistantWordStillCompetitive() {
        try {
            val fixture = "teclapo\t1000\naaa\t990\naab\t980\naac\t970\naad\t960\nteclado\t10\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 6) > 0)
            assertEquals(listOf("teclaro", "teclapo", "teclado"), KeyboardLogic.suggestions("teclaro"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun explicitAccentsStayInCompletions() {
        try {
            val fixture = "cafe\t50000\ncafé\t10000\ncafés\t1000\ncafezal\t30000\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 4) > 0)
            assertEquals(listOf("café", "cafés"), KeyboardLogic.suggestions("café"))
            assertEquals(listOf("CAFÉ", "CAFÉS"), KeyboardLogic.suggestions("CAFÉ"))
            assertEquals(listOf("CAFE\u0301", "CAFÉS"), KeyboardLogic.suggestions("CAFE\u0301"))
            assertTrue("café" in KeyboardLogic.suggestions("cafe"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun rareCorpusMatchDoesNotHideStrongCorrection() {
        try {
            val fixture = "teclado\t50000\nteclaro\t100\nteclarox\t120\nteclaroy\t140\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 4) > 0)
            assertEquals(listOf("teclaro", "teclado", "teclaroy"), KeyboardLogic.suggestions("teclaro"))
            assertEquals(listOf("TECLARO", "TECLADO", "TECLAROY"), KeyboardLogic.suggestions("TECLARO"))
            assertEquals("teclado", KeyboardLogic.suggestions("teclado").first())
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun rarePrefixDoesNotHideStrongCorrection() {
        try {
            val fixture = "mensagem\t50000\nmensagwma\t110\nmensagwmb\t150\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 3) > 0)
            assertEquals(listOf("mensagwm", "mensagem", "mensagwmb"), KeyboardLogic.suggestions("mensagwm"))
        } finally { KeyboardLogic.resetFrequencyDictionaryForTest() }
    }
    @Test fun weakEvidenceDoesNotOverrideCompletions() {
        try {
            val fixture = "teclado\t1200\nteclaro\t100\nteclarox\t120\nteclaroy\t140\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(fixture.reader(), 4) > 0)
            assertEquals(listOf("teclaro", "teclaroy", "teclarox"), KeyboardLogic.suggestions("teclaro"))
            val common = "teclado\t100000\nteclaro\t5000\nteclarox\t110\nteclaroy\t140\n"
            assertTrue(KeyboardLogic.installFrequencyDictionary(common.reader(), 4) > 0)
            assertEquals(listOf("teclaro", "teclaroy", "teclarox"), KeyboardLogic.suggestions("teclaro"))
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
