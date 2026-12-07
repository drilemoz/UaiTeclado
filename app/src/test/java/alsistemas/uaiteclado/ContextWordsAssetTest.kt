package alsistemas.uaiteclado

import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class ContextWordsAssetTest : LexiconTestBase() {
    @Test fun loadedCatalogPreservesRankingAndCase() {
        assertEquals(5135, ContextWords.count)
        assertEquals(listOf("dia", "trabalho", "demais"), ContextWords.predict(listOf("bom"), ""))
        assertEquals(listOf("GitHub", "projeto", "aplicativo"), ContextWords.predict(listOf("no", "repositório", "do"), ""))
        assertEquals(listOf("dados"), ContextWords.predict(listOf("o", "banco", "de"), ""))
    }
    @Test fun expandedDailyContexts() {
        assertEquals(listOf("bicicleta", "ônibus", "carro"), ContextWords.predict(listOf("vou", "viajar", "de"), ""))
        assertEquals(listOf("tela"), ContextWords.predict(listOf("preciso", "trocar", "a"), "te"))
    }
    @Test fun everydayThreeWordContexts() {
        assertEquals(listOf("abrir", "acessar", "baixar"), ContextWords.predict(listOf("não", "estou", "conseguindo"), ""))
        assertEquals(listOf("bateria", "tela", "passagem"), ContextWords.predict(listOf("preciso", "comprar", "uma"), ""))
        assertEquals("resposta", ContextWords.predict(listOf("estou", "esperando", "a"), "res").first())
    }
    @Test fun parserPreservesOrderAndSupportsThreeWordContexts() {
        val prepared = ContextWords.prepare(listOf("bom\tdia\ttrabalho", "o banco de\tdados", "boa\tnoite\ttarde"))
        assertEquals(3, prepared.count)
        assertEquals(listOf("dia", "trabalho"), prepared.model.predict(listOf("bom"), ""))
        assertEquals(listOf("dados"), prepared.model.predict(listOf("o", "banco", "de"), ""))
    }
    @Test fun invalidInputDoesNotChangeInstalledCatalog() {
        val invalid = listOf(emptyList(), listOf("bom"), listOf("bom\tdia\t"), listOf("bom\tdia", "bom\tnoite"),
            listOf("BOM\tdia"), listOf("um dois três quatro\tdia"), listOf("bom\t123"), listOf("bom\tboa noite"))
        for (lines in invalid) {
            try { ContextWords.prepare(lines); throw AssertionError("Aceitou $lines") } catch (_: IOException) { }
        }
        assertEquals(5135, ContextWords.count)
        assertEquals(listOf("dia", "trabalho", "demais"), ContextWords.predict(listOf("bom"), ""))
    }
    @Test fun preparingIndependentTableDoesNotPublishIt() {
        val prepared = ContextWords.prepare(listOf("bom\tnoite"))
        assertEquals(listOf("noite"), prepared.model.predict(listOf("bom"), ""))
        assertEquals(listOf("dia", "trabalho", "demais"), ContextWords.predict(listOf("bom"), ""))
    }
}
