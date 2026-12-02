package com.alsistemas.uaiteclados

import android.content.Context
import kotlinx.coroutines.*

/** One ephemeral editor session. The panel never owns credentials or accesses InputConnection. */
internal class WritingSession(context: Context, private val editor: WritingEditor,
    private val allowed: () -> Boolean, private val changed: () -> Unit, private val edited: () -> Unit) {
    private val store = GeminiStore(context)
    private val client = GeminiClient()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null
    private var generation = 0L
    var open = false; private set
    var snapshot: WritingSnapshot? = null; private set
    var span: WritingSpan? = null; private set
    var sourceScope = WritingScope.SENTENCE; private set
    var command = WritingCommand.GRAMMAR; private set
    var language = "Inglês"; private set
    var custom = ""; private set
    var expanded = false; private set
    var consent = false; private set
    var busy = false; private set
    var result: String? = null; private set
    var message = ""; private set
    var configured = false; private set
    private var undo: WritingSnapshot? = null
    private var editing = false
    val applied get() = undo != null
    val original get() = snapshot?.let { s -> span?.let { s.text.substring(it.start,it.end) } }.orEmpty()
    val instruction get() = WritingRules.command(command, if (command == WritingCommand.CUSTOM) custom else language)
    fun start(customInstruction: String) {
        close(); open = true; custom = customInstruction.take(500)
        configured = allowed() && store.enabled()
        message = if (configured) "Confirme o uso experimental para visualizar o trecho." else "Ative e configure Gemini nos Ajustes."
        changed()
    }
    fun authorize() {
        if (!open || !configured || !allowed() || !store.enabled()) return
        consent = true; refreshSource()
    }
    fun refreshSource() {
        if (!open || !consent || busy || !allowed() || !store.enabled()) return
        snapshot = editor.capture(); undo = null; result = null
        sourceScope = if (snapshot?.selection?.let { it.start != it.end } == true) WritingScope.SELECTION else WritingScope.SENTENCE
        chooseScope(sourceScope)
    }
    fun chooseScope(value: WritingScope) {
        if (busy || applied || !consent) return
        sourceScope = value; span = snapshot?.let { WritingRules.span(it,value) }; result = null
        message = if (span == null) "Trecho indisponível, vazio ou longo demais. Selecione até 4.000 caracteres em um editor compatível." else "Confira o trecho e a operação antes de enviar."
        changed()
    }
    fun chooseCommand(value: WritingCommand) { if (!busy && !applied) { command = value; result = null; changed() } }
    fun chooseLanguage(value: String) { if (!busy && !applied && value in WritingRules.languages) { language = value; result = null; changed() } }
    fun toggleMore() { expanded = !expanded; changed() }
    fun selectionChanged(start: Int, end: Int) {
        val current = snapshot ?: return
        if (!open || editing || !consent) return
        val expected = undo ?: current
        if (start < 0 || end < 0 || expected.selection != WritingSpan(minOf(start,end),maxOf(start,end))) {
            // Android may deliver a delayed callback from our own edit.
            if (editor.capture() != expected) invalidate()
        }
    }
    private fun invalidate() {
        cancelInternal(); snapshot = null; span = null; result = null; undo = null
        message = "O texto ou a seleção mudou. Atualize o trecho antes de continuar."; changed()
    }
    fun submit() {
        val captured = snapshot ?: return; val selected = span ?: return; val operation = instruction ?: return
        if (!open || !consent || !configured || busy || applied || !allowed() || !store.enabled()) return
        if (editor.capture() != captured) { invalidate(); return }
        val text = captured.text.substring(selected.start,selected.end)
        val token = ++generation; busy = true; result = null; message = "Revisando com Gemini…"; changed()
        job = scope.launch {
            try {
                val config = withContext(Dispatchers.IO) { if (store.enabled()) store.read() else null }
                    ?: throw GeminiFailure(null,"Configure e ative Gemini nos Ajustes.")
                if (token != generation || !allowed() || !store.enabled() || editor.capture() != captured) { if (token == generation) invalidate(); return@launch }
                val output = withTimeout(60_000) { client.revise(config,operation,text) }
                if (token != generation) return@launch
                if (!allowed() || !store.enabled() || editor.capture() != captured) { invalidate(); return@launch }
                result = output; message = if (output == text) "Nenhuma alteração sugerida." else "Revise o resultado antes de substituir."
            } catch (_: TimeoutCancellationException) { if (token == generation) message = "Tempo limite atingido. Tente novamente." }
            catch (e: CancellationException) { throw e }
            catch (e: GeminiFailure) { if (token == generation) message = e.message.orEmpty() }
            catch (_: Exception) { if (token == generation) message = "Não foi possível concluir a revisão. Confira a configuração." }
            finally { if (token == generation) { busy = false; job = null; changed() } }
        }
    }
    fun cancel() { cancelInternal(); message = "Revisão cancelada. Nenhum texto foi substituído. A solicitação já recebida pelo Google pode consumir cota."; changed() }
    private fun cancelInternal() { generation++; job?.cancel(); job = null; busy = false }
    fun apply() {
        val current = snapshot ?: return; val target = span ?: return; val output = result ?: return
        if (!open || busy || applied || !allowed() || !store.enabled() || output == original) return
        if (editor.capture() != current) { invalidate(); return }
        editing = true
        val after = try { editor.replace(current,target,output) } finally { editing = false }
        edited()
        when (after) {
            is WritingEditResult.Confirmed -> { undo = after.snapshot; message = "Texto substituído. Desfazer disponível enquanto o editor permanecer igual." }
            WritingEditResult.Refused -> { invalidate(); message = "Edição recusada antes da substituição. Atualize o trecho." }
            WritingEditResult.Unconfirmed -> { invalidate(); message = "O editor não confirmou a alteração. Confira o texto no aplicativo; não repetiremos a operação." }
        }
        changed()
    }
    fun undo() {
        val expected = undo ?: return; val target = span ?: return; val output = result ?: return
        if (!open || !allowed() || editor.capture() != expected) { invalidate(); return }
        editing = true
        val restored = try { editor.replace(expected, WritingSpan(target.start,target.start + output.length), original, snapshot?.selection) } finally { editing = false }
        edited(); undo = null; snapshot = null; span = null; result = null
        message = if (restored is WritingEditResult.Confirmed) "Texto original restaurado. Atualize o trecho para uma nova revisão." else "O editor não confirmou a restauração. Confira o texto no aplicativo."
        changed()
    }
    fun close() {
        cancelInternal(); open = false; snapshot = null; span = null; result = null; undo = null; consent = false
        command = WritingCommand.GRAMMAR; language = "Inglês"; expanded = false; custom = ""; message = ""; configured = false
    }
    fun destroy() { close(); scope.cancel() }
}
