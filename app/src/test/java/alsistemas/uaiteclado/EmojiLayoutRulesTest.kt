package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class EmojiLayoutRulesTest {
    @Test fun columnsAdaptToWidth() {
        assertEquals(3, EmojiLayoutRules.emojiColumns(150))
        assertEquals(6, EmojiLayoutRules.emojiColumns(344))
        assertEquals(8, EmojiLayoutRules.emojiColumns(800))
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
