package com.alsistemas.uaiteclados

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import org.json.JSONArray
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object Updates {
    private const val repo = "drilemoz/UaiTeclados"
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
    @Suppress("DEPRECATION")
    private fun validatePackage(context: Context, file: File) {
        val pm = context.packageManager
        val flags = if(Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        val installed = pm.getPackageInfo(context.packageName, flags)
        val candidate = pm.getPackageArchiveInfo(file.absolutePath, flags) ?: error("APK inválido")
        require(candidate.packageName == context.packageName) { "Pacote incorreto" }
        val oldCode = if(Build.VERSION.SDK_INT >= 28) installed.longVersionCode else installed.versionCode.toLong()
        val newCode = if(Build.VERSION.SDK_INT >= 28) candidate.longVersionCode else candidate.versionCode.toLong()
        require(newCode > oldCode) { "Versão do APK não é superior" }
        val oldSigners = if(Build.VERSION.SDK_INT >= 28) installed.signingInfo?.apkContentsSigners else installed.signatures
        val newSigners = if(Build.VERSION.SDK_INT >= 28) candidate.signingInfo?.apkContentsSigners else candidate.signatures
        require(!oldSigners.isNullOrEmpty() && !newSigners.isNullOrEmpty() && oldSigners.toSet() == newSigners.toSet()) { "Assinatura diferente da instalação atual" }
    }
    suspend fun download(context: Context, release: Release, progress: suspend (Int) -> Unit): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir,"updates").apply { mkdirs() }; val tmp = File(dir,"download.part"); val output = File(dir,"update.apk")
        output.delete(); tmp.delete(); val hash = MessageDigest.getInstance("SHA-256"); var total = 0L; var previousProgress = -1
        try {
            val conn = connect(release.url)
            try { conn.inputStream.use { input -> tmp.outputStream().use { out -> val buffer = ByteArray(32768); while(true) { val n = input.read(buffer); if(n < 0) break; total += n; require(total <= release.size && total <= maxBytes); hash.update(buffer,0,n); out.write(buffer,0,n); val percent = (total*100/release.size).toInt(); if(percent != previousProgress) { previousProgress = percent; withContext(Dispatchers.Main) { progress(percent) } } } } } } finally { conn.disconnect() }
            val digest = hash.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
            require(total == release.size && "sha256:$digest".equals(release.digest,true)) { "Falha na verificação de integridade" }
            require(tmp.renameTo(output)) { "Falha ao preparar APK" }; validatePackage(context, output); output
        } catch(e: Exception) { tmp.delete(); output.delete(); throw e }
    }
    fun install(context: Context, file: File): Boolean {
        if(!context.packageManager.canRequestPackageInstalls()) { context.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:${context.packageName}"))); return false }
        validatePackage(context,file)
        val uri = FileProvider.getUriForFile(context,"${context.packageName}.updates",file)
        context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)); return true
    }
}
