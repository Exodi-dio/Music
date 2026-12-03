package me.misa198.airmedy.ui.components

import androidx.annotation.StringRes
import me.misa198.airmedy.R

/** Shared Home action identifiers retained by destination models, not Retro UI. */
enum class HomeQuickAction(@StringRes val labelRes: Int, val symbol: String) {
    Shuffle(R.string.home_quick_shuffle, MaterialSymbols.Shuffle),
    RecentlyAdded(R.string.home_quick_recently_added, MaterialSymbols.Schedule),
    MostPlayed(R.string.home_quick_most_played, MaterialSymbols.BarChart),
    Favorites(R.string.home_quick_favorites, MaterialSymbols.Star),
}
