package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test
import java.text.Normalizer
import java.util.Locale

class SharedWordFormsTest {
    @Test fun sharedFoldMatchesPreviousImplementation() {
        val marks = Regex("\\p{M}+")
        for (text in listOf("OPINIÃO", "opinia\u0303o", "CORAÇÃO", "A\u0301GUA", "İ", "I", "São João", "👍🏽", "❤️", "", "  café  ")) {
            val expected = marks.replace(Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD), "")
            assertEquals(expected, WordForms.fold(text))
            assertEquals(expected, CorrectionContext.fold(text))
        }
    }
    @Test fun contextualAccentStillUsesFoldedCues() {
        assertEquals("lá", ContextualCorrection.accent("la", "VOU ", "", " ", false))
        assertEquals("têm", ContextualCorrection.accent("tem", "VOCÊS ", "", " ", false))
        assertEquals("está", ContextualCorrection.accent("esta", "Você ", " BEM", " ", false))
        assertNull(ContextualCorrection.accent("publico", "eu o ", "", " ", false))
    }
    @Test fun decomposedEmojiSearchAndDirectSequencesArePreserved() {
        assertEquals(EmojiCatalog.search("coração azul"), EmojiCatalog.search("CORAC\u0327A\u0303O AZUL"))
        assertEquals(listOf("❤️"), EmojiCatalog.search("❤️").map { it.glyph })
        assertEquals(listOf("👍🏽"), EmojiCatalog.search("👍🏽").map { it.glyph })
    }
    @Test fun pageToggleUsesExistingPageIds() {
        val r = KeyboardLayoutRules
        assertEquals(r.NUMBERS, r.textPageToggle(r.LETTERS))
        assertEquals(r.LETTERS, r.textPageToggle(r.NUMBERS))
        assertEquals(r.LETTERS, r.textPageToggle(r.SYMBOLS))
        assertEquals(r.SYMBOLS, r.symbolPageToggle(r.NUMBERS))
        assertEquals(r.SPECIALS, r.symbolPageToggle(r.SYMBOLS))
        assertEquals(r.NUMBERS, r.symbolPageToggle(r.SPECIALS))
        assertEquals(r.NUMBERS, r.pageFor(r.textPageToggle(r.NUMBERS), KeyboardLayoutRules.Field.NUMBER, true))
    }
}
