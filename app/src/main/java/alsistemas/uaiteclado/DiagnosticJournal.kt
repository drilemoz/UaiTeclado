package alsistemas.uaiteclado

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Fixed vocabulary: never accept editor text, arguments or application identifiers. */
internal enum class DiagnosticEvent {
    PROCESS_STARTED, SERVICE_CREATE_ENTER, SERVICE_CREATE_DONE,
    START_INPUT_ENTER, START_INPUT_DONE, ROOT_CREATE_ENTER, ROOT_CREATE_DONE,
    START_VIEW_ENTER, START_VIEW_DONE, INITIAL_RENDER_ENTER, INITIAL_RENDER_DONE,
    WINDOW_SHOWN_ENTER, WINDOW_SHOWN_DONE, WINDOW_HIDDEN, FINISH_VIEW, FINISH_INPUT,
    SERVICE_DESTROY_ENTER, SERVICE_DESTROY_DONE, RENDER_FAILURE,
    LEXICON_BUNDLED_FAILURE, LEXICON_FREQUENCY_FAILURE, UNCAUGHT_EXCEPTION
}

internal fun diagnosticTime(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS Z", Locale.ROOT).format(Date(timestamp))

/** Deliberately omits Throwable.message, suppressed messages and raw OS traces. */
internal fun diagnosticStack(error: Throwable): String = buildString {
    var current: Throwable? = error
    val visited = java.util.Collections.newSetFromMap(java.util.IdentityHashMap<Throwable, Boolean>())
    repeat(4) { index ->
        val cause = current ?: return@buildString
        if (!visited.add(cause)) return@buildString
        if (index > 0) append("Causa: ")
        append(cause.javaClass.name).append('\n')
        cause.stackTrace.take(32).forEach { frame ->
            append("  at ").append(frame.className).append('.').append(frame.methodName)
            append(':').append(frame.lineNumber).append('\n')
        }
        current = cause.cause
    }
}.take(16_000)

/** Two bounded generations per stream; no key events, networking or external storage. */
internal class DiagnosticJournal(private val directory: File, private val limit: Int = 48 * 1024) {
    init { require(limit >= 1024) }
    private val events = File(directory, "lifecycle.txt")
    private val errors = File(directory, "errors.txt")
    private fun previous(file: File) = File(directory, file.name + ".previous")

    @Synchronized fun event(header: String) = append(events, header)
    @Synchronized fun failure(header: String, error: Throwable) = append(errors, "$header\n${diagnosticStack(error)}")

    private fun append(file: File, value: String) {
        if (!directory.isDirectory && !directory.mkdirs()) throw java.io.IOException("diagnostic directory")
        // Stack traces are already capped. Also bound the UTF-8 bytes of each entry.
        val entry = (value.take((limit - 1) / 4) + "\n").toByteArray(Charsets.UTF_8)
        if (file.length() + entry.size > limit) {
            val old = previous(file)
            if (old.exists() && !old.delete()) throw java.io.IOException("diagnostic rotation")
            if (file.exists() && !file.renameTo(old)) throw java.io.IOException("diagnostic rotation")
        }
        file.appendBytes(entry)
    }

    private fun read(file: File): String = listOf(previous(file), file).joinToString("") {
        if (it.isFile) it.inputStream().use { stream ->
            val buffer = ByteArray(limit)
            var used = 0
            while (used < buffer.size) {
                val n = stream.read(buffer, used, buffer.size - used)
                if (n <= 0) break
                used += n
            }
            String(buffer, 0, used, Charsets.UTF_8)
        } else ""
    }.ifBlank { "Nenhum registro local.\n" }

    @Synchronized fun report(): String = "ERROS LOCAIS (tipo e pilha sem mensagem)\n${read(errors)}\nETAPAS DO PROCESSO E DO IME\n${read(events)}"

    @Synchronized fun clear(): Boolean = listOf(events, previous(events), errors, previous(errors))
        .map { !it.exists() || it.delete() }.all { it }
}
