package me.misa198.airmedy.local

import java.nio.charset.StandardCharsets
import java.util.UUID

/** File formats decoded by the bundled FFmpeg build and commonly used by local music libraries. */
private val SupportedAudioExtensions = setOf(
    "mp3", "mp2", "mp1", "mpa", "flac", "m4a", "m4b", "m4r", "mp4",
    "aac", "adts", "alac", "wav", "wave", "rf64", "ogg", "oga", "ogx", "opus",
    "aif", "aiff", "aifc", "ape", "mac", "wv", "wvp", "dsf", "dff", "wma",
    "ac3", "eac3", "ec3", "ac4", "dts", "dtshd", "dtswav", "mlp", "thd", "truehd",
    "mka", "webm", "au", "snd", "amr", "awb", "3ga", "3gp", "3g2", "ra", "ram",
    "mod", "xm", "s3m", "it", "sid", "spx", "tta", "tak",
)

internal fun isSupportedLocalAudio(displayName: String, mimeType: String?): Boolean {
    val extension = displayName.substringAfterLast('.', "").lowercase()
    return extension in SupportedAudioExtensions || (extension.isEmpty() && mimeType?.startsWith("audio/") == true)
}

internal fun localTrackTitleFromFilename(displayName: String): String =
    displayName.substringBeforeLast('.', displayName).trim().ifBlank { "Unknown song" }

internal fun localMetadataNames(value: String?, fallback: String = ""): List<String> = value
    .orEmpty()
    .split(';')
    .map(String::trim)
    .filter(String::isNotEmpty)
    .distinctBy { it.lowercase() }
    .ifEmpty { listOfNotNull(fallback.takeIf(String::isNotBlank)) }

internal fun localLeadingNumber(value: String?): Int = value
    .orEmpty()
    .substringBefore('/')
    .trim()
    .toIntOrNull()
    ?.coerceAtLeast(0)
    ?: 0

internal fun localPartialDate(value: String?): String {
    val digits = value.orEmpty().filter(Char::isDigit)
    return when (digits.length) {
        in 4..5 -> digits.take(4)
        6 -> "${digits.take(4)}-${digits.substring(4, 6)}"
        in 7..Int.MAX_VALUE -> if (digits.length >= 8) {
            "${digits.take(4)}-${digits.substring(4, 6)}-${digits.substring(6, 8)}"
        } else {
            "${digits.take(4)}-${digits.substring(4, 6)}"
        }
        else -> ""
    }
}

/** IDs remain stable across rescans and do not expose user folder names or document URIs. */
internal fun stableLocalId(kind: String, vararg identityParts: String): String {
    require(kind.matches(Regex("[a-z][a-z0-9_-]*"))) { "Invalid local ID kind" }
    val identity = identityParts.joinToString(separator = "\u001f") { it.trim().lowercase() }
    val uuid = UUID.nameUUIDFromBytes(identity.toByteArray(StandardCharsets.UTF_8))
    return "$kind-$uuid"
}

internal fun localIdentityHash(value: String): String {
    val digest = java.security.MessageDigest.getInstance("SHA-256")
    return digest.digest(value.toByteArray(StandardCharsets.UTF_8)).joinToString("") { "%02x".format(it) }
}

internal fun localFolderLabel(treeUri: String): String {
    val decoded = runCatching { java.net.URLDecoder.decode(treeUri, StandardCharsets.UTF_8.name()) }.getOrDefault(treeUri)
    return decoded.substringAfter("/tree/", decoded)
        .substringAfterLast('/')
        .substringAfterLast(':')
        .ifBlank { "Music folder" }
}
