package me.misa198.airmedy.bitchord.screens

import androidx.compose.ui.graphics.vector.ImageVector
import me.misa198.airmedy.R
import me.misa198.airmedy.bitchord.icons.SfIcons

/** BitChord's Settings route categories, in the original order. */
enum class SettingsCategory(val title: Int) {
    DOWNLOADS(R.string.bitchord_android_downloads),
    PLAYBACK(R.string.bitchord_android_playback),
    CONTENT_PREFERENCES(R.string.bitchord_android_content_preferences),
    APPEARANCE(R.string.bitchord_android_appearance),
    PERFORMANCE(R.string.bitchord_android_performance),
    LOCAL_MUSIC(R.string.bitchord_android_local_music),
    STORAGE(R.string.bitchord_android_storage),
    YOUR_DATA(R.string.bitchord_android_your_data),
    MISCELLANEOUS(R.string.bitchord_android_miscellaneous),
    LANGUAGE(R.string.bitchord_android_language),
    ;

    val icon: ImageVector
        get() = when (this) {
            DOWNLOADS -> SfIcons.Download
            PLAYBACK -> SfIcons.PlayCircle
            CONTENT_PREFERENCES -> SfIcons.Video
            APPEARANCE -> SfIcons.Appearance
            PERFORMANCE -> SfIcons.Performance
            LOCAL_MUSIC -> SfIcons.LibraryMusic
            STORAGE -> SfIcons.Storage
            YOUR_DATA -> SfIcons.YourData
            MISCELLANEOUS -> SfIcons.Miscellaneous
            LANGUAGE -> SfIcons.Language
        }
}

enum class SettingsChoiceKind(val title: Int) {
    AUDIO_QUALITY_WIFI(R.string.bitchord_android_on_wifi),
    AUDIO_QUALITY_CELLULAR(R.string.bitchord_android_on_mobile_data),
    DOWNLOAD_QUALITY(R.string.bitchord_android_download_quality),
    AUTOMIX_PERFORMANCE(R.string.bitchord_android_automix_performance),
    BIT_PERFECT(R.string.bitchord_android_bit_perfect_output),
    FONT(R.string.bitchord_android_font),
}
