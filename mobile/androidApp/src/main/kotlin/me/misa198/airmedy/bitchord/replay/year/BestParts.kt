package me.misa198.airmedy.bitchord.replay.year

import android.content.Context
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.flow.first
import me.misa198.airmedy.bitchord.adapter.bitChordLyrics
import me.misa198.airmedy.bitchord.lyrics.LyricLine
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.model.durationMillis
import me.misa198.airmedy.bitchord.settings.AppSettings
import me.misa198.airmedy.sync.AndroidSyncRuntime

/** Local-lyrics-backed best-part selection for Replay Year; no streaming lookup. */
object BestParts {
    private val starts = ConcurrentHashMap<String, BestPartStart>()

    fun known(videoId: String): BestPartStart? = starts[videoId]

    suspend fun startFor(context: Context, song: Song): BestPartStart {
        starts[song.videoId]?.let { return it }
        val lines = syncedLines(song).orEmpty()
        val result = BestPart.pick(null, lines, song.durationMillis())
        if (result.source != BestPartStart.Source.FALLBACK) starts[song.videoId] = result
        return result
    }

    /** Local stable IDs are never interpreted as YouTube IDs. */
    fun isYouTubeId(id: String): Boolean = false

    private suspend fun syncedLines(song: Song): List<LyricLine>? {
        if (!AppSettings.syncedLyrics.value) return null
        val store = AndroidSyncRuntime.syncStore()
        val lyric = store.desktopLyrics(song.videoId).first()
            ?: store.providerLyrics(song.videoId).first()
        return bitChordLyrics(lyric)?.takeIf { lines ->
            lines.any { it.timeMs > 0L || it.words.isNotEmpty() }
        }
    }
}
