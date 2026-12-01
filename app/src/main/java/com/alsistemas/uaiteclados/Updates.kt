package com.alsistemas.uaiteclados

import com.alsistemas.core.CorePolicy
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object Updates {
    private const val repo = "drilemoz/UaiTeclado"
    private const val maxBytes = 100L * 1024 * 1024
    data class Release(val version: String, val notes: String, val url: String, val size: Long, val digest: String)
    internal fun connect(raw: String, offset: Long = 0): HttpURLConnection {
        var url = URL(raw)
        repeat(6) {
            require(url.protocol == "https" && url.userInfo == null && (url.port == -1 || url.port == 443) && (url.host == "api.github.com" || url.host == "github.com" || url.host == "release-assets.githubusercontent.com" || url.host == "objects.githubusercontent.com")) { "Endereço de atualização inválido" }
            val conn = (url.openConnection() as HttpURLConnection).apply { connectTimeout = 15000; readTimeout = 15000; instanceFollowRedirects = false; setRequestProperty("User-Agent", "UaiTeclados/${BuildConfig.VERSION_NAME}"); setRequestProperty("Accept-Encoding", "identity"); if(offset > 0) setRequestProperty("Range", "bytes=$offset-") }
            val code = try { conn.responseCode } catch(e: Exception) { conn.disconnect(); throw e }
            if(code in 300..399) { val location = conn.getHeaderField("Location"); conn.disconnect(); url = URL(url, location ?: error("Redirecionamento inválido")) }
            else if(code in 200..299) return conn else { conn.disconnect(); error("GitHub: HTTP $code") }
        }
        error("Muitos redirecionamentos")
    }
    suspend fun check(): Release? = withContext(Dispatchers.IO) {
        val conn = connect("https://api.github.com/repos/$repo/releases?per_page=30")
        val arr = try {
            val bytes = java.io.ByteArrayOutputStream()
            conn.inputStream.use { input ->
                val buffer = ByteArray(8192)
                while(true) { val n = input.read(buffer); if(n < 0) break; require(bytes.size() + n <= 4*1024*1024) { "Resposta do GitHub muito grande" }; bytes.write(buffer,0,n) }
            }
            JSONArray(bytes.toString("UTF-8"))
        } finally { conn.disconnect() }
        var best: Release? = null
        for(i in 0 until arr.length()) {
            val item = arr.getJSONObject(i); val tag = item.optString("tag_name"); val v = tag.removePrefix("v")
            if(!v.matches(Regex("""[0-9]+\.[0-9]+\.[0-9]+(?:-alpha\.[0-9]+)?""")) || item.optBoolean("draft") || !KeyboardLogic.isNewer(v, BuildConfig.VERSION_NAME)) continue
            if(best != null && !KeyboardLogic.isNewer(v, best.version)) continue
            val assets = item.optJSONArray("assets") ?: continue
            val names = ReleaseAssets.preferredNames(v, Build.SUPPORTED_ABIS.toList())
            val candidates = HashMap<String, Release>()
            for(j in 0 until assets.length()) {
                val a = assets.getJSONObject(j)
                val name = a.optString("name")
                if(name !in names) continue
                val url = a.optString("browser_download_url"); val size = a.optLong("size"); val digest = a.optString("digest")
                if(url != "https://github.com/$repo/releases/download/v$v/$name" || size !in 1..maxBytes || !digest.matches(Regex("sha256:[a-fA-F0-9]{64}"))) continue
                candidates[name] = Release(v,CorePolicy.releaseNotes(item.optString("body"),v),url,size,digest)
            }
            val compatible = names.firstNotNullOfOrNull { candidates[it] }
            if (compatible != null) best = compatible
        }
        best
    }
    internal fun valid(release: Release): Boolean = release.version.matches(Regex("""[0-9]+\.[0-9]+\.[0-9]+(?:-alpha\.[0-9]+)?""")) &&
        KeyboardLogic.isNewer(release.version, BuildConfig.VERSION_NAME) && release.size in 1..maxBytes &&
        release.digest.matches(Regex("sha256:[a-fA-F0-9]{64}")) &&
        ReleaseAssets.preferredNames(release.version, Build.SUPPORTED_ABIS.toList()).any {
            release.url == "https://github.com/$repo/releases/download/v${release.version}/$it"
        }

    fun openRelease(context: Context, release: Release) {
        require(release.version.matches(Regex("""[0-9]+\.[0-9]+\.[0-9]+(?:-alpha\.[0-9]+)?""")))
        val uri = Uri.parse("https://github.com/$repo/releases/tag/v${release.version}")
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
}
