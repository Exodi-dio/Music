package me.misa198.airmedy.bitchord.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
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

internal fun adaptivePaneDirection(from: AdaptivePlayerPane, to: AdaptivePlayerPane): Int =
    if (to.ordinal >= from.ordinal) 1 else -1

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
    heroArtwork: @Composable (Modifier) -> Unit = artwork,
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
            // Lyrics/Queue keep the shared blur. Main uses the cover's exact
            // lower-edge colour so the hero can finish in the same RGB value.
            if (!fullBleedMain) background(Modifier.fillMaxSize())
            val heroAlpha by animateFloatAsState(
                targetValue = if (fullBleedMain && hasArtwork) 1f else 0f,
                animationSpec = if (reduceMotion) tween(0) else tween(280, easing = FastOutSlowInEasing),
                label = "adaptiveHeroVisibility",
            )
            val cardScrim = Brush.verticalGradient(
                0f to palette.wash.copy(alpha = 0.38f),
                0.52f to palette.background.copy(alpha = 0.60f),
                1f to palette.background.copy(alpha = 0.86f),
            )
            Box(Modifier.matchParentSize().background(cardScrim).graphicsLayer { alpha = 1f - heroAlpha })
            if (heroAlpha > 0f) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.58f)
                        .align(Alignment.TopCenter)
                        .graphicsLayer { alpha = heroAlpha },
                ) {
                    AdaptiveHeroArtwork(heroArtwork)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(stableStatusBarInsets())
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AdaptiveDismissHandle()
                AnimatedContent(
                    targetState = pane,
                    transitionSpec = {
                        if (reduceMotion) {
                            EnterTransition.None togetherWith ExitTransition.None
                        } else {
                            val direction = adaptivePaneDirection(initialState, targetState)
                            (
                                fadeIn(tween(220, delayMillis = 40)) +
                                    slideInHorizontally(tween(280, easing = FastOutSlowInEasing)) { width ->
                                        direction * width / 10
                                    }
                                ).togetherWith(
                                fadeOut(tween(160)) +
                                    slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { width ->
                                        -direction * width / 10
                                    },
                            )
                        }.using(SizeTransform(clip = false))
                    },
                    label = "adaptivePlayerPane",
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                ) { currentPane ->
                    when (currentPane) {
                        AdaptivePlayerPane.MAIN -> AdaptiveMainArtwork(
                            palette = palette,
                            fullBleedArtwork = fullBleedArtwork,
                            hasArtwork = hasArtwork,
                            artworkScale = artworkScale,
                            artwork = artwork,
                        )
                        else -> AdaptivePanelContent(
                            pane = currentPane,
                            palette = palette,
                            title = title,
                            artist = artist,
                            favorite = favorite,
                            hasArtwork = hasArtwork,
                            onToggleFavorite = onToggleFavorite,
                            onOpenMenu = onOpenMenu,
                            onShowMain = onShowMain,
                            artwork = artwork,
                            lyricsPanel = lyricsPanel,
                            queuePanel = queuePanel,
                            panelAccessory = panelAccessory,
                        )
                    }
                }
                AnimatedVisibility(
                    visible = controlsVisible,
                    enter = if (reduceMotion) EnterTransition.None else {
                        fadeIn(tween(200)) + expandVertically(tween(240, easing = FastOutSlowInEasing))
                    },
                    exit = if (reduceMotion) ExitTransition.None else {
                        fadeOut(tween(160)) + shrinkVertically(tween(220, easing = FastOutSlowInEasing))
                    },
                ) {
                    AdaptiveControlDeck(
                        palette = palette,
                        title = title,
                        artist = artist,
                        favorite = favorite,
                        onToggleFavorite = onToggleFavorite,
                        onOpenMenu = onOpenMenu,
                        onOpenAlbum = if (pane == AdaptivePlayerPane.MAIN) onOpenAlbum else null,
                        onOpenArtist = if (pane == AdaptivePlayerPane.MAIN) onOpenArtist else null,
                        onToggleLyrics = onToggleLyrics,
                        onToggleQueue = onToggleQueue,
                        onOpenOutput = onOpenOutput,
                        scrubber = scrubber,
                        transport = transport,
                        lyricsOpen = pane == AdaptivePlayerPane.LYRICS,
                        queueOpen = pane == AdaptivePlayerPane.QUEUE,
                        showMetadata = pane == AdaptivePlayerPane.MAIN,
                        reduceMotion = reduceMotion,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AdaptiveMainArtwork(
    palette: ArtworkPalette,
    fullBleedArtwork: Boolean,
    hasArtwork: Boolean,
    artworkScale: Float,
    artwork: @Composable (Modifier) -> Unit,
) {
    if (fullBleedArtwork) return
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 30.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Match the regular player's 30dp gutter and reserve its 20dp title gap
        // plus 60dp metadata row. Centring the whole group keeps the cover high
        // enough instead of centring the image alone in the remaining space.
        val side = adaptiveCardArtworkSide(maxWidth, maxHeight)
        val shape = RoundedCornerShape(22.dp)
        Box(
            modifier = Modifier
                .padding(bottom = 80.dp)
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

internal fun adaptiveCardArtworkSide(maxWidth: androidx.compose.ui.unit.Dp, maxHeight: androidx.compose.ui.unit.Dp) =
    minOf(maxWidth, maxHeight - 80.dp).coerceAtLeast(54.dp)

@Composable
private fun AdaptivePanelContent(
    pane: AdaptivePlayerPane,
    palette: ArtworkPalette,
    title: String,
    artist: String,
    favorite: Boolean,
    hasArtwork: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenMenu: () -> Unit,
    onShowMain: () -> Unit,
    artwork: @Composable (Modifier) -> Unit,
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
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("adaptive_controls"),
    ) {
        AnimatedVisibility(
            visible = showMetadata,
            enter = if (reduceMotion) EnterTransition.None else {
                fadeIn(tween(200)) + expandVertically(tween(240, easing = FastOutSlowInEasing))
            },
            exit = if (reduceMotion) ExitTransition.None else {
                fadeOut(tween(140)) + shrinkVertically(tween(200, easing = FastOutSlowInEasing))
            },
        ) {
            Column {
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
                Spacer(Modifier.height(4.dp))
            }
        }
        transport()
        scrubber()
        Spacer(Modifier.height(4.dp))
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
            compact = true,
            modifier = Modifier.testTag("adaptive_output"),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            AdaptivePlainAction(
                icon = BitChordIcons.LyricsQuote,
                contentDescription = stringResource(if (lyricsOpen) Res.string.close_lyrics else Res.string.open_lyrics),
                onClick = onToggleLyrics,
                active = lyricsOpen,
                compact = true,
            )
            AdaptivePlainAction(
                icon = BitChordIcons.Queue,
                contentDescription = stringResource(Res.string.queue),
                onClick = onToggleQueue,
                active = queueOpen,
                compact = true,
            )
            AdaptivePlainAction(
                icon = Icons.Rounded.MoreHoriz,
                contentDescription = stringResource(Res.string.more),
                onClick = onOpenMenu,
                compact = true,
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
    compact: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberHaptics()
    Row(
        modifier = modifier
            .size(if (compact) 48.dp else 52.dp)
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
            modifier = Modifier.size(if (compact) 22.dp else 25.dp),
        )
        trailingLabel?.let {
            Text(text = it, color = LocalAdaptiveAccent.current, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AdaptiveHeroArtwork(artwork: @Composable (Modifier) -> Unit) {
    Box(Modifier.fillMaxSize()) {
        // The blur is made from the exact same crop as the sharp cover, rather
        // than fading into a separately scaled and visibly flat backdrop.
        artwork(
            Modifier
                .fillMaxSize()
                .blur(24.dp, BlurredEdgeTreatment.Unbounded)
                .adaptiveHeroBlurReveal(),
        )
        artwork(Modifier.fillMaxSize().adaptiveHeroFade())
    }
}

internal const val ADAPTIVE_HERO_OPAQUE_FRACTION = 0.72f
internal const val ADAPTIVE_HERO_BLUR_START_FRACTION = 0.48f
internal const val ADAPTIVE_HERO_BLUR_VISIBLE_FRACTION = 0.88f
internal const val ADAPTIVE_HERO_TRANSITION_END_FRACTION = 0.96f

internal fun adaptiveSmoothstep(start: Float, end: Float, position: Float): Float {
    val progress = ((position - start) / (end - start)).coerceIn(0f, 1f)
    return progress * progress * (3f - 2f * progress)
}

internal fun adaptiveHeroBlurAlpha(position: Float): Float =
    adaptiveSmoothstep(ADAPTIVE_HERO_BLUR_START_FRACTION, ADAPTIVE_HERO_BLUR_VISIBLE_FRACTION, position) *
        (1f - adaptiveSmoothstep(ADAPTIVE_HERO_TRANSITION_END_FRACTION, 1f, position))

internal fun adaptiveHeroSharpAlpha(position: Float): Float =
    1f - adaptiveSmoothstep(ADAPTIVE_HERO_OPAQUE_FRACTION, ADAPTIVE_HERO_TRANSITION_END_FRACTION, position)

private fun Modifier.adaptiveHeroBlurReveal(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = List(17) { step ->
                    val position = step / 16f
                    position to Color.Black.copy(alpha = adaptiveHeroBlurAlpha(position))
                }.toTypedArray(),
                startY = 0f,
                endY = size.height,
            ),
            blendMode = BlendMode.DstIn,
        )
    }

/** Keeps the upper artwork clear and fades only the short lower edge into the backdrop. */
private fun Modifier.adaptiveHeroFade(): Modifier = this
    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = List(17) { step ->
                    val position = step / 16f
                    position to Color.Black.copy(alpha = adaptiveHeroSharpAlpha(position))
                }.toTypedArray(),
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
