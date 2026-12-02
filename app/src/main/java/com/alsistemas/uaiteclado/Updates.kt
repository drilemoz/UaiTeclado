package com.alsistemas.uaiteclado

import com.alsistemas.core.CorePolicy
import com.alsistemas.core.ReleaseVersion
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

object Updates {
    private const val repo = "drilemoz/UaiTeclado"
    private const val maxBytes = 100L * 1024 * 1024
    data class Release(val version: String, val notes: String, val url: String, val size: Long, val digest: String)
    private val checkLock = Mutex()
    internal sealed interface CheckResult {
        data class Checked(val release: Release?, val unavailableVersion: String? = null) : CheckResult
        data class Deferred(val message: String, val until: Long, val failed: Boolean) : CheckResult
    }
    private class HttpFailure(val code: Int, val remaining: String?, val reset: String?, val retry: String?) :
        IllegalStateException("GitHub: HTTP $code")
    internal fun connect(raw: String, offset: Long = 0): HttpURLConnection {
        var url = URL(raw)
        repeat(6) {
            require(url.protocol == "https" && url.userInfo == null && (url.port == -1 || url.port == 443) && (url.host == "api.github.com" || url.host == "github.com" || url.host == "release-assets.githubusercontent.com" || url.host == "objects.githubusercontent.com")) { "Endereço de atualização inválido" }
            val conn = (url.openConnection() as HttpURLConnection).apply { connectTimeout = 15000; readTimeout = 15000; instanceFollowRedirects = false; setRequestProperty("User-Agent", "UaiTeclado/${BuildConfig.VERSION_NAME}"); setRequestProperty("Accept-Encoding", "identity"); if(offset > 0) setRequestProperty("Range", "bytes=$offset-") }
            val code = try { conn.responseCode } catch(e: Exception) { conn.disconnect(); throw e }
            if(code in 300..399) { val location = conn.getHeaderField("Location"); conn.disconnect(); url = URL(url, location ?: error("Redirecionamento inválido")) }
            else if(code in 200..299) return conn else {
                val failure = HttpFailure(code, conn.getHeaderField("X-RateLimit-Remaining"), conn.getHeaderField("X-RateLimit-Reset"), conn.getHeaderField("Retry-After"))
                conn.disconnect(); throw failure
            }
        }
        error("Muitos redirecionamentos")
    }
    internal suspend fun check(context: Context, manual: Boolean): CheckResult = withContext(Dispatchers.IO) {
        checkLock.withLock {
            val prefs = context.applicationContext.getSharedPreferences("update_check_policy", Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val blocked = prefs.getLong("blocked_until", 0L)
            val next = UpdateCheckPolicy.nextAllowed(now, prefs.getLong("last_attempt", 0L), blocked, manual)
            if (next > now) {
                val message = if (blocked > now) prefs.getString("block_reason", "Consulta temporariamente adiada.").orEmpty() else "Intervalo mínimo entre consultas."
                return@withLock CheckResult.Deferred(message, next, blocked > now)
            }
            // Persist the reservation before contacting GitHub, including across activity restarts.
            prefs.edit().putLong("last_attempt", now).apply()
            try {
                val found = fetch { until ->
                    if (until > System.currentTimeMillis()) prefs.edit().putLong("blocked_until", until)
                        .putString("block_reason", "Cota de consultas do GitHub esgotada.").apply()
                }
                val edit = prefs.edit().putInt("failures", 0)
                if (prefs.getLong("blocked_until", 0L) <= System.currentTimeMillis()) edit.remove("blocked_until").remove("block_reason")
                edit.apply()
                found
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                val http = e as? HttpFailure
                val failures = (prefs.getInt("failures", 0).coerceIn(0, 6) + 1)
                val failure = UpdateCheckPolicy.failure(System.currentTimeMillis(), http?.code, http?.remaining, http?.reset, http?.retry, failures)
                val until = maxOf(failure.until, prefs.getLong("blocked_until", 0L))
                prefs.edit().putInt("failures", failures).putLong("blocked_until", until).putString("block_reason", failure.message).apply()
                CheckResult.Deferred(failure.message, until, true)
            }
        }
    }
    private fun fetch(onQuota: (Long) -> Unit): CheckResult.Checked {
        val conn = connect("https://api.github.com/repos/$repo/releases?per_page=30")
        val arr = try {
            onQuota(UpdateCheckPolicy.serverDeadline(System.currentTimeMillis(), conn.getHeaderField("X-RateLimit-Remaining"), conn.getHeaderField("X-RateLimit-Reset"), conn.getHeaderField("Retry-After")))
            val bytes = java.io.ByteArrayOutputStream()
            conn.inputStream.use { input ->
                val buffer = ByteArray(8192)
                while(true) { val n = input.read(buffer); if(n < 0) break; require(bytes.size() + n <= 4*1024*1024) { "Resposta do GitHub muito grande" }; bytes.write(buffer,0,n) }
            }
            JSONArray(bytes.toString("UTF-8"))
        } finally { conn.disconnect() }
        var best: Release? = null
        var newestPublished: String? = null
        for(i in 0 until arr.length()) {
            val item = arr.getJSONObject(i); val tag = item.optString("tag_name"); val v = tag.removePrefix("v")
            if(tag != "v$v" || !ReleaseVersion.valid(v) || item.optBoolean("draft") || !KeyboardLogic.isNewer(v, BuildConfig.VERSION_NAME)) continue
            if(newestPublished == null || KeyboardLogic.isNewer(v, newestPublished)) newestPublished = v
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
        val selected = best
        return CheckResult.Checked(selected, newestPublished?.takeIf { selected == null || KeyboardLogic.isNewer(it, selected.version) })
    }
    internal fun valid(release: Release): Boolean = ReleaseVersion.valid(release.version) &&
        KeyboardLogic.isNewer(release.version, BuildConfig.VERSION_NAME) && release.size in 1..maxBytes &&
        release.digest.matches(Regex("sha256:[a-fA-F0-9]{64}")) &&
        ReleaseAssets.preferredNames(release.version, Build.SUPPORTED_ABIS.toList()).any {
            release.url == "https://github.com/$repo/releases/download/v${release.version}/$it"
        }

    fun openReleases(context: Context) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/$repo/releases")))
    }

    fun openRelease(context: Context, release: Release) {
        require(ReleaseVersion.valid(release.version))
        val uri = Uri.parse("https://github.com/$repo/releases/tag/v${release.version}")
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    }
}
