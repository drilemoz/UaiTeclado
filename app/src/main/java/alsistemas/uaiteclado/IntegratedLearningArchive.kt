package alsistemas.uaiteclado

import java.io.InputStream

/** Explicit portable learning snapshot. No contacts, dictionary, credentials, or preferences. */
internal object IntegratedLearningArchive {
    const val MAX_BYTES = 16 * 1024 * 1024
    private const val HEADER = "UAI-TECLADO-INTELIGENCIA\t1\n[geral]\n"
    private const val PHRASES = "\n[expressoes-integradas]\n"
    private const val PROFILES = "\n[perfis-integrados]\n"
    private const val END = "\n[fim-integrado]"
    data class Data(val general: LearningArchive.Data, val phrases: String, val profiles: String)
    fun portableProfiles(data: String): String = data.lineSequence().filter { line ->
        val p = line.split('\t', limit = 3)
        if (p.size != 3) false else when (p[1]) {
            "w", "c" -> p[2].split('\t').dropLast(1).all(PhraseArchive::eligible)
            "p" -> p[2].substringBeforeLast('\t').split(' ').all(PhraseArchive::eligible)
            else -> false
        }
    }.joinToString("\n")
    fun encode(data: Data) = HEADER + LearningArchive.encode(LearningArchive.withoutSensitive(data.general)) +
        PHRASES + PhraseArchive.encode(data.phrases) + PROFILES + portableProfiles(data.profiles) + END
    fun decode(text: String): Data? {
        if (text.length > MAX_BYTES || text.toByteArray(Charsets.UTF_8).size > MAX_BYTES || !text.startsWith(HEADER) || !text.endsWith(END)) return null
        val parts = text.removePrefix(HEADER).removeSuffix(END).split(PHRASES, limit = 2)
        if (parts.size != 2) return null
        val tail = parts[1].split(PROFILES, limit = 2)
        if (tail.size != 2) return null
        val general = LearningArchive.decode(parts[0]) ?: return null
        val phrases = PhraseArchive.decode(tail[0]) ?: return null
        val profiles = tail[1]
        if (portableProfiles(profiles) != profiles || AppLearning().apply { restore(profiles) }.encode() != profiles) return null
        return Data(general, phrases, profiles)
    }
    fun read(input: InputStream): Data? = LearningArchive.readText(input, MAX_BYTES)?.let(::decode)
}
