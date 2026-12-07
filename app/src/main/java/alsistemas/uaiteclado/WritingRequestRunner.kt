package alsistemas.uaiteclado

import kotlinx.coroutines.withTimeout

/** Runs on the caller's main-thread coroutine; transport/config loading own their I/O. No editor access. */
internal class WritingRequestRunner(
    private val cache: WritingReuseCache,
    private val readConfig: suspend () -> GeminiConfig?,
    private val reuseEnabled: () -> Boolean,
    private val recordReuse: () -> Unit,
    private val revise: suspend (GeminiConfig, String, String) -> String,
    private val alternatives: suspend (GeminiConfig, String) -> List<WritingAlternative>,
    private val timeoutMs: Long = 60_000
) {
    internal data class Ticket(val enabled: Boolean, val epoch: Long)
    internal class Response(val value: CachedWriting, val reused: Boolean, internal val key: String?, internal val ticket: Ticket) {
        override fun toString() = "WritingRequestRunner.Response([redacted], reused=$reused)"
    }
    fun clear() = cache.clear()
    fun prepare(): Ticket {
        val enabled = reuseEnabled()
        if (!enabled) clear()
        return Ticket(enabled, cache.ticket())
    }
    suspend fun execute(ticket: Ticket, instruction: String, text: String, multiple: Boolean,
        forceFresh: Boolean, command: WritingCommand, stillAllowed: () -> Boolean): Response? {
        val config = readConfig() ?: throw GeminiFailure(null, "Configure e ative Gemini nos Ajustes.")
        // Recheck after credential I/O, before accessing cache or sending text.
        if (!stillAllowed()) return null
        val key = if (ticket.enabled && ticket.epoch == cache.ticket() && reuseEnabled())
            GeminiEconomy.key(config.key, config.model, config.testedAt,
                if (multiple) WritingAlternatives.INSTRUCTION else instruction, text, multiple) else null
        if (forceFresh && key != null) cache.remove(key)
        val cached = if (!forceFresh && key != null) cache.getIfCurrent(ticket.epoch, key) else null
        val value = cached ?: withTimeout(timeoutMs) {
            if (multiple) {
                val choices = alternatives(config, text)
                CachedWriting(choices.firstOrNull()?.text ?: throw GeminiFailure(null, "Nenhuma alternativa válida. Toque em Refazer."), choices)
            } else CachedWriting(revise(config, instruction, text), emptyList())
        }
        if (!WritingIntentGuard.accepts(command, text, value.output) ||
            value.alternatives.any { !WritingIntentGuard.accepts(command, text, it.text) }) {
            if (key != null) cache.remove(key)
            throw GeminiFailure(null, "O Gemini parece ter respondido ou alterado a intenção do texto. Nada foi substituído. Toque em Refazer.")
        }
        if (cached != null) runCatching { recordReuse() }
        return Response(value, cached != null, key, ticket)
    }
    /** Caller must first validate the editor snapshot and every returned alternative. */
    fun remember(response: Response) {
        if (response.reused || !reuseEnabled()) return
        val key = response.key ?: return
        cache.putIfCurrent(response.ticket.epoch, key, response.value)
    }
}
