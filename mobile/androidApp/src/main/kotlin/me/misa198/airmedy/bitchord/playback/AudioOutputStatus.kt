package me.misa198.airmedy.bitchord.playback

import android.media.AudioFormat
import kotlinx.coroutines.flow.MutableStateFlow

/** Live native AAudio route facts used by BitChord's pipeline readout. */
object AudioOutputStatus {
    data class Snapshot(
        val sink: String = "AAudio",
        val deviceName: String = "System default",
        val activeDeviceId: Int? = null,
        val isUsb: Boolean = false,
        val sampleRatesHz: IntArray = intArrayOf(48_000),
        val actualSampleRateHz: Int? = 48_000,
        val actualEncoding: Int? = AudioFormat.ENCODING_PCM_FLOAT,
        val dspAvailable: Boolean = true,
    )

    val current = MutableStateFlow(Snapshot())

    fun encodingLabel(snapshot: Snapshot): String = when (snapshot.actualEncoding) {
        AudioFormat.ENCODING_PCM_FLOAT -> "32-bit float PCM"
        AudioFormat.ENCODING_PCM_16BIT -> "16-bit PCM"
        AudioFormat.ENCODING_PCM_24BIT_PACKED -> "24-bit PCM"
        AudioFormat.ENCODING_PCM_32BIT -> "32-bit PCM"
        else -> "PCM"
    }
}
