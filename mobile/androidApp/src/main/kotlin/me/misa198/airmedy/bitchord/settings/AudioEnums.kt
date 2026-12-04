package me.misa198.airmedy.bitchord.settings

enum class ThemeMode(val label: String) { SYSTEM("System"), LIGHT("Light"), DARK("Dark") }

enum class OutputPcmMode(val label: String) { PCM_16("16-bit PCM"), FLOAT_32("32-bit float") }

enum class BitPerfectMode { OFF, USB_DIRECT, DAP_EXCLUSIVE, USB_ANDROID }

enum class AutomixPerformanceMode(val inferenceThreads: Int) {
    EFFICIENT(1), BALANCED(2), PERFORMANCE(4),
    ;
    val yieldsToPlayback: Boolean get() = this == EFFICIENT
}

enum class DownloadQuality(
    val maxKbps: Int,
    val label: String,
    val detail: String,
    val perTrack: String,
    val keepsLossless: Boolean,
) {
    STANDARD(128, "Standard", "~128 kbps Opus · fits on the device", "~4 MB", false),
    HIGH(Int.MAX_VALUE, "High", "Best audio on offer; source quality first", "~8 MB", false),
    LOSSLESS(Int.MAX_VALUE, "Lossless", "Bit-exact if a source has it, best Opus if not", "~35 MB", true),
}
