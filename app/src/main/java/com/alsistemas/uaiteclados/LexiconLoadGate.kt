package com.alsistemas.uaiteclados

/** Serialize background loads and keep a successful result for this process.
 * Failed or incomplete loads may be retried. Never call from the UI thread. */
internal class LexiconLoadGate {
    private var loadedCount = 0
    @Synchronized fun ensure(load: () -> Int): Int {
        if (loadedCount > 0) return loadedCount
        val count = load()
        if (count > 0) loadedCount = count
        return count
    }
}
