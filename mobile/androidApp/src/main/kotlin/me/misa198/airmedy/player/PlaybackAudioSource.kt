package me.misa198.airmedy.player

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Log
import java.io.File

private const val ContentSchemePrefix = "content://"

/** Kept free of android.net.Uri so host tests exercise the same decision as the device. */
internal fun isContentAudioSource(source: String): Boolean =
    source.regionMatches(0, ContentSchemePrefix, 0, ContentSchemePrefix.length, ignoreCase = true)

internal fun openPlaybackAudioDescriptor(context: Context, source: String): ParcelFileDescriptor {
    if (isContentAudioSource(source)) {
        val uri = Uri.parse(source)
        return runCatching { context.contentResolver.openFileDescriptor(uri, "r") }
            .getOrElse { error ->
                Log.w(PlaybackLogTag, "openFileDescriptor failed; trying asset descriptor", error)
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.parcelFileDescriptor
            } ?: throw IllegalArgumentException("Audio provider did not supply a readable file")
    }
    return ParcelFileDescriptor.open(File(source), ParcelFileDescriptor.MODE_READ_ONLY)
}

internal fun canOpenPlaybackAudioSource(context: Context, source: String?): Boolean {
    if (source.isNullOrBlank()) return false
    return runCatching { openPlaybackAudioDescriptor(context, source).use { } }
        .onFailure { error -> Log.w(PlaybackLogTag, "Cannot open audio source", error) }
        .isSuccess
}
