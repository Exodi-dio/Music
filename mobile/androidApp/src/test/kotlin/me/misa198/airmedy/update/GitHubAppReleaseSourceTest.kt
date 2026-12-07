package me.misa198.airmedy.update

import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class GitHubAppReleaseSourceTest {
    @Test fun readsLatestMusicReleaseAndFetchesExactTag() = runTest {
        val urls = mutableListOf<String>()
        val source = GitHubAppReleaseSource { url ->
            urls += url
            if (url.endsWith("?per_page=20")) "[${release()}]" else release()
        }
        val tag = source.latestAndroidTag()
        val update = source.androidRelease(tag)!!
        assertEquals("1.10.0", update.version)
        assertEquals("New features", update.notes)
        assertEquals(ApkUrl, update.releaseUrl)
        assertEquals("https://api.github.com/repos/Exodi-dio/Music/releases/tags/music-1.10.0", urls.last())
    }

    @Test fun prefersTuneApkWhileRetainingMusicCompatibility() = runTest {
        val tuneRelease = release().replace("Music-1.10.0.apk", "Tune-1.10.0.apk")
        val source = GitHubAppReleaseSource { tuneRelease }

        assertEquals(
            "https://github.com/Exodi-dio/Music/releases/download/music-1.10.0/Tune-1.10.0.apk",
            source.androidRelease("android-v1.10.0")!!.releaseUrl,
        )
    }

    @Test fun acceptsEmptyNotes() = runTest {
        val source = GitHubAppReleaseSource { release().replace("\"New features\"", "null") }
        assertEquals("", source.androidRelease("android-v1.10.0")!!.notes)
    }

    @Test fun selectsHighestOfficialNumericVersionRegardlessOfApiOrder() = runTest {
        val older = release().replace("1.10.0", "2.0.9")
        val latest = release().replace("1.10.0", "2.0.11")
        val abandonedPrerelease = release()
            .replace("1.10.0", "3.0.0")
            .replace("\"prerelease\":false", "\"prerelease\":true")
        val source = GitHubAppReleaseSource { "[$older,$abandonedPrerelease,$latest]" }

        assertEquals("android-v2.0.11", source.latestAndroidTag())
    }

    @Test fun rejectsDraftsMissingApksUnpublishedAndMismatchedTags() = runTest {
        for (body in listOf(
            release().replace("\"draft\":false", "\"draft\":true"),
            release().replace("Music-1.10.0.apk", "Music-1.10.0.zip"),
            release().replace("uploaded", "starter"),
            release().replace("\"2026-10-31T00:00:00Z\"", "null"),
            release().replace("\"prerelease\":false", "\"prerelease\":true"),
            release().replace("music-1.10.0", "music-1.9.0"),
        )) {
            assertNull(GitHubAppReleaseSource { body }.androidRelease("android-v1.10.0"))
        }
    }

    @Test fun malformedJsonAndHttpFailuresPropagate() = runTest {
        for (source in listOf(
            GitHubAppReleaseSource { "invalid" },
            GitHubAppReleaseSource { throw java.io.IOException("HTTP 403") },
        )) {
            try {
                source.latestAndroidTag()
                fail("Expected failure")
            } catch (_: Exception) { }
        }
    }

    private fun release() = """{"tag_name":"music-1.10.0","draft":false,"prerelease":false,"published_at":"2026-10-31T00:00:00Z","body":"New features","assets":[{"name":"Music-1.10.0.apk","state":"uploaded","browser_download_url":"$ApkUrl"}]}"""

    private companion object {
        const val ApkUrl = "https://github.com/Exodi-dio/Music/releases/download/music-1.10.0/Music-1.10.0.apk"
    }
}
