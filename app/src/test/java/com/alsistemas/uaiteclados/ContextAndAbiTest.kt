package com.alsistemas.uaiteclados
import org.junit.Assert.*
import org.junit.Test

class ContextAndAbiTest {
    private fun predict(text: String): List<String> = KeyboardLogic.suggestions(KeyboardLogic.suggestionContext(text)!!)
    @Test fun nextWords() {
        assertEquals(listOf("dia", "trabalho", "demais"), predict("Bom "))
        assertEquals(listOf("está", "sabe", "conseguiu"), predict("Como você "))
        assertEquals(listOf("obrigado", "bem", "tempo"), predict("Muito "))
        assertEquals(listOf("de", "fazer", "comprar"), predict("Eu preciso "))
        assertEquals(listOf("Eu", "Olá", "Tudo"), predict("Bom! "))
        assertEquals(listOf("Eu", "Olá", "Tudo"), predict("Bom \n"))
    }
    @Test fun contextAndCorrections() {
        assertEquals("di", predict("Bom di").first())
        assertEquals("dia", predict("Bom di")[1])
        assertEquals("DIA", predict("Bom DI")[1])
        assertEquals("você", predict("Como voce")[1])
        assertEquals("você", predict("Como vc")[1])
        assertTrue(predict("Eu presiso").contains("preciso"))
        assertEquals(KeyboardLogic.suggestions("atualiz"), predict("atualiz"))
        assertTrue(predict("Como você ").size <= 3)
        assertFalse(KeyboardLogic.suggestionContext("Bom ") == KeyboardLogic.suggestionContext("Boa "))
    }
    @Test fun boundedEditorContext() {
        assertEquals(listOf("você"), KeyboardLogic.suggestionContext("Como você ", 10)!!.previous)
        assertEquals(emptyList<String>(), KeyboardLogic.suggestionContext("bom ", 4)!!.previous)
        assertNull(KeyboardLogic.suggestionContext("a".repeat(96)))
        assertEquals(listOf("como", "você"), KeyboardLogic.suggestionContext("Oi! Como você ")!!.previous)
        assertEquals(listOf("você"), KeyboardLogic.suggestionContext("Como, você ")!!.previous)
        assertEquals(listOf("você"), KeyboardLogic.suggestionContext("você ")!!.previous)
    }
    @Test fun compatibleAbiOrder() {
        val v = "0.1.0-alpha.11"
        val base = "UaiTeclados-v$v"
        assertEquals(listOf("$base-arm64-v8a.apk", "$base-armeabi-v7a.apk", "$base.apk"), ReleaseAssets.preferredNames(v, listOf("arm64-v8a", "armeabi-v7a")))
        assertEquals(listOf("$base-armeabi-v7a.apk", "$base.apk"), ReleaseAssets.preferredNames(v, listOf("armeabi-v7a")))
        assertEquals(listOf("$base-x86_64.apk", "$base-x86.apk", "$base.apk"), ReleaseAssets.preferredNames(v, listOf("x86_64", "x86", "x86")))
        assertEquals(listOf("$base.apk"), ReleaseAssets.preferredNames(v, listOf("riscv64")))
    }
}
