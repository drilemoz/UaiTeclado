package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class KeyboardLayoutRulesTest {
    private val rules = KeyboardLayoutRules
    @Test fun punctuationConsistentAndOnlyOneReturn() {
        for (page in listOf(rules.LETTERS, rules.NUMBERS, rules.SYMBOLS, rules.SPECIALS)) {
            for (emoji in listOf(false, true)) for (settings in listOf(false, true)) {
                val keys = rules.bottomKeys(page, "↵", emoji, settings)
                val labels = keys.map { it.label }
                val expected = if (page == rules.LETTERS) listOf("123", "espaço", ".", "↵")
                    else listOf("ABC") + (if (emoji) listOf("☺") else emptyList()) + listOf(",", "espaço", ".", "↵")
                assertEquals(expected, labels)
                assertEquals(1, labels.count { it == "↵" })
                assertEquals(10f, keys.sumOf { it.weight.toDouble() }.toFloat(), .001f)
                assertTrue(keys.all { it.weight > 0f })
                // Right-hand keys keep their widths and positions across pages.
                assertEquals(listOf(1f, 1.65f), keys.takeLast(2).map { it.weight })
            }
        }
    }
    @Test fun allPreviousSymbolsRemainAvailable() {
        val previous = "1234567890-/:;()$&@\".,?!'[]{}#%^*+=_\\|~<>€£¥•"
        val now = (rules.numberRows + rules.symbolRows + listOf(",.")).joinToString("")
        assertTrue(previous.all { it in now })
        assertEquals("1234567890",rules.numberRows.first())
        assertTrue(rules.numberRows.last().indexOf('?') >= rules.numberRows.last().length / 2)
        assertFalse(rules.numberRows.any { ',' in it || '.' in it })
    }
    @Test fun restrictedNumberFlags() {
        val n = KeyboardLayoutRules.Field.NUMBER
        assertEquals("1234567890",rules.restrictedRows(n,false,false).joinToString(""))
        assertEquals("-+0",rules.restrictedRows(n,true,false).last())
        assertEquals("0.,",rules.restrictedRows(n,false,true).last())
        assertEquals("-+0.,",rules.restrictedRows(n,true,true).last())
    }
    @Test fun dateTimeAndPhoneHaveSeparateKeys() {
        assertEquals("*0#+,;",rules.restrictedRows(KeyboardLayoutRules.Field.PHONE,false,false).last())
        assertEquals("0/.-",rules.restrictedRows(KeyboardLayoutRules.Field.DATE,false,false).last())
        assertEquals("0:",rules.restrictedRows(KeyboardLayoutRules.Field.TIME,false,false).last())
        assertTrue(rules.restrictedRows(KeyboardLayoutRules.Field.TEXT,false,false).isEmpty())
    }
    @Test fun pageTransitionsRespectFieldAndPreference() {
        for (page in 0..rules.SPECIALS) {
            assertEquals(1,rules.pageFor(page,KeyboardLayoutRules.Field.NUMBER,true))
            assertEquals(1,rules.pageFor(page,KeyboardLayoutRules.Field.PHONE,true))
        }
        assertEquals(0,rules.pageFor(3,KeyboardLayoutRules.Field.TEXT,false))
        assertEquals(3,rules.pageFor(3,KeyboardLayoutRules.Field.TEXT,true))
        assertEquals(0,rules.pageFor(8,KeyboardLayoutRules.Field.TEXT,true))
    }
    @Test fun specialPageAndLongPressExposeAllNewCharacters() {
        val chars = rules.specialRows.joinToString("")
        assertEquals(listOf(10, 10, 6), rules.specialRows.map { it.length })
        assertEquals(chars.length, chars.toSet().size)
        assertTrue("ºª°¹²³⁴⁵⁶⁷⁸⁹⁰½¼¾⅓⅔±×÷©®™§¬".all { it in chars })
        assertEquals("#+=", rules.symbolPageLabel(rules.NUMBERS))
        assertEquals("ºª°", rules.symbolPageLabel(rules.SYMBOLS))
        assertEquals("123", rules.symbolPageLabel(rules.SPECIALS))
        assertEquals(rules.SYMBOLS, rules.symbolPageToggle(rules.NUMBERS))
        assertEquals(rules.SPECIALS, rules.symbolPageToggle(rules.SYMBOLS))
        assertEquals(rules.NUMBERS, rules.symbolPageToggle(rules.SPECIALS))
        assertEquals(rules.LETTERS, rules.textPageToggle(rules.SPECIALS))
        assertEquals(rules.SPECIALS, rules.pageFor(rules.SPECIALS, KeyboardLayoutRules.Field.TEXT, false))
        assertEquals(rules.SPECIALS, rules.pageFor(rules.SPECIALS, KeyboardLayoutRules.Field.TEXT, true))
        assertEquals("ºª°⁰", rules.numericHold("0"))
        for (i in 0..9) {
            val choices = rules.numericHold(i.toString())!!
            assertTrue("⁰¹²³⁴⁵⁶⁷⁸⁹"[i] in choices)
            assertTrue(choices.all { it in chars })
        }
        assertNull(rules.numericHold("@"))
        assertNull(rules.numericHold("a"))
        for (field in KeyboardLayoutRules.Field.values().filter { it != KeyboardLayoutRules.Field.TEXT }) {
            assertEquals(rules.NUMBERS, rules.pageFor(rules.SPECIALS, field, true))
        }
    }
    @Test fun contextualActionsAndCustomActions() {
        val names = listOf("ir","buscar","enviar","próximo","OK","anterior")
        for (action in 2..7) {
            assertEquals(names[action-2],rules.enter(false,false,action).label)
            assertEquals(action,rules.enter(false,false,action).action)
        }
        assertEquals(42,rules.enter(false,false,0,"Publicar",42).action)
        assertEquals("Publicar",rules.enter(false,false,0,"Publicar",42).label)
    }
    @Test fun onlyAcceptedStandardSearchClosesKeyboard() {
        for (action in 0..7) {
            val enter = rules.enter(false, false, action)
            assertEquals(action == 3, rules.closeAfterSearch(enter, null, true))
            assertFalse(rules.closeAfterSearch(enter, null, false))
        }
        assertFalse(rules.closeAfterSearch(rules.enter(false, false, 3, "Custom", 3), "Custom", true))
        assertFalse(rules.closeAfterSearch(rules.enter(true, false, 3), null, true))
        assertTrue(rules.closeAfterSearch(rules.enter(false, true, 3), null, true))
    }
    @Test fun newlineOverridesAction() {
        for (action in 0..7) {
            assertNull(rules.enter(true,false,action,"Enviar",42).action)
            if (action == 3) {
                assertEquals(3, rules.enter(false,true,action).action)
                assertEquals("buscar", rules.enter(false,true,action).label)
            } else {
                assertNull(rules.enter(false,true,action).action)
                assertEquals("↵",rules.enter(false,true,action).label)
            }
        }
        assertNull(rules.enter(false,false,0).action)
        assertNull(rules.enter(false,false,1).action)
        assertNull(rules.enter(false,false,99).action)
    }
    @Test fun numericGridAlignsZeroAndDecimalSeparators() {
        val n = KeyboardLayoutRules.Field.NUMBER
        val grid = rules.numericGrid(rules.restrictedRows(n, false, true))
        assertEquals(listOf('1', '2', '3'), grid.digits[0])
        assertEquals(listOf('4', '5', '6'), grid.digits[1])
        assertEquals(listOf('7', '8', '9'), grid.digits[2])
        assertEquals(listOf(',', '0', '.'), grid.digits[3])
        assertEquals(listOf(KeyboardLayoutRules.SideKeys(listOf("⌫"), 2), KeyboardLayoutRules.SideKeys(listOf("ENTER"), 2)), grid.side)
    }
    @Test fun numericGridPreservesEveryAllowedCharacterAndFourRows() {
        for (field in KeyboardLayoutRules.Field.values().filter { it != KeyboardLayoutRules.Field.TEXT }) {
            for (signed in listOf(false, true)) for (decimal in listOf(false, true)) {
                val rows = rules.restrictedRows(field, signed, decimal)
                val grid = rules.numericGrid(rows)
                assertEquals(4, grid.digits.size)
                assertTrue(grid.digits.all { it.size == 3 })
                assertEquals('0', grid.digits.last()[1])
                assertEquals(4, grid.side.sumOf { it.span })
                val actions = grid.side.flatMap { it.labels }
                assertEquals(1, actions.count { it == "⌫" })
                assertEquals(1, actions.count { it == "ENTER" })
                val actual = grid.digits.flatten().filterNotNull() + actions.filter { it != "⌫" && it != "ENTER" }.map { it.single() }
                assertEquals(rows.joinToString("").toList().sorted(), actual.sorted())
            }
        }
    }
    @Test fun integerGridDoesNotInventSymbols() {
        val grid = rules.numericGrid(rules.restrictedRows(KeyboardLayoutRules.Field.NUMBER, false, false))
        assertEquals(listOf(null, '0', null), grid.digits.last())
        assertEquals(listOf("⌫", "ENTER"), grid.side.flatMap { it.labels })
    }
}
