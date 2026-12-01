package me.misa198.airmedy.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Shared, robust image decoding/cropping for locally persisted artwork. */
internal object LocalImages {
    private const val ImageQuality = 92
    private const val MaxDecodeDimension = 2048

    suspend fun store(
        context: Context,
        uri: Uri,
        directory: String,
        baseName: String,
        aspectRatio: Float,
        targetWidth: Int,
    ): String = withContext(Dispatchers.IO) {
        val bitmap = decodeCropped(context, uri, aspectRatio, targetWidth)
        val folder = File(context.filesDir, directory).apply { mkdirs() }
        val fileName = "$baseName-${UUID.randomUUID()}.webp"
        val output = File(folder, fileName)
        val temporary = File(folder, "$fileName.tmp")
        try {
            FileOutputStream(temporary).use { stream ->
                check(bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, ImageQuality, stream)) {
                    "Could not encode image"
                }
            }
            if (!temporary.renameTo(output)) {
                temporary.copyTo(output, overwrite = true)
                temporary.delete()
            }
        } finally {
            bitmap.recycle()
            temporary.delete()
        }
        "$directory/$fileName"
    }

    fun delete(context: Context, relativePath: String?) {
        if (relativePath.isNullOrBlank()) return
        val file = File(relativePath)
        val target = if (file.isAbsolute) file else File(context.filesDir, relativePath)
        if (target.isFile) target.delete()
    }

    private fun decodeCropped(
        context: Context,
        uri: Uri,
        aspectRatio: Float,
        targetWidth: Int,
    ): Bitmap {
        val source = decodeSampled(context, uri)
            ?: throw IllegalArgumentException("Image could not be decoded")
        val sourceWidth = source.width
        val sourceHeight = source.height
        require(sourceWidth > 0 && sourceHeight > 0) { "Image has no pixels" }
        val sourceAspect = sourceWidth.toFloat() / sourceHeight.toFloat()
        val cropWidth: Int
        val cropHeight: Int
        if (sourceAspect > aspectRatio) {
            cropHeight = sourceHeight
            cropWidth = (sourceHeight * aspectRatio).roundToInt().coerceAtMost(sourceWidth)
        } else {
            cropWidth = sourceWidth
            cropHeight = (sourceWidth / aspectRatio).roundToInt().coerceAtMost(sourceHeight)
        }
        val left = (sourceWidth - cropWidth) / 2
        val top = (sourceHeight - cropHeight) / 2
        val cropped = Bitmap.createBitmap(source, left, top, cropWidth, cropHeight)
        if (cropped !== source) source.recycle()
        val width = min(cropWidth, targetWidth).coerceAtLeast(1)
        val height = (width / aspectRatio).roundToInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(cropped, width, height, true)
        if (scaled !== cropped) cropped.recycle()
        return scaled
    }

    private fun decodeSampled(context: Context, uri: Uri): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sampleSize = 1
        while (max(bounds.outWidth, bounds.outHeight) / (sampleSize * 2) >= MaxDecodeDimension) {
            sampleSize *= 2
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }
    }
}
