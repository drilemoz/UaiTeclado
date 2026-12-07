package alsistemas.uaiteclado

import kotlin.math.abs

/** Coordinates are normalized against the actual tapped cell, then discarded. */
internal object TouchGeometry {
    data class Center(val letter: Char, val x: Float, val y: Float)
    data class Hint(val neighbor: Char, val strong: Boolean)
    fun nearEdge(x: Float, y: Float): Boolean = x.isFinite() && y.isFinite() &&
        x in -0.25f..1.25f && y in -0.25f..1.25f && (abs(x - .5f) >= .28f || abs(y - .5f) >= .28f)

    fun hint(letter: Char, x: Float, y: Float, centers: List<Center>): Hint? {
        if (!nearEdge(x, y)) return null
        val own = (x - .5f) * (x - .5f) + (y - .5f) * (y - .5f)
        var best: Center? = null
        var distance = Float.POSITIVE_INFINITY
        for (center in centers) {
            if (center.letter == letter || center.letter !in 'a'..'z') continue
            // Limit alternatives to immediate physical neighbors, excluding controls.
            if (abs(center.x - .5f) > 1.25f || abs(center.y - .5f) > 1.25f) continue
            val dx = x - center.x; val dy = y - center.y
            val d = dx * dx + dy * dy
            if (d < distance) { best = center; distance = d }
        }
        val neighbor = best ?: return null
        if (distance > .85f || distance - own > .55f) return null
        return Hint(neighbor.letter, distance - own <= .22f)
    }
}

/** Main-thread, editor-session-only model. No coordinates or text are persisted. */
internal class AdaptiveTouch {
    data class Tap(val letter: Char, val hint: TouchGeometry.Hint?)
    data class Alternative(val index: Int, val neighbor: Char, val priority: Int)
    data class Evidence(val prefix: String, val alternatives: List<Alternative>)
    private val taps = ArrayList<Tap>(32)
    private val counts = IntArray(26 * 26)
    private var end = -1
    var revision = 0L; private set

    fun clearWord() { if (taps.isNotEmpty()) revision++; taps.clear(); end = -1 }
    fun reset() { clearWord(); counts.fill(0) }
    fun append(tap: Tap, start: Int, finish: Int) {
        if (start < 0 || finish != start + 1 || tap.letter.lowercaseChar() !in 'a'..'z') { clearWord(); return }
        if (end != start || taps.size >= 32) clearWord()
        taps.add(tap); end = finish; revision++
    }
    private fun pair(from: Char, to: Char) = (from.lowercaseChar() - 'a') * 26 + (to - 'a')
    fun evidence(prefix: String, cursor: Int, adaptive: Boolean): Evidence? {
        if (cursor != end || prefix.length != taps.size || prefix.length !in 3..32 ||
            prefix.indices.any { prefix[it] != taps[it].letter } || prefix.drop(1).any(Char::isUpperCase)) return null
        val alternatives = taps.mapIndexedNotNull { i, tap ->
            val hint = tap.hint ?: return@mapIndexedNotNull null
            if (hint.neighbor !in 'a'..'z' || hint.neighbor == tap.letter.lowercaseChar()) return@mapIndexedNotNull null
            val learned = if (adaptive) counts[pair(tap.letter, hint.neighbor)] else 0
            Alternative(i, hint.neighbor, (if (hint.strong) 3 else 0) + learned)
        }.sortedByDescending { it.priority }.take(4)
        return Evidence(prefix, alternatives).takeIf { alternatives.isNotEmpty() }
    }
    /** Only a confirmed explicit choice, differing by one observed neighbor, trains a pair. */
    fun observe(evidence: Evidence?, selected: String) {
        val e = evidence ?: return
        if (selected == e.prefix) {
            for (a in e.alternatives) {
                val key = pair(e.prefix[a.index], a.neighbor)
                counts[key] = (counts[key] - 1).coerceAtLeast(0)
            }
            return
        }
        if (selected.length != e.prefix.length) return
        val differences = selected.indices.filter { selected[it] != e.prefix[it] }
        val i = differences.singleOrNull() ?: return
        val a = e.alternatives.firstOrNull { it.index == i && selected[i].lowercaseChar() == it.neighbor } ?: return
        val key = pair(e.prefix[i], a.neighbor)
        counts[key] = (counts[key] + 1).coerceAtMost(4)
    }
    companion object {
        /** At most four exact dictionary lookups; no fuzzy scan or automatic evidence. */
        fun candidates(prefix: String, evidence: Evidence?, known: (String) -> Boolean,
                       protected: (String) -> Boolean): List<String> {
            if (evidence?.prefix != prefix || prefix.length !in 3..32 || protected(prefix)) return emptyList()
            return evidence.alternatives.take(4).filter { it.priority >= 2 && it.index in prefix.indices }
                .map { a -> prefix.replaceRange(a.index, a.index + 1,
                    (if (prefix[a.index].isUpperCase()) a.neighbor.uppercaseChar() else a.neighbor).toString()) }
                .filter(known).distinct().take(2)
        }
    }
}
