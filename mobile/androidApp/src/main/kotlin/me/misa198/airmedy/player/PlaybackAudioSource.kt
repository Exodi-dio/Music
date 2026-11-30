package me.misa198.airmedy.player

import android.content.Context
import android.net.Uri
import android.os.ParcelFileDescriptor
import java.io.File

internal fun isContentAudioSource(source: String): Boolean =
    runCatching { Uri.parse(source).scheme.equals("content", ignoreCase = true) }.getOrDefault(false)

internal fun openPlaybackAudioDescriptor(context: Context, source: String): ParcelFileDescriptor {
    if (isContentAudioSource(source)) {
        return context.contentResolver.openFileDescriptor(Uri.parse(source), "r")
            ?: throw IllegalArgumentException("Audio provider did not supply a readable file")
    }
    return ParcelFileDescriptor.open(File(source), ParcelFileDescriptor.MODE_READ_ONLY)
}

internal fun canOpenPlaybackAudioSource(context: Context, source: String?): Boolean {
    if (source.isNullOrBlank()) return false
    return runCatching { openPlaybackAudioDescriptor(context, source).use { } }.isSuccess
}
