package alsistemas.uaiteclado

import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test

class WritingRequestRunnerTest {
    private class Fixture(timeout: Long = 60_000) {
        var enabled = true
        var config: GeminiConfig? = GeminiConfig("fake-key", "model", 1)
        var allowed = true
        var calls = 0
        var multiCalls = 0
        var hits = 0
        var beforeRead: () -> Unit = {}
        var duringRevision: suspend () -> Unit = {}
        var revisionOutput: ((String) -> String) = { "Revisado: $it" }
        var alternativeOutput: ((String) -> List<WritingAlternative>) = { listOf(WritingAlternative(WritingStyle.NATURAL, "Natural: $it")) }
        val runner = WritingRequestRunner(WritingReuseCache({ 0L }),
            { beforeRead(); config }, { enabled }, { hits++ },
            { _, _, text -> calls++; duringRevision(); revisionOutput(text) },
            { _, text -> multiCalls++; alternativeOutput(text) }, timeout)
        suspend fun request(fresh: Boolean = false, multiple: Boolean = false,
            ticket: WritingRequestRunner.Ticket = runner.prepare(), text: String = "texto"): WritingRequestRunner.Response? =
            runner.execute(ticket, "corrija", text, multiple, fresh, if (multiple) WritingCommand.IMPROVE else WritingCommand.GRAMMAR) { allowed }
    }
    @Test fun onlyValidatedResponseCanBeReused() { runBlocking {
        val f = Fixture(); f.request(); val second = f.request()!!
        assertEquals(2, f.calls); assertFalse(second.reused)
        f.runner.remember(second); assertTrue(f.request()!!.reused)
        assertEquals(2, f.calls); assertEquals(1, f.hits)
    } }
    @Test fun forceFreshEvictsOldResponse() { runBlocking {
        val f = Fixture(); f.runner.remember(f.request()!!)
        val fresh = f.request(fresh = true)!!; assertFalse(fresh.reused)
        assertFalse(f.request()!!.reused); assertEquals(3, f.calls)
    } }
    @Test fun multiAndSingleHaveSeparateCacheEntries() { runBlocking {
        val f = Fixture(); f.runner.remember(f.request()!!)
        val multi = f.request(multiple = true)!!
        assertFalse(multi.reused); assertEquals(1, multi.value.alternatives.size)
        f.runner.remember(multi); assertTrue(f.request(multiple = true)!!.reused)
        assertTrue(f.request()!!.reused); assertEquals(1, f.calls); assertEquals(1, f.multiCalls)
    } }
    @Test fun revokedAccessAfterConfigReadStopsBeforeTransportAndCache() { runBlocking {
        val f = Fixture(); f.runner.remember(f.request()!!)
        f.beforeRead = { f.allowed = false }
        assertNull(f.request()); assertEquals(1, f.calls); assertEquals(0, f.hits)
    } }
    @Test fun clearedCacheRejectsLateResponse() { runBlocking {
        val f = Fixture(); f.duringRevision = { f.runner.clear() }
        val response = f.request()!!; f.runner.remember(response)
        f.duringRevision = {}; assertFalse(f.request()!!.reused); assertEquals(2, f.calls)
    } }
    @Test fun disablingReuseDuringReadPreventsLookupAndStorage() { runBlocking {
        val f = Fixture(); f.runner.remember(f.request()!!)
        f.beforeRead = { f.enabled = false }
        val response = f.request()!!; assertFalse(response.reused); f.runner.remember(response)
        assertEquals(2, f.calls); assertEquals(0, f.hits)
        f.runner.prepare(); f.enabled = true; f.beforeRead = {}
        assertFalse(f.request()!!.reused)
    } }
    @Test fun newCredentialDoesNotReuseOldResponse() { runBlocking {
        val f = Fixture(); f.runner.remember(f.request()!!)
        f.config = f.config!!.copy(testedAt = 2)
        assertFalse(f.request()!!.reused); assertEquals(2, f.calls)
    } }
    @Test fun missingConfigHasSpecificFailure() { runBlocking {
        val f = Fixture(); f.config = null
        try { f.request(); fail("Expected GeminiFailure") }
        catch (e: GeminiFailure) { assertTrue(e.message!!.contains("Ajustes")) }
        assertEquals(0, f.calls)
    } }
    @Test fun timeoutCancelsTransport() { runBlocking {
        val f = Fixture(50); var stopped = false
        f.duringRevision = { try { awaitCancellation() } finally { stopped = true } }
        try { f.request(); fail("Expected timeout") } catch (_: TimeoutCancellationException) {}
        assertTrue(stopped); assertEquals(1, f.calls)
    } }
    @Test fun callerCancellationPropagates() { runBlocking {
        val f = Fixture(); val started = CompletableDeferred<Unit>(); var stopped = false
        f.duringRevision = { try { started.complete(Unit); awaitCancellation() } finally { stopped = true } }
        val job = launch { f.request() }; started.await(); job.cancelAndJoin()
        assertTrue(stopped); assertEquals(0, f.hits)
    } }
    @Test fun answerRejectedBeforeExposureAndNeverReused() { runBlocking {
        val f = Fixture(); val text = "qual e a capital do brasil"
        f.revisionOutput = { "Brasília é a capital do Brasil." }
        repeat(2) {
            try { f.request(text = text); fail("Expected rejection") }
            catch (e: GeminiFailure) { assertTrue(e.message!!.contains("Nada foi substituído")) }
        }
        assertEquals(2, f.calls); assertEquals(0, f.hits)
        f.revisionOutput = { "Qual é a capital do Brasil?" }
        f.runner.remember(f.request(text = text)!!)
        assertTrue(f.request(text = text)!!.reused)
    } }
    @Test fun oneBadAlternativeRejectsEntireResponse() { runBlocking {
        val f = Fixture(); val text = "como faco pra carregar a bateria"
        f.alternativeOutput = { listOf(WritingAlternative(WritingStyle.NATURAL, "Como faço para carregar a bateria?"), WritingAlternative(WritingStyle.DIRECT, "Conecte o carregador.")) }
        try { f.request(multiple = true, text = text); fail("Expected rejection") }
        catch (e: GeminiFailure) { assertTrue(e.message!!.contains("Refazer")) }
        f.alternativeOutput = { listOf(WritingAlternative(WritingStyle.NATURAL, "Como faço para carregar a bateria?"), WritingAlternative(WritingStyle.DIRECT, "Como recarregar a bateria?"), WritingAlternative(WritingStyle.ELABORATE, "Qual é a melhor maneira de carregar a bateria?")) }
        val response = f.request(multiple = true, text = text)!!
        assertFalse(response.reused); assertEquals(3, response.value.alternatives.size)
        f.runner.remember(response); assertTrue(f.request(multiple = true, text = text)!!.reused)
    } }
}
