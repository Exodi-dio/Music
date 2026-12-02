package me.misa198.airmedy.bitchord.data.webdav

import kotlinx.coroutines.flow.MutableStateFlow
import me.misa198.airmedy.bitchord.model.Song

/** WebDAV is not configured by Music; its upload row remains absent. */
object WebDavUploads {
    sealed interface TrackState {
        data class Running(val fraction: Float) : TrackState
        data class Failed(val reason: String) : TrackState
    }

    val active = MutableStateFlow<Map<String, TrackState>>(emptyMap())
    fun isUploadable(song: Song): Boolean = false
}
