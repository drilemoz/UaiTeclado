package com.alsistemas.core

import android.content.Context
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.io.ByteArrayOutputStream
import java.time.Instant

/** No access to IME, personal dictionary, sample text or clipboard history. */
internal class CoreRepository(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("al_core", Context.MODE_PRIVATE)
    private val appId = app.packageName
    val local: CoreConfig = CoreConfigParser.parse(asset("config.json"), appId)
    val endpoint = CorePolicy.https(asset("endpoint.txt").trim())?.takeIf { URL(it).ref == null }
    private fun asset(name: String) = app.assets.open("alsistemas/$name").bufferedReader(Charsets.UTF_8).use { it.readText() }
    fun current(): CoreConfig = runCatching { CoreConfigParser.parse(prefs.getString("cache", "").orEmpty(), appId, local) }
        .getOrNull()?.takeIf { it.configVersion >= local.configVersion } ?: local
    data class Result(val config: CoreConfig, val message: String)
    suspend fun refresh(manual: Boolean): Result = withContext(Dispatchers.IO) {
        mutex.withLock {
            val old = current()
            val url = endpoint ?: return@withLock Result(old,"API ainda não configurada. Informações locais disponíveis.")
            val now = System.currentTimeMillis()
            if (!CorePolicy.due(now,prefs.getLong("last_attempt",0),manual)) return@withLock Result(old,"Informações em cache. Aguarde antes de tentar novamente.")
            prefs.edit().putLong("last_attempt",now).commit()
            try {
                val raw = fetch(url)
                val config = CoreConfigParser.parse(raw,appId,local)
                require(config.configVersion >= old.configVersion && config.updatedAt >= old.updatedAt) { "Configuração anterior à atual." }
                require(prefs.edit().putString("cache",CoreConfigParser.cachePayload(raw)).commit()) { "Não foi possível salvar as informações." }
                Result(config,"Informações atualizadas.")
            } catch(e: CancellationException) { throw e }
            catch(e: Exception) { Result(old,"Não foi possível atualizar. Informações locais ou em cache preservadas.") }
        }
    }
    private fun fetch(endpoint: String): String {
        val connection = (URL(endpoint).openConnection() as HttpsURLConnection).apply {
            requestMethod = "GET"; connectTimeout = 8_000; readTimeout = 8_000; instanceFollowRedirects = false
            useCaches = false; setRequestProperty("Accept","application/json"); setRequestProperty("Accept-Encoding","identity")
        }
        try {
            val started = android.os.SystemClock.elapsedRealtime()
            require(connection.responseCode == 200)
            require(connection.contentLengthLong <= CorePolicy.MAX_CONFIG_BYTES)
            val out = ByteArrayOutputStream()
            connection.inputStream.use { input ->
                val b = ByteArray(8192)
                while(true) {
                    require(android.os.SystemClock.elapsedRealtime() - started < 20_000) { "Tempo limite" }
                    val n = input.read(b); if(n < 0) break
                    require(out.size()+n <= CorePolicy.MAX_CONFIG_BYTES); out.write(b,0,n)
                }
            }
            return out.toString("UTF-8")
        } finally { connection.disconnect() }
    }
    data class InstalledNotice(val kind: CorePolicy.Initial, val previous: String?, val notes: String?)
    @Suppress("DEPRECATION")
    fun initial(config: CoreConfig, installed: String): InstalledNotice {
        val previous = prefs.getString("shown_version",null)
        val info = app.packageManager.getPackageInfo(app.packageName,0)
        // Read legacy transfer metadata before the updater discards an already installed APK.
        val legacy = app.getSharedPreferences("update_transfer", Context.MODE_PRIVATE).getString("release",null)
        val pending = prefs.getString("pending_release",null)
        val matching = listOfNotNull(pending,legacy).firstNotNullOfOrNull { raw ->
            runCatching { org.json.JSONObject(raw) }.getOrNull()?.takeIf { it.optString("version") == installed }
        }
        val kind = CorePolicy.initial(previous,installed,info.lastUpdateTime > info.firstInstallTime || matching != null,config.welcome,config.updateNotice)
        val notes = matching?.optString("notes")?.let { CorePolicy.releaseNotes(it,installed) }?.takeIf { it.isNotBlank() }
            ?: CorePolicy.matchingNotes(asset("release-notes.txt"),installed)
        return InstalledNotice(kind, matching?.optString("fromVersion")?.takeIf { it.isNotBlank() } ?: previous,notes)
    }
    fun markInstalled(installed: String) { prefs.edit().putString("shown_version",installed).commit() }
    fun rememberRelease(from: String, version: String, notes: String) {
        prefs.edit().putString("pending_release",org.json.JSONObject().put("fromVersion",from).put("version",version).put("notes",notes.take(12_000)).toString()).commit()
    }
    fun promotions() = prefs.getBoolean("promotions",false)
    fun setPromotions(on: Boolean) { prefs.edit().putBoolean("promotions",on).apply() }
    fun seen(a: CoreAnnouncement): Boolean = prefs.contains("seen_${a.id}")
    fun dismissed(a: CoreAnnouncement): Boolean = prefs.getBoolean("dismissed_${a.id}",false)
    fun markSeen(a: CoreAnnouncement) { prefs.edit().putLong("seen_${a.id}",System.currentTimeMillis()).apply() }
    fun dismiss(a: CoreAnnouncement) { if(a.dismissible) prefs.edit().putBoolean("dismissed_${a.id}",true).apply() }
    fun eligible(config: CoreConfig, installed: String): List<CoreAnnouncement> = if(!config.announcementsEnabled) emptyList() else config.announcements
        .filter { CorePolicy.eligible(it,appId,installed,Instant.now()) && !dismissed(it) && (!it.promotional || promotions()) }
        .sortedWith(compareByDescending<CoreAnnouncement> { it.priority }.thenByDescending { it.published })
    fun next(config: CoreConfig, installed: String): CoreAnnouncement? = eligible(config,installed).firstOrNull {
        CorePolicy.canShow(it, prefs.getLong("seen_${it.id}",0).takeIf { n -> n > 0 },dismissed(it),promotions(),System.currentTimeMillis())
    }
    fun schedule() {
        val scheduler = app.getSystemService(JobScheduler::class.java) ?: return
        if(endpoint == null) { scheduler.cancel(JOB_ID); return }
        if(scheduler.getPendingJob(JOB_ID) == null) runCatching {
            scheduler.schedule(JobInfo.Builder(JOB_ID,ComponentName(app,CoreRefreshJob::class.java))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(CorePolicy.REFRESH_MS).build())
        }
    }
    companion object { private val mutex = Mutex(); private const val JOB_ID = 0x414C01 }
}

/** Only refreshes public configuration; never opens UI. Android may defer the job. */
class CoreRefreshJob : JobService() {
    private var work: Job? = null
    override fun onStartJob(params: JobParameters): Boolean {
        work = CoroutineScope(SupervisorJob()+Dispatchers.Main).launch {
            try { CoreRepository(applicationContext).refresh(false) }
            catch(e: CancellationException) { throw e }
            catch(_: Exception) { }
            if(isActive) jobFinished(params,false)
        }
        return true
    }
    override fun onStopJob(params: JobParameters): Boolean { work?.cancel(); work = null; return false }
    override fun onDestroy() { work?.cancel(); super.onDestroy() }
}
