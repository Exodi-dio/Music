package me.misa198.airmedy

import android.app.Application
import me.misa198.airmedy.lyrics.createLyricsPluginService
import me.misa198.airmedy.bitchord.AppUi
import me.misa198.airmedy.bitchord.MusicAppUiHost
import me.misa198.airmedy.bitchord.player.MusicPlayerHost
import me.misa198.airmedy.bitchord.player.PlayerPlatform
import me.misa198.airmedy.bitchord.settings.MusicPlayerSettings
import me.misa198.airmedy.bitchord.settings.AppSettings
import me.misa198.airmedy.bitchord.canvas.AppleArtistArtRepository
import me.misa198.airmedy.bitchord.canvas.ArtistSignatureRepository
import me.misa198.airmedy.bitchord.data.OfflinePlaylists
import me.misa198.airmedy.bitchord.data.stats.ListeningStats
import me.misa198.airmedy.bitchord.playback.smart.AutomixModels
import me.misa198.airmedy.bitchord.data.sources.addon.AddonAuth

internal class AirmedyApplication : Application() {
    internal val lyricsPlugins by lazy { createLyricsPluginService(this) }
    internal val bitChordPlayerSettings by lazy { MusicPlayerSettings(this) }
    internal val bitChordPlayerHost by lazy { MusicPlayerHost(this, bitChordPlayerSettings) }
    internal val bitChordAppUiHost by lazy { MusicAppUiHost(this) }

    override fun onCreate() {
        super.onCreate()
        AppSettings.initialize(this)
        AppleArtistArtRepository.initialize(this)
        ArtistSignatureRepository.initialize(this)
        OfflinePlaylists.init(this, getString(R.string.bitchord_android_auto_liked))
        ListeningStats.init(this)
        AutomixModels.install(this)
        AddonAuth.init(this)
        PlayerPlatform.install(bitChordPlayerHost)
        AppUi.install(bitChordAppUiHost)
    }
}
