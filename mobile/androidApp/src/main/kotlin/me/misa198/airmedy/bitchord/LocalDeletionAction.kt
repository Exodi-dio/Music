package me.misa198.airmedy.bitchord

import me.misa198.airmedy.bitchord.model.Song

internal fun confirmTrackDeletion(confirmed: Boolean, song: Song?, onDelete: (String) -> Unit) {
    if (confirmed && song != null) onDelete(song.videoId)
}
