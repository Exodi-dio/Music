package me.misa198.airmedy.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AirmedyThemeTest {
    @Test
    fun `light and dark accents are monochrome inversions`() {
        assertEquals(Color(0xFF0A0A0A), LightColors.primary)
        assertEquals(Color.White, LightColors.onPrimary)
        assertEquals(Color.White, DarkColors.primary)
        assertEquals(Color.Black, DarkColors.onPrimary)
        assertEquals(Color.White, OledColors.primary)
        assertEquals(Color.Black, OledColors.onPrimary)

        listOf(
            LightColors.qualityHiRes,
            LightColors.qualityDsd,
            LightColors.qualityDsdSurface,
            DarkColors.qualityHiRes,
            DarkColors.qualityDsd,
            DarkColors.qualityDsdSurface,
        ).forEach { color ->
            assertTrue(color.red == color.green && color.green == color.blue)
        }
    }

    @Test
    fun `Insights chart palettes are neutral and distinct in every appearance`() {
        listOf(LightColors, DarkColors, OledColors).forEach { colors ->
            assertEquals(6, colors.insightChartPalette.size)
            assertEquals(6, colors.insightChartPalette.toSet().size)
            colors.insightChartPalette.forEach { color ->
                assertTrue(color.red == color.green && color.green == color.blue)
            }
        }
    }

    @Test
    fun `OLED uses pure black backgrounds and keeps dark foreground colors`() {
        assertEquals(Color.Black, OledColors.background)
        assertEquals(Color.Black, OledColors.playerBackdrop)
        assertEquals(
            DarkColors,
            OledColors.copy(
                background = DarkColors.background,
                playerBackdrop = DarkColors.playerBackdrop,
                card = DarkColors.card,
                glass = DarkColors.glass,
                glassOpaque = DarkColors.glassOpaque,
                glassElevated = DarkColors.glassElevated,
                buttonSecondary = DarkColors.buttonSecondary,
                textFieldClear = DarkColors.textFieldClear,
            ),
        )
    }
}
