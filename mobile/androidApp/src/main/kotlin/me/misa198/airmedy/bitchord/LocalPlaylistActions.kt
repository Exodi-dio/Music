package me.misa198.airmedy.bitchord

import me.misa198.airmedy.bitchord.model.Song

internal fun addSongsToMusicPlaylist(
    playlistId: String,
    favoritesPlaylistId: String,
    songs: List<Song>,
    onMembershipChange: (String, List<String>, Boolean) -> Unit,
    onFavoriteToggle: (String, Boolean) -> Unit,
) {
    val trackIds = songs.map { it.videoId }.filter(String::isNotBlank).distinct()
    if (trackIds.isEmpty()) return
    if (playlistId == favoritesPlaylistId) {
        trackIds.forEach { onFavoriteToggle(it, true) }
    } else {
        onMembershipChange(playlistId, trackIds, true)
    }
}

internal fun createMusicPlaylist(
    rawTitle: String,
    songs: List<Song>,
    onCreate: (String) -> Unit,
    onCreateWithTracks: (String, List<String>) -> Unit,
) {
    val title = rawTitle.trim()
    if (title.isEmpty()) return
    val trackIds = songs.map { it.videoId }.filter(String::isNotBlank).distinct()
    if (trackIds.isEmpty()) onCreate(title) else onCreateWithTracks(title, trackIds)
}
