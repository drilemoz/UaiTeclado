package alsistemas.uaiteclado

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.View
import androidx.core.content.FileProvider
import java.io.File
import java.util.UUID
import kotlin.math.sqrt

/** Explicit snapshot of the IME's own view only; never uses screen projection or accessibility. */
internal object KeyboardCapture {
    private const val MAX_PIXELS = 4_000_000L
    fun render(view: View): Bitmap? {
        val width = view.width
        val height = view.height
        if (!view.isAttachedToWindow || !view.isShown || width <= 0 || height <= 0) return null
        val pixels = width.toLong() * height.toLong()
        val scale = if (pixels > MAX_PIXELS) sqrt(MAX_PIXELS.toDouble() / pixels).toFloat() else 1f
        var bitmap: Bitmap? = null
        return try {
            val image = Bitmap.createBitmap((width * scale).toInt().coerceAtLeast(1), (height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
            bitmap = image
            val canvas = Canvas(image)
            canvas.scale(scale, scale)
            view.draw(canvas)
            image
        } catch (_: RuntimeException) { bitmap?.recycle(); null }
          catch (_: OutOfMemoryError) { bitmap?.recycle(); null }
    }

    /** Called off the UI thread. Pending MediaStore entries are removed on failure. */
    fun save(context: Context, image: Bitmap): Uri? {
        val name = "UaiTeclado_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.png"
        if (Build.VERSION.SDK_INT >= 29) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/UaiTeclado")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
            var published = false
            try {
                val written = resolver.openOutputStream(uri)?.use { image.compress(Bitmap.CompressFormat.PNG, 100, it) } ?: false
                if (!written) return null
                published = resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null) > 0
                return if (published) uri else null
            } finally {
                if (!published) runCatching { resolver.delete(uri, null, null) }
            }
        }
        // API 26–28: share an app-cache PNG without requesting legacy storage permission.
        val folder = File(context.cacheDir, "keyboard-captures")
        if (!folder.isDirectory && !folder.mkdirs()) return null
        folder.listFiles()?.filter { it.isFile && it.lastModified() < System.currentTimeMillis() - 86_400_000L }?.forEach { it.delete() }
        val file = File(folder, name)
        var ready = false
        try {
            if (!file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }) return null
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.captures", file)
            ready = true
            return uri
        } finally { if (!ready) file.delete() }
    }

    fun shareIntent(uri: Uri): Intent {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri("Captura do Uai Teclado", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, "Compartilhar captura do teclado").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}

/** Separate authority: does not expose update APKs or other files. */
class KeyboardCaptureProvider : FileProvider()
