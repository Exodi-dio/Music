package me.misa198.airmedy.bitchord

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import me.misa198.airmedy.R
import me.misa198.airmedy.AppDestinationModels
import me.misa198.airmedy.AppIntent
import me.misa198.airmedy.AppUiState
import me.misa198.airmedy.PlaybackModel
import me.misa198.airmedy.bitchord.adapter.MusicDetailAdapter
import me.misa198.airmedy.bitchord.adapter.MusicSongAdapter
import dev.chrisbanes.haze.hazeSource
import me.misa198.airmedy.bitchord.components.AppLanguageDialog
import me.misa198.airmedy.bitchord.components.BottomFadeScrim
import me.misa198.airmedy.bitchord.components.BottomTab
import me.misa198.airmedy.bitchord.components.BrowseActionsMenu
import me.misa198.airmedy.bitchord.components.BrowseTarget
import me.misa198.airmedy.bitchord.components.ConfirmationAlert
import me.misa198.airmedy.bitchord.components.FloatingBarsTapGuard
import me.misa198.airmedy.bitchord.components.FloatingBottomBar
import me.misa198.airmedy.bitchord.components.FrostedSortMenu
import me.misa198.airmedy.bitchord.components.IosMenuPopover
import me.misa198.airmedy.bitchord.components.LyricsSourcesDialog
import me.misa198.airmedy.bitchord.components.TranslationLanguageDialog
import me.misa198.airmedy.bitchord.components.TopFadeBlur
import me.misa198.airmedy.bitchord.components.FrostedTopBar
import me.misa198.airmedy.bitchord.components.GlassNavBar
import me.misa198.airmedy.bitchord.components.LocalLiquidGlassEnabled
import me.misa198.airmedy.bitchord.components.LocalAppBackdrop
import me.misa198.airmedy.bitchord.components.MiniPlayer
import me.misa198.airmedy.bitchord.components.PlaylistPickerSheet
import me.misa198.airmedy.bitchord.components.ReorderPlaylistPage
import me.misa198.airmedy.bitchord.components.backdrop.backdrops.rememberLayerBackdrop
import me.misa198.airmedy.bitchord.components.floatingtabbar.rememberFloatingTabBarScrollConnection
import me.misa198.airmedy.bitchord.data.MusicSearchHistory
import me.misa198.airmedy.bitchord.icons.BitChordIcons
import me.misa198.airmedy.bitchord.lyrics.defaultLyricsProviderOptions
import me.misa198.airmedy.bitchord.lyrics.installedLyricsProviderOptions
import me.misa198.airmedy.bitchord.model.BrowseItem
import me.misa198.airmedy.bitchord.navigation.AppRoute
import me.misa198.airmedy.bitchord.model.BrowseType
import me.misa198.airmedy.bitchord.model.DetailPage
import me.misa198.airmedy.bitchord.model.EntityType
import me.misa198.airmedy.bitchord.model.HomeShelf
import me.misa198.airmedy.bitchord.model.KeyedMix
import me.misa198.airmedy.bitchord.model.LibraryPage
import me.misa198.airmedy.bitchord.model.PlaybackSourceType
import me.misa198.airmedy.bitchord.model.SearchFilter
import me.misa198.airmedy.bitchord.model.SearchHistoryEntity
import me.misa198.airmedy.bitchord.model.SearchResult
import me.misa198.airmedy.bitchord.model.ShelfItem
import me.misa198.airmedy.bitchord.model.ShelfLayout
import me.misa198.airmedy.bitchord.model.Song
import me.misa198.airmedy.bitchord.model.TopPick
import me.misa198.airmedy.bitchord.model.TopPickKind
import me.misa198.airmedy.bitchord.model.UiState
import me.misa198.airmedy.bitchord.model.UserPlaylist
import me.misa198.airmedy.bitchord.model.WatchTarget
import me.misa198.airmedy.bitchord.player.MusicNowPlaying
import me.misa198.airmedy.bitchord.replay.ReplayCreditCard
import me.misa198.airmedy.bitchord.replay.ReplayScreen
import me.misa198.airmedy.bitchord.replay.year.ReplayYearHost
import me.misa198.airmedy.bitchord.replay.year.rememberReplayYear
import me.misa198.airmedy.bitchord.screens.ReplayYearBadge
import me.misa198.airmedy.bitchord.replay.ReplayShareSheet
import me.misa198.airmedy.bitchord.replay.ReplayStories
import me.misa198.airmedy.bitchord.replay.ReplayStoryPage
import me.misa198.airmedy.bitchord.replay.rememberReplayState
import me.misa198.airmedy.bitchord.settings.AppSettings
import me.misa198.airmedy.bitchord.settings.BitPerfectMode
import me.misa198.airmedy.bitchord.settings.LibrarySort
import me.misa198.airmedy.bitchord.settings.SongSort
import me.misa198.airmedy.ui.screens.isFavorite
import me.misa198.airmedy.bitchord.screens.DetailScreen
import me.misa198.airmedy.bitchord.screens.ExploreScreen
import me.misa198.airmedy.bitchord.screens.HomeScreen
import me.misa198.airmedy.bitchord.screens.LibraryGridPage
import me.misa198.airmedy.bitchord.screens.LibraryLink
import me.misa198.airmedy.bitchord.screens.LibraryScreen
import me.misa198.airmedy.bitchord.screens.MixesScreen
import me.misa198.airmedy.bitchord.screens.SearchScreen
import me.misa198.airmedy.bitchord.screens.SettingsCategory
import me.misa198.airmedy.bitchord.screens.SettingsChoiceKind
import me.misa198.airmedy.bitchord.screens.SettingsScreen
import me.misa198.airmedy.bitchord.screens.SignatureApiEditor
import me.misa198.airmedy.bitchord.screens.SpotifyCanvasAuthScreen
import me.misa198.airmedy.bitchord.theme.ArtworkPalette
import me.misa198.airmedy.bitchord.theme.BitChordTheme
import me.misa198.airmedy.bitchord.theme.LocalBitChordReduceAnimation
import me.misa198.airmedy.player.PlaybackState as MusicPlaybackState
import me.misa198.airmedy.settings.ThemeMode
import me.misa198.airmedy.sync.LibraryAlbum
import me.misa198.airmedy.sync.LibraryArtist
import me.misa198.airmedy.sync.LibraryTrack
import me.misa198.airmedy.update.AppUpdate
import me.misa198.airmedy.bitchord.components.UpdateAvailableDialog
import me.misa198.airmedy.update.AppUpdateDownloadState

private const val TabHome = "home"
private const val TabExplore = "explore"
private const val TabRadio = "radio"
private const val TabLibrary = "library"
private const val TabSearch = "search"

private data class DetailRequest(val type: BrowseType, val id: String)
private data class SongMenuRequest(val song: Song, val playlistId: String? = null)

internal fun playbackAlbumSourceId(track: LibraryTrack?): String? =
    track?.albumId?.takeIf(String::isNotBlank)

internal fun localMoodRadioSeed(candidateTrackIds: List<String>, eligibleTrackIds: Set<String>): String? =
    candidateTrackIds.firstOrNull { it in eligibleTrackIds }

internal fun shouldUseProgressiveTopBlur(
    reduceDynamicBlur: Boolean,
    liquidGlass: Boolean,
    progressiveBlur: Boolean,
): Boolean = !reduceDynamicBlur && liquidGlass && progressiveBlur

internal enum class DetailBackAction { CLOSE_SHELF, CLOSE_REORDER, CLOSE_PAGE }

internal fun detailBackAction(activeShelf: HomeShelf?, reordering: Boolean): DetailBackAction = when {
    activeShelf != null -> DetailBackAction.CLOSE_SHELF
    reordering -> DetailBackAction.CLOSE_REORDER
    else -> DetailBackAction.CLOSE_PAGE
}

internal fun detailPlaybackQueue(songs: List<Song>, tracksById: Map<String, LibraryTrack>): List<LibraryTrack> =
    songs.mapNotNull { tracksById[it.videoId] }

private data class LocalShelf(val shelf: HomeShelf, val tracks: List<LibraryTrack>, val type: BrowseType)

/** Full BitChord shell over Music's local library and native playback. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun BitChordApp(
    uiState: AppUiState,
    destinations: AppDestinationModels,
    playback: PlaybackModel,
    onIntent: (AppIntent) -> Unit,
    onFullScreenPlayerVisibilityChanged: (Boolean) -> Unit,
    appUpdate: AppUpdate?,
    appUpdateDownloadState: AppUpdateDownloadState,
    onDismissAppUpdate: () -> Unit,
    onAppUpdateDownload: () -> Unit,
    onAppUpdateInstall: () -> Unit,
) {
    val selectedTheme by AppSettings.themeMode.collectAsStateWithLifecycle()
    val selectedFont by AppSettings.appFont.collectAsStateWithLifecycle()
    val dark = resolveBitChordDarkTheme(selectedTheme, uiState.themeMode, isSystemInDarkTheme())
    BitChordTheme(darkTheme = dark, font = selectedFont) {
        val context = androidx.compose.ui.platform.LocalContext.current
        val songAdapter = remember(context) { MusicSongAdapter(context.filesDir) }
        val detailAdapter = remember(songAdapter) { MusicDetailAdapter(songAdapter) }
        val reduceMotion by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
        val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
        val liquidGlass by AppSettings.liquidGlass.collectAsStateWithLifecycle()
        val progressiveBlur by AppSettings.progressiveBlur.collectAsStateWithLifecycle()
        val appBackdrop = rememberLayerBackdrop()
        CompositionLocalProvider(
            LocalBitChordReduceAnimation provides reduceMotion,
            LocalLiquidGlassEnabled provides liquidGlass,
            LocalAppBackdrop provides appBackdrop,
        ) {
            var selectedTab by rememberSaveable { mutableStateOf(TabHome) }
            val navigationTabIds by AppSettings.navigationTabIds.collectAsStateWithLifecycle()
            val librarySort by AppUi.host.librarySort.collectAsStateWithLifecycle()
            val pinnedPlaylists by AppUi.host.pinnedPlaylists.collectAsStateWithLifecycle()
            var librarySortMenuOpen by remember { mutableStateOf(false) }
            val activeTab = selectedTab.takeIf { it in navigationTabIds } ?: navigationTabIds.first()
            LaunchedEffect(navigationTabIds) {
                if (selectedTab !in navigationTabIds) selectedTab = navigationTabIds.first()
            }
            var detailRequest by remember { mutableStateOf<DetailRequest?>(null) }
            val detailListState = remember(detailRequest?.id) { LazyListState() }
            var detailPalette by remember(detailRequest?.id) { mutableStateOf<ArtworkPalette?>(null) }
            val chromePageColor = detailPalette?.background ?: MaterialTheme.colorScheme.background
            var showAllShelf by remember { mutableStateOf<HomeShelf?>(null) }
            var settingsSection by remember { mutableStateOf<SettingsCategory?>(null) }
            var settingsChoice by remember { mutableStateOf<SettingsChoiceKind?>(null) }
            var settingsOpen by rememberSaveable { mutableStateOf(false) }
            var specialRoute by remember { mutableStateOf<AppRoute?>(null) }
            var showNowPlaying by rememberSaveable { mutableStateOf(false) }
            var showLyricsSources by remember { mutableStateOf(false) }
            var showTranslationLanguage by remember { mutableStateOf(false) }
            var showAppLanguage by remember { mutableStateOf(false) }
            var showSignatureApiEditor by remember { mutableStateOf(false) }
            var showSpotifyCanvasAuth by remember { mutableStateOf(false) }
            var songMenu by remember { mutableStateOf<SongMenuRequest?>(null) }
            var collectionMenu by remember { mutableStateOf<BrowseTarget?>(null) }
            var reorderPlaylistRequest by remember { mutableStateOf<String?>(null) }
            var playlistTargets by remember { mutableStateOf<List<Song>?>(null) }
            var creatingPlaylist by remember { mutableStateOf(false) }
            var confirmBitPerfect by remember { mutableStateOf<BitPerfectMode?>(null) }
            var confirmFixedVolume by remember { mutableStateOf(false) }
            var deleteSong by remember { mutableStateOf<Song?>(null) }
            LaunchedEffect(destinations.settings.lastFmStatus) {
                AppSettings.syncLastFmStatus(destinations.settings.lastFmStatus)
            }
            val pluginSettings = destinations.settings.lyricsPluginSettings
            val lyricsProviders = remember(pluginSettings.preferences, pluginSettings.providerNames) {
                pluginSettings.preferences?.let {
                    installedLyricsProviderOptions(it.providers, pluginSettings.providerNames)
                } ?: defaultLyricsProviderOptions()
            }
            var replayStory by remember { mutableStateOf<ReplayStoryPage?>(null) }
            var replaySharePage by remember { mutableStateOf<ReplayStoryPage?>(null) }
            var showReplayShare by remember { mutableStateOf(false) }
            var replayYearOpen by rememberSaveable { mutableStateOf(false) }
            val replayYear = rememberReplayYear(activeTab == TabHome || replayYearOpen)
            val replayYearBadge = remember(replayYear) {
                replayYear?.let { year ->
                    ReplayYearBadge(
                        year = year.year,
                        artworkUrl = year.data.summary.songs.firstOrNull()?.song?.thumbnailUrl,
                        contentDescription = context.getString(R.string.bitchord_android_replay_year_open, year.year.toString()),
                        onOpen = { replayYearOpen = true },
                    )
                }
            }
            LaunchedEffect(replayYearOpen) {
                if (replayYearOpen && playback.state is MusicPlaybackState.Playing) playback.onPlayPause()
            }
            val replayOpen = specialRoute == AppRoute.Replay || replayStory != null || showReplayShare
            val (replay, setReplayPeriod) = rememberReplayState(active = replayOpen, pageOpen = replayOpen)
            BackHandler(enabled = replayStory != null && !showReplayShare) { replayStory = null }
            BackHandler(enabled = showReplayShare) { showReplayShare = false }
            val currentSong = playback.currentBitChordSong(songAdapter)
            val currentTrack = playback.currentLibraryTrack()
            val openDetail: (BrowseType, String) -> Unit = { type, id ->
                settingsOpen = false
                specialRoute = null
                showAllShelf = null
                detailRequest = DetailRequest(type, id)
            }
            val detailPageFor: (BrowseType, String) -> DetailPage? = { type, id ->
                when (type) {
                    BrowseType.ARTIST -> detailAdapter.artist(destinations.library.details.artists, id)
                    BrowseType.ALBUM -> detailAdapter.album(destinations.library.details.albums, id)
                    BrowseType.PLAYLIST -> detailAdapter.playlist(destinations.library.details.playlists, id)
                    BrowseType.OTHER -> detailAdapter.genre(destinations.library.details.genres, id)
                }
            }
            val openCollectionMenu: (BrowseType, String) -> Unit = { type, id ->
                detailPageFor(type, id)?.let { page ->
                    val editablePlaylistId = id.takeIf {
                        type == BrowseType.PLAYLIST && it != me.misa198.airmedy.ui.screens.FavoritesPlaylistId
                    }
                    collectionMenu = BrowseTarget(
                        browseId = id,
                        title = page.title,
                        subtitle = page.subtitle,
                        thumbnailUrl = page.thumbnailUrl,
                        type = type,
                        songs = (page.songs as? UiState.Success)?.data.orEmpty(),
                        playlist = editablePlaylistId?.let { playlistId ->
                            UserPlaylist(playlistId, page.title, page.subtitle, page.thumbnailUrl)
                        },
                        fromCard = true,
                    )
                }
            }
            val openPlayerDetail: (BrowseType, String) -> Unit = { type, id ->
                showNowPlaying = false
                onFullScreenPlayerVisibilityChanged(false)
                openDetail(type, id)
            }
            val playTracks: (List<LibraryTrack>, String) -> Unit = { tracks, id ->
                destinations.home.onTrackClick(tracks, id)
            }
            val openItem: (LocalShelf, ShelfItem) -> Unit = { shelf, item ->
                item.videoId?.let { id -> playTracks(shelf.tracks, id) }
                    ?: item.browseId?.let { id -> openDetail(shelf.type, id) }
            }
            val listPadding = PaddingValues(bottom = 104.dp)
            val hazeState = dev.chrisbanes.haze.rememberHazeState()
            val homeListState = rememberLazyListState()
            val artistHeader = detailRequest?.type == BrowseType.ARTIST
            val headerListState = when {
                artistHeader -> detailListState
                detailRequest == null && specialRoute == null && showAllShelf == null &&
                    !settingsOpen && activeTab == TabHome -> homeListState
                else -> null
            }
            val topFadeAlpha by remember(headerListState, artistHeader) {
                derivedStateOf {
                    val list = headerListState ?: return@derivedStateOf 1f
                    if (list.firstVisibleItemIndex > 0) return@derivedStateOf 1f
                    val header = list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == 0 }
                        ?.size?.toFloat() ?: return@derivedStateOf 0f
                    val fadeStart = if (artistHeader) 0.55f else 0f
                    val fadeRamp = if (artistHeader) 0.3f else 1f
                    ((list.firstVisibleItemScrollOffset - header * fadeStart) /
                        (header * fadeRamp)).coerceIn(0f, 1f)
                }
            }
            Box(Modifier.fillMaxSize().hazeSource(hazeState)) {
                when {
                    showSpotifyCanvasAuth -> SpotifyCanvasAuthScreen(
                        onNavigateUp = { showSpotifyCanvasAuth = false },
                    )
                    specialRoute != null -> when (specialRoute) {
                        AppRoute.History -> me.misa198.airmedy.bitchord.screens.HistoryScreen(
                            state = UiState.Success(destinations.home.state.keepListeningTracks.map { songAdapter.song(it) }),
                            listState = androidx.compose.foundation.lazy.rememberLazyListState(),
                            onSongClick = { songs, index ->
                                songs.getOrNull(index)?.let { playTracks(destinations.home.state.keepListeningTracks, it.videoId) }
                            },
                            onSongLongPress = { songMenu = SongMenuRequest(it) },
                            onSongSwipe = { playback.onTrackPlayNext(it.videoId) },
                            onRetry = destinations.settings.onReconcileLocalLibrary,
                            contentPadding = listPadding,
                        )
                        AppRoute.Equalizer -> me.misa198.airmedy.bitchord.screens.EqualizerScreen(
                            contentPadding = listPadding,
                            onOpenPresets = { specialRoute = AppRoute.EqualizerPresets },
                        )
                        AppRoute.EqualizerPresets -> me.misa198.airmedy.bitchord.screens.EqualizerPresetPage(
                            onChosen = { specialRoute = AppRoute.Equalizer },
                            contentPadding = listPadding,
                        )
                        AppRoute.AccountScrobbling -> me.misa198.airmedy.bitchord.screens.AccountAndScrobblingScreen(
                            status = destinations.settings.lastFmStatus,
                            onConnect = {
                                AppSettings.setLastfmEnabled(true)
                                destinations.settings.onLastFmConnect()
                            },
                            onDisconnect = {
                                destinations.settings.onLastFmDisconnect()
                                AppSettings.clearLastFmConnection()
                            },
                            contentPadding = listPadding,
                        )
                        AppRoute.Replay -> ReplayScreen(
                            state = replay,
                            holder = "",
                            onPeriodChange = setReplayPeriod,
                            onOpenStory = { replayStory = it },
                            onPlaySong = { song ->
                                if (song.videoId in playback.moodRadioEligibleTrackIds) {
                                    playback.onStartMoodRadio(song.videoId)
                                } else {
                                    playTracks(destinations.library.tracks.state.tracks, song.videoId)
                                }
                            },
                            onOpenArtist = { id, name ->
                                val artistId = id ?: destinations.library.artists.state.artists.firstOrNull {
                                    it.name.equals(name, ignoreCase = true)
                                }?.id
                                artistId?.let { openDetail(BrowseType.ARTIST, it) }
                            },
                            onOpenAlbum = { id, title, artist, _ ->
                                val albumId = id ?: destinations.library.albums.state.albums.firstOrNull {
                                    it.title.equals(title, ignoreCase = true) &&
                                        (artist == null || it.artist.equals(artist, ignoreCase = true))
                                }?.id
                                albumId?.let { openDetail(BrowseType.ALBUM, it) }
                            },
                            onOpenGenre = { name ->
                                destinations.library.genres.state.genres.firstOrNull {
                                    it.name.equals(name, ignoreCase = true)
                                }?.let { openDetail(BrowseType.OTHER, it.id) }
                            },
                            onShare = {
                                replaySharePage = null
                                showReplayShare = true
                            },
                            contentPadding = listPadding,
                        )
                        else -> Unit
                    }
                    showAllShelf != null -> {
                        val shelf = showAllShelf!!
                        LibraryGridPage(
                            shelf = shelf,
                            gridState = androidx.compose.foundation.lazy.grid.rememberLazyGridState(),
                            onItemClick = { item ->
                                item.videoId?.let { id -> playTracks(destinations.library.tracks.state.tracks, id) }
                                    ?: item.browseId?.let { id ->
                                        val type = when (id) {
                                            in destinations.library.albums.state.albums.map { it.id } -> BrowseType.ALBUM
                                            in destinations.library.artists.state.artists.map { it.id } -> BrowseType.ARTIST
                                            else -> BrowseType.PLAYLIST
                                        }
                                        openDetail(type, id)
                                    }
                            },
                            onItemLongPress = { item ->
                                item.videoId?.let { id ->
                                    destinations.library.tracks.state.tracks.firstOrNull { it.id == id }
                                        ?.let { songMenu = SongMenuRequest(songAdapter.song(it)) }
                                } ?: item.browseId?.let { id ->
                                    val type = when (id) {
                                        in destinations.library.albums.state.albums.map { it.id } -> BrowseType.ALBUM
                                        in destinations.library.artists.state.artists.map { it.id } -> BrowseType.ARTIST
                                        else -> BrowseType.PLAYLIST
                                    }
                                    openCollectionMenu(type, id)
                                }
                            },
                            onNewPlaylist = if (shelf.title == "Playlists") {
                                { creatingPlaylist = true }
                            } else {
                                null
                            },
                            contentPadding = listPadding,
                        )
                        FrostedTopBar(
                            title = shelf.title,
                            scrolled = { false },
                            transparentBackdrop = true,
                            artworkPageChrome = true,
                            onBack = { showAllShelf = null },
                            actions = {
                                Box {
                                    IconButton(onClick = { librarySortMenuOpen = true }) {
                                        Icon(
                                            Icons.Rounded.Sort,
                                            contentDescription = stringResource(R.string.bitchord_android_sort_library),
                                            tint = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = librarySortMenuOpen,
                                        onDismissRequest = { librarySortMenuOpen = false },
                                    ) {
                                        LibrarySort.entries.forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option.localizedLabel()) },
                                                trailingIcon = if (option == librarySort) {
                                                    { Icon(Icons.Rounded.Check, contentDescription = null) }
                                                } else {
                                                    null
                                                },
                                                onClick = {
                                                    AppUi.host.setLibrarySort(option)
                                                    librarySortMenuOpen = false
                                                },
                                            )
                                        }
                                    }
                                }
                            },
                        )
                    }
                    detailRequest != null -> {
                        val request = detailRequest!!
                        val page = detailPageFor(request.type, request.id)
                        if (page == null) {
                            detailRequest = null
                        } else {
                            val editablePlaylistId = request.id.takeIf {
                                request.type == BrowseType.PLAYLIST &&
                                    it != me.misa198.airmedy.ui.screens.FavoritesPlaylistId
                            }
                            BitChordDetailPage(
                                page = page,
                                currentSong = currentSong,
                                playback = playback,
                                onPlayTracks = playTracks,
                                onSongMenu = { songMenu = SongMenuRequest(it, editablePlaylistId) },
                                onOpenDetail = openDetail,
                                onBack = {
                                    detailRequest = null
                                    reorderPlaylistRequest = null
                                },
                                reorderRequested = reorderPlaylistRequest == request.id,
                                onReorderRequestHandled = { reorderPlaylistRequest = null },
                                listState = detailListState,
                                onPaletteChanged = { detailPalette = it },
                                contentPadding = listPadding,
                                localTracks = destinations.library.tracks.state.tracks,
                                editablePlaylistId = editablePlaylistId,
                                onTrackMove = destinations.library.playlists.onTrackMove,
                                onPlaylistUpdate = destinations.library.playlists.onUpdate,
                                onPlaylistDelete = destinations.library.playlists.onDelete,
                                onAddToPlaylists = { playlistTargets = it },
                                onPlayNext = destinations.library.playlists.onPlayNext,
                                onAddToQueue = destinations.library.playlists.onAddToQueue,
                                hazeState = hazeState,
                            )
                        }
                    }
                    settingsOpen && settingsChoice == null -> SettingsScreen(
                        windowWidth = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp,
                        signedIn = false,
                        account = null,
                        lastFmStatus = destinations.settings.lastFmStatus,
                        localLibrary = destinations.settings.localLibrary,
                        appUpdateCheckState = destinations.settings.appUpdateCheckState,
                        onCheckAppUpdate = destinations.settings.onCheckAppUpdate,
                        onOpenExternalUrl = { onIntent(AppIntent.OpenExternalUrl(it)) },
                        onAddAudioFolder = destinations.settings.onAddAudioFolder,
                        onRemoveAudioFolder = destinations.settings.onRemoveAudioFolder,
                        onReconcileLocalLibrary = destinations.settings.onReconcileLocalLibrary,
                        onSignIn = {},
                        onSignOut = {},
                        onAccountScrobbling = { specialRoute = AppRoute.AccountScrobbling },
                        onEqualizer = { specialRoute = AppRoute.Equalizer },
                        onOpenReplay = { specialRoute = AppRoute.Replay },
                        onDriveBackup = {},
                        onLyricsSources = { showLyricsSources = true },
                        onTranslationLanguage = { showTranslationLanguage = true },
                        onSources = { specialRoute = AppRoute.Sources },
                        onListenTogether = { specialRoute = AppRoute.ListenTogether },
                        onWearOs = {},
                        onSpotifyCanvasAuth = { showSpotifyCanvasAuth = true },
                        onAppLanguage = { showAppLanguage = true },
                        onEditSignatureApi = { showSignatureApiEditor = true },
                        onConfirmBitPerfect = { confirmBitPerfect = it },
                        onConfirmFixedVolume = { confirmFixedVolume = true },
                        section = settingsSection,
                        onOpenSection = { settingsSection = it },
                        onOpenChoice = { settingsChoice = it },
                        contentPadding = listPadding,
                    )
                    settingsOpen -> Unit
                    else -> when (activeTab) {
                        TabHome -> BitChordHome(destinations, songAdapter, openItem, playTracks, openDetail, { songMenu = SongMenuRequest(it) }, openCollectionMenu, replayYearBadge, { selectedTab = TabExplore }, homeListState, listPadding)
                        TabExplore -> BitChordExplore(destinations, openDetail, listPadding)
                        TabRadio -> BitChordRadio(destinations, songAdapter, openDetail, playback, listPadding)
                        TabLibrary -> BitChordLibrary(
                            destinations = destinations,
                            adapter = songAdapter,
                            onOpenDetail = openDetail,
                            onShowAll = { showAllShelf = it },
                            onPlayTracks = playTracks,
                            onSongMenu = { songMenu = SongMenuRequest(it) },
                            onCollectionMenu = openCollectionMenu,
                            onReplay = { specialRoute = AppRoute.Replay },
                            onCreatePlaylist = { creatingPlaylist = true },
                            contentPadding = listPadding,
                        )
                        else -> BitChordSearch(destinations, songAdapter, playTracks, openDetail, listPadding, playback, { playlistTargets = it }, { songMenu = SongMenuRequest(it) }, openCollectionMenu)
                    }
                }
                if (!replayOpen && !showNowPlaying && !showSpotifyCanvasAuth) {
                    val fadeModifier = Modifier
                        .align(androidx.compose.ui.Alignment.TopCenter)
                        .graphicsLayer { alpha = topFadeAlpha }
                    if (shouldUseProgressiveTopBlur(reduceDynamicBlur, liquidGlass, progressiveBlur)) {
                        TopFadeBlur(
                            hazeState = hazeState,
                            pageColor = chromePageColor,
                            modifier = fadeModifier,
                        )
                    } else {
                        BottomFadeScrim(
                            pageColor = chromePageColor,
                            modifier = fadeModifier.rotate(180f),
                        )
                    }
                }
                if (specialRoute != null) {
                    FrostedTopBar(
                        title = when (specialRoute) {
                            AppRoute.History -> "History"
                            AppRoute.Equalizer -> "Equalizer"
                            AppRoute.EqualizerPresets -> "Presets"
                            AppRoute.AccountScrobbling -> "Account & Scrobbling"
                            AppRoute.Sources -> "Sources"
                            AppRoute.ListenTogether -> "Listen Together"
                            AppRoute.Replay -> "Replay"
                            else -> "Music"
                        },
                        scrolled = { false },
                        transparentBackdrop = true,
                        artworkPageChrome = true,
                        onBack = { specialRoute = null },
                    )
                } else if (!settingsOpen && detailRequest == null && showAllShelf == null) {
                    FrostedTopBar(
                        title = "Music",
                        scrolled = { false },
                        transparentBackdrop = true,
                        artworkPageChrome = true,
                        actions = {
                            if (activeTab == TabLibrary) {
                                IconButton(onClick = { specialRoute = AppRoute.History }) {
                                    Icon(
                                        Icons.Rounded.History,
                                        contentDescription = stringResource(R.string.bitchord_android_listening_history),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            androidx.compose.material3.IconButton(onClick = {
                                settingsSection = null
                                settingsChoice = null
                                settingsOpen = true
                            }) {
                                androidx.compose.material3.Icon(
                                    imageVector = me.misa198.airmedy.bitchord.icons.SfIcons.Settings,
                                    contentDescription = "Settings",
                                )
                            }
                        },
                    )
                } else if (settingsOpen) {
                    FrostedTopBar(
                        title = settingsChoice?.let { "Options" } ?: settingsSection?.let { "Settings" } ?: "Settings",
                        scrolled = { false },
                        transparentBackdrop = true,
                        artworkPageChrome = true,
                        onBack = {
                            when {
                                settingsChoice != null -> settingsChoice = null
                                settingsSection != null -> settingsSection = null
                                else -> settingsOpen = false
                            }
                        },
                    )
                }
                if (settingsOpen && settingsChoice != null) {
                    me.misa198.airmedy.bitchord.screens.SettingsChoicePage(
                        choice = settingsChoice!!,
                        onChosen = { settingsChoice = null },
                        onConfirmBitPerfect = { confirmBitPerfect = it },
                        contentPadding = listPadding,
                    )
                }
                val floatingBarsHeight = remember { mutableIntStateOf(0) }
                if (!replayOpen && !showNowPlaying && !showSpotifyCanvasAuth) {
                    BottomFadeScrim(
                        withMiniPlayer = currentSong != null,
                        pageColor = chromePageColor,
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter),
                    )
                }
                FloatingBarsTapGuard(
                    barsHeight = { if (showNowPlaying) 0 else floatingBarsHeight.intValue },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter),
                )
                if (!showNowPlaying) {
                    Column(
                        Modifier
                            .align(androidx.compose.ui.Alignment.BottomCenter)
                            .onSizeChanged { floatingBarsHeight.intValue = it.height },
                    ) {
                        if (liquidGlass) {
                            GlassNavBar(
                                tabs = bitChordTabs(navigationTabIds),
                                selectedIndex = navigationTabIds.indexOf(activeTab),
                                onTabSelected = { selectedTab = navigationTabIds[it] },
                                scrollConnection = rememberFloatingTabBarScrollConnection(),
                                song = currentSong,
                                isPlaying = playback.state is MusicPlaybackState.Playing,
                                isLoading = playback.state is MusicPlaybackState.Preparing,
                                onPlayPause = playback.onPlayPause,
                                onNext = playback.onNext,
                                onPrevious = playback.onPrevious,
                                onExpand = { showNowPlaying = true },
                            )
                        } else {
                            if (currentSong != null) {
                                MiniPlayer(
                                    song = currentSong,
                                    isPlaying = playback.state is MusicPlaybackState.Playing,
                                    isLoading = playback.state is MusicPlaybackState.Preparing,
                                    hazeState = hazeState,
                                    onPlayPause = playback.onPlayPause,
                                    onNext = playback.onNext,
                                    onPrevious = playback.onPrevious,
                                    onExpand = { showNowPlaying = true },
                                )
                            }
                            FloatingBottomBar(
                                tabs = bitChordTabs(navigationTabIds),
                                selectedIndex = navigationTabIds.indexOf(activeTab),
                                onTabSelected = { selectedTab = navigationTabIds[it] },
                                hazeState = hazeState,
                            )
                        }
                    }
                }
                MusicNowPlaying(
                    visible = showNowPlaying,
                    playback = playback,
                    lyricsProviders = lyricsProviders,
                    onDismiss = {
                        showNowPlaying = false
                        onFullScreenPlayerVisibilityChanged(false)
                    },
                    onOpenAlbum = { openPlayerDetail(BrowseType.ALBUM, it) },
                    onOpenArtist = { id, name ->
                        val artistId = id ?: destinations.library.artists.state.artists.firstOrNull {
                            it.name.equals(name, ignoreCase = true)
                        }?.id
                        artistId?.let { openPlayerDetail(BrowseType.ARTIST, it) }
                    },
                    onOpenPlaybackSource = {
                        val albumId = playbackAlbumSourceId(currentTrack)
                        if (albumId != null) {
                            openPlayerDetail(BrowseType.ALBUM, albumId)
                        } else {
                            showNowPlaying = false
                            onFullScreenPlayerVisibilityChanged(false)
                        }
                    },
                    onListenTogether = {},
                    onQueueAddAllToPlaylist = { songs ->
                        playlistTargets = songs
                    },
                    onDeleteTrack = { deleteSong = it },
                )
                if (showLyricsSources) {
                    LyricsSourcesDialog(hazeState = hazeState, onDismiss = { showLyricsSources = false })
                }
                if (showTranslationLanguage) {
                    TranslationLanguageDialog(hazeState = hazeState, onDismiss = { showTranslationLanguage = false })
                }
                if (showAppLanguage) {
                    AppLanguageDialog(hazeState = hazeState, onDismiss = { showAppLanguage = false })
                }
                if (showSignatureApiEditor) {
                    SignatureApiEditor(hazeState = hazeState, onDismiss = { showSignatureApiEditor = false })
                }
                ReplayYearHost(
                    year = replayYear,
                    open = replayYearOpen,
                    onClose = { replayYearOpen = false },
                )
                replayStory?.let { start ->
                    replay.summary?.takeUnless { it.isEmpty }?.let { summary ->
                        ReplayStories(
                            summary = summary,
                            start = start,
                            onClose = { replayStory = null },
                            onShare = { card ->
                                replaySharePage = card
                                showReplayShare = true
                            },
                            paused = showReplayShare,
                        )
                    }
                }
                if (showReplayShare) {
                    replay.summary?.takeUnless { it.isEmpty }?.let { summary ->
                        androidx.compose.material3.ModalBottomSheet(
                            onDismissRequest = { showReplayShare = false },
                            sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true),
                            containerColor = MaterialTheme.colorScheme.background,
                        ) {
                            ReplayShareSheet(
                                summary = summary,
                                holder = "",
                                memberSince = replay.memberSince,
                                page = replaySharePage,
                                onDismiss = { showReplayShare = false },
                            )
                        }
                    }
                }
                confirmBitPerfect?.let { mode ->
                    ConfirmationAlert(
                        hazeState = hazeState,
                        title = androidx.compose.ui.res.stringResource(R.string.bitchord_android_bit_perfect_confirm_title),
                        description = androidx.compose.ui.res.stringResource(R.string.bitchord_android_bit_perfect_confirm_message),
                        confirmLabel = androidx.compose.ui.res.stringResource(R.string.bitchord_android_enable),
                        onConfirm = {
                            AppSettings.setBitPerfectMode(mode)
                            confirmBitPerfect = null
                        },
                        onDismiss = { confirmBitPerfect = null },
                    )
                }
                if (confirmFixedVolume) {
                    ConfirmationAlert(
                        hazeState = hazeState,
                        title = androidx.compose.ui.res.stringResource(R.string.bitchord_android_usb_allow_fixed_volume_confirm_title),
                        description = androidx.compose.ui.res.stringResource(R.string.bitchord_android_usb_allow_fixed_volume_confirm_message),
                        confirmLabel = androidx.compose.ui.res.stringResource(R.string.bitchord_android_enable),
                        onConfirm = {
                            AppSettings.setUsbAllowFixedVolume(true)
                            confirmFixedVolume = false
                        },
                        onDismiss = { confirmFixedVolume = false },
                    )
                }
                deleteSong?.let { song ->
                    ConfirmationAlert(
                        hazeState = hazeState,
                        title = androidx.compose.ui.res.stringResource(R.string.bitchord_android_delete_track_confirm_title, song.title),
                        description = androidx.compose.ui.res.stringResource(R.string.bitchord_android_delete_track_confirm_body),
                        confirmLabel = androidx.compose.ui.res.stringResource(R.string.bitchord_android_delete_track_action),
                        onConfirm = {
                            confirmTrackDeletion(true, song, destinations.library.tracks.onDeleteTrack)
                            deleteSong = null
                        },
                        onDismiss = { deleteSong = null },
                    )
                }
                if (playlistTargets != null || creatingPlaylist) {
                    val targets = playlistTargets.orEmpty()
                    val choices = destinations.library.playlists.state.playlists.map { playlist ->
                        UserPlaylist(
                            playlistId = playlist.id,
                            title = playlist.name,
                            subtitle = "${playlist.trackIds.size} songs",
                            thumbnailUrl = if (playlist.isFavorite) null else songAdapter.artworkUrl(playlist.customArtworkPath ?: playlist.artworkPaths.firstOrNull()),
                        )
                    }
                    PlaylistPickerSheet(
                        playlists = choices,
                        loading = false,
                        song = targets.singleOrNull(),
                        songs = targets.takeIf { it.size > 1 }.orEmpty(),
                        startCreating = creatingPlaylist,
                        offline = true,
                        onDismiss = {
                            playlistTargets = null
                            creatingPlaylist = false
                        },
                        onAdd = { picked ->
                            picked.forEach { playlist ->
                                addSongsToMusicPlaylist(
                                    playlistId = playlist.playlistId,
                                    favoritesPlaylistId = me.misa198.airmedy.ui.screens.FavoritesPlaylistId,
                                    songs = targets,
                                    onMembershipChange = destinations.library.playlists.onMembershipChange,
                                    onFavoriteToggle = playback.onFavoriteToggle,
                                )
                            }
                        },
                        onCreate = { title, _ ->
                            createMusicPlaylist(
                                rawTitle = title,
                                songs = targets,
                                onCreate = { destinations.library.playlists.onCreate(it, null) },
                                onCreateWithTracks = { name, ids ->
                                    destinations.library.playlists.onCreateWithTracks(name, null, ids)
                                },
                            )
                        },
                    )
                }
                LocalSongMenuHost(
                    song = songMenu?.song,
                    tracks = destinations.library.tracks.state.tracks,
                    playback = playback,
                    hazeState = hazeState,
                    onDismiss = { songMenu = null },
                    onAddToPlaylist = { selected ->
                        playlistTargets = listOf(selected)
                    },
                    onOpenAlbum = { openDetail(BrowseType.ALBUM, it) },
                    onOpenArtist = { id, name ->
                        val artistId = id ?: destinations.library.artists.state.artists.firstOrNull {
                            it.name.equals(name, ignoreCase = true)
                        }?.id
                        artistId?.let { openDetail(BrowseType.ARTIST, it) }
                    },
                    onDeleteTrack = { deleteSong = it },
                    onRemoveFromPlaylist = songMenu?.playlistId?.let { playlistId ->
                        { song -> destinations.library.playlists.onTrackRemove(playlistId, song.videoId) }
                    },
                )
                IosMenuPopover(
                    item = collectionMenu,
                    anchor = null,
                    onDismiss = { collectionMenu = null },
                    hazeState = hazeState,
                ) { target ->
                    BrowseActionsMenu(
                        target = target,
                        onPlayNext = target.songs.takeIf { it.isNotEmpty() }?.let { songs ->
                            {
                                destinations.library.playlists.onPlayNext(songs.map { it.videoId })
                                collectionMenu = null
                            }
                        },
                        onAddToQueue = target.songs.takeIf { it.isNotEmpty() }?.let { songs ->
                            {
                                destinations.library.playlists.onAddToQueue(songs.map { it.videoId })
                                collectionMenu = null
                            }
                        },
                        onPlay = target.songs.takeIf { it.isNotEmpty() }?.let { songs ->
                            {
                                playback.onPlayTracks(songs.map { it.videoId })
                                collectionMenu = null
                            }
                        },
                        onShuffle = target.songs.takeIf { it.isNotEmpty() }?.let { songs ->
                            {
                                playback.onShuffleTracks(songs.map { it.videoId })
                                collectionMenu = null
                            }
                        },
                        onAddToPlaylists = target.songs.takeIf {
                            target.type == BrowseType.ALBUM && it.isNotEmpty()
                        }?.let { songs ->
                            {
                                playlistTargets = songs
                                collectionMenu = null
                            }
                        },
                        onOpen = target.browseId?.let { id ->
                            {
                                openDetail(target.type, id)
                                collectionMenu = null
                            }
                        },
                        isPinned = target.playlist?.playlistId?.let(pinnedPlaylists::contains) == true,
                        onTogglePin = target.playlist?.let { playlist ->
                            {
                                val wasPinned = playlist.playlistId in pinnedPlaylists
                                val nowPinned = AppUi.host.togglePinnedPlaylist(playlist.playlistId)
                                if (!nowPinned && !wasPinned) {
                                    android.widget.Toast.makeText(
                                        context,
                                        context.getString(R.string.bitchord_android_pinned_playlist_limit, MaxPinnedPlaylists),
                                        android.widget.Toast.LENGTH_SHORT,
                                    ).show()
                                }
                                collectionMenu = null
                            }
                        },
                        onRename = target.playlist?.let { playlist ->
                            { name ->
                                destinations.library.playlists.onUpdate(playlist.playlistId, name, null, false)
                                collectionMenu = null
                            }
                        },
                        onReorder = target.playlist?.takeIf { target.songs.size > 1 }?.let { playlist ->
                            {
                                reorderPlaylistRequest = playlist.playlistId
                                openDetail(BrowseType.PLAYLIST, playlist.playlistId)
                                collectionMenu = null
                            }
                        },
                        onDelete = target.playlist?.let { playlist ->
                            {
                                if (detailRequest?.id == playlist.playlistId) detailRequest = null
                                destinations.library.playlists.onDelete(playlist.playlistId)
                                collectionMenu = null
                            }
                        },
                    )
                }
                appUpdate?.let { update ->
                    UpdateAvailableDialog(
                        version = update.version,
                        notes = update.notes,
                        hazeState = hazeState,
                        downloadState = appUpdateDownloadState,
                        onDismiss = onDismissAppUpdate,
                        onDownload = onAppUpdateDownload,
                        onCancelDownload = onDismissAppUpdate,
                        onInstall = onAppUpdateInstall,
                        onOpenReleasePage = { onIntent(AppIntent.OpenExternalUrl(update.releaseUrl)) },
                    )
                }
            }
        }
    }
}

internal fun resolveBitChordDarkTheme(
    selected: me.misa198.airmedy.bitchord.settings.ThemeMode,
    musicTheme: ThemeMode,
    systemDark: Boolean,
): Boolean = when (selected) {
    me.misa198.airmedy.bitchord.settings.ThemeMode.LIGHT -> false
    me.misa198.airmedy.bitchord.settings.ThemeMode.DARK -> true
    me.misa198.airmedy.bitchord.settings.ThemeMode.SYSTEM -> when (musicTheme) {
        ThemeMode.System -> systemDark
        ThemeMode.Light -> false
        ThemeMode.Dark, ThemeMode.Oled -> true
    }
}

private fun bitChordTabs(ids: List<String>): List<BottomTab> = ids.mapNotNull { id ->
    when (id) {
        TabHome -> BottomTab("Home", BitChordIcons.Home)
        TabExplore -> BottomTab("Explore", BitChordIcons.TabExplore)
        TabRadio -> BottomTab("Radio", BitChordIcons.TabRadio)
        TabLibrary -> BottomTab("Library", BitChordIcons.TabLibrary)
        TabSearch -> BottomTab("Search", BitChordIcons.TabSearch)
        else -> null
    }
}

@Composable
private fun BitChordHome(
    destinations: AppDestinationModels,
    songAdapter: MusicSongAdapter,
    onItem: (LocalShelf, ShelfItem) -> Unit,
    playTracks: (List<LibraryTrack>, String) -> Unit,
    openDetail: (BrowseType, String) -> Unit,
    onSongMenu: (Song) -> Unit,
    onCollectionMenu: (BrowseType, String) -> Unit,
    replayYearBadge: ReplayYearBadge?,
    onExplore: () -> Unit,
    listState: LazyListState,
    padding: PaddingValues,
) {
    val state = destinations.home.state
    val shelves = homeShelves(state, songAdapter)
    val current = destinations.library.tracks.state.tracks
    val topPicks = state.recentAlbums.take(1).map { album ->
        TopPick(
            kind = TopPickKind.LATEST_RELEASE,
            title = album.title,
            subtitle = album.artist,
            images = listOfNotNull(songAdapter.artworkUrl(album.artworkPath)),
            browseId = album.id,
            artistName = album.artist,
        )
    }
    HomeScreen(
        state = if (state.isLoaded) UiState.Success(shelves.map { it.shelf }) else UiState.Loading,
        listState = listState,
        onItemClick = { item, title ->
            val shelf = shelves.firstOrNull { it.shelf.title == title } ?: return@HomeScreen
            onItem(shelf, item)
        },
        onRetry = destinations.settings.onReconcileLocalLibrary,
        refreshing = false,
        onRefresh = destinations.settings.onReconcileLocalLibrary,
        pullState = rememberPullToRefreshState(),
        title = "Music",
        signedIn = false,
        topPicks = topPicks,
        replayYear = replayYearBadge,
        onTopPickClick = { pick, _ -> pick.browseId?.let { openDetail(BrowseType.ALBUM, it) } },
        onTopPickLongPress = { pick -> pick.browseId?.let { onCollectionMenu(BrowseType.ALBUM, it) } },
        onMoodClick = { _, _ -> onExplore() },
        onMoodsShowAll = onExplore,
        currentSong = null,
        contentPadding = padding,
        onItemLongPress = { item ->
            item.videoId?.let { id ->
                current.firstOrNull { it.id == id }?.let { onSongMenu(songAdapter.song(it)) }
            } ?: item.browseId?.let { id ->
                shelves.firstOrNull { local -> item in local.shelf.items }?.let { local ->
                    onCollectionMenu(local.type, id)
                }
            }
        },
    )
}

@Composable
private fun BitChordExplore(destinations: AppDestinationModels, openDetail: (BrowseType, String) -> Unit, padding: PaddingValues) {
    val genres = destinations.library.genres.state.genres
    ExploreScreen(
        state = UiState.Success(listOf(
            me.misa198.airmedy.bitchord.model.MoodGenreSection(
                title = "Your genres",
                items = genres.map { genre ->
                    me.misa198.airmedy.bitchord.model.MoodGenre(
                        title = genre.name,
                        browseId = genre.id,
                        params = null,
                    )
                },
            ),
        )),
        listState = androidx.compose.foundation.lazy.rememberLazyListState(),
        onCategoryClick = { openDetail(BrowseType.OTHER, it.browseId) },
        onRetry = destinations.settings.onReconcileLocalLibrary,
        refreshing = false,
        onRefresh = destinations.settings.onReconcileLocalLibrary,
        pullState = rememberPullToRefreshState(),
        contentPadding = padding,
    )
}

@Composable
private fun BitChordRadio(
    destinations: AppDestinationModels,
    adapter: MusicSongAdapter,
    openDetail: (BrowseType, String) -> Unit,
    playback: PlaybackModel,
    padding: PaddingValues,
) {
    val home = destinations.home.state
    val mixes = buildList {
        home.topArtists.take(1).forEach { artist ->
            add(KeyedMix(
                item = ShelfItem("My Supermix", artist.name, adapter.artworkUrl(artist.artworkPath), null, artist.id),
                englishTitle = "My Supermix",
            ))
        }
        home.forgottenTracks.take(1).forEach { track ->
            add(KeyedMix(
                item = ShelfItem("Discover Mix", track.artists, adapter.artworkUrl(track.artworkPath), track.id, null),
                englishTitle = "Discover Mix",
            ))
        }
        home.recentAlbums.take(1).forEach { album ->
            add(KeyedMix(
                item = ShelfItem("New Release Mix", album.artist, adapter.artworkUrl(album.artworkPath), null, album.id),
                englishTitle = "New Release Mix",
            ))
        }
        home.favoriteTracks.take(1).forEach { track ->
            add(KeyedMix(
                item = ShelfItem("Liked Music", track.artists, adapter.artworkUrl(track.artworkPath), track.id, null),
                englishTitle = "Liked Music",
            ))
        }
    }
    MixesScreen(
        title = "Radio",
        state = UiState.Success(mixes),
        // Local mixes never depend on a streaming account.
        signedIn = true,
        listState = androidx.compose.foundation.lazy.rememberLazyListState(),
        onItemClick = { item ->
            when (item.title) {
                "My Supermix" -> {
                    val artistId = item.browseId
                    val candidates = artistId?.let { id ->
                        me.misa198.airmedy.ui.screens.artistDetailsUiStateFor(
                            destinations.library.details.artists,
                            id,
                        ).tracks
                    }.orEmpty()
                    val radioSeed = localMoodRadioSeed(candidates.map { it.id }, playback.moodRadioEligibleTrackIds)
                    when {
                        radioSeed != null -> playback.onStartMoodRadio(radioSeed)
                        candidates.isNotEmpty() -> destinations.home.onTrackClick(candidates, candidates.first().id)
                        artistId != null -> openDetail(BrowseType.ARTIST, artistId)
                    }
                }
                "Discover Mix" -> item.videoId?.let { id ->
                    if (id in playback.moodRadioEligibleTrackIds) {
                        playback.onStartMoodRadio(id)
                    } else {
                        destinations.home.onTrackClick(home.forgottenTracks, id)
                    }
                }
                "Liked Music" -> item.videoId?.let { id ->
                    destinations.home.onTrackClick(home.favoriteTracks, id)
                }
                else -> item.browseId?.let { id -> openDetail(BrowseType.ALBUM, id) }
            }
        },
        onRetry = destinations.settings.onReconcileLocalLibrary,
        onSignIn = {},
        refreshing = false,
        onRefresh = destinations.settings.onReconcileLocalLibrary,
        pullState = rememberPullToRefreshState(),
        contentPadding = padding,
    )
}

@Composable
private fun BitChordLibrary(
    destinations: AppDestinationModels,
    adapter: MusicSongAdapter,
    onOpenDetail: (BrowseType, String) -> Unit,
    onShowAll: (HomeShelf) -> Unit,
    onPlayTracks: (List<LibraryTrack>, String) -> Unit,
    onSongMenu: (Song) -> Unit,
    onCollectionMenu: (BrowseType, String) -> Unit,
    onReplay: () -> Unit,
    onCreatePlaylist: () -> Unit,
    contentPadding: PaddingValues,
) {
    val tracks = destinations.library.tracks.state.tracks
    val favorites = tracks.filter { it.isFavorite() }
    val albums = destinations.library.albums.state.albums
    val artists = destinations.library.artists.state.artists
    val playlists = destinations.library.playlists.availablePlaylists
    val page = LibraryPage(
        likedSongs = favorites.map { adapter.song(it) },
        librarySongs = tracks.map { adapter.song(it) },
        shelves = listOfNotNull(
            HomeShelf("Playlists", playlists.map { playlist ->
                ShelfItem(playlist.name, "${playlist.trackIds.size} songs", null, null, playlist.id)
            }).takeIf { it.items.isNotEmpty() },
            HomeShelf("Albums", albums.map { album ->
                ShelfItem(album.title, album.artist, adapter.artworkUrl(album.artworkPath), null, album.id)
            }).takeIf { it.items.isNotEmpty() },
            HomeShelf("Artists", artists.map { artist ->
                ShelfItem(artist.name, "Artist", adapter.artworkUrl(artist.artworkPath), null, artist.id)
            }).takeIf { it.items.isNotEmpty() },
        ),
    )
    LibraryScreen(
        // The local library is always available; this flag only controls
        // BitChord's streaming-account sign-in placeholder.
        signedIn = true,
        state = UiState.Success(page),
        listState = androidx.compose.foundation.lazy.rememberLazyListState(),
        onShelfItemClick = { item ->
            item.videoId?.let { onPlayTracks(tracks, it) }
                ?: item.browseId?.let { id ->
                    when (id) {
                        in albums.map { it.id } -> onOpenDetail(BrowseType.ALBUM, id)
                        in artists.map { it.id } -> onOpenDetail(BrowseType.ARTIST, id)
                        else -> onOpenDetail(BrowseType.PLAYLIST, id)
                    }
                }
        },
        onShelfItemLongPress = { item ->
            item.videoId?.let { id ->
                tracks.firstOrNull { it.id == id }?.let { onSongMenu(adapter.song(it)) }
            } ?: item.browseId?.let { id ->
                val type = when (id) {
                    in albums.map { it.id } -> BrowseType.ALBUM
                    in artists.map { it.id } -> BrowseType.ARTIST
                    else -> BrowseType.PLAYLIST
                }
                onCollectionMenu(type, id)
            }
        },
        onNewPlaylist = onCreatePlaylist,
        onShowAll = onShowAll,
        replay = {
            ReplayCreditCard(
                label = "Replay",
                value = "Your listening",
                detail = null,
                artworkUrl = null,
                holder = "",
                memberSince = null,
                onClick = onReplay,
                modifier = Modifier.width(260.dp),
            )
        },
        onSignIn = {},
        onRetry = destinations.settings.onReconcileLocalLibrary,
        refreshing = false,
        onRefresh = destinations.settings.onReconcileLocalLibrary,
        pullState = rememberPullToRefreshState(),
        contentPadding = contentPadding,
        links = emptyList(),
        deviceItems = emptyList(),
    )
}

@Composable
private fun BitChordSearch(
    destinations: AppDestinationModels,
    adapter: MusicSongAdapter,
    playTracks: (List<LibraryTrack>, String) -> Unit,
    openDetail: (BrowseType, String) -> Unit,
    padding: PaddingValues,
    playback: PlaybackModel,
    onPlaylist: (List<Song>) -> Unit,
    onSongMenu: (Song) -> Unit,
    onCollectionMenu: (BrowseType, String) -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val historyStore = remember(context) { MusicSearchHistory(context) }
    val history by historyStore.entries.collectAsStateWithLifecycle(initialValue = emptyList())
    val state = destinations.library.search.state
    var filter by remember { mutableStateOf(SearchFilter.ALL) }
    val tracks = state.tracks
    val results = if (state.query.isBlank()) null else UiState.Success(buildList<SearchResult> {
        if (filter == SearchFilter.ALL || filter == SearchFilter.SONGS || filter == SearchFilter.LIBRARY) {
            tracks.forEach { add(SearchResult.Track(adapter.song(it))) }
        }
        if (filter == SearchFilter.ALL || filter == SearchFilter.ARTISTS) {
            state.artists.forEach { artist ->
                add(SearchResult.Browse(BrowseItem(artist.id, artist.name, "Artist", adapter.artworkUrl(artist.artworkPath), BrowseType.ARTIST)))
            }
        }
        if (filter == SearchFilter.ALL || filter == SearchFilter.ALBUMS) {
            state.albums.forEach { album ->
                add(SearchResult.Browse(BrowseItem(album.id, album.title, album.artist, adapter.artworkUrl(album.artworkPath), BrowseType.ALBUM)))
            }
        }
        if (filter == SearchFilter.ALL || filter == SearchFilter.PLAYLISTS) {
            state.playlists.forEach { playlist ->
                add(SearchResult.Browse(BrowseItem(playlist.id, playlist.name, "Playlist", null, BrowseType.PLAYLIST)))
            }
        }
    })
    SearchScreen(
        query = state.query,
        onQueryChange = destinations.library.search.onQueryChange,
        filter = filter,
        currentSong = null,
        isPlaying = false,
        onFilterChange = { filter = it },
        results = results,
        loadingMore = false,
        onLoadMore = {},
        listState = androidx.compose.foundation.lazy.rememberLazyListState(),
        scrollResetTrigger = 0,
        focusRequested = false,
        onFocusHandled = {},
        onSongClick = { songs, index -> songs.getOrNull(index)?.let { song -> playTracks(tracks, song.videoId) } },
        onSongLongPress = onSongMenu,
        onSongSwipe = { song -> playback.onTrackPlayNext(song.videoId) },
        onTopResultPlay = { song -> playTracks(tracks, song.videoId) },
        onTopResultPlaylist = { song -> onPlaylist(listOf(song)) },
        onBrowseClick = { item -> openDetail(item.type, item.browseId) },
        onBrowseLongPress = { item -> onCollectionMenu(item.type, item.browseId) },
        history = history,
        suggestions = history.map { it.title }.filter { it.startsWith(state.query, ignoreCase = true) }.distinct().take(8),
        typeaheadResults = tracks.take(5).map { SearchResult.Track(adapter.song(it)) },
        onSubmit = {
            if (state.query.isNotBlank()) {
                historyStore.recordSync(SearchHistoryEntity("q:${state.query}", state.query, "Search", null, EntityType.TRACK))
            }
        },
        onSuggestionClick = destinations.library.search.onQueryChange,
        onHistoryClick = { entry ->
            if (entry.id.startsWith("q:")) {
                destinations.library.search.onQueryChange(entry.title)
            } else {
                playTracks(tracks, entry.id)
            }
        },
        onHistoryRemove = { id -> historyStore.removeSync(id) },
        onHistoryClear = { historyStore.clearSync() },
        contentPadding = padding,
        topPadding = 0.dp,
        searchingLibrary = true,
        libraryResults = (results as? UiState.Success<List<SearchResult>>)?.let { result ->
            UiState.Success(result.data.mapNotNull { (it as? SearchResult.Track)?.song })
        },
    )
}

@Composable
private fun BitChordDetailPage(
    page: DetailPage,
    currentSong: Song?,
    playback: PlaybackModel,
    onPlayTracks: (List<LibraryTrack>, String) -> Unit,
    onSongMenu: (Song) -> Unit,
    onOpenDetail: (BrowseType, String) -> Unit,
    onBack: () -> Unit,
    reorderRequested: Boolean,
    onReorderRequestHandled: () -> Unit,
    listState: LazyListState,
    onPaletteChanged: (ArtworkPalette) -> Unit,
    contentPadding: PaddingValues,
    localTracks: List<LibraryTrack>,
    editablePlaylistId: String?,
    onTrackMove: (String, String, String?, String?) -> Unit,
    onPlaylistUpdate: (String, String, android.net.Uri?, Boolean) -> Unit,
    onPlaylistDelete: (String) -> Unit,
    onAddToPlaylists: (List<Song>) -> Unit,
    onPlayNext: (List<String>) -> Unit,
    onAddToQueue: (List<String>) -> Unit,
    hazeState: dev.chrisbanes.haze.HazeState,
) {
    val tracks = (page.songs as? UiState.Success)?.data.orEmpty()
    val context = androidx.compose.ui.platform.LocalContext.current
    val tracksById = remember(localTracks) { localTracks.associateBy { it.id } }
    val pinnedPlaylists by AppUi.host.pinnedPlaylists.collectAsStateWithLifecycle()
    val detailSongSorts by AppUi.host.detailSongSorts.collectAsStateWithLifecycle()
    val songSort = detailSongSorts[page.browseId] ?: SongSort.DEFAULT
    var songSortMenuOpen by remember(page.browseId) { mutableStateOf(false) }
    var searching by remember(page.browseId) { mutableStateOf(false) }
    var browseMenuOpen by remember(page.browseId) { mutableStateOf(false) }
    var reordering by remember(page.browseId) { mutableStateOf(false) }
    var activeShelf by remember(page.browseId) { mutableStateOf<HomeShelf?>(null) }
    val playlist = editablePlaylistId?.let { id ->
        UserPlaylist(id, page.title, page.subtitle, page.thumbnailUrl)
    }
    LaunchedEffect(reorderRequested, page.browseId) {
        if (reorderRequested) {
            if (playlist != null) {
                searching = false
                reordering = true
            }
            onReorderRequestHandled()
        }
    }
    val browseTarget = BrowseTarget(
        browseId = page.browseId,
        title = page.title,
        subtitle = page.subtitle,
        thumbnailUrl = page.thumbnailUrl,
        type = page.type,
        songs = tracks,
        playlist = playlist,
        fromCard = false,
    )
    fun visibleQueue(songs: List<Song>): List<LibraryTrack> = detailPlaybackQueue(songs, tracksById)

    DetailScreen(
        initialPage = page,
        currentSong = currentSong,
        isPlaying = playback.state is MusicPlaybackState.Playing,
        onSongClick = { songs, index ->
            songs.getOrNull(index)?.let { song -> onPlayTracks(visibleQueue(songs), song.videoId) }
        },
        onSongLongPress = onSongMenu,
        onSongSwipe = { song -> playback.onTrackPlayNext(song.videoId) },
        onShuffle = { songs -> playback.onShuffleTracks(songs.map { it.videoId }) },
        onPlay = { songs ->
            songs.firstOrNull()?.let { song -> onPlayTracks(visibleQueue(songs), song.videoId) }
        },
        onSectionItemClick = { item -> item.browseId?.let { onOpenDetail(BrowseType.ALBUM, it) } },
        onArtistClick = { id, _ -> onOpenDetail(BrowseType.ARTIST, id) },
        onAddSuggested = { song -> playback.onTrackAddToQueue(song.videoId) },
        contentPadding = contentPadding,
        listState = listState,
        onPaletteChanged = onPaletteChanged,
        onToggleLibrary = null,
        onToggleSubscription = null,
        folder = null,
        activeShelf = activeShelf,
        onActiveShelfChange = { activeShelf = it },
        searching = searching,
        onSearchingChange = { searching = it },
        songSort = songSort,
        reorder = if (reordering && playlist != null) {
            { palette ->
                ReorderPlaylistPage(
                    playlist = playlist,
                    entries = page.songs,
                    saving = false,
                    palette = palette,
                    contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding()),
                    onClose = { reordering = false },
                    onSave = { reordered ->
                        reorderMusicPlaylist(tracks, reordered) { trackId, previous, next ->
                            onTrackMove(playlist.playlistId, trackId, previous, next)
                        }
                        reordering = false
                    },
                )
            }
        } else {
            null
        },
    )
    FrostedTopBar(
        title = page.title,
        scrolled = { false },
        transparentBackdrop = true,
        artworkPageChrome = true,
        onBack = {
            when (detailBackAction(activeShelf, reordering)) {
                DetailBackAction.CLOSE_SHELF -> activeShelf = null
                DetailBackAction.CLOSE_REORDER -> reordering = false
                DetailBackAction.CLOSE_PAGE -> onBack()
            }
        },
        actions = {
            val release = page.type == BrowseType.ALBUM || page.type == BrowseType.PLAYLIST
            if (release && !reordering) {
                if (tracks.isNotEmpty()) {
                    IconButton(onClick = { searching = !searching }) {
                        Icon(
                            if (searching) Icons.Rounded.Close else BitChordIcons.Search,
                            contentDescription = stringResource(
                                if (searching) R.string.bitchord_android_close_search else R.string.bitchord_android_search_this_list,
                            ),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                IconButton(onClick = { songSortMenuOpen = true }) {
                    Icon(
                        Icons.Rounded.Sort,
                        contentDescription = stringResource(R.string.bitchord_android_sort_songs),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (tracks.isNotEmpty()) {
                    IconButton(onClick = { browseMenuOpen = true }) {
                        Icon(
                            Icons.Rounded.MoreHoriz,
                            contentDescription = stringResource(R.string.bitchord_android_more),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
    )
    IosMenuPopover(
        item = browseTarget.takeIf { browseMenuOpen },
        anchor = null,
        onDismiss = { browseMenuOpen = false },
        hazeState = hazeState,
    ) { target ->
        BrowseActionsMenu(
            target = target,
            onPlayNext = {
                onPlayNext(target.songs.map { it.videoId })
                browseMenuOpen = false
            },
            onAddToQueue = {
                onAddToQueue(target.songs.map { it.videoId })
                browseMenuOpen = false
            },
            onAddToPlaylists = if (target.type == BrowseType.ALBUM) {
                {
                    onAddToPlaylists(target.songs)
                    browseMenuOpen = false
                }
            } else {
                null
            },
            isPinned = playlist?.playlistId?.let(pinnedPlaylists::contains) == true,
            onTogglePin = playlist?.let { editable ->
                {
                    val wasPinned = editable.playlistId in pinnedPlaylists
                    val nowPinned = AppUi.host.togglePinnedPlaylist(editable.playlistId)
                    if (!nowPinned && !wasPinned) {
                        android.widget.Toast.makeText(
                            context,
                            context.getString(R.string.bitchord_android_pinned_playlist_limit, MaxPinnedPlaylists),
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                    }
                    browseMenuOpen = false
                }
            },
            onRename = playlist?.let { editable ->
                { name ->
                    onPlaylistUpdate(editable.playlistId, name, null, false)
                    browseMenuOpen = false
                }
            },
            onReorder = playlist?.takeIf { tracks.size > 1 }?.let {
                {
                    searching = false
                    browseMenuOpen = false
                    reordering = true
                }
            },
            onDelete = playlist?.let { editable ->
                {
                    browseMenuOpen = false
                    onBack()
                    onPlaylistDelete(editable.playlistId)
                }
            },
        )
    }
    if (songSortMenuOpen) {
        BackHandler { songSortMenuOpen = false }
        FrostedSortMenu(
            hazeState = hazeState,
            selected = songSort,
            offerTrackNumber = tracks.any { it.trackNumber != null },
            onSelect = { option ->
                AppUi.host.setDetailSongSort(page.browseId, option)
                songSortMenuOpen = false
            },
            onFlipDateDirection = {
                val next = when (songSort) {
                    SongSort.DATE_ADDED_DESC -> SongSort.DATE_ADDED_ASC
                    SongSort.DATE_ADDED_ASC -> SongSort.DATE_ADDED_DESC
                    else -> SongSort.DATE_ADDED_DESC
                }
                AppUi.host.setDetailSongSort(page.browseId, next)
            },
            onDismiss = { songSortMenuOpen = false },
        )
    }
}

@Composable
private fun LibrarySort.localizedLabel(): String = when (this) {
    LibrarySort.DEFAULT -> stringResource(R.string.bitchord_android_sort_default)
    LibrarySort.TITLE_ASC -> stringResource(R.string.bitchord_android_sort_title_ascending)
    LibrarySort.TITLE_DESC -> stringResource(R.string.bitchord_android_sort_title_descending)
}

@Composable
private fun PlaybackModel.currentLibraryTrack(): LibraryTrack? {
    val item = when (val state = state) {
        is MusicPlaybackState.Preparing -> state.item
        is MusicPlaybackState.Playing -> state.item
        is MusicPlaybackState.Paused -> state.item
        else -> null
    } ?: return null
    return queueTracks.firstOrNull { it.id == item.trackId }
}

@Composable
private fun PlaybackModel.currentBitChordSong(adapter: MusicSongAdapter): Song? =
    currentLibraryTrack()?.let { adapter.song(it, playbackSourceType = PlaybackSourceType.BROWSE) }

private fun homeShelves(state: me.misa198.airmedy.ui.screens.HomeUiState, adapter: MusicSongAdapter): List<LocalShelf> {
    fun trackShelf(title: String, tracks: List<LibraryTrack>, layout: ShelfLayout = ShelfLayout.CARDS) = LocalShelf(
        HomeShelf(title, tracks.map { track ->
            ShelfItem(track.title, track.artists, adapter.artworkUrl(track.artworkPath), track.id, null)
        }, layout = layout),
        tracks,
        BrowseType.ALBUM,
    )
    return buildList {
        if (state.keepListeningTracks.isNotEmpty()) add(trackShelf("Listen again", state.keepListeningTracks, ShelfLayout.LIST))
        if (state.mostPlayedTracks.isNotEmpty()) add(trackShelf("Most played", state.mostPlayedTracks))
        if (state.topArtists.isNotEmpty()) add(LocalShelf(
            HomeShelf("Top artists", state.topArtists.map { ShelfItem(it.name, "Artist", adapter.artworkUrl(it.artworkPath), null, it.id) }),
            emptyList(),
            BrowseType.ARTIST,
        ))
        if (state.topAlbums.isNotEmpty()) add(LocalShelf(
            HomeShelf("Top albums", state.topAlbums.map { ShelfItem(it.title, it.artist, adapter.artworkUrl(it.artworkPath), null, it.id) }),
            emptyList(),
            BrowseType.ALBUM,
        ))
        if (state.recentArtists.isNotEmpty()) add(LocalShelf(
            HomeShelf("Recently added artists", state.recentArtists.map { ShelfItem(it.name, "Artist", adapter.artworkUrl(it.artworkPath), null, it.id) }),
            emptyList(),
            BrowseType.ARTIST,
        ))
        if (state.recentAlbums.isNotEmpty()) add(LocalShelf(
            HomeShelf("Recently added albums", state.recentAlbums.map { ShelfItem(it.title, it.artist, adapter.artworkUrl(it.artworkPath), null, it.id) }),
            emptyList(),
            BrowseType.ALBUM,
        ))
        if (state.favoriteTracks.isNotEmpty()) add(trackShelf("Favorites", state.favoriteTracks))
        if (state.forgottenTracks.isNotEmpty()) add(trackShelf("Rediscover", state.forgottenTracks))
    }
}

private fun MusicSearchHistory.recordSync(entry: SearchHistoryEntity) {
    kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) { record(entry) }
}

private fun MusicSearchHistory.removeSync(id: String) {
    kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) { remove(id) }
}

private fun MusicSearchHistory.clearSync() {
    kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) { clear() }
}
