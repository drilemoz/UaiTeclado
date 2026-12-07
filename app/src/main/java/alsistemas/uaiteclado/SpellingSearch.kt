package alsistemas.uaiteclado

import alsistemas.uaiteclado.LexiconIndex.Entry
import alsistemas.uaiteclado.LexiconIndex.lowerBound
import alsistemas.uaiteclado.WordForms.fold
import alsistemas.uaiteclado.SuggestionRanking.Correction
import alsistemas.uaiteclado.SuggestionRanking.offerCorrection

internal object SpellingSearch {
    const val MAX_EDIT_LENGTH = 20
    private const val ALPHABET = "abcdefghijklmnopqrstuvwxyz"

    // Approximate physical QWERTY positions (in half-key units), matching the
    // staggered rows of the IME. No touch coordinates or typing history retained.
    private val neighborCosts: Array<IntArray> = run {
        val x = IntArray(26)
        val y = IntArray(26)
        val offsets = intArrayOf(0, 1, 3)
        KeyboardLogic.letters.forEachIndexed { row, line -> line.forEachIndexed { col, c ->
            x[c - 'a'] = col * 2 + offsets[row]
            y[c - 'a'] = row
        } }
        Array(26) { a -> IntArray(26) { b ->
            if (a == b || (kotlin.math.abs(y[a] - y[b]) <= 1 &&
                    kotlin.math.abs(x[a] - x[b]) <= 2)) 0 else 2
        } }
    }
    fun substitutionPenalty(typed: Char, expected: Char): Int =
        if (typed in 'a'..'z' && expected in 'a'..'z') neighborCosts[typed - 'a'][expected - 'a'] else 2

    // Repeated-key evidence changes ranking, not the candidate set.
    private fun repeatedAt(word: String, index: Int): Boolean =
        word.getOrNull(index - 1) == word[index] || word.getOrNull(index + 1) == word[index]

    // One edit: rank by frequency, geometry and repeated-key evidence.
    fun nearbyWords(dictionary: List<Entry>, normalized: String, limit: Int,
        accept: (Entry, Int) -> Boolean = { _, _ -> true }): List<String> {
        if (limit <= 0 || normalized.length !in 4..MAX_EDIT_LENGTH ||
            normalized.any { it !in 'a'..'z' }) return emptyList()
        val best = ArrayList<Correction>(limit)
        fun probe(candidate: String, penalty: Int) {
            if (candidate == normalized) return
            var i = lowerBound(dictionary, candidate)
            while (i < dictionary.size && dictionary[i].folded == candidate) {
                val entry = dictionary[i++]
                if (accept(entry, penalty)) offerCorrection(best, entry, penalty, limit)
            }
        }
        for (i in normalized.indices) {
            SuggestionCancellation.checkpoint()
            val left = normalized.substring(0, i)
            val right = normalized.substring(i + 1)
            if (i == 0 || normalized[i] != normalized[i - 1]) probe(left + right, if (repeatedAt(normalized, i)) 0 else 1)
            if (i + 1 < normalized.length && normalized[i] != normalized[i + 1]) {
                probe(left + normalized[i + 1] + normalized[i] + normalized.substring(i + 2), 0)
            }
            for (c in ALPHABET) if (c != normalized[i]) probe(left + c + right, substitutionPenalty(normalized[i], c))
        }
        for (i in 0..normalized.length) {
            SuggestionCancellation.checkpoint()
            val left = normalized.substring(0, i)
            val right = normalized.substring(i)
            for (c in ALPHABET) if (i == 0 || c != normalized[i - 1]) probe(left + c + right, if (normalized.getOrNull(i) == c) 0 else 1)
        }
        return best.map { it.entry.word }
    }

    // Shared costs for the two-edit trie and the accelerator verifier.
    private fun deletionPenalty(typed: String, index: Int): Int =
        if (repeatedAt(typed, index)) 0 else 1
    private fun insertionPenalty(typed: String, consumed: Int, c: Char, previous: Char): Int =
        if (previous == c || typed.getOrNull(consumed) == c) 0 else 1

    // Two edits: traverse the implicit trie. Encode distance and geometry in
    // one integer, so the primary edit-distance limit remains unchanged.
    private const val MAX_TWO_EDIT_LENGTH = 16
    private const val TWO_EDIT_NODE_BUDGET = 12000
    private const val EDIT_UNIT = 128 // larger than any accumulated penalty at these lengths
    fun twoEditWords(dictionary: List<Entry>, normalized: String, limit: Int, excluded: Set<String>,
        seeds: List<Correction> = emptyList()): List<String> {
        if (limit <= 0 || normalized.length !in 6..MAX_TWO_EDIT_LENGTH ||
            normalized.any { it !in 'a'..'z' }) return emptyList()
        val length = normalized.length
        val maxDepth = length + 2
        val rows = Array(maxDepth + 1) { IntArray(length + 1) }
        for (j in 1..length) rows[0][j] = rows[0][j - 1] + EDIT_UNIT + deletionPenalty(normalized, j - 1)
        val best = ArrayList<Correction>(limit)
        val excludedForms = excluded.mapTo(HashSet()) { fold(it) }
        for (seed in seeds) if (seed.entry.folded !in excludedForms) {
            offerCorrection(best, seed.entry, seed.penalty, limit)
        }
        var visited = 0
        fun visit(start: Int, end: Int, depth: Int, previousChar: Char) {
            var i = start
            val terminalCost = rows[depth][length]
            while (i < end && dictionary[i].folded.length == depth) {
                if (terminalCost / EDIT_UNIT == 2 && dictionary[i].folded !in excludedForms) {
                    offerCorrection(best, dictionary[i], terminalCost % EDIT_UNIT, limit)
                }
                i++
            }
            if (depth >= maxDepth) return
            while (i < end && visited < TWO_EDIT_NODE_BUDGET) {
                val c = dictionary[i].folded[depth]
                var low = i + 1
                var high = end
                while (low < high) {
                    val mid = (low + high) ushr 1
                    if (dictionary[mid].folded[depth] <= c) low = mid + 1 else high = mid
                }
                val next = low
                visited++
                if ((visited and 63) == 0) SuggestionCancellation.checkpoint()
                val row = rows[depth + 1]
                val prev = rows[depth]
                row[0] = prev[0] + EDIT_UNIT + insertionPenalty(normalized, 0, c, previousChar)
                var minimum = row[0]
                for (j in 1..length) {
                    val typed = normalized[j - 1]
                    val substitution = if (c == typed) 0 else EDIT_UNIT + substitutionPenalty(typed, c)
                    var cost = minOf(prev[j] + EDIT_UNIT + insertionPenalty(normalized, j, c, previousChar),
                        row[j - 1] + EDIT_UNIT + deletionPenalty(normalized, j - 1), prev[j - 1] + substitution)
                    if (depth > 0 && j > 1 && c == normalized[j - 2] && previousChar == typed) {
                        cost = minOf(cost, rows[depth - 1][j - 2] + EDIT_UNIT)
                    }
                    row[j] = cost
                    minimum = minOf(minimum, cost)
                }
                if (minimum / EDIT_UNIT <= 2) visit(i, next, depth + 1, c)
                i = next
            }
        }
        visit(0, dictionary.size, 0, '\u0000')
        return best.map { it.entry.word }
    }

    /** A query-local verifier: three reusable rows rather than a matrix per candidate. */
    class TwoEditVerifier(private val typed: String) {
        private val rows = Array(3) { IntArray(typed.length + 1) }
        fun penalty(candidate: String): Int? {
            if (kotlin.math.abs(candidate.length - typed.length) > 2) return null
            rows[0][0] = 0
            for (j in 1..typed.length) rows[0][j] = rows[0][j - 1] + EDIT_UNIT + deletionPenalty(typed, j - 1)
            for (i in 1..candidate.length) {
                val row = rows[i % 3]
                val prev = rows[(i - 1) % 3]
                val c = candidate[i - 1]
                val previous = candidate.getOrNull(i - 2) ?: '\u0000'
                row[0] = prev[0] + EDIT_UNIT + insertionPenalty(typed, 0, c, previous)
                for (j in 1..typed.length) {
                    val t = typed[j - 1]
                    val sub = if (c == t) 0 else EDIT_UNIT + substitutionPenalty(t, c)
                    var cost = minOf(prev[j] + EDIT_UNIT + insertionPenalty(typed, j, c, previous),
                        row[j - 1] + EDIT_UNIT + deletionPenalty(typed, j - 1), prev[j - 1] + sub)
                    if (i > 1 && j > 1 && c == typed[j - 2] && candidate[i - 2] == t) {
                        cost = minOf(cost, rows[(i - 2) % 3][j - 2] + EDIT_UNIT)
                    }
                    row[j] = cost
                }
            }
            val cost = rows[candidate.length % 3][typed.length]
            return if (cost / EDIT_UNIT == 2) cost % EDIT_UNIT else null
        }
    }

    fun oneCloseEdit(a: String, b: String): Boolean {
        if (a == b || a.any { it !in 'a'..'z' } || b.any { it !in 'a'..'z' }) return false
        if (a.length == b.length) {
            var first = -1
            var second = -1
            for (i in a.indices) if (a[i] != b[i]) {
                if (first < 0) first = i
                else if (second < 0) second = i
                else return false
            }
            return first >= 0 && if (second < 0) substitutionPenalty(a[first], b[first]) == 0
                else second == first + 1 && a[first] == b[second] && a[second] == b[first]
        }
        if (kotlin.math.abs(a.length - b.length) != 1) return false
        val longer = if (a.length > b.length) a else b
        val shorter = if (a.length > b.length) b else a
        // Skip the first mismatch, then compare the suffix in place. Equivalent
        // to removing each possible character, without allocating substrings.
        var i = 0
        while (i < shorter.length && longer[i] == shorter[i]) i++
        while (i < shorter.length) {
            if (longer[i + 1] != shorter[i]) return false
            i++
        }
        return true
    }
}
