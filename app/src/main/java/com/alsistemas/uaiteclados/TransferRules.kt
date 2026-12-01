package com.alsistemas.uaiteclados

internal object TransferRules {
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
