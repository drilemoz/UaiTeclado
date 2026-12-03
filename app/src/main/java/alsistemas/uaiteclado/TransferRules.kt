package alsistemas.uaiteclado

internal object TransferRules {
    fun sameAsset(version: String, url: String, size: Long, digest: String,
                  otherVersion: String, otherUrl: String, otherSize: Long, otherDigest: String): Boolean =
        version == otherVersion && url == otherUrl && size == otherSize && digest.equals(otherDigest, ignoreCase = true)

    enum class Completion { PAUSE, VERIFY, INCOMPLETE }
    fun completion(pausing: Boolean, bytes: Long, size: Long): Completion = when {
        pausing -> Completion.PAUSE
        size > 0 && bytes == size -> Completion.VERIFY
        else -> Completion.INCOMPLETE
    }

    fun validateHeaders(length: String?, encoding: String?, expected: Long) {
        require(expected > 0)
        require(length == null || length.trim().toLongOrNull() == expected) { "Tamanho do arquivo não corresponde ao release." }
        require(encoding.isNullOrBlank() || encoding.trim().equals("identity", true)) { "Codificação de download incompatível." }
    }

    enum class Mode { RESTART, APPEND }
    fun responseMode(code: Int, offset: Long, size: Long, contentRange: String?): Mode {
        require(offset in 0 until size)
        if (code == 200) return Mode.RESTART
        require(code == 206 && offset > 0) { "Resposta HTTP inesperada: $code" }
        val range = Regex("bytes ([0-9]+)-([0-9]+)/([0-9]+)").matchEntire(contentRange.orEmpty())
            ?: error("Intervalo de download inválido")
        val (start, end, total) = range.destructured
        require(start.toLong() == offset && end.toLong() == size - 1 && total.toLong() == size) { "Intervalo não corresponde ao APK" }
        return Mode.APPEND
    }
}
