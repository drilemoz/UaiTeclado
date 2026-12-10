package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EmojiLayoutRulesTest {
    @Test fun allCatalogCategoriesRemainReachable() {
        for (personal in listOf(false, true)) {
            val categories = EmojiLayoutRules.categories(personal)
            val names = categories.map { it.name }
            assertEquals(names.size, names.distinct().size)
            assertTrue(names.containsAll(EmojiCatalog.groups.map { it.name }))
            assertTrue("Todos" in names)
            assertTrue(EmojiLayoutRules.defaultTab in names)
            assertEquals(personal, "Recentes" in names)
            assertEquals(personal, "Favoritos" in names)
            assertEquals(personal, "Frequentes" in names)
        }
        assertEquals("Carinhas", EmojiLayoutRules.defaultTab)
    }
    @Test fun columnsAdaptToWidth() {
        assertEquals(3, EmojiLayoutRules.emojiColumns(150))
        assertEquals(7, EmojiLayoutRules.emojiColumns(344))
        assertEquals(10, EmojiLayoutRules.emojiColumns(800))
    }
    @Test fun compactCategoriesAndDedicatedPanel() {
        assertEquals(6, EmojiLayoutRules.categoryColumns(400, 12))
        assertEquals(4, EmojiLayoutRules.categoryColumns(250, 12))
        assertEquals(3, EmojiLayoutRules.categoryColumns(160, 12))
        assertEquals(274, EmojiLayoutRules.panelHeight(224, 50))
        assertEquals(44, EmojiLayoutRules.HEADER_HEIGHT)
        assertEquals(44, EmojiLayoutRules.GLYPH_HEIGHT)
    }
    @Test fun longFacesGetFullRowsWithoutChangingOrder() {
        val faces = EmojiCatalog.groups.last().entries.map { it.glyph }
        val rows = EmojiLayoutRules.textRows(faces, 344)
        assertEquals(faces, rows.flatMap { it.glyphs })
        assertTrue(rows.filter { it.glyphs.any { glyph -> glyph.codePointCount(0, glyph.length) >= 8 } }.all { it.columns == 1 && it.glyphs.size == 1 })
        assertTrue(rows.any { it.columns == 2 })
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
