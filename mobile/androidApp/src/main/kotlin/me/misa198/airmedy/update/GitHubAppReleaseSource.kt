package me.misa198.airmedy.update

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Reads Tune's GitHub releases and exposes the installable ARM64 APK asset. */
internal class GitHubAppReleaseSource(
    private val fetch: suspend (String) -> String = ::fetchReleaseJson,
) : AppReleaseSource {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun latestAndroidTag(): String {
        val releases = json.decodeFromString<List<GitHubRelease>>(fetch("$ReleasesUrl?per_page=20"))
        val release = releases
            .filter { it.isUsableMusicRelease() && AppVersion.parse(it.musicVersion()) != null }
            .maxByOrNull { AppVersion.parse(it.musicVersion())!! }
            ?: throw IllegalStateException("No Tune release is available")
        return "android-v" + release.musicVersion()
    }

    override suspend fun androidRelease(tag: String): AppUpdate? {
        val version = tag.removePrefix("android-v")
        if (AppVersion.parse(version) == null) return null
        val release = json.decodeFromString<GitHubRelease>(fetch("$ReleasesUrl/tags/music-$version"))
        if (!release.isUsableMusicRelease() || release.musicVersion() != version) return null
        val apk = release.apkAsset(version) ?: return null
        return AppUpdate(version, release.body.orEmpty(), apk.browserDownloadUrl)
    }

    private fun GitHubRelease.isUsableMusicRelease(): Boolean =
        tag.startsWith("music-") && !draft && !prerelease && !publishedAt.isNullOrBlank() &&
            assets.any { it.name.endsWith(".apk") }

    private fun GitHubRelease.musicVersion(): String = tag.removePrefix("music-")

    private fun GitHubRelease.apkAsset(version: String): ReleaseAsset? =
        assets.firstOrNull { it.name == "Tune-$version.apk" && it.state == "uploaded" }
            ?: assets.firstOrNull { it.name == "Music-$version.apk" && it.state == "uploaded" }
            ?: assets.firstOrNull { it.name.endsWith(".apk") && !it.name.contains("unminified") && it.state == "uploaded" }

    companion object {
        private const val ReleasesUrl = "https://api.github.com/repos/Exodi-dio/Music/releases"
    }
}

@Serializable
private data class GitHubRelease(
    @SerialName("tag_name") val tag: String,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    @SerialName("published_at") val publishedAt: String? = null,
    val body: String? = null,
    val assets: List<ReleaseAsset> = emptyList(),
)

@Serializable
private data class ReleaseAsset(
    val name: String,
    val state: String = "uploaded",
    @SerialName("browser_download_url") val browserDownloadUrl: String,
)

private suspend fun fetchReleaseJson(address: String): String = withContext(Dispatchers.IO) {
    ensureActive()
    val connection = (URL(address).openConnection() as HttpURLConnection).apply {
        connectTimeout = 10_000
        readTimeout = 10_000
        setRequestProperty("Accept", "application/vnd.github+json")
        setRequestProperty("User-Agent", "Tune-Android")
    }
    try {
        check(connection.responseCode == HttpURLConnection.HTTP_OK) { "Update check HTTP ${connection.responseCode}" }
        connection.inputStream.bufferedReader().use { it.readText() }.also { ensureActive() }
    } finally {
        connection.disconnect()
    }
}
