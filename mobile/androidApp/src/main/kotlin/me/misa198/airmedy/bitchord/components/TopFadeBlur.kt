package me.misa198.airmedy.bitchord.components

import androidx.compose.animation.core.EaseInOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.materials.HazeMaterials
import me.misa198.airmedy.bitchord.settings.AppSettings

private val FADE_RUN = 16.dp
private val BLUR_MAX = 24.dp
private const val FOOT_FADE_START = 0.6f
private const val FOOT_FADE_STOPS = 8

/** The strip's opacity: whole down to [FOOT_FADE_START], then eased out to none at its foot. */
private val FootFade = Brush.verticalGradient(
    colorStops = Array(FOOT_FADE_STOPS + 1) { i ->
        val t = i / FOOT_FADE_STOPS.toFloat()
        val at = FOOT_FADE_START + (1f - FOOT_FADE_START) * t
        at to Color.Black.copy(alpha = 1f - EaseInOut.transform(t))
    },
)

/**
 * Apple's scroll edge at the top of the screen: content passing beneath the
 * status bar and floating controls is blurred hardest at the top and eases to
 * none just below them. Music's Haze version expresses the vertical intensity
 * ramp as a mask rather than the snapshot's older `progressive` property.
 */
@Composable
fun TopFadeBlur(
    hazeState: HazeState,
    pageColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(topBarHeight() + FADE_RUN)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(FootFade, blendMode = BlendMode.DstIn)
            }
            .optimizedHazeEffect(
                state = hazeState,
                style = HazeBlurStyle(
                    backgroundColor = pageColor,
                    colorEffects = emptyList(),
                    blurRadius = BLUR_MAX,
                    noiseFactor = 0f,
                ),
            ) {
                inputScale = HazeInputScale.Fixed(0.33f)
                mask = Brush.verticalGradient(
                    0f to Color.Black,
                    1f to Color.Transparent,
                )
            },
    )
}

/** The uniform glass used by ordinary top bars. */
@Composable
fun TopBarBlur(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
) {
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    if (reduceDynamicBlur) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(topBarHeight())
            .optimizedHazeEffect(
                state = hazeState,
                style = HazeMaterials.regular(MaterialTheme.colorScheme.surface),
            ),
    )
}
