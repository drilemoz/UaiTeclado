package alsistemas.uaiteclado

import org.junit.Assert.*
import org.junit.Test

class AdaptiveTouch075Test : LexiconTestBase() {
    private val centers = listOf(TouchGeometry.Center('a', -.5f, .5f), TouchGeometry.Center('d', 1.5f, .5f),
        TouchGeometry.Center('e', .9f, -.5f), TouchGeometry.Center('x', 3f, .5f))
    @Test fun actualCellGeometryAndEdgeStrength() {
        assertNull(TouchGeometry.hint('s', .5f, .5f, centers))
        assertEquals(TouchGeometry.Hint('d', true), TouchGeometry.hint('s', .96f, .5f, centers))
        assertEquals(TouchGeometry.Hint('a', false), TouchGeometry.hint('s', .19f, .5f, centers))
        assertEquals(TouchGeometry.Hint('e', true), TouchGeometry.hint('s', .82f, .04f, centers))
        assertNull(TouchGeometry.hint('s', 2f, .5f, centers))
        assertNull(TouchGeometry.hint('s', Float.NaN, .5f, centers))
        assertNull(TouchGeometry.hint('s', .95f, .5f, listOf(TouchGeometry.Center('x', 3f, .5f))))
    }
    @Test fun streamingGeometryMatchesPreviousAlgorithmAcrossGrid() {
        fun reference(letter: Char, x: Float, y: Float, options: List<TouchGeometry.Center>): TouchGeometry.Hint? {
            if (!TouchGeometry.nearEdge(x, y)) return null
            val own = (x - .5f) * (x - .5f) + (y - .5f) * (y - .5f)
            var best: TouchGeometry.Center? = null
            var distance = Float.POSITIVE_INFINITY
            for (center in options) {
                if (center.letter == letter || center.letter !in 'a'..'z') continue
                if (kotlin.math.abs(center.x - .5f) > 1.25f || kotlin.math.abs(center.y - .5f) > 1.25f) continue
                val dx = x - center.x; val dy = y - center.y
                val d = dx * dx + dy * dy
                if (d < distance) { best = center; distance = d }
            }
            val neighbor = best ?: return null
            if (distance > .85f || distance - own > .55f) return null
            return TouchGeometry.Hint(neighbor.letter, distance - own <= .22f)
        }
        val options = centers + listOf(TouchGeometry.Center('s', .5f, .5f), TouchGeometry.Center('!', 1f, .5f),
            TouchGeometry.Center('f', 1.5f, .5f), TouchGeometry.Center('r', Float.NaN, .5f))
        val selector = TouchGeometry.Selector()
        for (i in -25..125) for (j in -25..125) {
            val x = i / 100f; val y = j / 100f
            selector.begin('s', x, y)
            options.forEach { selector.consider(it.letter, it.x, it.y) }
            assertEquals(reference('s', x, y, options), selector.finish())
        }
    }
    @Test fun streamingGeometryDoesNotRetainPreviousTap() {
        val selector = TouchGeometry.Selector()
        selector.begin('s', .96f, .5f); selector.consider('d', 1.5f, .5f)
        assertEquals(TouchGeometry.Hint('d', true), selector.finish())
        assertNull(selector.finish())
        selector.begin('s', .96f, .5f); assertNull(selector.finish())
        selector.begin('s', Float.NaN, .5f); selector.consider('d', 1.5f, .5f); assertNull(selector.finish())
    }
    private fun model(raw: String, index: Int, neighbor: Char, strong: Boolean, model: AdaptiveTouch = AdaptiveTouch()): AdaptiveTouch {
        raw.forEachIndexed { i, c -> model.append(AdaptiveTouch.Tap(c, if (i == index) TouchGeometry.Hint(neighbor, strong) else null), i, i + 1) }
        return model
    }
    @Test fun validatesExactPrefixCursorAndClearsDiscontinuousTaps() {
        val m = model("texte", 2, 's', true)
        assertNotNull(m.evidence("texte", 5, false))
        assertNull(m.evidence("texte", 4, false))
        assertNull(m.evidence("Texte", 5, false))
        assertNull(m.evidence("exte", 5, false))
        m.append(AdaptiveTouch.Tap('a', null), 8, 9)
        assertNull(m.evidence("textea", 9, false))
        m.append(AdaptiveTouch.Tap('b', null), 9, 9)
        assertNull(m.evidence("ab", 9, false))
        assertNull(model("TEXTE", 2, 's', true).evidence("TEXTE", 5, false))
    }
    @Test fun learnsOnlyMatchingExplicitNeighborAndRejectsOriginal() {
        val m = model("texte", 2, 's', false)
        fun ev(adaptive: Boolean = true) = m.evidence("texte", 5, adaptive)
        fun choices(adaptive: Boolean = true) = AdaptiveTouch.candidates("texte", ev(adaptive), { it == "teste" }, { false })
        assertTrue(choices().isEmpty())
        m.observe(ev(), "texto"); m.observe(ev(), "testes")
        assertTrue(choices().isEmpty())
        m.observe(ev(), "teste")
        assertTrue(choices().isEmpty())
        m.observe(ev(), "teste")
        assertEquals(listOf("teste"), choices())
        assertTrue(choices(false).isEmpty())
        m.observe(ev(), "texte")
        assertTrue(choices().isEmpty())
        repeat(10) { m.observe(ev(), "teste") }
        assertEquals(4, ev()!!.alternatives.single().priority)
        m.clearWord(); model("texte", 2, 's', false, m)
        assertEquals(listOf("teste"), choices())
        m.reset(); model("texte", 2, 's', false, m)
        assertTrue(choices().isEmpty())
    }
    @Test fun candidatesAreBoundedKnownAndPreserveCaseAndProtectedWords() {
        val m = model("Texte", 2, 's', true)
        val e = m.evidence("Texte", 5, false)
        assertEquals(listOf("Teste"), AdaptiveTouch.candidates("Texte", e, { it == "Teste" }, { false }))
        assertTrue(AdaptiveTouch.candidates("Texte", e, { false }, { false }).isEmpty())
        assertTrue(AdaptiveTouch.candidates("Texte", e, { true }, { true }).isEmpty())
        assertTrue(AdaptiveTouch.candidates("texte", e, { true }, { false }).isEmpty())
        val full = AdaptiveTouch()
        repeat(32) { full.append(AdaptiveTouch.Tap('a', TouchGeometry.Hint('s', true)), it, it + 1) }
        val bounded = full.evidence("a".repeat(32), 32, false)!!
        assertEquals(4, bounded.alternatives.size)
        var calls = 0
        assertEquals(2, AdaptiveTouch.candidates(bounded.prefix, bounded, { calls++; true }, { false }).size)
        assertEquals(4, calls)
        full.append(AdaptiveTouch.Tap('a', null), 32, 33)
        assertNull(full.evidence("a".repeat(33), 33, false))
    }
    @Test fun pipelineKeepsEvidenceAndOriginalAndProtectsKnownOrPersonal() {
        fun req(raw: String, i: Int, target: Char) = SuggestionRequest(KeyboardLogic.SuggestionContext(raw, emptyList()),
            KeyboardLogic.suggestionCacheEpoch(), null, null, null, null,
            touch = model(raw, i, target, true).evidence(raw, raw.length, false))
        val r = req("texte", 2, 's')
        val base = SuggestionPipeline.compute(r.copy(touch = null))
        val changed = SuggestionPipeline.compute(r)
        assertEquals(base.automatic, changed.automatic)
        assertEquals(base.linguistic, changed.linguistic)
        assertEquals("texte", changed.words.first())
        assertTrue("teste" in changed.words || "teste" in changed.extra)
        assertTrue(changed.words.size <= 3 && changed.words.size + changed.extra.size <= 13)
        val known = req("casa", 0, 'm')
        assertEquals(SuggestionPipeline.compute(known.copy(touch = null)), SuggestionPipeline.compute(known))
        val personal = PersonalDictionaryLogic().apply { add("texte") }.suggestionIndex()
        assertEquals(SuggestionPipeline.compute(r.copy(personal = personal, touch = null)), SuggestionPipeline.compute(r.copy(personal = personal)))
        val restricted = r.copy(context = r.context.copy(personalOnly = true))
        assertEquals(SuggestionPipeline.compute(restricted.copy(touch = null)), SuggestionPipeline.compute(restricted))
    }
}
