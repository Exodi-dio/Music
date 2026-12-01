package me.misa198.airmedy.bitchord.online

import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppleArtistEnrichmentSourceTest {
    private lateinit var root: File
    private lateinit var cache: PermanentArtistCache
    private val requests = mutableListOf<String>()
    private val responses = mutableMapOf<String, String>()

    @Before fun setUp() {
        root = Files.createTempDirectory("music-apple-artist").toFile()
        cache = PermanentArtistCache(root)
        requests.clear()
        responses.clear()
        responses["https://itunes.apple.com/search?term=Kvi+Baba&entity=musicArtist&limit=5"] = """
            {"results":[
              {"artistId":1,"artistName":"Kvi Baba","artistLinkUrl":"https://music.apple.com/us/artist/wrong/1"},
              {"artistId":2,"artistName":"Kvi Baba","artistLinkUrl":"https://music.apple.com/us/artist/right/2"}
            ]}
        """.trimIndent()
        responses["https://itunes.apple.com/lookup?id=1&entity=song&limit=200"] =
            """{"results":[{"trackName":"Unrelated Song","collectionName":"Other Album"}]}"""
        responses["https://itunes.apple.com/lookup?id=2&entity=song&limit=200"] =
            """{"results":[{"trackName":"Friends, Family & God","collectionName":"Friends, Family & God - Single"}]}"""
        responses["https://music.apple.com/us/artist/right/2"] = applePage()
    }

    @After fun tearDown() { root.deleteRecursively() }

    @Test fun `same name candidates need local catalogue evidence and result persists offline`() = runTest {
        val source = AppleArtistEnrichmentSource(cache, ::fetch, clock = { 123L }, cacheImages = { it })
        val result = source.artist("artist-local", "Kvi Baba", listOf("Friends, Family & God"))
        assertEquals(ArtistEnrichmentStatus.MATCHED, result?.status)
        assertEquals("2", result?.sourceArtistId)
        assertEquals("https://img/1200x600bb.jpg", result?.heroUrl)
        assertEquals(0xFF112233.toInt(), result?.background)
        assertTrue(requests.any { it.contains("id=1") })
        assertTrue(requests.any { it.contains("id=2") })

        val count = requests.size
        responses.clear()
        val offline = source.artist("artist-local", "Kvi Baba", listOf("Friends, Family & God"))
        assertEquals(result, offline)
        assertEquals(count, requests.size)

        val refreshed = source.artist("artist-local", "Kvi Baba", listOf("Friends, Family & God"), refresh = true)
        assertEquals(result, refreshed)
    }

    private suspend fun fetch(url: String): String {
        requests += url
        return responses[url] ?: error("offline")
    }

    private fun applePage() = """
        <html><script id="serialized-server-data">{"data":[{"artistLogo":null,"artwork":{"dictionary":{"width":1000,"height":500,"url":"https://img/{w}x{h}bb.{f}","bgColor":"112233","textColor1":"445566"}},"keyColor":"778899"}]}</script></html>
    """.trimIndent()
}
