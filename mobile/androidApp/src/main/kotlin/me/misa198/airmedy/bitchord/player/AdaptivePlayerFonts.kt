package me.misa198.airmedy.bitchord.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.settings.AdaptiveLyricsFont

internal val LocalAdaptiveLyricsFont = staticCompositionLocalOf { AdaptiveLyricsFont.DEFAULT }

private val AdaptiveTypewriter = FontFamily(
    Font(R.font.adaptive_courier_prime_regular, FontWeight.W400),
    Font(R.font.adaptive_courier_prime_bold, FontWeight.W700),
)

private val AdaptiveBlackletter = FontFamily(
    Font(R.font.adaptive_unifrakturcook_bold, FontWeight.W700),
)

/** Null keeps the player's existing SF Pro typography and Arabic-script fallback. */
@Composable
internal fun adaptiveLyricsFontFamily(): FontFamily? = when (LocalAdaptiveLyricsFont.current) {
    AdaptiveLyricsFont.DEFAULT -> null
    AdaptiveLyricsFont.SERIF -> FontFamily.Serif
    AdaptiveLyricsFont.TYPEWRITER -> AdaptiveTypewriter
    AdaptiveLyricsFont.BLACKLETTER -> AdaptiveBlackletter
}
