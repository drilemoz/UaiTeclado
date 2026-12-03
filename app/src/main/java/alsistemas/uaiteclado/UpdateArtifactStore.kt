package alsistemas.uaiteclado

import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.IOException
import java.security.MessageDigest

/** Private update files and streaming I/O, independent of Android and UI state. */
internal class UpdateArtifactStore(val storage: File) {
    val partial = File(storage, "download.part")
    val apk = File(File(storage, "verified"), "update.apk")

    init { storage.mkdirs(); apk.parentFile?.mkdirs() }

    fun bytes(size: Long): Long = (if (apk.exists()) apk.length() else partial.length()).coerceIn(0, size)

    fun clear(): Boolean {
        val partialRemoved = remove(partial)
        val apkRemoved = remove(apk)
        return partialRemoved && apkRemoved
    }

    fun remove(file: File): Boolean = !file.exists() || file.delete()

    fun prepare(size: Long) {
        if (apk.exists() && apk.length() != size) require(remove(apk)) { "Não foi possível remover o APK inválido." }
        if (partial.length() > size) require(remove(partial)) { "Não foi possível remover o download inválido." }
    }

    /** Never open/truncate a partial file if pause was requested while connecting. */
    fun copy(input: InputStream, offset: Long, size: Long, running: () -> Boolean, progress: (Long) -> Unit) {
        require(offset in 0 until size)
        if (!running()) return
        require(offset == 0L || partial.length() == offset) { "Download parcial alterado. Tente novamente." }
        var bytes = offset
        // Delay opening the output until there are bytes to persist. A pause or
        // network failure during the first read must not destroy an older partial.
        var output: FileOutputStream? = null
        val buffer = ByteArray(64 * 1024)
        try {
            while (running()) {
                val n = input.read(buffer)
                if (n < 0 || !running()) break
                if (n == 0) continue
                if (n.toLong() > size - bytes) throw IOException("Arquivo maior que o esperado.")
                val writer = output ?: FileOutputStream(partial, offset > 0).also { output = it }
                writer.write(buffer, 0, n)
                bytes += n
                progress(bytes)
            }
        } finally {
            output?.use { it.fd.sync() }
        }
    }

    fun verifyHash(file: File, size: Long, digest: String) {
        require(file.isFile && file.length() == size) { "Tamanho do APK incorreto." }
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { stream ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = stream.read(buffer)
                if (n < 0) break
                md.update(buffer, 0, n)
            }
        }
        val hash = md.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
        require("sha256:$hash".equals(digest, true)) { "SHA-256 incorreto. Baixe novamente." }
    }
}
