package me.misa198.airmedy.bitchord.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.misa198.airmedy.bitchord.lyrics.LyricLine

private data class CutoutPlacement(
    val placeable: androidx.compose.ui.layout.Placeable,
    val x: Int,
    val y: Int,
    val angle: Float,
)

/** A deterministic angle keeps the collage stable while the playhead moves. */
internal fun adaptiveCutoutAngle(seed: Int, index: Int): Float {
    val value = (seed * 31 + index * 47 + index * index * 17) % 19
    return value - 9f
}

@Composable
internal fun AdaptiveCutoutLyricLine(
    line: LyricLine,
    clock: MutableLongState,
    style: TextStyle,
    isActive: Boolean,
    sung: Boolean,
    synced: Boolean,
    browsing: Boolean,
    room: Dp,
    modifier: Modifier = Modifier,
) {
    val ink = playerInk()
    val revealed by remember(line, clock, synced, browsing, sung, isActive) {
        derivedStateOf {
            when {
                !synced -> line.text.length.toFloat()
                browsing -> if (sung || isActive) line.text.length.toFloat() else 0f
                else -> line.revealedChars(clock.longValue)
            }
        }
    }
    val restingAlpha = if (!synced || sung || isActive) 1f else UNSUNG_ALPHA_FOR_CUTOUT
    AdaptiveCutoutText(
        text = line.text,
        revealedChars = revealed,
        restingAlpha = restingAlpha,
        ink = ink,
        style = style,
        modifier = modifier.padding(room),
    )
}

@Composable
private fun AdaptiveCutoutText(
    text: String,
    revealedChars: Float,
    restingAlpha: Float,
    ink: Color,
    style: TextStyle,
    modifier: Modifier = Modifier,
) {
    val seed = text.hashCode()
    Layout(
        modifier = modifier.semantics { contentDescription = text },
        content = {
            text.forEachIndexed { index, character ->
                val visibility = (revealedChars - index).coerceIn(UNSUNG_ALPHA_FOR_CUTOUT, 1f)
                val alpha = restingAlpha * visibility
                val angle = if (character.isWhitespace()) 0f else adaptiveCutoutAngle(seed, index)
                val paper = ink.copy(alpha = ink.alpha * alpha * (0.24f + visibility * 0.30f))
                val glyphColor = Color.Black.copy(alpha = 0.78f * alpha)
                Text(
                    text = character.toString(),
                    style = style.copy(
                        fontFamily = adaptiveCutoutFont(seed + index),
                        fontWeight = if ((seed + index) % 3 == 0) FontWeight.Normal else FontWeight.Bold,
                        fontSize = style.fontSize * (0.92f + ((seed + index) % 5) * 0.035f),
                        color = glyphColor,
                        background = if (character.isWhitespace()) Color.Transparent else paper,
                    ),
                    modifier = Modifier
                        .background(
                            color = if (character.isWhitespace()) Color.Transparent else paper,
                            shape = RoundedCornerShape(1.5.dp),
                        )
                        .padding(horizontal = if (character.isWhitespace()) 0.dp else 1.5.dp),
                )
            }
        },
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(Constraints()) }
        val defaultRowHeight = style.lineHeight.toPx().toInt().coerceAtLeast(1)
        val rowHeight = maxOf(defaultRowHeight, placeables.maxOfOrNull { it.height } ?: 0)
        val hasWidthLimit = constraints.hasBoundedWidth
        val widthLimit = if (hasWidthLimit) constraints.maxWidth else Int.MAX_VALUE
        val placements = ArrayList<CutoutPlacement>(placeables.size)
        var x = 0
        var y = 0
        var lineWidth = 0
        var contentWidth = 0
        placeables.forEachIndexed { index, placeable ->
            if (x > 0 && x + placeable.width > widthLimit) {
                contentWidth = maxOf(contentWidth, lineWidth)
                x = 0
                y += rowHeight
                lineWidth = 0
            }
            placements += CutoutPlacement(
                placeable = placeable,
                x = x,
                y = y,
                angle = adaptiveCutoutAngle(seed, index),
            )
            x += placeable.width
            lineWidth = x
        }
        contentWidth = maxOf(contentWidth, lineWidth)
        val width = if (hasWidthLimit) widthLimit else contentWidth
        val height = if (placeables.isEmpty()) 0 else y + rowHeight
        layout(width, height) {
            placements.forEach { placement ->
                placement.placeable.placeWithLayer(placement.x, placement.y) {
                    rotationZ = placement.angle
                }
            }
        }
    }
}

private const val UNSUNG_ALPHA_FOR_CUTOUT = 0.45f
