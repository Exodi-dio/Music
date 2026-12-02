package me.misa198.airmedy.bitchord.data.sources

import android.media.MediaCodecList
import me.misa198.airmedy.bitchord.playback.BitPerfectOutput
import me.misa198.airmedy.bitchord.settings.AppSettings

/** Dolby capability probe used by BitChord's audio settings. */
object DeviceCodecs {
    private const val TAG = "DeviceCodecs"
    @Volatile private var probed: Boolean? = null

    val playsDolbyAtmos: Boolean
        get() = probed ?: probe().also { probed = it }

    val atmosWanted: Boolean
        get() = playsDolbyAtmos && AppSettings.dolbyAtmos.value && !BitPerfectOutput.ready.value

    fun atmosRefusal(): String = when {
        !playsDolbyAtmos -> "which this device has no decoder for"
        BitPerfectOutput.ready.value -> "which bit-perfect output cannot carry"
        else -> "which is switched off in Settings"
    }

    private fun probe(): Boolean = runCatching {
        MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.any { info ->
            info.supportedTypes.any { it.equals("audio/eac3", true) || it.equals("audio/eac3-joc", true) }
        }
    }.getOrDefault(true)
}
