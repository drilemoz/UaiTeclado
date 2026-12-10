package alsistemas.uaiteclado

import kotlin.math.abs

/** Coordinates are normalized against the actual tapped cell, then discarded. */
internal object TouchGeometry {
    data class Center(val letter: Char, val x: Float, val y: Float)
    data class Hint(val neighbor: Char, val strong: Boolean)
    fun nearEdge(x: Float, y: Float, sensitivity: Int = 50): Boolean = x.isFinite() && y.isFinite() &&
        x in -0.25f..1.25f && y in -0.25f..1.25f && (abs(x - .5f) >= TypingTouchPolicy.edgeThreshold(sensitivity) || abs(y - .5f) >= TypingTouchPolicy.edgeThreshold(sensitivity))

    /** Reusable streaming selection: no list or Center allocation on each edge tap. */
    class Selector {
        private var letter = ' '
        private var x = 0f
        private var y = 0f
        private var enabled = false
        private var sensitivity = 50
        private var best = ' '
        private var distance = Float.POSITIVE_INFINITY
        fun begin(letter: Char, x: Float, y: Float, sensitivity: Int = 50) {
            this.letter = letter; this.x = x; this.y = y; this.sensitivity = sensitivity
            enabled = nearEdge(x, y, sensitivity); best = ' '; distance = Float.POSITIVE_INFINITY
        }
        fun consider(other: Char, cx: Float, cy: Float) {
            if (!enabled || other == letter || other !in 'a'..'z') return
            if (abs(cx - .5f) > 1.25f || abs(cy - .5f) > 1.25f) return
            val dx = x - cx; val dy = y - cy
            val d = dx * dx + dy * dy
            if (d < distance) { best = other; distance = d }
        }
        fun finish(): Hint? {
            val own = (x - .5f) * (x - .5f) + (y - .5f) * (y - .5f)
            val result = if (enabled && best != ' ' && distance <= .85f && distance - own <= .55f)
                Hint(best, distance - own <= TypingTouchPolicy.strongDifference(sensitivity)) else null
            // Never retain the coordinates between taps.
            begin(' ', 0f, 0f); enabled = false
            return result
        }
    }
    fun hint(letter: Char, x: Float, y: Float, centers: List<Center>): Hint? = Selector().run {
        begin(letter, x, y)
        for (center in centers) consider(center.letter, center.x, center.y)
        finish()
    }
}

/** Main-thread model. Only bounded letter-pair counts may be persisted; never coordinates or words. */
internal class AdaptiveTouch {
    data class Tap(val letter: Char, val hint: TouchGeometry.Hint?)
    data class Alternative(val index: Int, val neighbor: Char, val priority: Int, val strong: Boolean = false)
    data class Evidence(val prefix: String, val alternatives: List<Alternative>)
    private val taps = ArrayList<Tap>(32)
    private val counts = IntArray(26 * 26)
    private var end = -1
    var revision = 0L; private set

    fun clearWord() { if (taps.isNotEmpty()) revision++; taps.clear(); end = -1 }
    fun reset() { clearWord(); counts.fill(0) }
    /** Strict versioned profile: only letter pairs and counts, no words or geometry. */
    fun encode(): String = buildString {
        append("UAI-TOUCH-1\n")
        counts.forEachIndexed { index, count ->
            if (count > 0) append(('a'.code + index / 26).toChar()).append(('a'.code + index % 26).toChar())
                .append('\t').append(count).append('\n')
        }
    }
    fun restore(data: String): Boolean {
        reset()
        if (data.isEmpty()) return true
        if (data.length > 3400 || !data.startsWith("UAI-TOUCH-1\n") || !data.endsWith('\n')) return false
        val restored = IntArray(counts.size)
        for (line in data.removePrefix("UAI-TOUCH-1\n").dropLast(1).split('\n')) {
            if (data == "UAI-TOUCH-1\n") break
            if (line.length != 4 || line[0] !in 'a'..'z' || line[1] !in 'a'..'z' || line[0] == line[1] ||
                line[2] != '\t' || line[3] !in '1'..'4') return false
            val key = pair(line[0], line[1])
            if (restored[key] != 0) return false
            restored[key] = line[3].digitToInt()
        }
        restored.copyInto(counts)
        return true
    }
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
            Alternative(i, hint.neighbor, (if (hint.strong) 3 else 0) + learned, hint.strong)
        }.sortedByDescending { it.priority }.take(4)
        return Evidence(prefix, alternatives).takeIf { alternatives.isNotEmpty() }
    }
    /** Only a confirmed explicit choice, differing by one observed neighbor, trains a pair. */
    fun observe(evidence: Evidence?, selected: String): Boolean {
        val e = evidence ?: return false
        if (e.prefix.length !in 3..32 || e.prefix.any { it.lowercaseChar() !in 'a'..'z' }) return false
        val alternatives = e.alternatives.take(4).filter { it.index in e.prefix.indices &&
            it.neighbor in 'a'..'z' && it.neighbor != e.prefix[it.index].lowercaseChar() }
        if (selected == e.prefix) {
            var changed = false
            for (key in alternatives.map { pair(e.prefix[it.index], it.neighbor) }.distinct()) {
                if (counts[key] > 0) { counts[key]--; changed = true }
            }
            return changed
        }
        if (selected.length != e.prefix.length) return false
        val differences = selected.indices.filter { selected[it] != e.prefix[it] }
        val i = differences.singleOrNull() ?: return false
        val a = alternatives.firstOrNull { it.index == i && selected[i].lowercaseChar() == it.neighbor } ?: return false
        val key = pair(e.prefix[i], a.neighbor)
        if (counts[key] >= 4) return false
        counts[key]++
        return true
    }
    companion object {
        const val PERSIST = "touch_profile_enabled"
        const val PROFILE = "touch_profile_counts"
        const val CLEARED = "touch_profile_cleared"
        /** Unique, strong geometric alternative; ordinary spelling rules still take precedence. */
        fun uniqueStrongCandidate(prefix: String, evidence: Evidence?, known: (String) -> Boolean,
                                  protected: (String) -> Boolean): String? {
            if (prefix.length !in 5..20 || prefix.any { it !in 'a'..'z' } || evidence?.prefix != prefix || protected(prefix)) return null
            val alternatives = evidence.alternatives.take(4).filter { it.index in prefix.indices && it.neighbor in 'a'..'z' && it.neighbor != prefix[it.index] }
            val candidates = alternatives.groupBy { prefix.replaceRange(it.index, it.index + 1, it.neighbor.toString()) }
            val winner = candidates.keys.filter(known).singleOrNull() ?: return null
            return winner.takeIf { candidates[winner]?.any { it.strong } == true }
        }
        /** At most four exact dictionary lookups; no fuzzy scan for manual alternatives. */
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
