package me.misa198.airmedy.bitchord.online

import kotlinx.serialization.Serializable
import me.misa198.airmedy.bitchord.model.ArtistRef
import me.misa198.airmedy.bitchord.model.BrowseType
import me.misa198.airmedy.bitchord.model.DetailPage
import me.misa198.airmedy.bitchord.model.HomeShelf
import me.misa198.airmedy.bitchord.model.PlaybackSourceType
import me.misa198.airmedy.bitchord.model.QueueTier
import me.misa198.airmedy.bitchord.model.ShelfItem
import me.misa198.airmedy.bitchord.model.ShelfLayout
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.model.UiState

/** Complete provider response plus the local evidence/page that selected it. */
@Serializable
internal data class CachedOnlineArtistPage(
    val schemaVersion: Int = 1,
    val key: String,
    val provider: String,
    val providerArtistId: String,
    val providerResponseJson: String,
    val localTitleEvidence: List<String>,
    val providerTitleEvidence: List<String>,
    val localPage: CachedLocalDetailPage? = null,
)

@Serializable
internal data class CachedLocalDetailPage(
    val browseId: String,
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String? = null,
    val songs: List<CachedLocalSong>,
    val continuation: String? = null,
    val sections: List<CachedLocalShelf> = emptyList(),
    val suggestedSongs: List<CachedLocalSong> = emptyList(),
    val description: String? = null,
    val subscriberCountText: String? = null,
    val monthlyListenerCount: String? = null,
) {
    fun toDetailPage(): DetailPage = DetailPage(
        browseId = browseId,
        title = title,
        subtitle = subtitle,
        thumbnailUrl = thumbnailUrl,
        songs = UiState.Success(songs.map(CachedLocalSong::toSong)),
        type = BrowseType.ARTIST,
        continuation = continuation,
        sections = sections.map(CachedLocalShelf::toShelf),
        suggestedSongs = suggestedSongs.map(CachedLocalSong::toSong),
        description = description,
        subscriberCountText = subscriberCountText,
        monthlyListenerCount = monthlyListenerCount,
    )
}

@Serializable
internal data class CachedLocalArtistRef(val name: String, val browseId: String? = null) {
    fun toArtistRef() = ArtistRef(name, browseId)
}

@Serializable
internal data class CachedLocalSong(
    val videoId: String,
    val title: String,
    val artist: String,
    val thumbnailUrl: String? = null,
    val durationText: String? = null,
    val artistId: String? = null,
    val artists: List<CachedLocalArtistRef> = emptyList(),
    val albumId: String? = null,
    val albumName: String? = null,
    val isVideo: Boolean = false,
    val isVideoOrigin: Boolean = false,
    val setVideoId: String? = null,
    val queueTier: String = "CONTEXT",
    val queueEntryId: String? = null,
    val radioName: String? = null,
    val localUri: String? = null,
    val downloadFormat: String? = null,
    val localPath: String? = null,
    val localDateAddedSeconds: Long? = null,
    val localDateModifiedSeconds: Long? = null,
    val trackNumber: Int? = null,
    val sourceQuality: String? = null,
    val sourceHiRes: Boolean = false,
    val isExplicit: Boolean? = null,
    val playbackSource: String? = null,
    val playbackSourceType: String? = null,
    val playbackSourceId: String? = null,
    val feedbackToken: String? = null,
) {
    fun toSong() = Song(
        videoId = videoId,
        title = title,
        artist = artist,
        thumbnailUrl = thumbnailUrl,
        durationText = durationText,
        artistId = artistId,
        artists = artists.map(CachedLocalArtistRef::toArtistRef),
        albumId = albumId,
        albumName = albumName,
        isVideo = isVideo,
        isVideoOrigin = isVideoOrigin,
        setVideoId = setVideoId,
        queueTier = runCatching { QueueTier.valueOf(queueTier) }.getOrDefault(QueueTier.CONTEXT),
        queueEntryId = queueEntryId,
        radioName = radioName,
        localUri = localUri,
        downloadFormat = downloadFormat,
        localPath = localPath,
        localDateAddedSeconds = localDateAddedSeconds,
        localDateModifiedSeconds = localDateModifiedSeconds,
        trackNumber = trackNumber,
        sourceQuality = sourceQuality,
        sourceHiRes = sourceHiRes,
        isExplicit = isExplicit,
        playbackSource = playbackSource,
        playbackSourceType = playbackSourceType?.let { runCatching { PlaybackSourceType.valueOf(it) }.getOrNull() },
        playbackSourceId = playbackSourceId,
        feedbackToken = feedbackToken,
    )
}

@Serializable
internal data class CachedLocalShelfItem(
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String? = null,
    val videoId: String? = null,
    val browseId: String? = null,
    val isVideo: Boolean = false,
) {
    fun toShelfItem() = ShelfItem(title, subtitle, thumbnailUrl, videoId, browseId, isVideo)
}

@Serializable
internal data class CachedLocalShelf(
    val title: String,
    val items: List<CachedLocalShelfItem>,
    val subtitle: String = "",
    val moreBrowseId: String? = null,
    val moreParams: String? = null,
    val layout: String = "CARDS",
) {
    fun toShelf() = HomeShelf(
        title = title,
        items = items.map(CachedLocalShelfItem::toShelfItem),
        subtitle = subtitle,
        moreBrowseId = moreBrowseId,
        moreParams = moreParams,
        layout = runCatching { ShelfLayout.valueOf(layout) }.getOrDefault(ShelfLayout.CARDS),
    )
}

internal fun DetailPage.toCachedLocalPage(): CachedLocalDetailPage? {
    val successfulSongs = (songs as? UiState.Success)?.data ?: return null
    return CachedLocalDetailPage(
        browseId = browseId,
        title = title,
        subtitle = subtitle,
        thumbnailUrl = thumbnailUrl,
        songs = successfulSongs.map(Song::toCachedLocalSong),
        continuation = continuation,
        sections = sections.map(HomeShelf::toCachedLocalShelf),
        suggestedSongs = suggestedSongs.map(Song::toCachedLocalSong),
        description = description,
        subscriberCountText = subscriberCountText,
        monthlyListenerCount = monthlyListenerCount,
    )
}

internal fun Song.toCachedLocalSong() = CachedLocalSong(
    videoId = videoId,
    title = title,
    artist = artist,
    thumbnailUrl = thumbnailUrl,
    durationText = durationText,
    artistId = artistId,
    artists = artists.map { CachedLocalArtistRef(it.name, it.browseId) },
    albumId = albumId,
    albumName = albumName,
    isVideo = isVideo,
    isVideoOrigin = isVideoOrigin,
    setVideoId = setVideoId,
    queueTier = queueTier.name,
    queueEntryId = queueEntryId,
    radioName = radioName,
    localUri = localUri,
    downloadFormat = downloadFormat,
    localPath = localPath,
    localDateAddedSeconds = localDateAddedSeconds,
    localDateModifiedSeconds = localDateModifiedSeconds,
    trackNumber = trackNumber,
    sourceQuality = sourceQuality,
    sourceHiRes = sourceHiRes,
    isExplicit = isExplicit,
    playbackSource = playbackSource,
    playbackSourceType = playbackSourceType?.name,
    playbackSourceId = playbackSourceId,
    feedbackToken = feedbackToken,
)

internal fun HomeShelf.toCachedLocalShelf() = CachedLocalShelf(
    title = title,
    items = items.map { CachedLocalShelfItem(it.title, it.subtitle, it.thumbnailUrl, it.videoId, it.browseId, it.isVideo) },
    subtitle = subtitle,
    moreBrowseId = moreBrowseId,
    moreParams = moreParams,
    layout = layout.name,
)
