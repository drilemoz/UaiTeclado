package com.alsistemas.uaiteclado

import android.content.Context
import android.content.SharedPreferences

/** Settings and IME share one process. Persist aggregate numbers only; no text, key or model history. */
internal class GeminiUsageStore(context: Context) {
    val preferences: SharedPreferences = context.applicationContext.getSharedPreferences("gemini_usage", Context.MODE_PRIVATE)
    companion object { private val lock = Any() }
    private fun read() = with(preferences) {
        fun number(key: String) = getLong(key, 0).coerceAtLeast(0)
        GeminiUsageTotals(number("epoch"), number("attempts"), number("measured"), number("reused"),
            number("total"), number("input"), number("output"), number("thoughts"), number("cachedInput"))
    }
    private fun write(value: GeminiUsageTotals) {
        preferences.edit().putLong("epoch", value.epoch).putLong("attempts", value.attempts)
            .putLong("measured", value.measured).putLong("reused", value.reused).putLong("total", value.total)
            .putLong("input", value.input).putLong("output", value.output).putLong("thoughts", value.thoughts)
            .putLong("cachedInput", value.cachedInput).apply()
    }
    fun snapshot() = synchronized(lock) { read() }
    fun begin(): Long = synchronized(lock) { val next = read().attempt(); write(next); next.epoch }
    fun record(ticket: Long, usage: GeminiTokenUsage) = synchronized(lock) {
        val current = read(); val next = current.record(ticket, usage); if (next != current) write(next)
    }
    fun reuse() = synchronized(lock) { write(read().reuse()) }
    fun reset() = synchronized(lock) { write(read().reset()) }
}
