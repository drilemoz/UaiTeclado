package alsistemas.uaiteclado

import java.io.InputStream
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

/** Explicit, bounded, versioned portable backup. No settings, phrases or identifiers. */
internal object LearningArchive {
    // Enough for the maximum bounded UTF-8 frequency, context and correction records.
    const val MAX_BYTES = 1_048_576
    private const val HEADER = "UAI-TECLADO-APRENDIZADO\t1"
    data class Data(val frequency: String, val context: String, val corrections: String)
    fun encode(data: Data): String = listOf(HEADER, "[frequencia]", data.frequency, "[contexto]", data.context,
        "[correcoes]", data.corrections, "[fim]").joinToString("\n")
    fun decode(text: String): Data? {
        if (text.length > MAX_BYTES || text.toByteArray(Charsets.UTF_8).size > MAX_BYTES) return null
        val prefix = "$HEADER\n[frequencia]\n"
        val suffix = "\n[fim]"
        if (!text.startsWith(prefix) || !text.endsWith(suffix)) return null
        val body = text.removePrefix(prefix).removeSuffix(suffix)
        val first = body.split("\n[contexto]\n", limit = 2)
        if (first.size != 2) return null
        val second = first[1].split("\n[correcoes]\n", limit = 2)
        if (second.size != 2) return null
        val f = first[0]; val c = second[0]; val r = second[1]
        // Existing decoders bound counts and shapes. Exact round-trip rejects malformed, duplicated or truncated records.
        if (PersonalFrequency().apply { restore(f) }.encode() != f ||
            PersonalContext().apply { restore(c) }.encode() != c ||
            LearnedCorrections().apply { restore(r) }.encode() != r) return null
        if (listOf(f, c, r).any { section -> section.lineSequence().any { line ->
            line.split('\t').dropLast(1).any { PhraseMemory.sensitive(it) }
        } }) return null
        return Data(f, c, r)
    }
    fun withoutSensitive(data: Data): Data {
        fun clean(section: String) = section.lineSequence().filterNot { line -> line.split('\t').dropLast(1).any { PhraseMemory.sensitive(it) } }.joinToString("\n")
        return Data(clean(data.frequency), clean(data.context), clean(data.corrections))
    }
    /** Never activate automatic correction from an external file; require new local confirmations. */
    fun manualCorrections(data: String): String = if (data.isEmpty()) "" else data.lineSequence().joinToString("\n") { it.substringBeforeLast('\t') + "\t1" }
    fun read(input: InputStream): Data? = readText(input, MAX_BYTES)?.let(::decode)
    internal fun readText(input: InputStream, limit: Int): String? {
        val out = ByteArrayOutputStream(); val buffer = ByteArray(4096)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            if (n == 0 || out.size() + n > limit) return null
            out.write(buffer, 0, n)
        }
        val text = try {
            Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(out.toByteArray())).toString()
        } catch (_: java.nio.charset.CharacterCodingException) { return null }
        return text
    }
}
