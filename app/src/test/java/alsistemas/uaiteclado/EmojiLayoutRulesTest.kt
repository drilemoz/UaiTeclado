package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EmojiLayoutRulesTest {
    @Test fun mostUsedComeFirstAndNothingIsHidden() {
        val catalog = listOf("a", "b", "c", "d")
        assertEquals(listOf("c", "b", "a", "d"), EmojiLayoutRules.ordered(catalog, mapOf("b" to 2, "c" to 5, "a" to 0)))
        assertEquals(catalog, EmojiLayoutRules.ordered(catalog, emptyMap()))
    }
    @Test fun mixedKindsKeepUsageOrder() {
        val glyphs = listOf("😂", ":)", ":D", "👍")
        assertEquals(glyphs, EmojiLayoutRules.runs(glyphs, EmojiCatalog::isText).flatMap { it.second })
        assertEquals(listOf(false, true, false), EmojiLayoutRules.runs(glyphs, EmojiCatalog::isText).map { it.first })
    }
    @Test fun columnsAdaptToWidth() {
        assertEquals(3, EmojiLayoutRules.emojiColumns(150))
        assertEquals(7, EmojiLayoutRules.emojiColumns(344))
        assertEquals(10, EmojiLayoutRules.emojiColumns(800))
    }
    @Test fun compactCategoriesAndDedicatedPanel() {
        assertEquals(274, EmojiLayoutRules.panelHeight(224, 50))
        assertEquals(44, EmojiLayoutRules.HEADER_HEIGHT)
        assertEquals(44, EmojiLayoutRules.GLYPH_HEIGHT)
    }
    @Test fun longFacesGetFullRowsWithoutChangingOrder() {
        val faces = EmojiCatalog.groups.last().entries.map { it.glyph }
        val rows = EmojiLayoutRules.textRows(faces, 344)
        assertEquals(faces, rows.flatMap { it.glyphs })
        assertTrue(rows.filter { it.glyphs.any { glyph -> glyph.codePointCount(0, glyph.length) >= 8 } }.all { it.columns == 1 && it.glyphs.size == 1 })
        assertTrue(rows.any { it.columns == 5 })
        assertTrue(rows.all { row -> row.glyphs.size <= row.columns && row.glyphs.all { row.columns <= EmojiLayoutRules.textColumns(it, 344) } })
    }
    @Test fun narrowLayoutHasSingleColumn() {
        val faces = listOf(":)", ":D", "(づ｡◕‿‿◕｡)づ")
        assertEquals(faces.map { EmojiLayoutRules.TextRow(listOf(it), 1) }, EmojiLayoutRules.textRows(faces, 200))
    }
    @Test fun quickRowSkipsWideTextFacesButPreservesPanelCatalog() {
        val wide = "(づ｡◕‿‿◕｡)づ"
        val row = QuickEmojiState.merge(emptyList(), listOf(wide, ":)", "👍"))
        assertFalse(wide in row)
        assertEquals(listOf(":)", "👍"), row.take(2))
        assertEquals(8, row.size)
        assertTrue(EmojiCatalog.valid(wide))
    }
}
