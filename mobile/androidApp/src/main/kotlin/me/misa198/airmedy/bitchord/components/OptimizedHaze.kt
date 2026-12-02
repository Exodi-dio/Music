package me.misa198.airmedy.bitchord.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeInputScale
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur

/** Haze 2 equivalent of BitChord's sampling/source controls. */
class OptimizedHazeScope {
    var inputScale: HazeInputScale? = null
    var canDrawArea: (() -> Boolean)? = null
    var mask: Brush? = null
}

/** Keeps BitChord's visual style and explicit reduced sampling policy. */
fun Modifier.optimizedHazeEffect(
    state: HazeState,
    style: HazeBlurStyle = HazeBlurStyle,
    block: (OptimizedHazeScope.() -> Unit)? = null,
): Modifier {
    val scope = OptimizedHazeScope().apply { block?.invoke(this) }
    val resolvedStyle = scope.mask?.let { mask -> style.then { mask(mask) } } ?: style
    return hazeBlur(
        input = HazeInput.Sources(
            state = state,
            selection = if (scope.canDrawArea != null) HazeSourceSelection.All else HazeSourceSelection.Behind,
        ),
        style = resolvedStyle,
        performanceMode = scope.inputScale?.let { HazePerformanceMode.Fixed(it.value) },
    )
}

/** The shared iOS menu/player frost, unchanged in color, blur and fallback. */
fun menuFrost(fill: Color, alpha: Float = MENU_FROST_ALPHA): HazeBlurStyle = HazeBlurStyle {
    backgroundColor(fill)
    colorEffects(listOf(HazeColorEffect.tint(fill.copy(alpha = alpha))))
    blurRadius(24.dp)
    noiseFactor(0f)
    fallbackColorEffect(HazeColorEffect.tint(fill))
}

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
