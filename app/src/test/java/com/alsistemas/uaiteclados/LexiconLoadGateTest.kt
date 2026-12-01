package com.alsistemas.uaiteclados

import org.junit.Assert.*
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class LexiconLoadGateTest {
    @Test fun successIsReusedAndFailureCanRetry() {
        val gate = LexiconLoadGate(); var calls = 0
        assertEquals(0, gate.ensure { calls++; 0 })
        assertEquals(100, gate.ensure { calls++; 100 })
        assertEquals(100, gate.ensure { calls++; 200 }); assertEquals(2, calls)
    }
    @Test fun concurrentServicesLoadDictionaryOnlyOnce() {
        val gate = LexiconLoadGate(); val calls = AtomicInteger(); val start = CountDownLatch(1)
        val pool = Executors.newFixedThreadPool(4)
        try {
            val futures = (1..16).map { pool.submit<Int> {
                start.await(); gate.ensure { calls.incrementAndGet(); 100 }
            } }
            start.countDown()
            futures.forEach { assertEquals(100, it.get(5, TimeUnit.SECONDS)) }
            assertEquals(1, calls.get())
        } finally { pool.shutdownNow() }
    }
}
