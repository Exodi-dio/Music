package me.misa198.airmedy.bitchord

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import me.misa198.airmedy.bitchord.settings.LibrarySort
import me.misa198.airmedy.bitchord.settings.SongSort
import me.misa198.airmedy.bitchord.canvas.CanvasArtwork
import me.misa198.airmedy.bitchord.canvas.CanvasRepository

private val Context.bitChordUiDataStore by preferencesDataStore(name = "bitchord_ui")

internal fun decodeDetailSongSorts(raw: String?): Map<String, SongSort> = runCatching {
    Json.decodeFromString<Map<String, String>>(raw.orEmpty())
        .mapNotNull { (browseId, sortName) ->
            SongSort.entries.firstOrNull { it.name == sortName }?.let { browseId to it }
        }.toMap()
}.getOrDefault(emptyMap())

internal fun encodeDetailSongSorts(sorts: Map<String, SongSort>): String =
    Json.encodeToString(sorts.toSortedMap().mapValues { it.value.name })

internal const val MaxPinnedPlaylists = 5

internal data class PlaylistPinToggle(val playlistIds: List<String>, val isPinned: Boolean)

internal fun playlistPinsAfterToggle(
    pinned: List<String>,
    browseId: String,
    maximum: Int = MaxPinnedPlaylists,
): PlaylistPinToggle {
    if (browseId.isBlank()) return PlaylistPinToggle(pinned, false)
    if (browseId in pinned) return PlaylistPinToggle(pinned.filterNot { it == browseId }, false)
    if (pinned.size >= maximum) return PlaylistPinToggle(pinned, false)
    return PlaylistPinToggle(pinned + browseId, true)
}

/** Local/offline answers for the shared BitChord screens and track rows. */
internal class MusicAppUiHost(
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : AppUiHost {
    override val swipeToPlayNext = MutableStateFlow(false)
    override val pinnedPlaylists = MutableStateFlow<List<String>>(emptyList())
    override val librarySort = MutableStateFlow(LibrarySort.DEFAULT)
    override val detailSongSorts = MutableStateFlow<Map<String, SongSort>>(emptyMap())

    override fun setLibrarySort(sort: LibrarySort) {
        librarySort.value = sort
    }

    override fun togglePinnedPlaylist(browseId: String): Boolean {
        val result = playlistPinsAfterToggle(pinnedPlaylists.value, browseId)
        pinnedPlaylists.value = result.playlistIds
        return result.isPinned
    }

    override fun setDetailSongSort(browseId: String, sort: SongSort) {
        if (browseId.isBlank()) return
        detailSongSorts.value = detailSongSorts.value.toMutableMap().apply {
            if (sort == SongSort.DEFAULT) remove(browseId) else put(browseId, sort)
        }
    }

    init {
        scope.launch {
            val swipeKey = booleanPreferencesKey("swipeToPlayNext")
            val pinnedKey = stringPreferencesKey("pinnedPlaylists")
            val sortKey = stringPreferencesKey("librarySort")
            val detailSortsKey = stringPreferencesKey("detailSongSorts")
            val preferences = context.bitChordUiDataStore.data.first()
            swipeToPlayNext.value = preferences[swipeKey] ?: false
            pinnedPlaylists.value = preferences[pinnedKey].orEmpty().split(',').filter(String::isNotBlank)
            librarySort.value = LibrarySort.entries.firstOrNull { it.name == preferences[sortKey] } ?: LibrarySort.DEFAULT
            detailSongSorts.value = decodeDetailSongSorts(preferences[detailSortsKey])
            swipeToPlayNext.drop(1).collect { value ->
                context.bitChordUiDataStore.edit { it[swipeKey] = value }
            }
        }
        scope.launch {
            pinnedPlaylists.drop(1).collect { value ->
                context.bitChordUiDataStore.edit { it[stringPreferencesKey("pinnedPlaylists")] = value.joinToString(",") }
            }
        }
        scope.launch {
            librarySort.drop(1).collect { value ->
                context.bitChordUiDataStore.edit { it[stringPreferencesKey("librarySort")] = value.name }
            }
        }
        scope.launch {
            detailSongSorts.drop(1).collect { value ->
                val serialized = encodeDetailSongSorts(value)
                context.bitChordUiDataStore.edit { it[stringPreferencesKey("detailSongSorts")] = serialized }
            }
        }
    }

    @Composable
    override fun downloadedIds(): Set<String> = emptySet()

    override suspend fun releaseMotion(album: String, artist: String): CanvasArtwork? =
        CanvasRepository.canvasForAlbum(album, artist)
}
