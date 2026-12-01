package me.misa198.airmedy.local

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import java.io.File

internal data class LocalTrackDeletionResult(val deleted: Int, val failed: Int)

/** Deletes one user-visible audio file without copying or moving the library. */
internal fun deleteLocalAudioSource(context: Context, source: String): Boolean {
    if (source.startsWith("content://", ignoreCase = true)) {
        return runCatching {
            DocumentsContract.deleteDocument(context.contentResolver, Uri.parse(source))
        }.onFailure { error ->
            Log.w("LocalLibrary", "Document provider refused track deletion", error)
        }.getOrDefault(false)
    }
    val file = File(source)
    return !file.exists() || file.delete()
}
