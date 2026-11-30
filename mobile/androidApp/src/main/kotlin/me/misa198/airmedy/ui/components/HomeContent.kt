package me.misa198.airmedy.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalTime
import me.misa198.airmedy.R
import me.misa198.airmedy.player.PlaybackQueueSnapshot
import me.misa198.airmedy.profile.HomeProfile
import me.misa198.airmedy.sync.LibraryAlbum
import me.misa198.airmedy.sync.LibraryArtist
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.ui.theme.LocalAirmedyColors

enum class HomeQuickAction(@StringRes val labelRes: Int, val symbol: String) {
    Shuffle(R.string.home_quick_shuffle, MaterialSymbols.Shuffle),
    RecentlyAdded(R.string.home_quick_recently_added, MaterialSymbols.Schedule),
    MostPlayed(R.string.home_quick_most_played, MaterialSymbols.BarChart),
    Favorites(R.string.home_quick_favorites, MaterialSymbols.Star),
}

@Composable
internal fun HomeContent(
    isLoaded: Boolean,
    profile: HomeProfile,
    keepListeningTracks: List<LibraryTrack>,
    mostPlayedTracks: List<LibraryTrack>,
    forgottenTracks: List<LibraryTrack>,
    topArtists: List<LibraryArtist>,
    topAlbums: List<LibraryAlbum>,
    recentArtists: List<LibraryArtist>,
    recentAlbums: List<LibraryAlbum>,
    favoriteTracks: List<LibraryTrack>,
    onQuickAction: (HomeQuickAction) -> Unit,
    onEditProfile: () -> Unit,
    onArtistClick: (LibraryArtist) -> Unit,
    onAlbumClick: (LibraryAlbum) -> Unit,
    onTrackClick: (List<LibraryTrack>, String) -> Unit,
    playbackQueue: PlaybackQueueSnapshot,
    onTrackPlayNext: (LibraryTrack) -> Unit,
    onTrackAddToQueue: (LibraryTrack) -> Unit,
    onTrackFavoriteToggle: (LibraryTrack, Boolean) -> Unit,
    onTrackAlbumClick: (LibraryTrack) -> Unit,
    onTrackArtistClick: (TrackContextArtist) -> Unit,
    onTrackContextBottomSheet: (TrackContextBottomSheetRequest) -> Unit,
    listState: LazyListState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    val titleHorizontalPadding = contentPadding.calculateStartPadding(layoutDirection)
    val hasLibraryContent = keepListeningTracks.isNotEmpty() ||
        mostPlayedTracks.isNotEmpty() ||
        forgottenTracks.isNotEmpty() ||
        topArtists.isNotEmpty() ||
        topAlbums.isNotEmpty() ||
        recentArtists.isNotEmpty() ||
        recentAlbums.isNotEmpty() ||
        favoriteTracks.isNotEmpty()
    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding(),
            bottom = contentPadding.calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(36.dp),
    ) {
        item(key = "profile") {
            HomeProfileCard(
                profile = profile,
                onEdit = onEditProfile,
                modifier = Modifier.padding(horizontal = titleHorizontalPadding),
            )
        }
        item(key = "quick-actions") {
            HomeQuickActions(
                onAction = onQuickAction,
                contentPadding = PaddingValues(horizontal = titleHorizontalPadding),
            )
        }
        if (!isLoaded && !hasLibraryContent) {
            return@LazyColumn
        }
        if (!hasLibraryContent) {
            item(key = "empty-library") {
                Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                    HeroCard(
                        symbol = MaterialSymbols.MusicNote,
                        title = stringResource(R.string.library_empty_title),
                        description = stringResource(R.string.library_empty_description),
                    )
                }
            }
        } else {
            if (topArtists.isNotEmpty()) item(key = "top-artists") {
                HomeArtistSection(
                    titleRes = R.string.home_top_artists,
                    artists = topArtists,
                    onArtistClick = onArtistClick,
                    horizontalPadding = titleHorizontalPadding,
                )
            }
            if (topAlbums.isNotEmpty()) item(key = "top-albums") {
                HomeAlbumSection(
                    titleRes = R.string.home_top_albums,
                    albums = topAlbums,
                    onAlbumClick = onAlbumClick,
                    horizontalPadding = titleHorizontalPadding,
                )
            }
            if (recentArtists.isNotEmpty()) item(key = "recent-artists") {
                HomeArtistSection(
                    titleRes = R.string.home_recent_artists,
                    artists = recentArtists,
                    onArtistClick = onArtistClick,
                    horizontalPadding = titleHorizontalPadding,
                )
            }
            if (recentAlbums.isNotEmpty()) item(key = "recent-albums") {
                HomeAlbumSection(
                    titleRes = R.string.home_recent_albums,
                    albums = recentAlbums,
                    onAlbumClick = onAlbumClick,
                    horizontalPadding = titleHorizontalPadding,
                )
            }
            if (favoriteTracks.isNotEmpty()) item(key = "favorite-tracks") {
                HomeTrackSection(
                    titleRes = R.string.home_favorites,
                    tracks = favoriteTracks,
                    onTrackClick = onTrackClick,
                    playbackQueue = playbackQueue,
                    onTrackPlayNext = onTrackPlayNext,
                    onTrackAddToQueue = onTrackAddToQueue,
                    onTrackFavoriteToggle = onTrackFavoriteToggle,
                    onTrackAlbumClick = onTrackAlbumClick,
                    onTrackArtistClick = onTrackArtistClick,
                    onTrackContextBottomSheet = onTrackContextBottomSheet,
                    titleHorizontalPadding = titleHorizontalPadding,
                )
            }
            if (keepListeningTracks.isNotEmpty()) item(key = "keep-listening") {
                HomeTrackSection(
                    titleRes = R.string.home_keep_listening,
                    tracks = keepListeningTracks,
                    onTrackClick = onTrackClick,
                    playbackQueue = playbackQueue,
                    onTrackPlayNext = onTrackPlayNext,
                    onTrackAddToQueue = onTrackAddToQueue,
                    onTrackFavoriteToggle = onTrackFavoriteToggle,
                    onTrackAlbumClick = onTrackAlbumClick,
                    onTrackArtistClick = onTrackArtistClick,
                    onTrackContextBottomSheet = onTrackContextBottomSheet,
                    titleHorizontalPadding = titleHorizontalPadding,
                )
            }
            if (mostPlayedTracks.isNotEmpty()) item(key = "most-played") {
                HomeTrackSection(
                    titleRes = R.string.home_most_played,
                    tracks = mostPlayedTracks,
                    onTrackClick = onTrackClick,
                    playbackQueue = playbackQueue,
                    onTrackPlayNext = onTrackPlayNext,
                    onTrackAddToQueue = onTrackAddToQueue,
                    onTrackFavoriteToggle = onTrackFavoriteToggle,
                    onTrackAlbumClick = onTrackAlbumClick,
                    onTrackArtistClick = onTrackArtistClick,
                    onTrackContextBottomSheet = onTrackContextBottomSheet,
                    titleHorizontalPadding = titleHorizontalPadding,
                )
            }
            if (forgottenTracks.isNotEmpty()) item(key = "forgotten") {
                HomeTrackSection(
                    titleRes = R.string.home_forgotten,
                    tracks = forgottenTracks,
                    onTrackClick = onTrackClick,
                    playbackQueue = playbackQueue,
                    onTrackPlayNext = onTrackPlayNext,
                    onTrackAddToQueue = onTrackAddToQueue,
                    onTrackFavoriteToggle = onTrackFavoriteToggle,
                    onTrackAlbumClick = onTrackAlbumClick,
                    onTrackArtistClick = onTrackArtistClick,
                    onTrackContextBottomSheet = onTrackContextBottomSheet,
                    titleHorizontalPadding = titleHorizontalPadding,
                )
            }
        }
    }
}

@Composable
private fun HomeProfileCard(
    profile: HomeProfile,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val greeting = stringResource(homeGreetingRes(remember { LocalTime.now().hour }))
    if (profile.bannerEnabled) {
        HomeProfileBanner(profile = profile, greeting = greeting, onEdit = onEdit, modifier = modifier)
    } else {
        HomeCompactProfile(profile = profile, greeting = greeting, onEdit = onEdit, modifier = modifier)
    }
}

@Composable
private fun HomeProfileBanner(
    profile: HomeProfile,
    greeting: String,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAirmedyColors.current
    val banner = rememberArtworkThumbnail(profile.bannerPath, targetPx = 1000)
    val avatar = rememberArtworkThumbnail(profile.avatarPath, targetPx = 240)
    val defaultName = stringResource(R.string.profile_default_name)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(HomeBannerAspectRatio)
            .clip(RoundedCornerShape(32.dp))
            .background(colors.buttonSecondary)
            .clickable(role = Role.Button, onClick = onEdit),
    ) {
        if (banner != null) {
            Image(
                bitmap = banner,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            listOf(colors.buttonSecondary, colors.card, colors.background),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                MaterialSymbol(
                    symbol = MaterialSymbols.MusicNote,
                    contentDescription = null,
                    size = 72.dp,
                    tint = colors.textMuted.copy(alpha = 0.35f),
                )
            }
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0.25f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.76f),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(14.dp)
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.32f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            MaterialSymbol(
                symbol = MaterialSymbols.Edit,
                contentDescription = stringResource(R.string.home_edit_profile),
                size = 20.dp,
                tint = Color.White,
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            HomeAvatar(
                image = avatar,
                size = 64.dp,
                borderColor = Color.White.copy(alpha = 0.90f),
                placeholderTint = Color.White.copy(alpha = 0.90f),
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = greeting,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.76f),
                )
                Text(
                    text = profile.displayName.ifBlank { defaultName },
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun HomeCompactProfile(
    profile: HomeProfile,
    greeting: String,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalAirmedyColors.current
    val avatar = rememberArtworkThumbnail(profile.avatarPath, targetPx = 240)
    val defaultName = stringResource(R.string.profile_default_name)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(colors.card)
            .border(1.dp, colors.borderGlass, RoundedCornerShape(28.dp))
            .clickable(role = Role.Button, onClick = onEdit)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        HomeAvatar(
            image = avatar,
            size = 64.dp,
            borderColor = colors.borderGlass,
            placeholderTint = colors.textMuted,
        )
        Column(Modifier.weight(1f)) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textMuted,
            )
            Text(
                text = profile.displayName.ifBlank { defaultName },
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textMain,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        MaterialSymbol(
            symbol = MaterialSymbols.Edit,
            contentDescription = stringResource(R.string.home_edit_profile),
            size = 22.dp,
            tint = colors.textMuted,
        )
    }
}

@Composable
private fun HomeAvatar(
    image: ImageBitmap?,
    size: Dp,
    borderColor: Color,
    placeholderTint: Color,
) {
    val colors = LocalAirmedyColors.current
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(colors.glassElevated)
            .border(2.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            MaterialSymbol(
                symbol = MaterialSymbols.Person,
                contentDescription = null,
                size = size * 0.48f,
                tint = placeholderTint,
            )
        }
    }
}

@Composable
private fun HomeQuickActions(
    onAction: (HomeQuickAction) -> Unit,
    contentPadding: PaddingValues,
) {
    val colors = LocalAirmedyColors.current
    LazyRow(
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(HomeQuickAction.entries, key = HomeQuickAction::name) { action ->
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.card)
                    .border(1.dp, colors.borderGlass, RoundedCornerShape(18.dp))
                    .clickable(role = Role.Button) { onAction(action) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MaterialSymbol(
                    symbol = action.symbol,
                    contentDescription = null,
                    size = 21.dp,
                    tint = colors.textMain,
                    filled = action == HomeQuickAction.Favorites,
                )
                Text(
                    text = stringResource(action.labelRes),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textMain,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun HomeArtistSection(
    @StringRes titleRes: Int,
    artists: List<LibraryArtist>,
    onArtistClick: (LibraryArtist) -> Unit,
    horizontalPadding: Dp,
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        HomeSectionTitle(titleRes = titleRes, horizontalPadding = horizontalPadding)
        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(artists, key = LibraryArtist::id) { artist ->
                HomeArtistCard(artist = artist, onClick = { onArtistClick(artist) })
            }
        }
    }
}

@Composable
private fun HomeArtistCard(
    artist: LibraryArtist,
    onClick: () -> Unit,
) {
    val colors = LocalAirmedyColors.current
    val bitmap = rememberArtworkThumbnail(artist.artworkPath, targetPx = 250)
    Column(
        modifier = Modifier
            .width(112.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .clip(CircleShape)
                .background(colors.glassElevated)
                .border(1.dp, colors.borderGlass, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                MaterialSymbol(
                    symbol = MaterialSymbols.Person,
                    contentDescription = null,
                    size = 40.dp,
                    tint = colors.textMuted,
                )
            }
        }
        Text(
            text = artist.name,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textMain,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 10.dp),
        )
    }
}

@Composable
private fun HomeAlbumSection(
    @StringRes titleRes: Int,
    albums: List<LibraryAlbum>,
    onAlbumClick: (LibraryAlbum) -> Unit,
    horizontalPadding: Dp,
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        HomeSectionTitle(titleRes = titleRes, horizontalPadding = horizontalPadding)
        LazyRow(
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(albums, key = LibraryAlbum::id) { album ->
                DiscCard(
                    title = album.title,
                    subtitle = album.artist,
                    artworkPath = album.artworkPath,
                    modifier = Modifier.width(140.dp),
                    onClick = { onAlbumClick(album) },
                )
            }
        }
    }
}

@Composable
private fun HomeSectionTitle(
    @StringRes titleRes: Int,
    horizontalPadding: Dp,
) {
    Text(
        text = stringResource(titleRes),
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        color = LocalAirmedyColors.current.textMain,
        modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 4.dp),
    )
}

@Composable
private fun HomeTrackSection(
    titleRes: Int,
    tracks: List<LibraryTrack>,
    onTrackClick: (List<LibraryTrack>, String) -> Unit,
    playbackQueue: PlaybackQueueSnapshot,
    onTrackPlayNext: (LibraryTrack) -> Unit,
    onTrackAddToQueue: (LibraryTrack) -> Unit,
    onTrackFavoriteToggle: (LibraryTrack, Boolean) -> Unit,
    onTrackAlbumClick: (LibraryTrack) -> Unit,
    onTrackArtistClick: (TrackContextArtist) -> Unit,
    onTrackContextBottomSheet: (TrackContextBottomSheetRequest) -> Unit,
    titleHorizontalPadding: Dp,
) {
    if (tracks.isEmpty()) return

    val colors = LocalAirmedyColors.current
    var contextTrack by remember { mutableStateOf<LibraryTrack?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textMain,
            modifier = Modifier.padding(horizontal = titleHorizontalPadding, vertical = 4.dp),
        )
        LazyHorizontalGrid(
            rows = GridCells.Fixed(homeTrackSectionRows(tracks.size)),
            modifier = Modifier
                .fillMaxWidth()
                .height(homeTrackSectionHeight(tracks.size)),
            contentPadding = PaddingValues(horizontal = titleHorizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            items(tracks.size, key = { index -> tracks[index].id }) { index ->
                val track = tracks[index]
                TrackContextMenu(
                    track = track,
                    expanded = contextTrack?.id == track.id,
                    onDismiss = { if (contextTrack?.id == track.id) contextTrack = null },
                    modifier = Modifier.width(128.dp),
                    playbackQueue = playbackQueue,
                    onPlayNext = onTrackPlayNext,
                    onAddToQueue = onTrackAddToQueue,
                    onFavoriteChange = onTrackFavoriteToggle,
                    onGoToAlbum = onTrackAlbumClick,
                    onGoToArtist = onTrackArtistClick,
                    onBottomSheetRequested = onTrackContextBottomSheet,
                ) {
                    DiscCard(
                        title = track.title,
                        subtitle = track.artists,
                        artworkPath = track.artworkPath,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onTrackClick(tracks, track.id) },
                        onLongClick = { contextTrack = track },
                    )
                }
            }
        }
    }
}

internal const val HomeBannerAspectRatio = 21f / 10f

internal fun homeGreetingRes(hour: Int): Int = when (hour) {
    in 5..11 -> R.string.home_greeting_morning
    in 12..16 -> R.string.home_greeting_afternoon
    in 17..21 -> R.string.home_greeting_evening
    else -> R.string.home_greeting_night
}

internal fun homeTrackSectionRows(trackCount: Int) = minOf(trackCount, 2)

internal fun homeTrackSectionHeight(trackCount: Int) = if (homeTrackSectionRows(trackCount) == 1) 182.dp else 384.dp
