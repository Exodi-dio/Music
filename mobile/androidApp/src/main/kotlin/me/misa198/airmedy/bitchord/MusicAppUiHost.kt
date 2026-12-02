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
import me.misa198.airmedy.bitchord.settings.LibrarySort
import me.misa198.airmedy.bitchord.canvas.CanvasArtwork
import me.misa198.airmedy.bitchord.canvas.CanvasRepository

private val Context.bitChordUiDataStore by preferencesDataStore(name = "bitchord_ui")

/** Local/offline answers for the shared BitChord screens and track rows. */
internal class MusicAppUiHost(
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : AppUiHost {
    override val swipeToPlayNext = MutableStateFlow(false)
    override val pinnedPlaylists = MutableStateFlow<List<String>>(emptyList())
    override val librarySort = MutableStateFlow(LibrarySort.DEFAULT)

    init {
        scope.launch {
            val swipeKey = booleanPreferencesKey("swipeToPlayNext")
            val pinnedKey = stringPreferencesKey("pinnedPlaylists")
            val sortKey = stringPreferencesKey("librarySort")
            val preferences = context.bitChordUiDataStore.data.first()
            swipeToPlayNext.value = preferences[swipeKey] ?: false
            pinnedPlaylists.value = preferences[pinnedKey].orEmpty().split(',').filter(String::isNotBlank)
            librarySort.value = LibrarySort.entries.firstOrNull { it.name == preferences[sortKey] } ?: LibrarySort.DEFAULT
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
    }

    @Composable
    override fun downloadedIds(): Set<String> = emptySet()

    override suspend fun releaseMotion(album: String, artist: String): CanvasArtwork? =
        CanvasRepository.canvasForAlbum(album, artist)
}
