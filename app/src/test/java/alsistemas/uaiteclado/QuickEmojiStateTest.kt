package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class QuickEmojiStateTest {
    @Test fun reuseDoesNotReadStoreAgain() {
        val state = QuickEmojiState(); var reads = 0
        repeat(1000) { assertEquals(listOf("😀"), state.base(true) { reads++; listOf("😀") }) }
        assertEquals(1, reads)
    }
    @Test fun disablingPersonalizationDiscardsPrivateBase() {
        val state = QuickEmojiState()
        state.base(true) { listOf("❤️") }
        assertEquals(listOf("😀"), state.base(false) { listOf("😀") })
        assertEquals(listOf("👍"), state.base(true) { listOf("👍") })
    }
    @Test fun invalidationLoadsChangedFavorites() {
        val state = QuickEmojiState(); state.base(true) { listOf("😀") }
        state.invalidate()
        assertEquals(listOf("👍"), state.base(true) { listOf("👍") })
    }
    @Test fun baseIsSnapshot() {
        val state = QuickEmojiState(); val source = mutableListOf("😀", "👍")
        state.base(true) { source }; source.clear()
        assertEquals(listOf("😀", "👍"), state.base(true) { emptyList() })
    }
    @Test fun mergedListPrioritizesContextAndLimitsSlots() {
        assertEquals(listOf("🎉", "😀", "1", "2", "3", "4", "5", "6"),
            QuickEmojiState.merge(listOf("🎉", "😀", "🎉"), listOf("😀", "1", "2", "3", "4", "5", "6", "7", "8")))
    }
}
