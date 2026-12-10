package me.misa198.airmedy.bitchord.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.settings.AdaptiveLyricsFont

internal val LocalAdaptiveLyricsFont = staticCompositionLocalOf { AdaptiveLyricsFont.DEFAULT }

private fun adaptiveFont(regular: Int, bold: Int? = null): FontFamily =
    if (bold == null) {
        FontFamily(Font(regular, FontWeight.W400))
    } else {
        FontFamily(
            Font(regular, FontWeight.W400),
            Font(bold, FontWeight.W700),
        )
    }

private val AdaptiveTypewriter = adaptiveFont(
    R.font.adaptive_courier_prime_regular,
    R.font.adaptive_courier_prime_bold,
)
private val AdaptiveBlackletter = FontFamily(
    Font(R.font.adaptive_unifrakturcook_bold, FontWeight.W700),
)
private val AdaptiveInstrumentSerif = adaptiveFont(R.font.adaptive_instrument_serif_regular)
private val AdaptivePlayfairDisplay = adaptiveFont(
    R.font.adaptive_playfair_display_regular,
    R.font.adaptive_playfair_display_bold,
)
private val AdaptiveDmSerifDisplay = adaptiveFont(R.font.adaptive_dm_serif_display_regular)
private val AdaptiveCormorantGaramond = adaptiveFont(
    R.font.adaptive_cormorant_garamond_regular,
    R.font.adaptive_cormorant_garamond_bold,
)
private val AdaptiveSpaceGrotesk = adaptiveFont(
    R.font.adaptive_space_grotesk_regular,
    R.font.adaptive_space_grotesk_bold,
)
private val AdaptiveComfortaa = adaptiveFont(
    R.font.adaptive_comfortaa_regular,
    R.font.adaptive_comfortaa_bold,
)
private val AdaptiveCaveat = adaptiveFont(
    R.font.adaptive_caveat_regular,
    R.font.adaptive_caveat_bold,
)
private val AdaptiveDancingScript = adaptiveFont(
    R.font.adaptive_dancing_script_regular,
    R.font.adaptive_dancing_script_bold,
)
private val AdaptivePixel = adaptiveFont(R.font.adaptive_dotgothic16_regular)

private val CutoutFamilies = listOf(
    FontFamily.Serif,
    AdaptiveSpaceGrotesk,
    AdaptivePlayfairDisplay,
    AdaptiveTypewriter,
    AdaptiveCormorantGaramond,
    AdaptiveComfortaa,
)

internal fun adaptiveCutoutFont(index: Int): FontFamily =
    CutoutFamilies[(index % CutoutFamilies.size).let { if (it < 0) it + CutoutFamilies.size else it }]

/** Null keeps the player's existing SF Pro typography and Arabic-script fallback. */
@Composable
internal fun adaptiveLyricsFontFamily(): FontFamily? = when (LocalAdaptiveLyricsFont.current) {
    AdaptiveLyricsFont.DEFAULT -> null
    AdaptiveLyricsFont.SERIF -> FontFamily.Serif
    AdaptiveLyricsFont.TYPEWRITER -> AdaptiveTypewriter
    AdaptiveLyricsFont.BLACKLETTER -> AdaptiveBlackletter
    AdaptiveLyricsFont.INSTRUMENT_SERIF -> AdaptiveInstrumentSerif
    AdaptiveLyricsFont.PLAYFAIR_DISPLAY -> AdaptivePlayfairDisplay
    AdaptiveLyricsFont.DM_SERIF_DISPLAY -> AdaptiveDmSerifDisplay
    AdaptiveLyricsFont.CORMORANT_GARAMOND -> AdaptiveCormorantGaramond
    AdaptiveLyricsFont.SPACE_GROTESK -> AdaptiveSpaceGrotesk
    AdaptiveLyricsFont.COMFORTAA -> AdaptiveComfortaa
    AdaptiveLyricsFont.CAVEAT -> AdaptiveCaveat
    AdaptiveLyricsFont.DANCING_SCRIPT -> AdaptiveDancingScript
    AdaptiveLyricsFont.PIXEL -> AdaptivePixel
}
