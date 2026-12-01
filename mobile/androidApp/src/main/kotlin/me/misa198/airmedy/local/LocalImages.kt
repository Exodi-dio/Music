package me.misa198.airmedy.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.net.toUri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A normalized, interactive crop. Offsets move the image inside its crop frame. */
internal data class LocalImageCrop(
    val zoom: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
)

internal data class LocalImageCropRect(val left: Int, val top: Int, val width: Int, val height: Int)

/** Pure crop geometry shared with host tests; offsets of -1/1 reach the source edges. */
internal fun localImageCropRect(
    sourceWidth: Int,
    sourceHeight: Int,
    aspectRatio: Float,
    crop: LocalImageCrop,
): LocalImageCropRect {
    require(sourceWidth > 0 && sourceHeight > 0 && aspectRatio > 0f)
    val sourceAspect = sourceWidth.toFloat() / sourceHeight.toFloat()
    val baseWidth: Int
    val baseHeight: Int
    if (sourceAspect > aspectRatio) {
        baseHeight = sourceHeight
        baseWidth = (sourceHeight * aspectRatio).roundToInt().coerceAtMost(sourceWidth)
    } else {
        baseWidth = sourceWidth
        baseHeight = (sourceWidth / aspectRatio).roundToInt().coerceAtMost(sourceHeight)
    }
    val zoom = crop.zoom.coerceIn(1f, 4f)
    val width = (baseWidth / zoom).roundToInt().coerceIn(1, sourceWidth)
    val height = (baseHeight / zoom).roundToInt().coerceIn(1, sourceHeight)
    val availableX = (sourceWidth - width).toFloat()
    val availableY = (sourceHeight - height).toFloat()
    val left = (availableX * (1f - crop.offsetX.coerceIn(-1f, 1f)) / 2f).roundToInt()
        .coerceIn(0, sourceWidth - width)
    val top = (availableY * (1f - crop.offsetY.coerceIn(-1f, 1f)) / 2f).roundToInt()
        .coerceIn(0, sourceHeight - height)
    return LocalImageCropRect(left, top, width, height)
}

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
        crop: LocalImageCrop = LocalImageCrop(),
    ): String = withContext(Dispatchers.IO) {
        val bitmap = decodeCropped(context, uri, aspectRatio, targetWidth, crop)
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

    /** Applies the interactive crop once, before the normal private-storage save. */
    suspend fun cropToCache(
        context: Context,
        uri: Uri,
        aspectRatio: Float,
        targetWidth: Int,
        crop: LocalImageCrop,
    ): Uri = withContext(Dispatchers.IO) {
        val bitmap = decodeCropped(context, uri, aspectRatio, targetWidth, crop)
        val folder = File(context.cacheDir, "profile_crops").apply { mkdirs() }
        val output = File(folder, "${UUID.randomUUID()}.webp")
        try {
            FileOutputStream(output).use { stream ->
                check(bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, ImageQuality, stream)) {
                    "Could not encode cropped image"
                }
            }
        } finally {
            bitmap.recycle()
        }
        output.toUri()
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
        crop: LocalImageCrop = LocalImageCrop(),
    ): Bitmap {
        val source = decodeSampled(context, uri)
            ?: throw IllegalArgumentException("Image could not be decoded")
        val sourceWidth = source.width
        val sourceHeight = source.height
        require(sourceWidth > 0 && sourceHeight > 0) { "Image has no pixels" }
        val cropRect = localImageCropRect(sourceWidth, sourceHeight, aspectRatio, crop)
        val cropWidth = cropRect.width
        val cropHeight = cropRect.height
        val cropped = Bitmap.createBitmap(source, cropRect.left, cropRect.top, cropWidth, cropHeight)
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
