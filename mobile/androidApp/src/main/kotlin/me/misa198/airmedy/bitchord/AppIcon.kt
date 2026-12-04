package me.misa198.airmedy.bitchord

import android.content.Context
import me.misa198.airmedy.R

/** Music's official icon choices; no BitChord launcher artwork is imported. */
enum class AppIcon(val iconRes: Int, val labelRes: Int, val previewRes: Int? = null) {
    Default(R.mipmap.ic_launcher, R.string.bitchord_android_app_icon_default),
    Dark(R.mipmap.ic_launcher, R.string.bitchord_android_app_icon_liquid_glass_dark, R.drawable.apple_music_dark),
    Monochrome(R.mipmap.ic_launcher, R.string.bitchord_android_app_icon_monochrome, R.drawable.apple_music_monochrome),
    ;

    companion object {
        fun current(context: Context): AppIcon = Default

        /** Android's existing night-aware launcher resources select Default/Dark automatically. */
        fun apply(context: Context, icon: AppIcon) = Unit
    }
}
