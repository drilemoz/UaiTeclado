package com.alsistemas.uaiteclados

/** Synthetic JVM microbenchmark, not an Android latency or heap measurement. */
fun main() {
    val roots = listOf("ab", "ac", "ba", "be", "bi", "ca", "co", "de", "fa", "fi", "ga", "gu", "le", "ma", "pa", "pe", "po", "re", "sa", "te", "va", "ve", "vi", "zu", "ág", "cé", "pá", "pr", "tr", "es")
    val f = PersonalFrequency()
    for (root in roots) for (i in 0..9) repeat(i + 3) { f.observe(root + "termo" + ('a' + i)) { true } }
    check(f.size == 300)
    val data = f.encode()
    val cases = roots.flatMap { root -> listOf(root, root + "t", root.replaceFirstChar(Char::uppercaseChar)) }.map { p ->
        KeyboardLogic.SuggestionContext(p, emptyList()) to listOf(p, p + "x", p + "y")
    }
    fun batch(index: PersonalFrequency.Index, repetitions: Int): Int {
        var hash = 1
        repeat(repetitions) { for ((ctx, base) in cases) hash = 31 * hash + index.rank(ctx, base, emptyList()).hashCode() }
        return hash
    }
    val index = f.index()
    println("digest=" + batch(index, 1))
    repeat(4) { batch(index, 30) }
    val warm = List(7) {
        val start = System.nanoTime(); val hash = batch(index, 100)
        check(hash != 0); (System.nanoTime() - start) / (cases.size * 100.0)
    }.sorted()
    // Include creation and first use after a new snapshot; 5 queries per snapshot.
    fun fresh(): Int {
        var hash = 1
        repeat(150) { i ->
            val new = PersonalFrequency().apply { restore(data) }.index()
            for (j in 0..4) {
                val (ctx, base) = cases[(i + j) % cases.size]
                hash = 31 * hash + new.rank(ctx, base, emptyList()).hashCode()
            }
        }
        return hash
    }
    repeat(3) { fresh() }
    val cold = List(7) {
        val start = System.nanoTime(); check(fresh() != 0); (System.nanoTime() - start) / 150.0
    }.sorted()
    println("warm median ns/query=${warm[3]}; fresh median ns/snapshot+5 queries=${cold[3]}")
    val saturated = PersonalFrequency(); repeat(100) { saturated.observe("palavra") { true } }
    println("writes requested for 100 repeated saturated observations=" + (1..100).count { saturated.observe("palavra") { true } })
}
