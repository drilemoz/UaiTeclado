package alsistemas.uaiteclado

import android.app.ActivityManager
import android.app.Application
import android.app.ApplicationExitInfo
import android.content.Context
import android.os.Build
import android.os.Process
import androidx.annotation.RequiresApi
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean

/** App and IME use the same process. Install before either component is created. */
class UaiApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        runCatching { CrashDiagnostics.install(this) }.onFailure {
            android.util.Log.w("UaiDiagnostic", "Coletor indisponível")
        }
    }
}

internal object CrashDiagnostics {
    @Volatile private var journal: DiagnosticJournal? = null
    @Volatile private var lastStage = DiagnosticEvent.PROCESS_STARTED
    private val handlingFatal = AtomicBoolean(false)
    private val started = System.currentTimeMillis()

    @Synchronized fun install(context: Context) {
        if (journal != null) return
        journal = DiagnosticJournal(File(context.filesDir, "ime-diagnostics"))
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                if (handlingFatal.compareAndSet(false, true)) failure(DiagnosticEvent.UNCAUGHT_EXCEPTION, error)
            } finally {
                // Never swallow a fatal error or replace Android's normal crash handling.
                if (previous != null) previous.uncaughtException(thread, error)
                else Process.killProcess(Process.myPid())
            }
        }
        event(DiagnosticEvent.PROCESS_STARTED)
    }

    private fun header(event: DiagnosticEvent): String =
        "${diagnosticTime(System.currentTimeMillis())} | pid=${Process.myPid()} | ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) | $event"

    fun event(event: DiagnosticEvent) {
        lastStage = event
        runCatching { journal?.event(header(event)) }.onFailure { android.util.Log.w("UaiDiagnostic", "Falha ao gravar etapa") }
    }

    fun failure(event: DiagnosticEvent, error: Throwable) {
        runCatching {
            val thread = if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) "principal" else "worker"
            journal?.failure("${header(event)} | thread=$thread | última etapa=$lastStage", error)
        }.onFailure { android.util.Log.w("UaiDiagnostic", "Falha ao gravar erro") }
    }

    fun clearLocal(): Boolean = runCatching { journal?.clear() == true }.getOrDefault(false)

    /** Call from an IO dispatcher. Only metadata, no descriptions or trace streams. */
    fun report(context: Context): String = buildString {
        appendLine("Uai Teclado ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) | Android API ${Build.VERSION.SDK_INT}")
        appendLine("Processo atual: pid=${Process.myPid()} | início=${diagnosticTime(started)} | última etapa=$lastStage")
        appendLine()
        appendLine(runCatching { journal?.report() ?: "Coletor local indisponível." }.getOrDefault("Não foi possível ler os registros locais."))
        appendLine("ENCERRAMENTOS INFORMADOS PELO ANDROID (até 12)")
        if (Build.VERSION.SDK_INT >= 30) {
            appendLine(runCatching { historicalExits(context) }.getOrDefault("Histórico do sistema indisponível."))
        } else appendLine("Disponível a partir do Android 11 (API 30).")
    }

    @RequiresApi(30)
    private fun historicalExits(context: Context): String {
        val manager = context.getSystemService(ActivityManager::class.java) ?: return "Serviço indisponível."
        val exits = manager.getHistoricalProcessExitReasons(context.packageName, 0, 12)
        return exits.joinToString("\n") { exit ->
            val reason = when (exit.reason) {
                ApplicationExitInfo.REASON_CRASH -> "Crash Java/Kotlin"
                ApplicationExitInfo.REASON_CRASH_NATIVE -> "Crash nativo"
                ApplicationExitInfo.REASON_ANR -> "ANR (sem resposta)"
                ApplicationExitInfo.REASON_LOW_MEMORY -> "Pouca memória"
                ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "Falha de inicialização"
                ApplicationExitInfo.REASON_SIGNALED -> "Sinal do sistema"
                ApplicationExitInfo.REASON_USER_REQUESTED -> "Solicitação do usuário/sistema"
                ApplicationExitInfo.REASON_EXIT_SELF -> "Saída voluntária"
                else -> "Outro motivo"
            }
            "${diagnosticTime(exit.timestamp)} | pid=${exit.pid} | $reason (${exit.reason}) | status=${exit.status}"
        }.ifBlank { "Nenhum encerramento retornado pelo Android." }
    }
}
