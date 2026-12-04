package me.misa198.airmedy.bitchord

import androidx.compose.runtime.Composable
import dev.chrisbanes.haze.HazeState
import me.misa198.airmedy.PlaybackModel
import me.misa198.airmedy.bitchord.components.IosMenuPopover
import me.misa198.airmedy.bitchord.components.SongActionsMenu
import me.misa198.airmedy.bitchord.model.LikeStatus
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.ui.screens.isFavorite

/** BitChord's original song menu bound to Music's local library actions. */
@Composable
internal fun LocalSongMenuHost(
    song: Song?,
    tracks: List<LibraryTrack>,
    playback: PlaybackModel,
    hazeState: HazeState,
    onDismiss: () -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenArtist: (String?, String) -> Unit,
    onDeleteTrack: ((Song) -> Unit)? = null,
    onRemoveFromPlaylist: ((Song) -> Unit)? = null,
) {
    if (song == null) return
    val selectedTrack = tracks.firstOrNull { it.id == song.videoId }
    val favorite = selectedTrack?.isFavorite() == true
    IosMenuPopover(
        item = song,
        anchor = null,
        onDismiss = onDismiss,
        hazeState = hazeState,
    ) { selected ->
        SongActionsMenu(
            song = selected,
            signedIn = false,
            likeStatus = if (favorite) LikeStatus.LIKE else LikeStatus.INDIFFERENT,
            onPlayNext = {
                playback.onTrackPlayNext(selected.videoId)
                onDismiss()
            },
            onAddToQueue = {
                playback.onTrackAddToQueue(selected.videoId)
                onDismiss()
            },
            onStartRadio = {
                playback.onStartMoodRadio(selected.videoId)
                onDismiss()
            },
            onDownload = {},
            onToggleLike = { playback.onFavoriteToggle(selected.videoId, !favorite) },
            onToggleDislike = {},
            onAddToPlaylist = {
                onAddToPlaylist(selected)
                onDismiss()
            },
            onOpenAlbum = { albumId ->
                onOpenAlbum(albumId)
                onDismiss()
            },
            onOpenArtist = { artistId ->
                onOpenArtist(artistId, selected.artist)
                onDismiss()
            },
            onRemoveFromPlaylist = onRemoveFromPlaylist?.let { remove ->
                {
                    remove(selected)
                    onDismiss()
                }
            },
            onDeleteTrack = onDeleteTrack?.let { delete ->
                {
                    delete(selected)
                    onDismiss()
                }
            },
        )
    }
}
