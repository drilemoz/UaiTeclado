package com.alsistemas.uaiteclados
import org.junit.Assert.*
import org.junit.Test
class KeyboardLogicTest {
    @Test fun versionOrdering() { assertTrue(KeyboardLogic.isNewer("0.1.0-alpha.10","0.1.0-alpha.9")); assertTrue(KeyboardLogic.isNewer("0.1.0","0.1.0-alpha.10")); assertFalse(KeyboardLogic.isNewer("0.1.0-alpha.1","0.1.0-alpha.1")); assertFalse(KeyboardLogic.isNewer("invalid","0.1.0-alpha.1")); assertFalse(KeyboardLogic.isNewer("0.0.9","0.1.0-alpha.1")) }
    @Test fun localSuggestions() { assertEquals(listOf("Eu","Olá","Tudo"),KeyboardLogic.suggestions("")); assertTrue(KeyboardLogic.suggestions("vo").contains("você")); assertTrue(KeyboardLogic.accents['c']!!.contains('ç')); assertEquals("XYZ",KeyboardLogic.suggestions("XYZ").first()) }
}
