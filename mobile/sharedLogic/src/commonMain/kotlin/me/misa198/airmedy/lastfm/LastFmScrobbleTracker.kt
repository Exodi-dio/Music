package me.misa198.airmedy.lastfm

enum class LastFmPlaybackEvent {
    NowPlaying,
    Scrobble,
}

/** User-configurable Last.fm thresholds for one playback instance. */
data class LastFmScrobblePolicy(
    val minimumDurationMs: Long = 30_000L,
    val delayFraction: Float = 0.5f,
    val maximumDelayMs: Long = 240_000L,
) {
    init {
        require(minimumDurationMs >= 0L)
        require(delayFraction in 0f..1f)
        require(maximumDelayMs >= 0L)
    }

    fun qualifies(positionMs: Long, durationMs: Long): Boolean =
        durationMs >= minimumDurationMs &&
            (positionMs >= durationMs * delayFraction || positionMs >= maximumDelayMs)
}

/** Desktop-compatible Last.fm thresholds for one playback instance. */
class LastFmScrobbleTracker {
    private var trackId: String? = null
    private var nowPlayingSent = false
    private var scrobbled = false

    fun start(trackId: String) {
        this.trackId = trackId
        nowPlayingSent = false
        scrobbled = false
    }

    fun update(
        trackId: String,
        positionMs: Long,
        durationMs: Long,
        playing: Boolean,
        policy: LastFmScrobblePolicy = LastFmScrobblePolicy(),
    ): List<LastFmPlaybackEvent> {
        if (!playing || trackId != this.trackId) return emptyList()
        return buildList {
            if (!nowPlayingSent && positionMs >= 3_000) {
                nowPlayingSent = true
                add(LastFmPlaybackEvent.NowPlaying)
            }
            if (!scrobbled && policy.qualifies(positionMs, durationMs)) {
                scrobbled = true
                add(LastFmPlaybackEvent.Scrobble)
            }
        }
    }
}
