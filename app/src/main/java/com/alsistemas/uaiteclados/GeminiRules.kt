package com.alsistemas.uaiteclados

internal data class GeminiModel(val id: String, val name: String)
internal object GeminiRules {
    const val recommended = "gemini-3.5-flash-lite"
    private val preferred = listOf(recommended, "gemini-3.1-flash-lite", "gemini-2.5-flash-lite", "gemini-3.6-flash", "gemini-3.8-flash")
    // Do not assume a key prefix: AI Studio also issues authorization keys.
    fun validKey(key: String) = key.length in 16..2048 && key.all { it.code in 33..126 }
    private val modelPattern = Regex("gemini-[a-z0-9][a-z0-9.-]{0,100}")
    fun validModel(id: String) = modelPattern.matches(id) &&
        listOf("image", "tts", "audio", "live", "embedding", "transcribe", "robotics", "omni", "preview", "experimental", "-exp", "-latest").none { id.contains(it) }
    fun order(models: List<GeminiModel>) = models.filter { validModel(it.id) }.distinctBy { it.id }
        .sortedWith(compareBy<GeminiModel> { preferred.indexOf(it.id).let { n -> if (n < 0) Int.MAX_VALUE else n } }.thenBy { it.id })
    fun failure(code: Int): String = when (code) {
        400 -> "Solicitação recusada. Confira a chave e o modelo no AI Studio."
        401, 403 -> "Chave inválida, bloqueada ou sem autorização. Confira o projeto no AI Studio."
        402 -> "Créditos insuficientes ou cobrança necessária. Confira a conta no AI Studio."
        404 -> "Modelo indisponível. Atualize a lista e escolha outro."
        408 -> "Tempo de resposta excedido. Tente novamente."
        429 -> "Limite de uso ou requisições atingido. Consulte as cotas do projeto no AI Studio."
        500, 502, 503, 504 -> "Serviço temporariamente indisponível. Tente novamente mais tarde."
        else -> "O serviço recusou a operação. Confira o projeto e tente novamente."
    }
    fun canSave(key: String, model: String, testedKey: String?, testedModel: String?) =
        validKey(key) && validModel(model) && key == testedKey && model == testedModel
}
