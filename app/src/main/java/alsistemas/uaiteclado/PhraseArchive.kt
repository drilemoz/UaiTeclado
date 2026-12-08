package alsistemas.uaiteclado

import java.io.InputStream

/** Separate opt-in archive; legacy learning backups remain unchanged. */
internal object PhraseArchive {
    // Supports all bounded phrase records even with multibyte Unicode letters.
    const val MAX_BYTES = 8_388_608
    private const val HEADER = "UAI-TECLADO-EXPRESSOES\t1\n"
    fun eligible(token: String) = PhraseMemory.valid(token) && token.all { it.isLetter() || Character.getType(it) == Character.NON_SPACING_MARK.toInt() } && !PhraseMemory.sensitive(token)
    fun portable(data: String): String = data.lineSequence().filter { line -> line.substringBeforeLast('\t').split(' ').all(::eligible) }.joinToString("\n")
    fun encode(data: String) = HEADER + portable(data) + "\n[fim]"
    fun decode(text: String): String? {
        if (text.length > MAX_BYTES || text.toByteArray(Charsets.UTF_8).size > MAX_BYTES || !text.startsWith(HEADER) || !text.endsWith("\n[fim]")) return null
        val data = text.removePrefix(HEADER).removeSuffix("\n[fim]")
        if (portable(data) != data || PhraseMemory().apply { restore(data) }.encode() != data) return null
        return data
    }
    fun read(input: InputStream): String? = LearningArchive.readText(input, MAX_BYTES)?.let(::decode)
}
