package me.misa198.airmedy.ui.navigation

import me.misa198.airmedy.AppDestination
import me.misa198.airmedy.AppStackPage
import me.misa198.airmedy.R
import me.misa198.airmedy.ui.components.MaterialSymbols
import org.junit.Assert.assertEquals
import org.junit.Test

class AppNavigationMetadataTest {
    @Test
    fun libraryDestinationUsesMusicVideoSymbol() {
        assertEquals(MaterialSymbols.Library, AppDestination.Library.symbol)
        assertEquals("music_video", AppDestination.Library.symbol)
    }

    @Test
    fun settingsCategoriesHaveDistinctTitlesAndKeepAppearanceAlias() {
        assertEquals(R.string.settings_now_playing, AppStackPage.SettingsNowPlaying.titleRes(AppDestination.Settings))
        assertEquals(R.string.settings_queue, AppStackPage.SettingsQueue.titleRes(AppDestination.Settings))
        assertEquals(R.string.settings_audio, AppStackPage.SettingsAudio.titleRes(AppDestination.Settings))
        assertEquals(R.string.lyrics_title, AppStackPage.SettingsLyrics.titleRes(AppDestination.Settings))
        assertEquals(R.string.appearance_title, AppStackPage.SettingsPlayback.titleRes(AppDestination.Settings))
    }

    @Test
    fun mapsDestinationsToCorrectSymbols() {
        assertEquals(
            listOf(AppDestination.Home, AppDestination.Insight, AppDestination.Library, AppDestination.Settings),
            AppDestination.entries,
        )
        assertEquals(MaterialSymbols.Home, AppDestination.Home.symbol)
        assertEquals(MaterialSymbols.BarChart, AppDestination.Insight.symbol)
        assertEquals(MaterialSymbols.Library, AppDestination.Library.symbol)
        assertEquals(MaterialSymbols.Settings, AppDestination.Settings.symbol)
    }
}
