package alsistemas.uaiteclado

import java.io.IOException

internal data class GeminiConfig(val key: String, val model: String, val testedAt: Long) {
    override fun toString() = "GeminiConfig(key=[redacted], model=$model, testedAt=$testedAt)"
}
internal class GeminiFailure(val status: Int?, message: String) : IOException(message)
