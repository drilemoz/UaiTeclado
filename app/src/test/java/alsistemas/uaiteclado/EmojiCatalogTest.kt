package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EmojiCatalogTest {
    @Test fun catalogIsUniqueAndNonEmpty() {
        val all = EmojiCatalog.all
        assertEquals(416, all.size)
        assertEquals(all.size, all.map { it.glyph }.distinct().size)
        assertTrue(all.all { it.words.isNotBlank() })
    }
    @Test fun searchIgnoresAccentsAndCaseAndSupportsMultipleWords() {
        assertTrue(EmojiCatalog.search("coracao").any { it.glyph == "❤️" })
        assertTrue(EmojiCatalog.search("CORAÇÃO AZUL").any { it.glyph == "💙" })
        assertTrue(EmojiCatalog.search("  ").isEmpty())
        assertTrue(EmojiCatalog.search("qzxz").isEmpty())
    }
    @Test fun modifiersPreserveSequences() {
        assertEquals(5, EmojiCatalog.variants("👍").size)
        assertTrue("✌🏽" in EmojiCatalog.variants("✌️"))
        assertTrue("🧑🏿‍💻" in EmojiCatalog.variants("🧑‍💻"))
        assertTrue("👩‍💻" in EmojiCatalog.variants("🧑‍💻"))
        assertTrue(EmojiCatalog.valid("🇧🇷"))
        assertTrue(EmojiCatalog.valid("👍🏾"))
        assertFalse(EmojiCatalog.valid("invalid"))
    }
    @Test fun historyIsBoundedAndDeduplicated() {
        assertEquals(listOf("😀","👍"), EmojiCatalog.record(listOf("👍","😀","❤️"), "😀", 2))
        assertEquals(listOf("😀"), EmojiCatalog.record(listOf("invalid"), "😀"))
    }
    @Test fun contextIsLocalExactWordLookup() {
        assertTrue(EmojiCatalog.contextual("PARABÉNS").contains("🎉"))
        assertTrue(EmojiCatalog.contextual("unknown").isEmpty())
    }
}
