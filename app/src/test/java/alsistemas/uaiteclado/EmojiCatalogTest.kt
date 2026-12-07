package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EmojiCatalogTest {
    @Test fun catalogIsUniqueAndNonEmpty() {
        val all = EmojiCatalog.all
        assertEquals(452, all.size)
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
    @Test fun exactWordsRankAheadOfPrefixesAndSubstrings() {
        assertEquals("🐶", EmojiCatalog.search("cão").first().glyph)
        assertTrue(EmojiCatalog.search("cora").any { it.glyph == "❤️" })
        assertTrue(EmojiCatalog.search("açã").any { it.glyph == "❤️" })
        assertEquals(EmojiCatalog.search("coração azul"), EmojiCatalog.search(" azul  CORAÇÃO coração "))
    }
    @Test fun aliasesAndDirectGlyphQueries() {
        assertTrue(EmojiCatalog.search("android").any { it.glyph == "📱" })
        assertTrue(EmojiCatalog.search("keyboard").any { it.glyph == "⌨️" })
        assertTrue(EmojiCatalog.search("ia").any { it.glyph == "🤖" })
        assertEquals(listOf("👍🏾"), EmojiCatalog.search("👍🏾").map { it.glyph })
        assertTrue(EmojiCatalog.search("a").none { it.glyph == "🐶" })
    }
    @Test fun variantsCanReturnToBaseAndChangeTone() {
        assertEquals("👍", EmojiCatalog.base("👍🏽"))
        assertEquals("🧑‍💻", EmojiCatalog.base("👩‍💻"))
        assertEquals("👍", EmojiCatalog.choices("👍🏽").first())
        assertTrue("👍🏻" in EmojiCatalog.choices("👍🏽"))
        assertTrue(EmojiCatalog.choices("👍🏽").all(EmojiCatalog::valid))
        assertTrue(EmojiCatalog.choices("😂").isEmpty())
        assertEquals(EmojiCatalog.description("👍"), EmojiCatalog.description("👍🏽"))
    }
    @Test fun textEmoticonsAreIdentifiedWithoutConfusingUnicodeEmoji() {
        assertTrue(EmojiCatalog.isText(":)"))
        assertTrue(EmojiCatalog.isText("<3"))
        assertFalse(EmojiCatalog.isText("❤️"))
        assertFalse(EmojiCatalog.isText("👍🏽"))
    }
    @Test fun expandedTextCatalogIsSearchableAndRetainsExistingFaces() {
        val text = EmojiCatalog.groups.last()
        assertEquals("Emoticons", text.name)
        assertEquals(48, text.entries.size)
        val expected = text.entries.map { it.glyph }.toSet()
        assertEquals(expected, EmojiCatalog.search("emoticons").map { it.glyph }.toSet())
        assertEquals(expected, EmojiCatalog.search("kaomoji").map { it.glyph }.toSet())
        assertTrue(EmojiCatalog.search("abraço").any { it.glyph == "(っ˘ω˘ς)" })
        assertTrue(EmojiCatalog.valid("¯\\_(ツ)_/¯"))
        assertTrue(EmojiCatalog.valid("XD"))
        assertTrue(EmojiCatalog.search("XD").single().glyph == "XD")
    }
}
