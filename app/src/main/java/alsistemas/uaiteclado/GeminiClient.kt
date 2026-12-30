package alsistemas.uaiteclado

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

internal data class GeminiTest(val model: String, val elapsedMs: Long, val tokens: Int?)
/** Explicit test and authorized revision; transport never reads the editor. */
internal class GeminiClient(private val usage: GeminiUsageStore) {
    private val base = "https://generativelanguage.googleapis.com/v1beta/"
    private suspend fun request(key: String, path: String, body: JSONObject? = null): JSONObject = suspendCancellableCoroutine { cont ->
        val connection = AtomicReference<HttpsURLConnection?>()
        cont.invokeOnCancellation { connection.get()?.let { c -> Thread({ c.disconnect() }, "uai-gemini-cancel").start() } }
        Thread({
            var usageTicket: Long? = null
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
                    c.setFixedLengthStreamingMode(bytes.size)
                    if (!cont.isActive) return@Thread
                    // Count attempted generations (including tests), not GET model-list requests.
                    if (path.endsWith(":generateContent")) usageTicket = runCatching { usage.begin() }.getOrNull()
                    c.outputStream.use { it.write(bytes) }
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
                // Account even for blocked/truncated candidates and responses later rejected by the editor.
                usageTicket?.let { ticket ->
                    json.optJSONObject("usageMetadata")?.let { metadata ->
                        fun count(name: String) = metadata.optLong(name, -1L).takeIf { it >= 0 }
                        runCatching { usage.record(ticket, GeminiTokenUsage(count("totalTokenCount"),
                            count("promptTokenCount"), count("candidatesTokenCount"), count("thoughtsTokenCount"), count("cachedContentTokenCount"))) }
                    }
                }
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
    suspend fun alternatives(config: GeminiConfig, text: String): List<WritingAlternative> {
        val properties = JSONObject()
        val required = JSONArray()
        WritingStyle.entries.forEach { style ->
            properties.put(style.key, JSONObject().put("type", "STRING"))
            required.put(style.key)
        }
        val schema = JSONObject().put("type", "OBJECT").put("properties", properties).put("required", required)
        val output = generate(config, WritingAlternatives.INSTRUCTION, text, schema)
        return try {
            val json = JSONObject(output)
            WritingAlternatives.validate(WritingStyle.entries.associateWith { json.opt(it.key) as? String })
                ?: throw GeminiFailure(null, "Alternativas incompletas ou inválidas. Toque em Refazer.")
        } catch (e: org.json.JSONException) {
            throw GeminiFailure(null, "O modelo não devolveu alternativas válidas. Toque em Refazer.")
        }
    }
    suspend fun revise(config: GeminiConfig, instruction: String, text: String): String =
        generate(config, instruction, text)

    private suspend fun generate(config: GeminiConfig, instruction: String, text: String, schema: JSONObject? = null): String {
        require(GeminiRules.validKey(config.key) && GeminiRules.validModel(config.model))
        require(text.length in 1..WritingRules.MAX_INPUT && instruction.length in 1..1000)
        val policy = GeminiEconomy.policy(instruction, schema != null)
        val careful = schema == null && GeminiEconomy.proofreading(instruction)
        val generationConfig = JSONObject().put("maxOutputTokens", GeminiEconomy.outputLimit(config.model, text.length, schema != null, careful)).put("candidateCount", 1)
        when {
            GeminiEconomy.minimalThinking(config.model) -> generationConfig.put("thinkingConfig", JSONObject().put("thinkingLevel", if (careful) "LOW" else "MINIMAL"))
            GeminiEconomy.zeroThinking(config.model) -> generationConfig.put("thinkingConfig", JSONObject().put("thinkingBudget", if (careful) GeminiEconomy.PROOFREADING_BUDGET else 0))
        }
        if (schema != null) generationConfig.put("responseMimeType", "application/json").put("responseSchema", schema)
        val body = JSONObject().put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", policy))))
            .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", text)))))
            .put("generationConfig", generationConfig)
        val response = request(config.key, "models/${config.model}:generateContent", body)
        val candidate = response.optJSONArray("candidates")?.optJSONObject(0)
        if (candidate?.optString("finishReason") != "STOP") throw GeminiFailure(null,
            if (candidate?.optString("finishReason") == "MAX_TOKENS") "Limite de geração atingido. Selecione um trecho menor; nada foi substituído."
            else "Resposta incompleta ou bloqueada. Nenhuma alteração foi feita.")
        val parts = candidate.optJSONObject("content")?.optJSONArray("parts") ?: JSONArray()
        val output = buildString {
            for (i in 0 until parts.length()) {
                val part = parts.optJSONObject(i) ?: continue
                if (!part.optBoolean("thought")) append(part.optString("text", ""))
            }
        }
        if (output.isBlank() || output.length > (if (schema == null) WritingRules.MAX_OUTPUT else 3 * WritingRules.MAX_OUTPUT * 6 + 1024)) throw GeminiFailure(null, "Resposta vazia ou acima do limite local.")
        return output
    }

}
