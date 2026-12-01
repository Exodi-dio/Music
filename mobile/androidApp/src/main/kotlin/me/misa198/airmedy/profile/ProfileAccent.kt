package me.misa198.airmedy.profile

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import java.io.File
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Extracts one restrained hue from the owner's imagery, never a full Material You palette. */
@Composable
internal fun rememberProfileAccent(profile: HomeProfile): Color? {
    val context = LocalContext.current
    val path = profile.bannerPath.takeIf { profile.bannerEnabled && !it.isNullOrBlank() }
        ?: profile.avatarPath?.takeIf(String::isNotBlank)
    var accent by remember { mutableStateOf<Color?>(null) }
    LaunchedEffect(path, profile.revision) {
        accent = if (path == null) null else withContext(Dispatchers.IO) {
            extractProfileAccent(context, path)?.let(::Color)
        }
    }
    return accent
}

private fun extractProfileAccent(context: Context, storedPath: String): Int? {
    val stored = File(storedPath)
    val file = if (stored.isAbsolute) stored else File(context.filesDir, storedPath)
    if (!file.isFile) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (max(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 64) sample *= 2
    val bitmap = BitmapFactory.decodeFile(
        file.absolutePath,
        BitmapFactory.Options().apply { inSampleSize = sample },
    ) ?: return null
    return try {
        val weights = DoubleArray(24)
        val hsv = FloatArray(3)
        var totalSaturation = 0.0
        var totalValue = 0.0
        var totalWeight = 0.0
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        pixels.forEach { pixel ->
            android.graphics.Color.colorToHSV(pixel, hsv)
            val saturation = hsv[1]
            val value = hsv[2]
            if (saturation >= 0.16f && value >= 0.14f && value <= 0.98f) {
                val weight = saturation.toDouble() * (0.35 + 0.65 * value)
                val bucket = (hsv[0].toInt() / 15).coerceIn(0, 23)
                weights[bucket] += weight
                totalSaturation += saturation * weight
                totalValue += value * weight
                totalWeight += weight
            }
        }
        if (totalWeight <= 0.0) return null
        val dominant = weights.indices.maxByOrNull(weights::get) ?: return null
        // Keep the hue recognizable but mute saturation/brightness so the black
        // and white shell remains in charge of contrast and hierarchy.
        val hue = dominant * 15f + 7.5f
        val saturation = (totalSaturation / totalWeight).toFloat().coerceIn(0.20f, 0.46f)
        val value = (totalValue / totalWeight).toFloat().coerceIn(0.42f, 0.72f)
        android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, value))
    } finally {
        bitmap.recycle()
    }
}
