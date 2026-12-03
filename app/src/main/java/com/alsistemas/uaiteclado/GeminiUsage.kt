package com.alsistemas.uaiteclado

/** Counts returned by generateContent, never inferred from characters or output limits. */
internal data class GeminiTokenUsage(val total: Long?, val input: Long?, val output: Long?, val thoughts: Long?, val cachedInput: Long?)

internal data class GeminiUsageTotals(
    val epoch: Long = 0, val attempts: Long = 0, val measured: Long = 0,
    val reused: Long = 0, val total: Long = 0, val input: Long = 0,
    val output: Long = 0, val thoughts: Long = 0, val cachedInput: Long = 0
) {
    val unmeasured get() = (attempts - measured).coerceAtLeast(0)
    private fun add(a: Long, b: Long?): Long {
        val n = (b ?: 0L).coerceAtLeast(0)
        return a + n.coerceAtMost(Long.MAX_VALUE - a)
    }
    fun attempt() = copy(attempts = add(attempts, 1))
    fun reuse() = copy(reused = add(reused, 1))
    fun record(ticket: Long, usage: GeminiTokenUsage): GeminiUsageTotals {
        if (ticket != epoch) return this
        val known = usage.total != null && usage.total >= 0
        return copy(measured = if (known) add(measured, 1).coerceAtMost(attempts) else measured,
            total = add(total, usage.total), input = add(input, usage.input), output = add(output, usage.output),
            thoughts = add(thoughts, usage.thoughts), cachedInput = add(cachedInput, usage.cachedInput))
    }
    fun reset() = GeminiUsageTotals(epoch = if (epoch == Long.MAX_VALUE) 0 else epoch + 1)
}
