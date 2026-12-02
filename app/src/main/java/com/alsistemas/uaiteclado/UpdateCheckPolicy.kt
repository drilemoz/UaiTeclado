package com.alsistemas.uaiteclado

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/** Wall-clock deadlines survive activity and process restarts. No network or Android dependency. */
internal object UpdateCheckPolicy {
    const val AUTO_MS = 15 * 60_000L
    const val MANUAL_MS = 60_000L
    const val POLL_MS = 60_000L
    data class Failure(val message: String, val until: Long)

    fun resultMessage(compatible: String?, downloading: String?, unavailable: String?): String = when {
        unavailable != null && compatible != null -> "Versão $unavailable publicada, mas sem APK compatível e validável. Versão $compatible disponível para atualização."
        unavailable != null -> "Versão $unavailable publicada, mas sem APK compatível e validável. Confira os arquivos nas Releases do GitHub."
        compatible != null -> "Nova versão encontrada: $compatible."
        downloading != null -> "Atualização $downloading em acompanhamento."
        else -> "Nenhuma atualização disponível."
    }

    fun nextAllowed(now: Long, lastAttempt: Long, blockedUntil: Long, manual: Boolean): Long {
        val interval = if (manual) MANUAL_MS else AUTO_MS
        val recent = if (lastAttempt > 0 && lastAttempt <= now) lastAttempt + interval else 0L
        return maxOf(recent, blockedUntil)
    }

    private fun secondsToMillis(seconds: Long): Long? =
        seconds.takeIf { it >= 0 && it <= Long.MAX_VALUE / 1000 }?.times(1000)
    private fun add(now: Long, delay: Long): Long = if (delay > Long.MAX_VALUE - now) Long.MAX_VALUE else now + delay
    fun serverDeadline(now: Long, remaining: String?, reset: String?, retry: String?): Long {
        val quota = if (remaining?.trim() == "0") reset?.trim()?.toLongOrNull()?.let(::secondsToMillis) ?: 0L else 0L
        val retryTime = retry?.trim()?.let { raw ->
            raw.toLongOrNull()?.let(::secondsToMillis)?.let { add(now, it) }
                ?: runCatching { ZonedDateTime.parse(raw, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli() }.getOrDefault(0L)
        } ?: 0L
        return maxOf(0L, quota, retryTime)
    }

    fun failure(now: Long, code: Int?, remaining: String?, reset: String?, retry: String?, consecutive: Int): Failure {
        val server = serverDeadline(now, remaining, reset, retry)
        val limited = code == 429 || (code == 403 && (remaining?.trim() == "0" || !retry.isNullOrBlank()))
        val initial = when (code) { 403, 429 -> AUTO_MS; 404 -> 60 * 60_000L; else -> 5 * 60_000L }
        val delay = minOf(6 * 60 * 60_000L, initial * (1L shl (consecutive - 1).coerceIn(0, 6)))
        val message = when {
            limited -> "Limite de consultas do GitHub atingido (HTTP $code)."
            code == 403 -> "GitHub recusou a consulta (HTTP 403). Pode ser limitação temporária ou restrição de acesso."
            code == 404 -> "Releases não encontradas ou indisponíveis para acesso público (HTTP 404)."
            code != null -> "GitHub indisponível para consulta (HTTP $code)."
            else -> "Não foi possível consultar as atualizações. Confira a conexão."
        }
        return Failure(message, maxOf(add(now, delay), server))
    }
}
