package com.alsistemas.uaiteclados

import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONObject
import org.json.JSONArray
import java.io.IOException
import java.net.URL
import java.net.URLEncoder
import java.net.SocketTimeoutException
import java.util.concurrent.atomic.AtomicReference
import javax.net.ssl.HttpsURLConnection
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

internal class GeminiFailure(val status: Int?, message: String) : IOException(message)
internal data class GeminiTest(val model: String, val elapsedMs: Long, val tokens: Int?)
/** The alpha.39 client sends only an explicit fixed test prompt; never reads the editor. */
internal class GeminiClient {
    private val base = "https://generativelanguage.googleapis.com/v1beta/"
    private suspend fun request(key: String, path: String, body: JSONObject? = null): JSONObject = suspendCancellableCoroutine { cont ->
        val connection = AtomicReference<HttpsURLConnection?>()
        cont.invokeOnCancellation { connection.get()?.let { c -> Thread({ c.disconnect() }, "uai-gemini-cancel").start() } }
        Thread({
            try {
                if (!cont.isActive) return@Thread
                val c = URL(base + path).openConnection() as HttpsURLConnection
                connection.set(c)
                if (!cont.isActive) return@Thread
                c.instanceFollowRedirects = false; c.connectTimeout = 12_000; c.readTimeout = 25_000
                c.setRequestProperty("x-goog-api-key", key); c.setRequestProperty("Accept", "application/json")
                if (body != null) {
                    c.requestMethod = "POST"; c.doOutput = true
                    c.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    val bytes = body.toString().toByteArray(Charsets.UTF_8)
                    c.setFixedLengthStreamingMode(bytes.size); c.outputStream.use { it.write(bytes) }
                }
                val code = c.responseCode
                if (code !in 200..299) throw GeminiFailure(code, GeminiRules.failure(code))
                val raw = c.inputStream.use { stream ->
                    val out = java.io.ByteArrayOutputStream(); val buffer = ByteArray(8192)
                    while (true) {
                        if (!cont.isActive) throw IOException()
                        val n = stream.read(buffer); if (n < 0) break
                        if (out.size() + n > 2_000_000) throw GeminiFailure(null, "Resposta maior que o limite local.")
                        out.write(buffer, 0, n)
                    }
                    out.toString("UTF-8")
                }
                val json = JSONObject(raw)
                if (cont.isActive) cont.resume(json)
            } catch (e: Exception) {
                val safe = when (e) {
                    is GeminiFailure -> e
                    is SocketTimeoutException -> GeminiFailure(null, "Tempo de resposta excedido. Tente novamente.")
                    else -> GeminiFailure(null, "Não foi possível comunicar com Gemini. Verifique a internet e tente novamente.")
                }
                if (cont.isActive) cont.resumeWithException(safe)
            } finally { connection.getAndSet(null)?.disconnect() }
        }, "uai-gemini-request").start()
    }
    suspend fun models(key: String): List<GeminiModel> {
        require(GeminiRules.validKey(key))
        val items = mutableListOf<GeminiModel>(); var page = ""; val seen = mutableSetOf<String>()
        repeat(20) {
            val suffix = if (page.isEmpty()) "" else "&pageToken=" + URLEncoder.encode(page, "UTF-8")
            val result = request(key, "models?pageSize=100$suffix")
            val models = result.optJSONArray("models") ?: JSONArray()
            for (i in 0 until models.length()) {
                val m = models.optJSONObject(i) ?: continue
                val id = m.optString("name").removePrefix("models/")
                val methods = m.optJSONArray("supportedGenerationMethods") ?: continue
                if ((0 until methods.length()).any { methods.optString(it) == "generateContent" } && GeminiRules.validModel(id)) {
                    items += GeminiModel(id, m.optString("displayName").ifBlank { id }.take(128))
                }
            }
            page = result.optString("nextPageToken")
            if (page.isBlank()) return GeminiRules.order(items)
            if (!seen.add(page)) throw GeminiFailure(null, "Lista de modelos incompleta. Tente novamente.")
        }
        throw GeminiFailure(null, "Lista de modelos maior que o limite local. Tente novamente.")
    }
    suspend fun test(key: String, model: String): GeminiTest {
        require(GeminiRules.validKey(key) && GeminiRules.validModel(model))
        val start = System.nanoTime()
        val body = JSONObject().put("contents", JSONArray().put(JSONObject().put("parts", JSONArray().put(JSONObject().put("text", "Responda somente OK.")))))
            .put("generationConfig", JSONObject().put("maxOutputTokens", 256))
        val result = request(key, "models/$model:generateContent", body)
        val candidates = result.optJSONArray("candidates") ?: JSONArray()
        val success = (0 until candidates.length()).any { i ->
            val parts = candidates.optJSONObject(i)?.optJSONObject("content")?.optJSONArray("parts") ?: JSONArray()
            (0 until parts.length()).any { p -> parts.optJSONObject(p)?.let { !it.optBoolean("thought") && it.optString("text").isNotBlank() } == true }
        }
        if (!success) throw GeminiFailure(null, "O modelo não devolveu texto. Escolha outro modelo ou tente novamente.")
        return GeminiTest(model, (System.nanoTime() - start) / 1_000_000, result.optJSONObject("usageMetadata")?.optInt("totalTokenCount", -1)?.takeIf { it >= 0 })
    }
}
