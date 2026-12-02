package me.misa198.airmedy.bitchord.adapter

import me.misa198.airmedy.bitchord.data.OfflinePlaylists
import me.misa198.airmedy.bitchord.model.BrowseType
import me.misa198.airmedy.bitchord.model.DetailPage
import me.misa198.airmedy.bitchord.model.HomeShelf
import me.misa198.airmedy.bitchord.model.ShelfItem
import me.misa198.airmedy.bitchord.model.UiState
import me.misa198.airmedy.ui.screens.AlbumDetailsUiState
import me.misa198.airmedy.ui.screens.ArtistDetailsUiState
import me.misa198.airmedy.ui.screens.GenreDetailsUiState
import me.misa198.airmedy.ui.screens.PlaylistDetailsUiState
import me.misa198.airmedy.ui.screens.albumDetailsUiStateFor
import me.misa198.airmedy.ui.screens.artistDetailsUiStateFor
import me.misa198.airmedy.ui.screens.genreDetailsUiStateFor
import me.misa198.airmedy.ui.screens.playlistDetailsUiStateFor

/** Builds BitChord's online detail models from Music's local projections. */
internal class MusicDetailAdapter(private val songs: MusicSongAdapter) {
    fun artist(state: ArtistDetailsUiState, artistId: String): DetailPage? {
        val selected = artistDetailsUiStateFor(state, artistId)
        val artist = selected.artist ?: return null
        val albums = selected.albums.sortedByDescending { it.releaseDate.ifEmpty { it.originalDate } }
        return DetailPage(
            browseId = artist.id,
            title = artist.name,
            subtitle = "Artist",
            thumbnailUrl = songs.artworkUrl(artist.artworkPath),
            songs = UiState.Success(selected.tracks.map { songs.song(it) }),
            type = BrowseType.ARTIST,
            sections = listOfNotNull(
                HomeShelf(
                    title = "Albums",
                    items = albums.map { album ->
                        ShelfItem(
                            title = album.title,
                            subtitle = album.artist,
                            thumbnailUrl = songs.artworkUrl(album.artworkPath),
                            videoId = null,
                            browseId = album.id,
                        )
                    },
                ).takeIf { it.items.isNotEmpty() },
            ),
        )
    }

    fun album(state: AlbumDetailsUiState, albumId: String): DetailPage? {
        val selected = albumDetailsUiStateFor(state, albumId)
        val album = selected.album ?: return null
        return DetailPage(
            browseId = album.id,
            title = album.title,
            subtitle = listOfNotNull(
                album.artist.takeIf(String::isNotBlank),
                album.releaseDate.take(4).takeIf(String::isNotBlank),
            ).joinToString(" • "),
            thumbnailUrl = songs.artworkUrl(album.artworkPath),
            songs = UiState.Success(selected.tracks.map { songs.song(it) }),
            type = BrowseType.ALBUM,
        )
    }

    fun genre(state: GenreDetailsUiState, genreId: String): DetailPage? {
        val selected = genreDetailsUiStateFor(state, genreId)
        val genre = selected.genre ?: return null
        return DetailPage(
            browseId = genre.id,
            title = genre.name,
            subtitle = "${selected.tracks.size} songs",
            thumbnailUrl = selected.tracks.firstNotNullOfOrNull { it.artworkPath }?.let(songs::artworkUrl),
            songs = UiState.Success(selected.tracks.map { songs.song(it) }),
            type = BrowseType.OTHER,
            sections = listOfNotNull(
                HomeShelf(
                    title = "Albums",
                    items = selected.albums.map { album ->
                        ShelfItem(album.title, album.artist, songs.artworkUrl(album.artworkPath), null, album.id)
                    },
                ).takeIf { it.items.isNotEmpty() },
            ),
        )
    }

    fun playlist(state: PlaylistDetailsUiState, playlistId: String): DetailPage? {
        val selected = playlistDetailsUiStateFor(state, playlistId)
        val playlist = selected.playlist ?: return null
        val liked = playlistId == me.misa198.airmedy.ui.screens.FavoritesPlaylistId
        return DetailPage(
            browseId = if (liked) OfflinePlaylists.PREFIX + OfflinePlaylists.LIKED_ID else playlist.id,
            title = playlist.name,
            subtitle = "${selected.tracks.size} songs",
            thumbnailUrl = songs.artworkUrl(selected.artworkPaths.firstOrNull()),
            songs = UiState.Success(selected.tracks.map { songs.song(it) }),
            type = BrowseType.PLAYLIST,
        )
    }
}
