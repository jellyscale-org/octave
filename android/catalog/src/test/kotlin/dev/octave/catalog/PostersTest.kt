package dev.octave.catalog

import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

class PostersTest {
    private val server = "https://films.example.test:8443/base".toHttpUrl()
    private val published = Regex(""""poster": ?"([^"]+)"""")
        .findAll(File("../../shared/contract/contract.json").readText())
        .map { it.groupValues[1] }
        .toList()

    @Test
    fun aPublishedPosterLoadsFromTheSignedInServer() {
        assertEquals(false, published.isEmpty())
        for (poster in published) {
            assertEquals("https://films.example.test:8443$poster", posterAddress(poster, server))
        }
    }

    @Test
    fun aTitleWithNoPosterHasNoAddress() {
        assertNull(posterAddress(null, server))
    }

    @Test
    fun anythingButAPicturesPathOnThisServerIsRefused() {
        val version = "a".repeat(43)
        val refused = listOf(
            "",
            "https://other.example.test/api/stream/v1/pictures/id/$version",
            "//other.example.test/api/stream/v1/pictures/id/$version",
            "api/stream/v1/pictures/id/$version",
            "/api/v1/me",
            "/api/stream/v1/playbacks/$version/film.mp4",
            "/api/stream/v1/pictures/../$version",
            "/api/stream/v1/pictures/%2E%2E/$version",
            "/api/stream/v1/pictures/id/$version/../../../../v1/me",
            "/api/stream/v1/pictures\\id\\$version",
            "/api/stream/v1/pictures/id/$version?next=1",
            "/api/stream/v1/pictures/id/$version#part",
            "/api/stream/v1/pictures/id/$version\n",
        )
        for (poster in refused) assertNull(poster, posterAddress(poster, server))
    }
}
