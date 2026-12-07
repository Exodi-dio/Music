package me.misa198.airmedy.bitchord.player

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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

/** Joi Tunes presentation over Tune's existing playback, lyrics, queue, output, and menu ownership. */
@Composable
internal fun AdaptivePlayerLayout(
    palette: ArtworkPalette,
    pane: AdaptivePlayerPane,
    fullBleedArtwork: Boolean,
    hasArtwork: Boolean,
    topArtworkLuminance: Float? = null,
    title: String,
    artist: String,
    favorite: Boolean,
    controlsVisible: Boolean,
    reduceMotion: Boolean,
    artworkScale: Float,
    onToggleFavorite: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAlbum: (() -> Unit)?,
    onOpenArtist: (() -> Unit)?,
    onShowMain: () -> Unit,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onOpenOutput: () -> Unit,
    artwork: @Composable (Modifier) -> Unit,
    background: @Composable (Modifier) -> Unit,
    scrubber: @Composable () -> Unit,
    transport: @Composable () -> Unit,
    lyricsPanel: @Composable (Modifier) -> Unit,
    queuePanel: @Composable (Modifier) -> Unit,
    panelAccessory: @Composable BoxScope.() -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val fullBleedMain = fullBleedArtwork && pane == AdaptivePlayerPane.MAIN
    val darkStatusIcons = if (fullBleedMain && hasArtwork && topArtworkLuminance != null) {
        topArtworkLuminance >= 0.48f
    } else {
        palette.background.luminance() >= 0.48f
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
                        artwork(Modifier.fillMaxSize().adaptiveHeroFade())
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
                            favorite = favorite,
                            artworkScale = artworkScale,
                            onToggleFavorite = onToggleFavorite,
                            onOpenMenu = onOpenMenu,
                            onOpenAlbum = onOpenAlbum,
                            onOpenArtist = onOpenArtist,
                            onToggleLyrics = onToggleLyrics,
                            onToggleQueue = onToggleQueue,
                            onOpenOutput = onOpenOutput,
                            artwork = artwork,
                            scrubber = scrubber,
                            transport = transport,
                        )
                        else -> AdaptivePanelPlayer(
                            pane = currentPane,
                            palette = palette,
                            title = title,
                            artist = artist,
                            favorite = favorite,
                            hasArtwork = hasArtwork,
                            controlsVisible = controlsVisible,
                            onToggleFavorite = onToggleFavorite,
                            onOpenMenu = onOpenMenu,
                            onShowMain = onShowMain,
                            onToggleLyrics = onToggleLyrics,
                            onToggleQueue = onToggleQueue,
                            onOpenOutput = onOpenOutput,
                            artwork = artwork,
                            scrubber = scrubber,
                            transport = transport,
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
    favorite: Boolean,
    artworkScale: Float,
    onToggleFavorite: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAlbum: (() -> Unit)?,
    onOpenArtist: (() -> Unit)?,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onOpenOutput: () -> Unit,
    artwork: @Composable (Modifier) -> Unit,
    scrubber: @Composable () -> Unit,
    transport: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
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
                    if (hasArtwork) artwork(Modifier.fillMaxSize()) else AdaptiveArtworkFallback(palette)
                }
            }
        }
        AdaptiveControlDeck(
            palette = palette,
            title = title,
            artist = artist,
            favorite = favorite,
            onToggleFavorite = onToggleFavorite,
            onOpenMenu = onOpenMenu,
            onOpenAlbum = onOpenAlbum,
            onOpenArtist = onOpenArtist,
            onToggleLyrics = onToggleLyrics,
            onToggleQueue = onToggleQueue,
            onOpenOutput = onOpenOutput,
            scrubber = scrubber,
            transport = transport,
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
    controlsVisible: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenMenu: () -> Unit,
    onShowMain: () -> Unit,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onOpenOutput: () -> Unit,
    artwork: @Composable (Modifier) -> Unit,
    scrubber: @Composable () -> Unit,
    transport: @Composable () -> Unit,
    lyricsPanel: @Composable (Modifier) -> Unit,
    queuePanel: @Composable (Modifier) -> Unit,
    panelAccessory: @Composable BoxScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 30.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(8.dp))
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
            CircleGlyph(
                icon = if (favorite) BitChordIcons.StarFilled else BitChordIcons.Star,
                contentDescription = stringResource(if (favorite) Res.string.remove_from_liked else Res.string.like),
                onClick = onToggleFavorite,
                active = favorite,
                haptic = if (favorite) Haptic.ToggleOff else Haptic.ToggleOn,
            )
            Spacer(Modifier.width(8.dp))
            CircleGlyph(
                icon = Icons.Rounded.MoreHoriz,
                contentDescription = stringResource(Res.string.more),
                onClick = onOpenMenu,
                modifier = Modifier.menuAnchor().testTag("adaptive_menu"),
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 30.dp)
                .testTag(if (pane == AdaptivePlayerPane.LYRICS) "adaptive_lyrics_panel" else "adaptive_queue_panel"),
        ) {
            if (pane == AdaptivePlayerPane.LYRICS) lyricsPanel(Modifier.fillMaxSize())
            else queuePanel(Modifier.fillMaxSize())
            panelAccessory()
        }
        if (controlsVisible) {
            AdaptiveControlDeck(
                palette = palette,
                title = title,
                artist = artist,
                favorite = favorite,
                onToggleFavorite = onToggleFavorite,
                onOpenMenu = onOpenMenu,
                onOpenAlbum = null,
                onOpenArtist = null,
                onToggleLyrics = onToggleLyrics,
                onToggleQueue = onToggleQueue,
                onOpenOutput = onOpenOutput,
                scrubber = scrubber,
                transport = transport,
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
    onToggleFavorite: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenAlbum: (() -> Unit)?,
    onOpenArtist: (() -> Unit)?,
    onToggleLyrics: () -> Unit,
    onToggleQueue: () -> Unit,
    onOpenOutput: () -> Unit,
    scrubber: @Composable () -> Unit,
    transport: @Composable () -> Unit,
    lyricsOpen: Boolean,
    queueOpen: Boolean,
    showMetadata: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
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
                CircleGlyph(
                    icon = if (favorite) BitChordIcons.StarFilled else BitChordIcons.Star,
                    contentDescription = stringResource(if (favorite) Res.string.remove_from_liked else Res.string.like),
                    onClick = onToggleFavorite,
                    active = favorite,
                    haptic = if (favorite) Haptic.ToggleOff else Haptic.ToggleOn,
                )
                Spacer(Modifier.width(8.dp))
                CircleGlyph(
                    icon = Icons.Rounded.MoreHoriz,
                    contentDescription = stringResource(Res.string.more),
                    onClick = onOpenMenu,
                    modifier = Modifier.menuAnchor().testTag("adaptive_menu"),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        transport()
        scrubber()
        Spacer(Modifier.height(8.dp))
        AdaptiveFooter(
            lyricsOpen = lyricsOpen,
            queueOpen = queueOpen,
            onToggleLyrics = onToggleLyrics,
            onToggleQueue = onToggleQueue,
            onOpenOutput = onOpenOutput,
            onOpenMenu = onOpenMenu,
        )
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
            style = if (compact) {
                MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp)
            } else {
                MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp)
            },
            fontWeight = if (compact) FontWeight.Normal else FontWeight.W700,
            color = palette.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = onOpenAlbum?.let { Modifier.clickable(onClick = it) } ?: Modifier,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = artist,
            style = if (compact) {
                MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.W500)
            } else {
                MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp)
            },
            color = palette.onBackgroundVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = onOpenArtist?.let { Modifier.clickable(onClick = it) } ?: Modifier,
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
    onOpenMenu: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AdaptivePlainAction(
            icon = BitChordIcons.AirPlay,
            contentDescription = stringResource(Res.string.audio_output),
            onClick = onOpenOutput,
            modifier = Modifier.testTag("adaptive_output"),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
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
            AdaptivePlainAction(
                icon = Icons.Rounded.MoreHoriz,
                contentDescription = stringResource(Res.string.more),
                onClick = onOpenMenu,
                modifier = Modifier.menuAnchor(),
            )
        }
    }
}

@Composable
internal fun AdaptivePlainAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    active: Boolean = false,
    trailingLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    Row(
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(if (active) LocalAdaptiveAccent.current.copy(alpha = 0.24f) else Color.Transparent)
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
            tint = if (active) LocalAdaptiveAccent.current else playerInk(alpha = 0.86f),
            modifier = Modifier.size(25.dp),
        )
        trailingLabel?.let {
            Text(text = it, color = LocalAdaptiveAccent.current, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

/** Feathers the full-bleed hero into the cover-derived background instead of leaving a hard horizontal seam. */
private fun Modifier.adaptiveHeroFade(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.Black,
                0.48f to Color.Black,
                1f to Color.Transparent,
                startY = 0f,
                endY = size.height,
            ),
            blendMode = BlendMode.DstIn,
        )
    }

@Composable
private fun AdaptiveDismissHandle() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp),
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

internal val LocalAdaptiveAccent = androidx.compose.runtime.compositionLocalOf { Color.White }
