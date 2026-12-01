package me.misa198.airmedy.update

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Streams the release APK into app-private cache while publishing byte progress. */
internal class AppUpdateDownloader(private val context: Context) {
    suspend fun download(
        update: AppUpdate,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val folder = File(context.cacheDir, "updates").apply { mkdirs() }
        val output = File(folder, "Music-${update.version}.apk")
        val connection = (URL(update.releaseUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Music-Android")
            setRequestProperty("Accept", "application/octet-stream")
        }
        try {
            check(connection.responseCode in 200..299) { "Download HTTP ${connection.responseCode}" }
            val total = connection.contentLengthLong
            if (total > 0L && output.isFile && output.length() == total) {
                onProgress(total, total)
                return@withContext output
            }
            val temporary = File(folder, "${output.name}.part")
            try {
                connection.inputStream.use { input ->
                    temporary.outputStream().use { stream ->
                        val buffer = ByteArray(DownloadBufferSize)
                        var downloaded = 0L
                        onProgress(0L, total)
                        while (true) {
                            ensureActive()
                            val read = input.read(buffer)
                            if (read < 0) break
                            stream.write(buffer, 0, read)
                            downloaded += read
                            onProgress(downloaded, total)
                        }
                        stream.fd.sync()
                    }
                }
                if (total > 0L) check(temporary.length() == total) { "Download was truncated" }
                if (!temporary.renameTo(output)) {
                    temporary.copyTo(output, overwrite = true)
                    temporary.delete()
                }
                output
            } finally {
                temporary.delete()
            }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val DownloadBufferSize = 64 * 1024
    }
}

/** Hands the completed APK to Android's package installer with a readable grant. */
internal fun installDownloadedUpdate(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", file)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "application/vnd.android.package-archive")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}
