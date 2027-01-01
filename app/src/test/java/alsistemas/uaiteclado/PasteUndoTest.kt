package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class PasteUndoTest {
    private val undo = PasteUndo()

    @Test fun removesTheRememberedPasteAndRestoresTheSelection() {
        undo.record("link errado", "link certo")
        assertEquals(PasteUndo.Plan(11, "link certo"), undo.plan("veja link errado", null))
        assertNull(undo.plan("veja link errado depois", null))
    }
    @Test fun appMenuPasteNeedsLongMatchingClipboard() {
        assertEquals(PasteUndo.Plan(20, ""), undo.plan("a https://exemplo.com/", "https://exemplo.com/"))
        assertNull(undo.plan("ola tudo bem", "bem"))
        assertNull(undo.plan(null, "https://exemplo.com/"))
    }
}
