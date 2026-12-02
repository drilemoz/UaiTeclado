package com.alsistemas.uaiteclados

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal data class GeminiConfig(val key: String, val model: String, val testedAt: Long) {
    override fun toString() = "GeminiConfig(key=[redacted], model=$model, testedAt=$testedAt)"
}
/** Only ciphertext/IV and an opt-in flag are persisted. No plaintext fallback. */
internal class GeminiStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("gemini_secure", Context.MODE_PRIVATE)
    private val alias = "uai_gemini_aes_v1"
    private fun keystore() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    private fun secret(create: Boolean): SecretKey {
        val existing = keystore().getKey(alias, null) as? SecretKey
        if (existing != null) return existing
        check(create)
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).setRandomizedEncryptionRequired(true).build())
        }.generateKey()
    }
    @Synchronized fun read(): GeminiConfig? {
        val encrypted = prefs.getString("record", null) ?: return null
        val parts = encrypted.split(':'); check(parts.size == 2)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secret(false), GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP)))
        val json = JSONObject(String(cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)), Charsets.UTF_8))
        return GeminiConfig(json.getString("key"), json.getString("model"), json.getLong("testedAt"))
    }
    @Synchronized fun save(config: GeminiConfig) {
        require(GeminiRules.validKey(config.key) && GeminiRules.validModel(config.model))
        val cipher = Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(Cipher.ENCRYPT_MODE, secret(true))
        val data = JSONObject().put("key", config.key).put("model", config.model).put("testedAt", config.testedAt).toString()
        val encrypted = Base64.encodeToString(cipher.iv, Base64.NO_WRAP) + ":" + Base64.encodeToString(cipher.doFinal(data.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
        check(prefs.edit().putString("record", encrypted).putBoolean("enabled", false).commit())
    }
    fun writingConsent() = prefs.getInt("writing_consent_version", 0) == WritingRules.CONSENT_VERSION
    fun acceptWritingConsent() = prefs.edit().putInt("writing_consent_version", WritingRules.CONSENT_VERSION).commit()
    fun enabled() = prefs.getBoolean("enabled", false)
    @Synchronized fun setEnabled(value: Boolean) {
        if (value) check(read() != null)
        check(prefs.edit().putBoolean("enabled", value).commit())
    }
    @Synchronized fun remove() {
        check(prefs.edit().clear().commit())
        keystore().deleteEntry(alias)
    }
}
