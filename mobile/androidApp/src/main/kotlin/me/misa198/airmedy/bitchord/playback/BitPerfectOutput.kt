package me.misa198.airmedy.bitchord.playback

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Native-output status consumed by BitChord's bit-perfect settings rows. */
data class DacVolumeInfo(val currentDb: Double, val minDb: Double, val maxDb: Double)

internal object BitPerfectOutput {
    data class Status(
        val active: Boolean = false,
        val driver: String? = null,
        val deviceName: String? = null,
        val sampleRateHz: Int = 0,
        val outputBits: Int = 0,
        val sourceBits: Int = 0,
        val sourceRateHz: Int = 0,
        val exact: Boolean = true,
        val verified: Boolean = false,
        val dacLimited: Boolean = false,
        val fallbackReason: String? = null,
    )

    private val mutableStatus = MutableStateFlow(Status())
    val status: StateFlow<Status> = mutableStatus.asStateFlow()
    private val mutableReady = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = mutableReady.asStateFlow()
    private val mutableHardwareVolume = MutableStateFlow<DacVolumeInfo?>(null)
    val hardwareVolume: StateFlow<DacVolumeInfo?> = mutableHardwareVolume.asStateFlow()

    fun setHardwareVolume(value: Double) {
        mutableHardwareVolume.value = mutableHardwareVolume.value?.copy(currentDb = value)
    }
}
