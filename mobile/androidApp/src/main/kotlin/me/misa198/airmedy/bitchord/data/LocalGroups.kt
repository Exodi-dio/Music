package me.misa198.airmedy.bitchord.data

import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.settings.LocalMusicSort
import java.util.Locale

/** BitChord's stable local-group id rules and pure local-list behavior. */
object LocalGroups {
    const val PREFIX = "local:group:"
    private const val ALBUM = "album"
    private const val ARTIST = "artist"
    private const val FOLDER = "folder"

    fun albumPageId(folderId: String, name: String): String = "$PREFIX$ALBUM:${folderId.removePrefix("local:")}:$name"
    fun artistPageId(folderId: String, name: String): String = "$PREFIX$ARTIST:${folderId.removePrefix("local:")}:$name"
    fun directoryPageId(folderId: String, path: String): String = "$PREFIX$FOLDER:${folderId.removePrefix("local:")}:$path"
    fun isArtist(browseId: String): Boolean = browseId.startsWith("$PREFIX$ARTIST:")
    fun isDirectory(browseId: String): Boolean = browseId.startsWith("$PREFIX$FOLDER:")
    fun folderOf(browseId: String?): String? {
        if (browseId == null || !browseId.startsWith(PREFIX)) return null
        val parts = browseId.removePrefix(PREFIX).split(':', limit = 3)
        return parts.getOrNull(1)?.takeIf(String::isNotEmpty)?.let { "local:$it" }
    }
}

fun Song.matchesSearch(query: String): Boolean =
    title.contains(query, ignoreCase = true) ||
        artist.contains(query, ignoreCase = true) ||
        albumName?.contains(query, ignoreCase = true) == true

fun List<Song>.sortedForLibrary(order: LocalMusicSort): List<Song> = when (order) {
    LocalMusicSort.TITLE_ASC -> sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
    LocalMusicSort.TITLE_DESC -> sortedWith(compareByDescending<Song> { it.title.lowercase(Locale.ROOT) })
    LocalMusicSort.DATE_ADDED -> sortedWith(
        compareByDescending<Song> { it.localDateAddedSeconds ?: Long.MIN_VALUE }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title },
    )
    LocalMusicSort.DATE_MODIFIED -> sortedWith(
        compareByDescending<Song> { it.localDateModifiedSeconds ?: Long.MIN_VALUE }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title },
    )
}

fun List<Song>.sortedForAlbum(): List<Song> {
    if (none { it.trackNumber != null }) return this
    return sortedWith(
        compareBy<Song> { it.trackNumber ?: Int.MAX_VALUE }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.title },
    )
}

fun List<Song>.useTrackTags(): Boolean {
    if (isEmpty() || none { it.trackNumber != null }) return false
    val album = first().albumName ?: return false
    return all { it.albumName == album }
}
