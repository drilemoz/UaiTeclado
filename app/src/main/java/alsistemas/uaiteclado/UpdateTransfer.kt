package alsistemas.uaiteclado

import android.content.Context
import alsistemas.core.CoreRepository
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.security.MessageDigest

/** Process-wide controller; never reads editor data. APKs remain in private storage. */
internal class UpdateTransfer private constructor(private val context: Context) {
    enum class Phase { IDLE, DOWNLOADING, PAUSING, PAUSED, VERIFYING, READY, ERROR }
    data class State(val release: Updates.Release? = null, val phase: Phase = Phase.IDLE,
                     val bytes: Long = 0, val speed: Long = 0, val message: String = "")
    private val storage = File(context.filesDir, "updates").apply { mkdirs() }
    private val partial = File(storage, "download.part")
    private val apkDir = File(storage, "verified").apply { mkdirs() }
    private val apk = File(apkDir, "update.apk")
    private val prefs = context.getSharedPreferences("update_transfer", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null
    private var cancelling = false
    private val _state = MutableStateFlow(restore())
    val state = _state.asStateFlow()

    private fun restore(): State {
        val r = runCatching {
            val j = JSONObject(prefs.getString("release", "") ?: "")
            Updates.Release(j.getString("version"), j.getString("notes"), j.getString("url"), j.getLong("size"), j.getString("digest"))
        }.getOrNull()
        if (r == null || !Updates.valid(r)) {
            partial.delete(); apk.delete(); prefs.edit().remove("release").apply(); return State()
        }
        return State(r, Phase.PAUSED, (if (apk.exists()) apk.length() else partial.length()).coerceIn(0, r.size), message = "Download anterior disponível para retomar.")
    }

    // Called on main; an in-flight transfer is never replaced by release polling.
    fun start(release: Updates.Release) {
        if (cancelling || job?.isActive == true || !Updates.valid(release)) return
        val old = _state.value.release
        if (old == null || !TransferRules.sameAsset(old.version, old.url, old.size, old.digest, release.version, release.url, release.size, release.digest)) {
            if ((partial.exists() && !partial.delete()) || (apk.exists() && !apk.delete())) {
                _state.value = State(old, Phase.ERROR, message = "Não foi possível remover o download anterior.")
                return
            }
        }
        val meta = JSONObject().put("version", release.version).put("notes", release.notes)
            .put("url", release.url).put("size", release.size).put("digest", release.digest)
        if (!prefs.edit().putString("release", meta.toString()).commit()) {
            _state.value = State(old ?: release, Phase.ERROR, message = "Não foi possível salvar o estado do download."); return
        }
        // Store version-specific notes independently of the download cleanup on the next launch.
        runCatching { CoreRepository(context).rememberRelease(BuildConfig.VERSION_NAME,release.version,release.notes) }
        _state.value = State(release, Phase.DOWNLOADING, if(apk.exists()) apk.length() else partial.length())
        job = scope.launch {
            try {
                withContext(Dispatchers.IO) { transfer(release) }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                val paused = _state.value.phase == Phase.PAUSING
                _state.value = State(release, if(paused) Phase.PAUSED else Phase.ERROR,
                    (if(apk.exists()) apk.length() else partial.length()).coerceIn(0, release.size),
                    message = if(paused) "Download pausado." else (e.message ?: "Falha no download."))
            }
        }
    }

    fun pause() {
        val s = _state.value
        if(s.phase == Phase.DOWNLOADING) {
            // Do not overwrite a terminal phase if the worker completed simultaneously.
            while(true) {
                val current = _state.value
                if(current.phase != Phase.DOWNLOADING) break
                if(_state.compareAndSet(current, current.copy(phase=Phase.PAUSING, speed=0, message="Aguardando a transferência parar…"))) break
            }
        }
    }
    fun discard() {
        if(job?.isActive == true) return
        partial.delete(); apk.delete(); prefs.edit().remove("release").apply(); _state.value = State()
    }

    /** Stop the writer before removing its files. Never interrupt signature/hash verification. */
    suspend fun cancelDownload() {
        val phase = _state.value.phase
        if (cancelling || phase == Phase.VERIFYING || phase == Phase.IDLE) return
        cancelling = true
        try {
            if (phase == Phase.DOWNLOADING) pause()
            job?.join()
            if (_state.value.phase != Phase.VERIFYING) discard()
        } finally { cancelling = false }
    }

    private fun transfer(r: Updates.Release) {
        if(apk.exists() && apk.length() != r.size) require(apk.delete()) { "Não foi possível remover o APK inválido." }
        if(apk.exists()) { finishDownload(r, apk); return }
        if(partial.length() > r.size) require(partial.delete()) { "Não foi possível remover o download inválido." }
        var offset = partial.length()
        if(offset < r.size) {
            require(storage.usableSpace >= r.size - offset + 1024*1024) { "Espaço insuficiente para atualizar." }
            var conn: HttpURLConnection? = null
            try {
                val c = Updates.connect(r.url, offset); conn = c
                val mode = TransferRules.responseMode(c.responseCode, offset, r.size, c.getHeaderField("Content-Range"))
                if(mode == TransferRules.Mode.RESTART) offset = 0
                require(storage.usableSpace >= r.size - offset + 1024*1024) { "Espaço insuficiente para atualizar." }
                val length = c.getHeaderField("Content-Length")?.toLongOrNull()
                require(length == null || length == r.size - offset) { "Tamanho do arquivo não corresponde ao release." }
                var bytes = offset; var tick = System.nanoTime(); var last = bytes
                c.inputStream.use { input -> java.io.FileOutputStream(partial, offset > 0).use { output ->
                    val buffer = ByteArray(64*1024)
                    while(_state.value.phase == Phase.DOWNLOADING) {
                        val n = input.read(buffer); if(n < 0) break
                        if(bytes + n > r.size) { throw IOException("Arquivo maior que o esperado.") }
                        output.write(buffer,0,n); bytes += n
                        val now = System.nanoTime(); val dt = now-tick
                        if(dt >= 250_000_000 && _state.value.phase == Phase.DOWNLOADING) {
                            val previous = _state.value
                            if(previous.phase == Phase.DOWNLOADING) _state.compareAndSet(previous, State(r, Phase.DOWNLOADING, bytes, ((bytes-last)*1_000_000_000L/dt).coerceAtLeast(0)))
                            tick=now; last=bytes
                        }
                    }
                    output.fd.sync()
                } }
            } finally { conn?.disconnect() }
        }
        finishDownload(r, partial)
    }

    private fun finishDownload(r: Updates.Release, file: File) {
        while (true) {
            val current = _state.value
            val completion = TransferRules.completion(current.phase == Phase.PAUSING, file.length(), r.size)
            if (completion == TransferRules.Completion.PAUSE) {
                if (_state.compareAndSet(current, State(r, Phase.PAUSED, file.length().coerceIn(0, r.size), message="Download pausado."))) return
            } else {
                require(current.phase == Phase.DOWNLOADING && completion == TransferRules.Completion.VERIFY) { "Download incompleto. Toque em retomar." }
                if (_state.compareAndSet(current, State(r, Phase.VERIFYING, r.size))) break
            }
        }
        verifyAndReady(r, file)
    }

    private fun verifyAndReady(r: Updates.Release, file: File) {
        try {
            // Android archive parser expects APK extension; never expose it before verification.
            verifyHash(r, file)
            if(file != apk) require(file.renameTo(apk)) { "Não foi possível preparar o APK." }
            validatePackage(r, apk)
        } catch(e: Exception) { partial.delete(); apk.delete(); throw e }
        _state.value = State(r, Phase.READY, r.size, message = "Integridade e assinatura verificadas.")
    }
    private fun verifyHash(r: Updates.Release, file: File) {
        require(file.length() == r.size) { "Tamanho do APK incorreto." }
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { stream -> val b = ByteArray(65536); while(true) { val n=stream.read(b); if(n<0) break; md.update(b,0,n) } }
        val hash = md.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
        require("sha256:$hash".equals(r.digest, true)) { "SHA-256 incorreto. Baixe novamente." }
    }
    @Suppress("DEPRECATION")
    private fun validatePackage(r: Updates.Release, file: File) {
        val pm = context.packageManager
        val flags = if(Build.VERSION.SDK_INT >= 28) PackageManager.GET_SIGNING_CERTIFICATES else PackageManager.GET_SIGNATURES
        val installed = pm.getPackageInfo(context.packageName, flags)
        val candidate = pm.getPackageArchiveInfo(file.absolutePath, flags) ?: error("APK inválido.")
        require(candidate.packageName == context.packageName && candidate.versionName == r.version) { "Identidade ou versão do APK incorreta." }
        val oldCode = if(Build.VERSION.SDK_INT >= 28) installed.longVersionCode else installed.versionCode.toLong()
        val newCode = if(Build.VERSION.SDK_INT >= 28) candidate.longVersionCode else candidate.versionCode.toLong()
        require(newCode > oldCode) { "O APK não é uma atualização." }
        val old = if(Build.VERSION.SDK_INT >= 28) installed.signingInfo?.apkContentsSigners else installed.signatures
        val next = if(Build.VERSION.SDK_INT >= 28) candidate.signingInfo?.apkContentsSigners else candidate.signatures
        require(!old.isNullOrEmpty() && !next.isNullOrEmpty() && old.toSet() == next.toSet()) { "Assinatura diferente da instalação atual." }
    }

    fun install(activity: Context) {
        val s = _state.value; val r = s.release ?: return
        if(s.phase != Phase.READY || job?.isActive == true) return
        if(!context.packageManager.canRequestPackageInstalls()) {
            try {
                activity.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")))
                _state.value = s.copy(message="Autorize a instalação nesta fonte e volte. Depois toque em Instalar.")
            } catch(e: Exception) { _state.value = s.copy(message="O Android não permite abrir a autorização de instalação.") }
            return
        }
        _state.value = s.copy(phase=Phase.VERIFYING, message="Conferindo o APK…")
        job = scope.launch {
            try {
                withContext(Dispatchers.IO) {
                    try { verifyHash(r,apk); validatePackage(r,apk) }
                    catch (e: Exception) { apk.delete(); throw e }
                }
                _state.value = s.copy(message="Confirme a atualização no instalador do Android.")
                val uri = FileProvider.getUriForFile(context,"${context.packageName}.updates",apk)
                activity.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
            } catch(e: CancellationException) { throw e }
            catch(e: Exception) { _state.value = s.copy(phase=Phase.ERROR,bytes=apk.length().coerceIn(0,r.size),message=e.message ?: "Não foi possível instalar.") }
        }
    }
    companion object {
        @Volatile private var instance: UpdateTransfer? = null
        fun get(context: Context): UpdateTransfer = instance ?: synchronized(this) {
            instance ?: UpdateTransfer(context.applicationContext).also { instance = it }
        }
    }
}
