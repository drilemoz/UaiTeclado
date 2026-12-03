package alsistemas.uaiteclado

import java.util.ArrayDeque
import java.util.concurrent.Executor
import java.util.concurrent.RejectedExecutionException
import org.junit.Assert.*
import org.junit.Test

class ImeConcurrencyTest {
    @Test fun gateRejectsNewWorkAndSkipsQueuedWorkAfterClose() {
        val queue = ArrayDeque<Runnable>()
        val gate = ImeCallbackGate { queue.add(it) }
        var calls = 0
        assertTrue(gate.post { calls++ })
        queue.removeFirst().run()
        assertEquals(1, calls)
        assertTrue(gate.post { calls++ })
        gate.close()
        assertFalse(gate.post { calls++ })
        queue.removeFirst().run()
        assertEquals(1, calls)
    }

    @Test fun gatePropagatesRejectedEnqueue() {
        val gate = ImeCallbackGate { false }
        assertFalse(gate.post { error("unexpected callback") })
    }

    @Test fun workerRecoversWhenExecutorRejectsFirstJob() {
        var reject = true
        val executor = Executor { if (reject) throw RejectedExecutionException() else it.run() }
        val shown = mutableListOf<Int>()
        val worker = LatestSuggestionWorker<Int, Int>(executor, { it() }, { it })
        worker.submit(1) { shown.add(it) }
        reject = false
        worker.submit(2) { shown.add(it) }
        assertEquals(listOf(2), shown)
    }

    @Test fun workerRecoversWhenUiRejectsFirstDelivery() {
        var reject = true
        val shown = mutableListOf<Int>()
        val worker = LatestSuggestionWorker<Int, Int>(Executor { it.run() },
            { if (reject) throw RejectedExecutionException() else it() }, { it })
        worker.submit(1) { shown.add(it) }
        reject = false
        worker.submit(2) { shown.add(it) }
        assertEquals(listOf(2), shown)
    }

    @Test fun closedWorkerDoesNotRestartAfterRejectedJob() {
        var launches = 0
        val worker = LatestSuggestionWorker<Int, Int>(Executor { launches++; throw RejectedExecutionException() }, { it() }, { it })
        worker.submit(1) { error("unexpected result") }
        worker.close()
        worker.submit(2) { error("unexpected result") }
        assertEquals(1, launches)
    }
}
