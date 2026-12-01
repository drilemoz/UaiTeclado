package com.alsistemas.uaiteclados

import android.content.Context
import android.content.Intent
import android.net.Uri
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object Updates {
    private const val repo = "drilemoz/UaiTeclado"
    private const val maxBytes = 100L * 1024 * 1024
    data class Release(val version: String, val notes: String, val url: String, val size: Long, val digest: String)
    private fun connect(raw: String): HttpURLConnection {
        var url = URL(raw)
        repeat(6) {
            require(url.protocol == "https" && (url.host == "api.github.com" || url.host == "github.com" || url.host.endsWith(".githubusercontent.com"))) { "Endereço de atualização inválido" }
            val conn = (url.openConnection() as HttpURLConnection).apply { connectTimeout = 15000; readTimeout = 30000; instanceFollowRedirects = false; setRequestProperty("User-Agent", "UaiTeclados/${BuildConfig.VERSION_NAME}") }
            val code = conn.responseCode
            if(code in 300..399) { val location = conn.getHeaderField("Location"); conn.disconnect(); url = URL(url, location ?: error("Redirecionamento inválido")) }
            else if(code in 200..299) return conn else { conn.disconnect(); error("GitHub: HTTP $code") }
        }
        error("Muitos redirecionamentos")
    }
    suspend fun check(): Release? = withContext(Dispatchers.IO) {
        val conn = connect("https://api.github.com/repos/$repo/releases?per_page=30")
        val arr = try { JSONArray(conn.inputStream.bufferedReader().use { it.readText() }) } finally { conn.disconnect() }
        var best: Release? = null
        for(i in 0 until arr.length()) {
            val item = arr.getJSONObject(i); val tag = item.optString("tag_name"); val v = tag.removePrefix("v")
            if(item.optBoolean("draft") || !KeyboardLogic.isNewer(v, BuildConfig.VERSION_NAME)) continue
            if(best != null && !KeyboardLogic.isNewer(v, best.version)) continue
            val assets = item.optJSONArray("assets") ?: continue
            for(j in 0 until assets.length()) {
                val a = assets.getJSONObject(j)
                if(a.optString("name") != "UaiTeclados-v$v.apk") continue
                val url = a.optString("browser_download_url"); val size = a.optLong("size"); val digest = a.optString("digest")
                if(!url.startsWith("https://github.com/$repo/releases/download/", true) || size !in 1..maxBytes || !digest.matches(Regex("sha256:[a-fA-F0-9]{64}"))) continue
                best = Release(v,item.optString("body").take(1200),url,size,digest); break
            }
        }
        best
    }
    // Hand off to the official release page. The keyboard does not install APKs.
    fun openRelease(context: Context, release: Release) {
        require(release.version.matches(Regex("""[0-9]+\.[0-9]+\.[0-9]+(?:-alpha\.[0-9]+)?""")))
        val uri = Uri.parse("https://github.com/$repo/releases/tag/v${release.version}")
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
}
