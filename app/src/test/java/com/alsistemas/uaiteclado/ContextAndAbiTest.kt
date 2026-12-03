package com.alsistemas.uaiteclado
import org.junit.Assert.*
import org.junit.Test

class ContextAndAbiTest : LexiconTestBase() {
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
    @Test fun expandedContext() {
        assertEquals(444, ContextWords.count)
        assertEquals(listOf("ajuda", "tempo", "dinheiro"), predict("preciso de "))
        assertEquals(listOf("semana", "ano", "mês"), predict("fim de "))
        assertEquals(listOf("manhã", "tarde", "padaria"), predict("café da "))
        assertEquals(listOf("aplicativo", "sistema", "arquivo"), predict("atualizar o "))
        assertEquals(listOf("fome", "sono", "dúvida"), predict("estou com "))
        assertEquals(listOf("aniversário", "natal", "ano"), predict("feliz "))
    }
    @Test fun accentlessContextAndBackoff() {
        assertEquals(predict("Como você "), predict("Como voce "))
        assertEquals(predict("não sei "), predict("nao sei "))
        assertEquals(predict("café da "), predict("cafe da "))
        assertEquals("quer", predict("como você qu")[1])
        assertEquals("QUER", predict("como voce QU")[1])
        assertEquals("semana", predict("fim de se")[1])
        assertEquals("você", predict("como voce")[1])
        assertEquals("preciso", predict("eu presiso")[1])
    }
    @Test fun contextBoundariesAndUniqueOptions() {
        for (phrase in listOf("bom ", "boa tarde ", "preciso de ", "nao sei ", "como voce qu", "café da ma")) {
            val results = predict(phrase)
            assertTrue(results.size <= 3)
            assertEquals(results.distinct(), results)
            assertTrue(results.all { it == it.trim() })
        }
        assertEquals(listOf("Eu", "Olá", "Tudo"), predict("preciso de! "))
        assertEquals(listOf("Eu", "Olá", "Tudo"), predict("preciso de\n"))
        assertEquals(KeyboardLogic.suggestions("zzz"), predict("preciso de zzz"))
    }
    @Test fun contextualCompletionsRespectExplicitAccent() {
        assertTrue("manhã" in predict("café da ma"))
        assertFalse("manhã" in predict("café da má"))
        assertTrue("MANHÃ" in predict("café da MA"))
    }
    @Test fun compatibleAbiOrder() {
        val v = "0.1.0-alpha.12"
        val base = "UaiTeclado-v$v"
        assertEquals(listOf("$base-arm64-v8a.apk", "$base-armeabi-v7a.apk", "$base.apk"), ReleaseAssets.preferredNames(v, listOf("arm64-v8a", "armeabi-v7a")))
        assertEquals(listOf("$base-armeabi-v7a.apk", "$base.apk"), ReleaseAssets.preferredNames(v, listOf("armeabi-v7a")))
        assertEquals(listOf("$base-x86_64.apk", "$base-x86.apk", "$base.apk"), ReleaseAssets.preferredNames(v, listOf("x86_64", "x86", "x86")))
        assertEquals(listOf("$base.apk"), ReleaseAssets.preferredNames(v, listOf("riscv64")))
    }
}
