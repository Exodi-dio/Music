package me.misa198.airmedy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.isSystemInDarkTheme
import me.misa198.airmedy.settings.ThemeMode

data class AirmedyColors(
    val background: Color,
    val playerBackdrop: Color,
    val card: Color,
    val glass: Color,
    val glassOpaque: Color,
    val glassElevated: Color,
    val sliderInactive: Color,
    val buttonSecondary: Color,
    val textFieldClear: Color,
    val borderGlass: Color,
    val textMain: Color,
    val textMuted: Color,
    val primary: Color,
    val onPrimary: Color,
    val foregroundSubtle: Color,
    val success: Color,
    val navigationActive: Color,
    val insightChartPalette: List<Color> = emptyList(),
    // Neutral quality badges; palettes override these with theme-appropriate values.
    val qualityHiRes: Color = Color(0xFF3F3F3F),
    val qualityDsd: Color = Color(0xFF525252),
    val qualityDsdSurface: Color = Color(0xFF262626),
)

internal val LightColors = AirmedyColors(
    background = Color(0xFFF4F4F5),
    playerBackdrop = Color(0xFF18181B),
    card = Color.White,
    glass = Color.White.copy(alpha = 0.4f),
    glassOpaque = Color.White,
    glassElevated = Color.White.copy(alpha = 0.90f),
    // The fullscreen player sits over artwork, so this remains translucent to
    // let that backdrop show through instead of reading as a solid gray bar.
    sliderInactive = Color.White.copy(alpha = 0.10f),
    buttonSecondary = Color(0xFFE4E4E7),
    textFieldClear = Color(0xFFD4D4D8),
    borderGlass = Color.Black.copy(alpha = 0.10f),
    textMain = Color(0xFF0A0A0A),
    textMuted = Color(0xFF52525B),
    primary = Color(0xFF0A0A0A),
    onPrimary = Color.White,
    foregroundSubtle = Color.White.copy(alpha = 0.46f),
    success = Color(0xFF16A34A),
    navigationActive = Color.Black.copy(alpha = 0.08f),
    insightChartPalette = listOf(
        Color(0xFF0A0A0A), Color(0xFF3F3F3F), Color(0xFF525252),
        Color(0xFF717171), Color(0xFFA1A1A1), Color(0xFFD4D4D4),
    ),
    // Quality badges stay neutral so the shell has no competing accent hue.
    qualityHiRes = Color(0xFF3F3F3F),
    qualityDsd = Color(0xFF525252),
    qualityDsdSurface = Color(0xFF262626),
)

internal val DarkColors = AirmedyColors(
    background = Color(0xFF18181B),
    playerBackdrop = Color(0xFF0A0A0A),
    card = Color(0xFF27272A),
    glass = Color(0xFF232326).copy(alpha = 0.4f),
    glassOpaque = Color(0xFF232326),
    glassElevated = Color(0xFF37373C).copy(alpha = 0.40f),
    sliderInactive = Color.White.copy(alpha = 0.10f),
    buttonSecondary = Color(0xFF52525B),
    textFieldClear = Color(0xFF3F3F46),
    borderGlass = Color.White.copy(alpha = 0.10f),
    textMain = Color.White,
    textMuted = Color(0xFFA1A1AA),
    primary = Color.White,
    onPrimary = Color.Black,
    foregroundSubtle = Color.White.copy(alpha = 0.46f),
    success = Color(0xFF4ADE80),
    navigationActive = Color.White.copy(alpha = 0.12f),
    insightChartPalette = listOf(
        Color.White, Color(0xFFE4E4E4), Color(0xFFA1A1A1),
        Color(0xFF717171), Color(0xFF525252), Color(0xFF3F3F3F),
    ),
    qualityHiRes = Color(0xFFD4D4D4),
    qualityDsd = Color(0xFFA1A1A1),
    qualityDsdSurface = Color(0xFFE4E4E4),
)

internal val OledColors = DarkColors.copy(
    background = Color.Black,
    playerBackdrop = Color.Black,
    card = Color(0xFF191919),
    glass = Color(0xFF191919).copy(alpha = 0.4f),
    glassOpaque = Color(0xFF191919),
    glassElevated = Color(0xFF2D2D2D).copy(alpha = 0.40f),
    buttonSecondary = Color(0xFF2D2D2D),
    textFieldClear = Color(0xFF2D2D2D),
)

val LocalAirmedyColors = staticCompositionLocalOf { LightColors }

private fun AirmedyColors.withProfileAccent(accent: Color?): AirmedyColors {
    if (accent == null) return this
    fun Color.blend(amount: Float): Color = lerp(this, accent, amount).copy(alpha = alpha)
    return copy(
        background = background.blend(0.075f),
        playerBackdrop = playerBackdrop.blend(0.035f),
        card = card.blend(0.05f),
        glass = glass.blend(0.085f),
        glassOpaque = glassOpaque.blend(0.065f),
        glassElevated = glassElevated.blend(0.075f),
        buttonSecondary = buttonSecondary.blend(0.06f),
        textFieldClear = textFieldClear.blend(0.04f),
        navigationActive = navigationActive.blend(0.09f),
    )
}

@Composable
fun AirmedyTheme(
    themeMode: ThemeMode,
    profileAccent: Color? = null,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark, ThemeMode.Oled -> true
    }
    val colors = when {
        themeMode == ThemeMode.Oled -> OledColors
        darkTheme -> DarkColors
        else -> LightColors
    }.withProfileAccent(profileAccent)
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            background = colors.background,
            surface = colors.glass,
            onBackground = colors.textMain,
            onSurface = colors.textMain,
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            onPrimary = colors.onPrimary,
            background = colors.background,
            surface = colors.glass,
            onBackground = colors.textMain,
            onSurface = colors.textMain,
        )
    }

    CompositionLocalProvider(
        LocalAirmedyColors provides colors,
        LocalContentColor provides colors.textMain,
    ) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
