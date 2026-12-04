package me.misa198.airmedy.bitchord.adapter

import me.misa198.airmedy.bitchord.lyrics.LyricAlignment
import me.misa198.airmedy.bitchord.lyrics.LyricLine as BitChordLyricLine
import me.misa198.airmedy.bitchord.lyrics.LyricsSource
import me.misa198.airmedy.bitchord.lyrics.LyricSyllable
import me.misa198.airmedy.bitchord.lyrics.LyricWord as BitChordLyricWord
import me.misa198.airmedy.lyrics.Lyric
import me.misa198.airmedy.lyrics.LyricsPlaybackContent
import me.misa198.airmedy.lyrics.LyricLine as MusicLyricLine
import me.misa198.airmedy.lyrics.LyricWord as MusicLyricWord
import me.misa198.airmedy.lyrics.PrepareLyrics

/** Converts Music's real parsed timing into BitChord's renderer models. */
internal fun bitChordLyrics(lyric: Lyric?): List<BitChordLyricLine>? {
    lyric ?: return null
    return runCatching {
        when (val content = PrepareLyrics(lyric)) {
            is LyricsPlaybackContent.Plain -> content.text.lines().map { line ->
                BitChordLyricLine(timeMs = 0L, text = line)
            }
            is LyricsPlaybackContent.Timed -> content.timeline.groups.map { group ->
                val lead = group.lines.first().toBitChord(content.timeline.hasWordTiming)
                lead.copy(
                    background = group.lines.drop(1).firstOrNull()?.toBitChord(content.timeline.hasWordTiming),
                )
            }
        }
    }.getOrNull()
}

private fun MusicLyricLine.toBitChord(wordSynced: Boolean): BitChordLyricLine = BitChordLyricLine(
    timeMs = startTime.toLong(),
    text = text,
    words = if (wordSynced) words.map(MusicLyricWord::toBitChord) else emptyList(),
    sungUntilMs = endTime.toLong().takeIf { it > startTime },
    alignment = if (isDuet) LyricAlignment.End else LyricAlignment.Start,
)

private fun MusicLyricWord.toBitChord(): BitChordLyricWord {
    var searchOffset = 0
    val syllables = ruby.mapNotNull { part ->
        val startChar = word.indexOf(part.word, searchOffset).takeIf { it >= 0 } ?: return@mapNotNull null
        searchOffset = startChar + part.word.length
        LyricSyllable(
            startMs = part.startTime.toLong(),
            endMs = part.endTime.toLong(),
            startChar = startChar,
            endChar = searchOffset,
        )
    }
    return BitChordLyricWord(
        startMs = startTime.toLong(),
        endMs = endTime.toLong(),
        text = word,
        syllables = LyricSyllable.normalized(syllables, word.length),
    )
}

internal fun bitChordLyricsSource(source: String): LyricsSource? = when {
    source.contains("lrc.red", ignoreCase = true) -> LyricsSource.LRC_RED
    source.contains("bini", ignoreCase = true) -> LyricsSource.BINI_LYRICS
    source.contains("better", ignoreCase = true) -> LyricsSource.BETTER_LYRICS
    source.contains("plus", ignoreCase = true) -> LyricsSource.LYRICS_PLUS
    source.contains("unison", ignoreCase = true) -> LyricsSource.UNISON
    source.contains("lrclib", ignoreCase = true) -> LyricsSource.LRCLIB
    source.contains("genius", ignoreCase = true) -> LyricsSource.GENIUS
    source.contains("kugou", ignoreCase = true) -> LyricsSource.KUGOU
    else -> null
}
