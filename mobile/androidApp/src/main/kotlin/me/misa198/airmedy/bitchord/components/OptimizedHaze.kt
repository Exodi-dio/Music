package me.misa198.airmedy.bitchord.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.blurEffect
import dev.chrisbanes.haze.hazeEffect

/** Haze 2.0.0-alpha03 equivalent of BitChord's sampling/source controls. */
class OptimizedHazeScope {
    var inputScale: HazeInputScale? = null
    var canDrawArea: (() -> Boolean)? = null
    var mask: Brush? = null
    var alpha: Float? = null
}

/** Keeps BitChord's visual style and explicit reduced sampling policy. */
fun Modifier.optimizedHazeEffect(
    state: HazeState,
    style: HazeBlurStyle = HazeBlurStyle.Unspecified,
    block: (OptimizedHazeScope.() -> Unit)? = null,
): Modifier = hazeEffect(state) {
    val scope = OptimizedHazeScope().apply { block?.invoke(this) }
    blurEffect {
        this.style = style
        this.mask = scope.mask
        scope.alpha?.let { alpha = it }
    }
    scope.inputScale?.let { inputScale = it }
    scope.canDrawArea?.let { allowed -> canDrawArea = { allowed() } }
}

/** The shared iOS menu/player frost, unchanged in color, blur and fallback. */
fun menuFrost(fill: Color, alpha: Float = MENU_FROST_ALPHA): HazeBlurStyle = HazeBlurStyle(
    backgroundColor = fill,
    colorEffects = listOf(HazeColorEffect.tint(fill.copy(alpha = alpha))),
    blurRadius = 24.dp,
    noiseFactor = 0f,
    fallbackColorEffect = HazeColorEffect.tint(fill),
)

/** Live frost across all player sources, sampled at a tenth for moving canvas. */
fun Modifier.liveMenuFrost(
    state: HazeState,
    fill: Color,
    alpha: Float = MENU_FROST_ALPHA,
): Modifier = optimizedHazeEffect(state = state, style = menuFrost(fill, alpha)) {
    inputScale = HazeInputScale.Fixed(LIVE_FROST_INPUT_SCALE)
    canDrawArea = { true }
}

private const val LIVE_FROST_INPUT_SCALE = 0.10f
const val MENU_FROST_ALPHA = 0.80f
val MenuFrostDark = Color(0xFF1C1C1E)
