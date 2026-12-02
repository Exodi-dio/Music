package me.misa198.airmedy

import android.app.Application
import me.misa198.airmedy.lyrics.createLyricsPluginService
import me.misa198.airmedy.bitchord.AppUi
import me.misa198.airmedy.bitchord.MusicAppUiHost
import me.misa198.airmedy.bitchord.player.MusicPlayerHost
import me.misa198.airmedy.bitchord.player.PlayerPlatform
import me.misa198.airmedy.bitchord.settings.MusicPlayerSettings
import me.misa198.airmedy.bitchord.settings.AppSettings

internal class AirmedyApplication : Application() {
    internal val lyricsPlugins by lazy { createLyricsPluginService(this) }
    internal val bitChordPlayerSettings by lazy { MusicPlayerSettings(this) }
    internal val bitChordPlayerHost by lazy { MusicPlayerHost(this, bitChordPlayerSettings) }
    internal val bitChordAppUiHost by lazy { MusicAppUiHost(this) }

    override fun onCreate() {
        super.onCreate()
        AppSettings.initialize(this)
        PlayerPlatform.install(bitChordPlayerHost)
        AppUi.install(bitChordAppUiHost)
    }
}
