package me.misa198.airmedy.bitchord.data.stats

import android.content.Context
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import me.misa198.airmedy.bitchord.adapter.MusicSongAdapter
import me.misa198.airmedy.bitchord.model.ArtistRef
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.settings.AppSettings
import me.misa198.airmedy.player.DailyTrackListeningStat
import me.misa198.airmedy.player.ListeningSession
import me.misa198.airmedy.sync.AndroidSyncRuntime
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.sync.metadataObject

/** Local artist/genre facts used by Replay; no network request is needed to draw it. */
object ArtistFacts {
    private val genres = MutableStateFlow<Map<String, List<String>>>(emptyMap())
    private val mutableRevision = MutableStateFlow(0)
    val revision: StateFlow<Int> = mutableRevision.asStateFlow()
    val genresAvailable: Boolean get() = AppSettings.replayGenres.value

    fun genresFor(artist: String): List<String> =
        if (genresAvailable) genres.value[artist.trim().lowercase(Locale.ROOT)].orEmpty() else emptyList()

    internal fun replaceGenres(value: Map<String, List<String>>) {
        if (genres.value == value) return
        genres.value = value
        mutableRevision.value++
    }
}

/** Replay's local listening store and BitChord-compatible public model. */
object ListeningStats {
    private lateinit var adapter: MusicSongAdapter
    private val mutablePeerRevision = MutableStateFlow(0)
    val peerRevision: StateFlow<Int> = mutablePeerRevision.asStateFlow()

    fun init(context: Context) {
        if (::adapter.isInitialized) return
        adapter = MusicSongAdapter(context.filesDir)
    }

    suspend fun summary(period: ReplayPeriod): ReplaySummary = withContext(Dispatchers.IO) {
        val store = AndroidSyncRuntime.syncStore()
        buildReplaySummary(
            period = period,
            today = LocalDate.now(),
            tracks = store.tracks.first(),
            daily = store.dailyTrackListeningStats.first(),
            sessions = store.listeningSessionsForReplay(),
            adapter = adapter,
        )
    }

    suspend fun year(year: Int): ReplayYearData = withContext(Dispatchers.IO) {
        val store = AndroidSyncRuntime.syncStore()
        val tracks = store.tracks.first()
        val daily = store.dailyTrackListeningStats.first()
        val sessions = store.listeningSessionsForReplay()
        val start = LocalDate.of(year, 1, 1)
        val end = LocalDate.of(year, 12, 31)
        val summary = buildReplaySummary(
            period = ReplayPeriod.ALL_TIME,
            today = end,
            tracks = tracks,
            daily = daily,
            sessions = sessions,
            adapter = adapter,
            rangeOverride = start to end,
        ).copy(label = year.toString())
        val yearDaily = daily.filter { it.localDate >= start.toString() && it.localDate <= end.toString() }
        val dayMs = yearDaily.groupBy { it.localDate }.mapValues { (_, rows) -> rows.sumOf { it.listenedSeconds * 1_000L } }
        val tracksById = tracks.associateBy { it.id }
        val monthTops = yearDaily.groupBy { YearMonth.parse(it.localDate.take(7)) }.mapNotNull { (month, rows) ->
            val top = rows.groupBy { it.trackId }.mapNotNull { (id, values) ->
                val track = tracksById[id] ?: return@mapNotNull null
                RankedSong(
                    song = adapter.song(track),
                    ms = values.sumOf { it.listenedSeconds * 1_000L },
                    plays = values.sumOf { it.playCount },
                )
            }.maxWithOrNull(compareByDescending<RankedSong> { it.ms }.thenByDescending { it.plays })
            top?.let { ReplayMonthTop(month, it) }
        }.sortedBy { it.month }
        val busiestSong = summary.busiestDay?.let { day ->
            sessions.filter {
                Instant.ofEpochMilli(it.startedAt).atZone(ZoneId.systemDefault()).toLocalDate().toString() == day
            }.groupBy { it.trackId }.mapNotNull { (id, rows) ->
                val track = tracksById[id] ?: return@mapNotNull null
                adapter.song(track) to rows.sumOf { it.listenedSeconds }
            }.maxByOrNull { it.second }?.first
        }
        ReplayYearData(year, summary, dayMs, monthTops, busiestSong)
    }

    /** Called on Replay's IO dispatcher; Room remains the source of truth. */
    fun allMonths(): List<YearMonth> = runBlocking(Dispatchers.IO) {
        AndroidSyncRuntime.syncStore().dailyTrackListeningStats.first()
            .mapNotNull { runCatching { YearMonth.parse(it.localDate.take(7)) }.getOrNull() }
            .distinct().sorted()
    }

    fun primaryArtist(credit: String): String? = credit.split(CREDIT_SEPARATORS)
        .firstOrNull { it.isNotBlank() }?.trim()?.takeIf { it.isNotEmpty() }

    private val CREDIT_SEPARATORS = Regex(
        """\s*,\s*|\s*;\s*|\s+&\s+|\s+x\s+|\s+feat\.?\s+|\s+ft\.?\s+|\s+featuring\s+""",
        RegexOption.IGNORE_CASE,
    )
}

/** One song row, retaining the full local song so tapping it can play it. */
data class RankedSong(val song: Song, val ms: Long, val plays: Int)

data class RankedEntry(
    val title: String,
    val subtitle: String?,
    val artworkUrl: String?,
    val browseId: String?,
    val ms: Long,
    val plays: Int,
)

data class ReplayYearData(
    val year: Int,
    val summary: ReplaySummary,
    val dayMs: Map<String, Long>,
    val monthTops: List<ReplayMonthTop>,
    val busiestDaySong: Song?,
)

data class ReplayMonthTop(val month: YearMonth, val song: RankedSong)

enum class ReplayPeriod(val chip: String) {
    THIS_WEEK("This week"),
    THIS_MONTH("This month"),
    THIS_YEAR("This year"),
    ALL_TIME("All time"),
    ;

    fun range(today: LocalDate): Pair<LocalDate, LocalDate>? = when (this) {
        THIS_WEEK -> today.with(DayOfWeek.MONDAY) to today
        THIS_MONTH -> YearMonth.from(today).let { it.atDay(1) to it.atEndOfMonth() }
        THIS_YEAR -> LocalDate.of(today.year, 1, 1) to LocalDate.of(today.year, 12, 31)
        ALL_TIME -> null
    }

    fun covers(month: YearMonth, today: LocalDate): Boolean = when (this) {
        THIS_WEEK -> range(today)?.let { !(it.second < month.atDay(1) || it.first > month.atEndOfMonth()) } == true
        THIS_MONTH -> month == YearMonth.from(today)
        THIS_YEAR -> month.year == today.year
        ALL_TIME -> true
    }

    fun needsDayFilter(): Boolean = this == THIS_WEEK

    fun label(today: LocalDate): String = when (this) {
        THIS_WEEK -> "This week"
        THIS_MONTH -> YearMonth.from(today).month.name.lowercase(Locale.ROOT)
            .replaceFirstChar { it.uppercase(Locale.ROOT) } + " ${today.year}"
        THIS_YEAR -> today.year.toString()
        ALL_TIME -> "All time"
    }
}

data class ReplaySummary(
    val period: ReplayPeriod,
    val label: String,
    val totalMs: Long,
    val totalPlays: Int,
    val songs: List<RankedSong>,
    val artists: List<RankedEntry>,
    val albums: List<RankedEntry>,
    val genres: List<RankedEntry>,
    val hourOfDay: List<Long>,
    val busiestDay: String?,
    val busiestDayMs: Long,
    val distinctSongs: Int,
    val distinctArtists: Int,
    val distinctAlbums: Int,
    val since: String?,
) {
    val minutes: Long get() = totalMs / 60_000
    val hours: Long get() = totalMs / 3_600_000
    val isEmpty: Boolean get() = songs.isEmpty()
    val peakHour: Int? get() = hourOfDay.withIndex().filter { it.value > 0 }.maxByOrNull { it.value }?.index
}

internal data class ReplayTrackTotal(val track: LibraryTrack, val ms: Long, val plays: Int)

internal fun buildReplaySummary(
    period: ReplayPeriod,
    today: LocalDate,
    tracks: List<LibraryTrack>,
    daily: List<DailyTrackListeningStat>,
    sessions: List<ListeningSession>,
    adapter: MusicSongAdapter,
    rangeOverride: Pair<LocalDate, LocalDate>? = null,
): ReplaySummary {
    val range = rangeOverride ?: period.range(today)
    val filtered = daily.filter { row ->
        val date = runCatching { LocalDate.parse(row.localDate) }.getOrNull() ?: return@filter false
        range == null || (date >= range.first && date <= range.second)
    }
    val tracksById = tracks.associateBy { it.id }
    val totals = filtered.groupBy { it.trackId }.mapNotNull { (id, rows) ->
        val track = tracksById[id] ?: return@mapNotNull null
        ReplayTrackTotal(track, rows.sumOf { it.listenedSeconds * 1_000L }, rows.sumOf { it.playCount })
    }.sortedWith(compareByDescending<ReplayTrackTotal> { it.ms }.thenByDescending { it.plays })

    val songs = totals.map { RankedSong(adapter.song(it.track), it.ms, it.plays) }
    val artistTotals = LinkedHashMap<String, Pair<ArtistRef, LongArray>>()
    val albumTotals = LinkedHashMap<String, Pair<LibraryTrack, LongArray>>()
    val genreTotals = LinkedHashMap<String, LongArray>()
    val genreArt = LinkedHashMap<String, String?>()
    val artistGenres = LinkedHashMap<String, MutableSet<String>>()

    totals.forEach { total ->
        val values = longArrayOf(total.ms, total.plays.toLong())
        total.track.replayArtists().forEach { artist ->
            val key = artist.name.trim().lowercase(Locale.ROOT)
            val current = artistTotals.getOrPut(key) { artist to LongArray(2) }.second
            current[0] += values[0]
            current[1] += values[1]
        }
        if (total.track.album.isNotBlank()) {
            val key = total.track.albumId.ifBlank { total.track.album + "\u001f" + total.track.artists }
            val current = albumTotals.getOrPut(key) { total.track to LongArray(2) }.second
            current[0] += values[0]
            current[1] += values[1]
        }
        val genres = total.track.replayGenres()
        genres.forEach { genre ->
            val current = genreTotals.getOrPut(genre) { LongArray(2) }
            current[0] += values[0]
            current[1] += values[1]
            if (genreArt[genre] == null) genreArt[genre] = adapter.artworkUrl(total.track.artworkPath)
            total.track.replayArtists().forEach { artist ->
                artistGenres.getOrPut(artist.name.trim().lowercase(Locale.ROOT)) { linkedSetOf() }.add(genre)
            }
        }
    }
    ArtistFacts.replaceGenres(artistGenres.mapValues { (_, value) -> value.sorted() })

    val artists = artistTotals.values.map { (artist, values) ->
        RankedEntry(artist.name, null, null, artist.browseId, values[0], values[1].toInt())
    }.sortedWith(compareByDescending<RankedEntry> { it.ms }.thenByDescending { it.plays })
    val albums = albumTotals.values.map { (track, values) ->
        RankedEntry(track.album, track.artists, adapter.artworkUrl(track.artworkPath), track.albumId.takeIf(String::isNotBlank), values[0], values[1].toInt())
    }.sortedWith(compareByDescending<RankedEntry> { it.ms }.thenByDescending { it.plays })
    val genres = genreTotals.map { (name, values) ->
        RankedEntry(name, null, genreArt[name], null, values[0], values[1].toInt())
    }.sortedWith(compareByDescending<RankedEntry> { it.ms }.thenByDescending { it.plays })

    val localTrackIds = totals.mapTo(HashSet()) { it.track.id }
    val zone = ZoneId.systemDefault()
    val hours = LongArray(24)
    sessions.forEach { session ->
        val zonedStart = Instant.ofEpochMilli(session.startedAt).atZone(zone)
        val date = zonedStart.toLocalDate()
        if (session.trackId in localTrackIds && (range == null || (date >= range.first && date <= range.second))) {
            hours[zonedStart.hour] += session.listenedSeconds * 1_000L
        }
    }
    val dayTotals = filtered.filter { it.trackId in localTrackIds }
        .groupBy { it.localDate }.mapValues { (_, rows) -> rows.sumOf { it.listenedSeconds * 1_000L } }
    val busiest = dayTotals.maxByOrNull { it.value }
    val earliest = daily.mapNotNull { runCatching { LocalDate.parse(it.localDate.take(7) + "-01") }.getOrNull() }
        .minOrNull()?.toString()?.take(7)
    return ReplaySummary(
        period = period,
        label = if (rangeOverride != null) rangeOverride.first.year.toString() else period.label(today),
        totalMs = totals.sumOf { it.ms },
        totalPlays = totals.sumOf { it.plays },
        songs = songs,
        artists = artists,
        albums = albums,
        genres = genres,
        hourOfDay = hours.toList(),
        busiestDay = busiest?.key,
        busiestDayMs = busiest?.value ?: 0L,
        distinctSongs = songs.size,
        distinctArtists = artists.size,
        distinctAlbums = albums.size,
        since = earliest,
    )
}

private fun LibraryTrack.replayArtists(): List<ArtistRef> {
    val credited = (metadataObject()?.get("artists") as? JsonArray).orEmpty().mapNotNull { entry ->
        val artist = entry as? JsonObject ?: return@mapNotNull null
        val name = artist["name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        if (name.isEmpty()) return@mapNotNull null
        ArtistRef(name, artist["id"]?.jsonPrimitive?.contentOrNull?.takeIf(String::isNotBlank))
    }
    if (credited.isNotEmpty()) return credited
    return artists.split(',', ';').map(String::trim).filter(String::isNotEmpty).distinctBy(String::lowercase)
        .map { ArtistRef(it, null) }
}

private fun LibraryTrack.replayGenres(): List<String> {
    val fromObjects = (metadataObject()?.get("genres") as? JsonArray).orEmpty().mapNotNull { entry ->
        when (entry) {
            is JsonObject -> entry["name"]?.jsonPrimitive?.contentOrNull ?: entry["title"]?.jsonPrimitive?.contentOrNull
            else -> runCatching { entry.jsonPrimitive.contentOrNull }.getOrNull()
        }?.trim()?.takeIf(String::isNotEmpty)
    }
    val tag = metadataObject()?.get("genre")?.jsonPrimitive?.contentOrNull
    return (fromObjects + tag.orEmpty().split(',', ';')).map(String::trim).filter(String::isNotEmpty).distinctBy(String::lowercase)
}
