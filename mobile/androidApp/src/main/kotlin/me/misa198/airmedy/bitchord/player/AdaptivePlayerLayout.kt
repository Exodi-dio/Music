package me.misa198.airmedy.bitchord.player

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.misa198.airmedy.bitchord.components.menuAnchor
import me.misa198.airmedy.bitchord.haptics.Haptic
import me.misa198.airmedy.bitchord.haptics.rememberHaptics
import me.misa198.airmedy.bitchord.icons.BitChordIcons
import me.misa198.airmedy.bitchord.resources.Res
import me.misa198.airmedy.bitchord.theme.ArtworkPalette
import me.misa198.airmedy.bitchord.theme.StatusBarIcons
import me.misa198.airmedy.bitchord.theme.stableStatusBarInsets

internal enum class AdaptivePlayerPane { MAIN, LYRICS, QUEUE }

internal fun adaptivePlayerPane(lyricsOpen: Boolean, queueOpen: Boolean): AdaptivePlayerPane = when {
    lyricsOpen -> AdaptivePlayerPane.LYRICS
    queueOpen -> AdaptivePlayerPane.QUEUE
    else -> AdaptivePlayerPane.MAIN
}

/**
 * The reference player's composition. Playback and panel behavior stay in NowPlayingScreen;
 * this layout only places the shared controls and supplies Adaptive's visual hierarchy.
 */
@Composable
internal fun AdaptivePlayerLayout(
    palette: ArtworkPalette,
    pane: AdaptivePlayerPane,
    fullBleedArtwork: Boolean,
    hasArtwork: Boolean,
    topArtworkLuminance: Float? = null,
    title: String,
    artist: String,
    origin: String?,
    favorite: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    controlsVisible: Boolean,
    reduceMotion: Boolean,
    artworkScale: Float,
    onToggleFavorite: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAlbum: (() -> Unit)?,
    onOpenArtist: (() -> Unit)?,
    onOpenOrigin: (() -> Unit)?,
    onShowMain: () -> Unit,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenOutput: () -> Unit,
    artwork: @Composable (Modifier) -> Unit,
    background: @Composable (Modifier) -> Unit,
    lyricPreview: (@Composable () -> Unit)?,
    scrubber: @Composable () -> Unit,
    transport: @Composable () -> Unit,
    volume: (@Composable () -> Unit)?,
    lyricsPanel: @Composable (Modifier) -> Unit,
    queuePanel: @Composable (Modifier) -> Unit,
    outputCaption: @Composable () -> Unit,
    panelAccessory: @Composable BoxScope.() -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val fullBleedMain = fullBleedArtwork && pane == AdaptivePlayerPane.MAIN
    val darkStatusIcons = if (fullBleedMain && hasArtwork && topArtworkLuminance != null) {
        topArtworkLuminance >= 0.48f
    } else {
        palette.onBackground == Color.Black
    }
    StatusBarIcons(dark = darkStatusIcons)
    CompositionLocalProvider(LocalAdaptiveAccent provides palette.accent) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("adaptive_player"),
    ) {
        if (fullBleedMain) {
            if (hasArtwork) {
                Box(Modifier.fillMaxWidth().fillMaxHeight(0.68f).align(Alignment.TopCenter)) {
                    artwork(Modifier.fillMaxSize())
                }
            }
            Box(Modifier.matchParentSize().background(palette.background.copy(alpha = 0.12f)))
        } else {
            background(Modifier.fillMaxSize())
        }
        val scrim = if (fullBleedMain) {
            Brush.verticalGradient(
                0f to palette.wash.copy(alpha = 0.08f),
                0.38f to palette.wash.copy(alpha = 0.18f),
                0.64f to palette.background.copy(alpha = 0.72f),
                1f to palette.background,
            )
        } else {
            Brush.verticalGradient(
                0f to palette.wash.copy(alpha = 0.64f),
                0.52f to palette.background.copy(alpha = 0.84f),
                1f to palette.background.copy(alpha = 0.97f),
            )
        }
        Box(Modifier.matchParentSize().background(scrim))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(stableStatusBarInsets())
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AdaptiveDismissHandle()
            Crossfade(
                targetState = pane,
                animationSpec = if (reduceMotion) snap() else tween(260),
                label = "adaptivePlayerPane",
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { currentPane ->
                when (currentPane) {
                    AdaptivePlayerPane.MAIN -> AdaptiveMainPlayer(
                        palette = palette,
                        fullBleedArtwork = fullBleedArtwork,
                        hasArtwork = hasArtwork,
                        title = title,
                        artist = artist,
                        origin = origin,
                        favorite = favorite,
                        shuffleEnabled = shuffleEnabled,
                        repeatMode = repeatMode,
                        artworkScale = artworkScale,
                        onToggleFavorite = onToggleFavorite,
                        onOpenMenu = onOpenMenu,
                        onOpenAlbum = onOpenAlbum,
                        onOpenArtist = onOpenArtist,
                        onOpenOrigin = onOpenOrigin,
                        onToggleLyrics = onToggleLyrics,
                        onToggleQueue = onToggleQueue,
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onOpenOutput = onOpenOutput,
                        artwork = artwork,
                        lyricPreview = lyricPreview,
                        scrubber = scrubber,
                        transport = transport,
                        volume = volume,
                        outputCaption = outputCaption,
                    )
                    else -> AdaptivePanelPlayer(
                        pane = currentPane,
                        palette = palette,
                        title = title,
                        artist = artist,
                        favorite = favorite,
                        hasArtwork = hasArtwork,
                        shuffleEnabled = shuffleEnabled,
                        repeatMode = repeatMode,
                        controlsVisible = controlsVisible,
                        onToggleFavorite = onToggleFavorite,
                        onOpenMenu = onOpenMenu,
                        onShowMain = onShowMain,
                        onToggleLyrics = onToggleLyrics,
                        onToggleQueue = onToggleQueue,
                        onToggleShuffle = onToggleShuffle,
                        onCycleRepeat = onCycleRepeat,
                        onOpenOutput = onOpenOutput,
                        artwork = artwork,
                        lyricPreview = lyricPreview,
                        scrubber = scrubber,
                        transport = transport,
                        volume = volume,
                        outputCaption = outputCaption,
                        lyricsPanel = lyricsPanel,
                        queuePanel = queuePanel,
                        panelAccessory = panelAccessory,
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun AdaptiveMainPlayer(
    palette: ArtworkPalette,
    fullBleedArtwork: Boolean,
    hasArtwork: Boolean,
    title: String,
    artist: String,
    origin: String?,
    favorite: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    artworkScale: Float,
    onToggleFavorite: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAlbum: (() -> Unit)?,
    onOpenArtist: (() -> Unit)?,
    onOpenOrigin: (() -> Unit)?,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenOutput: () -> Unit,
    artwork: @Composable (Modifier) -> Unit,
    lyricPreview: (@Composable () -> Unit)?,
    scrubber: @Composable () -> Unit,
    transport: @Composable () -> Unit,
    volume: (@Composable () -> Unit)?,
    outputCaption: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (origin != null) {
            AdaptiveOrigin(origin, onOpenOrigin, palette)
        }
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (!fullBleedArtwork) {
                val side = minOf(maxWidth, maxHeight - 12.dp).coerceAtLeast(128.dp)
                val shape = RoundedCornerShape(22.dp)
                Box(
                    modifier = Modifier
                        .size(side)
                        .graphicsLayer {
                            scaleX = artworkScale
                            scaleY = artworkScale
                        }
                        .shadow(18.dp, shape, clip = false)
                        .clip(shape)
                        .background(palette.elevated)
                        .testTag("adaptive_card_artwork"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (hasArtwork) {
                        artwork(Modifier.fillMaxSize())
                    } else {
                        AdaptiveArtworkFallback(palette)
                    }
                }
            }
        }
        AdaptiveControlDeck(
            palette = palette,
            title = title,
            artist = artist,
            favorite = favorite,
            shuffleEnabled = shuffleEnabled,
            repeatMode = repeatMode,
            onToggleFavorite = onToggleFavorite,
            onOpenMenu = onOpenMenu,
            onOpenAlbum = onOpenAlbum,
            onOpenArtist = onOpenArtist,
            onToggleLyrics = onToggleLyrics,
            onToggleQueue = onToggleQueue,
            onToggleShuffle = onToggleShuffle,
            onCycleRepeat = onCycleRepeat,
            onOpenOutput = onOpenOutput,
            lyricPreview = lyricPreview,
            scrubber = scrubber,
            transport = transport,
            volume = volume,
            outputCaption = outputCaption,
            lyricsOpen = false,
            queueOpen = false,
            modifier = Modifier.padding(bottom = 10.dp),
        )
    }
}

@Composable
private fun AdaptivePanelPlayer(
    pane: AdaptivePlayerPane,
    palette: ArtworkPalette,
    title: String,
    artist: String,
    favorite: Boolean,
    hasArtwork: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    controlsVisible: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenMenu: () -> Unit,
    onShowMain: () -> Unit,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenOutput: () -> Unit,
    artwork: @Composable (Modifier) -> Unit,
    lyricPreview: (@Composable () -> Unit)?,
    scrubber: @Composable () -> Unit,
    transport: @Composable () -> Unit,
    volume: (@Composable () -> Unit)?,
    outputCaption: @Composable () -> Unit,
    lyricsPanel: @Composable (Modifier) -> Unit,
    queuePanel: @Composable (Modifier) -> Unit,
    panelAccessory: @Composable BoxScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.elevated)
                    .clickable(onClick = onShowMain)
                    .testTag("adaptive_panel_artwork"),
                contentAlignment = Alignment.Center,
            ) {
                if (hasArtwork) artwork(Modifier.fillMaxSize()) else AdaptiveArtworkFallback(palette)
            }
            Spacer(Modifier.width(12.dp))
            AdaptiveMetadata(
                title = title,
                artist = artist,
                palette = palette,
                compact = true,
                onOpenAlbum = null,
                onOpenArtist = null,
                modifier = Modifier.weight(1f),
            )
            AdaptiveCircleAction(
                icon = if (favorite) BitChordIcons.HeartFilled else BitChordIcons.Heart,
                contentDescription = stringResource(if (favorite) Res.string.remove_from_liked else Res.string.like),
                onClick = onToggleFavorite,
                palette = palette,
                active = favorite,
            )
            Spacer(Modifier.width(8.dp))
            AdaptiveCircleAction(
                icon = Icons.Rounded.MoreHoriz,
                contentDescription = stringResource(Res.string.more),
                onClick = onOpenMenu,
                palette = palette,
                modifier = Modifier.menuAnchor().testTag("adaptive_menu"),
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag(if (pane == AdaptivePlayerPane.LYRICS) "adaptive_lyrics_panel" else "adaptive_queue_panel"),
        ) {
            if (pane == AdaptivePlayerPane.LYRICS) {
                lyricsPanel(Modifier.fillMaxSize())
            } else {
                queuePanel(Modifier.fillMaxSize())
            }
            panelAccessory()
        }
        if (controlsVisible) {
            AdaptiveControlDeck(
                palette = palette,
                title = title,
                artist = artist,
                favorite = favorite,
                shuffleEnabled = shuffleEnabled,
                repeatMode = repeatMode,
                onToggleFavorite = onToggleFavorite,
                onOpenMenu = onOpenMenu,
                onOpenAlbum = null,
                onOpenArtist = null,
                onToggleLyrics = onToggleLyrics,
                onToggleQueue = onToggleQueue,
                onToggleShuffle = onToggleShuffle,
                onCycleRepeat = onCycleRepeat,
                onOpenOutput = onOpenOutput,
                lyricPreview = lyricPreview,
                scrubber = scrubber,
                transport = transport,
                volume = volume,
                outputCaption = outputCaption,
                lyricsOpen = pane == AdaptivePlayerPane.LYRICS,
                queueOpen = pane == AdaptivePlayerPane.QUEUE,
                showMetadata = false,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun AdaptiveControlDeck(
    palette: ArtworkPalette,
    title: String,
    artist: String,
    favorite: Boolean,
    shuffleEnabled: Boolean,
    repeatMode: Int,
    onToggleFavorite: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAlbum: (() -> Unit)?,
    onOpenArtist: (() -> Unit)?,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenOutput: () -> Unit,
    lyricPreview: (@Composable () -> Unit)?,
    scrubber: @Composable () -> Unit,
    transport: @Composable () -> Unit,
    volume: (@Composable () -> Unit)?,
    outputCaption: @Composable () -> Unit,
    lyricsOpen: Boolean,
    queueOpen: Boolean,
    showMetadata: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .testTag("adaptive_controls"),
    ) {
        if (showMetadata) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AdaptiveMetadata(
                    title = title,
                    artist = artist,
                    palette = palette,
                    onOpenAlbum = onOpenAlbum,
                    onOpenArtist = onOpenArtist,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                AdaptiveCircleAction(
                    icon = if (favorite) BitChordIcons.HeartFilled else BitChordIcons.Heart,
                    contentDescription = stringResource(if (favorite) Res.string.remove_from_liked else Res.string.like),
                    onClick = onToggleFavorite,
                    palette = palette,
                    active = favorite,
                )
                Spacer(Modifier.width(8.dp))
                AdaptiveCircleAction(
                    icon = Icons.Rounded.MoreHoriz,
                    contentDescription = stringResource(Res.string.more),
                    onClick = onOpenMenu,
                    palette = palette,
                    modifier = Modifier.menuAnchor().testTag("adaptive_menu"),
                )
            }
        }
        lyricPreview?.let {
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(30.dp), contentAlignment = Alignment.CenterStart) { it() }
        }
        Spacer(Modifier.height(4.dp))
        transport()
        AdaptiveModeRow(
            shuffleEnabled = shuffleEnabled,
            repeatMode = repeatMode,
            onToggleShuffle = onToggleShuffle,
            onCycleRepeat = onCycleRepeat,
        )
        scrubber()
        volume?.let {
            Spacer(Modifier.height(6.dp))
            it()
        }
        Spacer(Modifier.height(8.dp))
        AdaptiveFooter(
            lyricsOpen = lyricsOpen,
            queueOpen = queueOpen,
            onToggleLyrics = onToggleLyrics,
            onToggleQueue = onToggleQueue,
            onOpenOutput = onOpenOutput,
        )
        Box(Modifier.fillMaxWidth().height(20.dp), contentAlignment = Alignment.Center) { outputCaption() }
    }
}

@Composable
private fun AdaptiveMetadata(
    title: String,
    artist: String,
    palette: ArtworkPalette,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onOpenAlbum: (() -> Unit)?,
    onOpenArtist: (() -> Unit)?,
) {
    Column(modifier) {
        Text(
            text = title,
            style = if (compact) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
            fontWeight = FontWeight.W700,
            color = palette.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = onOpenAlbum?.let { Modifier.clickable(onClick = it) } ?: Modifier,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = artist,
            style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
            color = palette.onBackgroundVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = onOpenArtist?.let { Modifier.clickable(onClick = it) } ?: Modifier,
        )
    }
}

@Composable
private fun AdaptiveOrigin(text: String, onClick: (() -> Unit)?, palette: ArtworkPalette) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = palette.onBackgroundVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .then(onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier),
    )
}

@Composable
private fun AdaptiveModeRow(
    shuffleEnabled: Boolean,
    repeatMode: Int,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AdaptivePlainAction(
            icon = BitChordIcons.Shuffle,
            contentDescription = stringResource(if (shuffleEnabled) Res.string.shuffle_on else Res.string.shuffle_off),
            onClick = onToggleShuffle,
            active = shuffleEnabled,
        )
        AdaptivePlainAction(
            icon = BitChordIcons.Repeat,
            contentDescription = when (repeatMode) {
                RepeatModes.ONE -> stringResource(Res.string.repeat_one)
                RepeatModes.ALL -> stringResource(Res.string.repeat_all)
                else -> stringResource(Res.string.repeat_off)
            },
            onClick = onCycleRepeat,
            active = repeatMode != RepeatModes.OFF,
            trailingLabel = if (repeatMode == RepeatModes.ONE) "1" else null,
        )
    }
}

@Composable
private fun AdaptiveFooter(
    lyricsOpen: Boolean,
    queueOpen: Boolean,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onOpenOutput: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AdaptivePlainAction(
            icon = BitChordIcons.AirPlay,
            contentDescription = stringResource(Res.string.audio_output),
            onClick = onOpenOutput,
        )
        AdaptivePlainAction(
            icon = BitChordIcons.LyricsQuote,
            contentDescription = stringResource(if (lyricsOpen) Res.string.close_lyrics else Res.string.open_lyrics),
            onClick = onToggleLyrics,
            active = lyricsOpen,
        )
        AdaptivePlainAction(
            icon = BitChordIcons.Queue,
            contentDescription = stringResource(Res.string.queue),
            onClick = onToggleQueue,
            active = queueOpen,
        )
    }
}

@Composable
private fun AdaptiveCircleAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    palette: ArtworkPalette,
    active: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(palette.elevated.copy(alpha = if (active) 0.92f else 0.62f))
            .border(1.dp, palette.onBackground.copy(alpha = 0.12f), CircleShape)
            .clickable(role = Role.Button) {
                haptics.play(if (active) Haptic.ToggleOff else Haptic.ToggleOn)
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) palette.accent else palette.onBackground,
            modifier = Modifier.size(21.dp),
        )
    }
}

@Composable
private fun AdaptivePlainAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    active: Boolean = false,
    trailingLabel: String? = null,
) {
    val haptics = rememberHaptics()
    Row(
        modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
            ) {
                haptics.play(Haptic.Tap)
                onClick()
            },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) LocalAdaptiveAccent.current else playerInk(alpha = 0.78f),
            modifier = Modifier.size(25.dp),
        )
        trailingLabel?.let {
            Text(text = it, color = LocalAdaptiveAccent.current, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdaptiveDismissHandle() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(width = 38.dp, height = 5.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(playerInk(alpha = 0.45f)),
        )
    }
}

@Composable
private fun AdaptiveArtworkFallback(palette: ArtworkPalette) {
    Icon(
        imageVector = BitChordIcons.MusicNote,
        contentDescription = null,
        tint = palette.onBackgroundVariant,
        modifier = Modifier.size(42.dp),
    )
}

/** Set by AdaptivePlayerLayout's caller so plain actions can use the same accent without another parameter. */
internal val LocalAdaptiveAccent = androidx.compose.runtime.compositionLocalOf { Color.White }
