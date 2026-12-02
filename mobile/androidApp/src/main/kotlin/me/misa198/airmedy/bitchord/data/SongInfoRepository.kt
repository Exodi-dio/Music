package me.misa198.airmedy.bitchord.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.sync.AndroidSyncRuntime

data class SongCredit(val role: String, val names: List<String>) {
    val text: String get() = names.joinToString(", ")
}

data class SongInfo(
    val album: String? = null,
    val releaseYear: String? = null,
    val releaseDate: String? = null,
    val views: String? = null,
    val likes: String? = null,
    val comments: String? = null,
    val credits: List<SongCredit> = emptyList(),
    val failed: Boolean = false,
)

/** YouTube-style compact count, preserved from BitChord for online metadata. */
fun compactCount(raw: String): String {
    val n = raw.toLongOrNull()?.takeIf { it >= 0 } ?: return raw
    val (unit, suffix) = when {
        n >= 1_000_000_000 -> 1_000_000_000L to "B"
        n >= 1_000_000 -> 1_000_000L to "M"
        n >= 1_000 -> 1_000L to "K"
        else -> return n.toString()
    }
    val whole = n / unit
    if (whole >= 10) return "$whole$suffix"
    val tenth = n % unit * 10 / unit
    val separator = java.text.DecimalFormatSymbols.getInstance().decimalSeparator
    return if (tenth == 0L) "$whole$suffix" else "$whole$separator$tenth$suffix"
}

/** Local-tag-backed Song Info; no streaming id is invented for a local track. */
object SongInfoRepository {
    suspend fun load(song: Song): SongInfo = withContext(Dispatchers.IO) {
        val track = AndroidSyncRuntime.syncStore().tracks.first().firstOrNull { it.id == song.videoId }
        val credits = buildList {
            track?.artists?.takeIf(String::isNotBlank)?.let {
                add(SongCredit("Artists", it.split(',', ';').map(String::trim).filter(String::isNotEmpty)))
            }
            track?.rawAlbumArtistNames?.takeIf(String::isNotBlank)?.let {
                add(SongCredit("Album artists", it.split(',', ';').map(String::trim).filter(String::isNotEmpty)))
            }
            track?.rawComposerNames?.takeIf(String::isNotBlank)?.let {
                add(SongCredit("Composers", it.split(',', ';').map(String::trim).filter(String::isNotEmpty)))
            }
        }
        SongInfo(
            album = song.albumName ?: track?.album?.takeIf(String::isNotBlank),
            releaseYear = track?.releaseDateForSorting?.take(4),
            releaseDate = track?.releaseDateForSorting,
            credits = credits,
        )
    }
}
