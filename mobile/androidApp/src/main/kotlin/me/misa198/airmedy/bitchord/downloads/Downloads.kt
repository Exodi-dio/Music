package me.misa198.airmedy.bitchord.downloads

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import me.misa198.airmedy.local.LocalLibraryRuntime
import me.misa198.airmedy.sync.AndroidSyncRuntime

/** BitChord's download-row states. Local files already occupy the saved state. */
sealed interface DownloadState {
    data object Queued : DownloadState
    data class Running(val fraction: Float) : DownloadState
    data class Failed(val reason: String) : DownloadState
}

/** A release downloaded as a collection, used by BitChord's optional folder UI. */
data class DownloadedCollection(
    val id: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String?,
    val playlist: Boolean,
    val songs: List<me.misa198.airmedy.bitchord.model.Song>,
)

/** Maps BitChord's saved/download UI to Music's real local documents. */
object Downloads {
    fun pageIdFor(id: String): String = "local:download:$id"
    val active = MutableStateFlow<Map<String, DownloadState>>(emptyMap())
    val requested = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    val saved = MutableStateFlow<Map<String, String>>(emptyMap())

    suspend fun savedUri(context: Context, trackId: String): Uri? =
        AndroidSyncRuntime.syncStore().tracks.first().firstOrNull { it.id == trackId }
            ?.audioPath?.takeIf(String::isNotBlank)?.let(Uri::parse)

    fun dismissFailure(trackId: String) = Unit
    fun cancel(trackId: String) = Unit

    suspend fun delete(context: Context, trackId: String) {
        LocalLibraryRuntime.deleteTracks(setOf(trackId))
    }
}
