package dev.octave.tv

import dev.octave.session.ApprovalSignIn
import dev.octave.session.ParsedAddress
import dev.octave.session.ServerAddress
import dev.octave.session.SignIns
import dev.octave.session.SignInState
import dev.octave.tv.library.ServerPictures
import dev.octave.tv.pictures.Fetched
import java.net.InetAddress
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

private const val POSTER = "/api/stream/v1/pictures/5eb97db7-0e14-4f7e-a883-38f7173f875f/q8bVb0d2mJx4Lk1nT7pZcA3sR9yE6uWf0hG2jK5oN1M"
private const val OTHER_POSTER = "/api/stream/v1/pictures/0d8c3a52-7b1e-4a4c-9c2f-6f1b2a9d4e11/Vn3Kp8sQ1xD7cF0bH4mJ2wL9tR6yA5eG1uZ3iO8kN0E"
private val PICTURE = byteArrayOf(1, 2, 3, 4, 5)
private const val WAIT_SECONDS = 10L

// Posters from the server the TV is signed in to: the TV signs in by approval to a server on this computer, which
// then answers its posters as each test needs.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ServerPicturesTest {
    private val server = MockWebServer()
    private val jellyscale = PosterServer()
    private val signIns = SignIns()
    private val pictures = ServerPictures(signIns)

    @Before
    fun start() {
        server.dispatcher = jellyscale
        server.start(InetAddress.getByName("127.0.0.1"), 0)
    }

    @After
    fun stop() = server.close()

    @Test
    fun aPosterLoadsFromTheSignedInServerWithoutTheCredential() {
        signIn()

        val fetched = pictures.fetch(POSTER)

        assertArrayEquals(PICTURE, (fetched as Fetched.Bytes).bytes)
        val asked = jellyscale.posters.single()
        assertEquals(POSTER, asked.path)
        assertNull(asked.authorization)
    }

    @Test
    fun tooBusyIsToldApartFromNoPicture() {
        signIn()
        jellyscale.answer = { json(429, """{"action":"retry","reason":"too-busy","service":"jellyscale"}""") }
        assertEquals(Fetched.Busy, pictures.fetch(POSTER))

        jellyscale.answer = { json(404, """{"action":"reload","reason":"picture-not-found","service":"jellyscale"}""") }
        assertEquals(Fetched.Missing, pictures.fetch(POSTER))
    }

    @Test
    fun aRedirectIsNeverFollowed() {
        signIn()
        jellyscale.answer = { MockResponse.Builder().code(302).addHeader("Location", OTHER_POSTER).build() }

        assertEquals(Fetched.Missing, pictures.fetch(POSTER))
        assertEquals(listOf(POSTER), jellyscale.posters.map { it.path })
    }

    // Only a poster's path is ever asked for, and only on the signed-in server.
    @Test
    fun anythingButAPostersPathIsNeverAsked() {
        signIn()
        val notPosters = listOf(
            "/api/v1/films",
            "https://elsewhere.example/api/stream/v1/pictures/5eb97db7/q8bVb0d2mJx4Lk1nT7pZcA3sR9yE6uWf0hG2jK5oN1M",
            "//elsewhere.example$POSTER",
            "/api/stream/v1/pictures/../../v1/films/q8bVb0d2mJx4Lk1nT7pZcA3sR9yE6uWf0hG2jK5oN1M",
            "$POSTER?download=1",
        )

        notPosters.forEach { assertEquals(it, Fetched.Missing, pictures.fetch(it)) }
        assertTrue(jellyscale.posters.isEmpty())
    }

    @Test
    fun withNoSignInHeldNothingIsSent() {
        assertEquals(Fetched.Missing, pictures.fetch(POSTER))
        assertTrue(jellyscale.posters.isEmpty())
    }

    @Test
    fun aPictureTooLargeToHoldIsNotKept() {
        signIn()
        val tooLarge = Buffer().write(ByteArray(12 * 1024 * 1024 + 1))
        jellyscale.answer = { MockResponse.Builder().code(200).addHeader("Content-Type", "image/jpeg").body(tooLarge).build() }

        assertEquals(Fetched.Missing, pictures.fetch(POSTER))
    }

    // Signs the TV in by approval; the server approves the first time it is asked.
    private fun signIn() {
        val address = (ServerAddress.parse(server.url("/").toString()) as ParsedAddress.NeedsWarning).address
        runBlocking {
            withTimeout(TimeUnit.SECONDS.toMillis(WAIT_SECONDS)) {
                ApprovalSignIn("Test TV", signIns).signIn(address).first { it == SignInState.SignedIn }
            }
        }
        assertEquals(1, signIns.signedIn.value.size)
    }
}

private class PosterAsked(val path: String, val authorization: String?)

// Starts a code, approves it at once, and answers every poster as the test says.
private class PosterServer : Dispatcher() {
    val posters = CopyOnWriteArrayList<PosterAsked>()

    @Volatile var answer: () -> MockResponse = {
        MockResponse.Builder().code(200).addHeader("Content-Type", "image/jpeg").body(Buffer().write(PICTURE)).build()
    }

    override fun dispatch(request: RecordedRequest): MockResponse {
        val path = request.url.encodedPath
        if (path == "/api/v1/tv-sign-ins") return json(201, started())
        if (path == "/api/v1/tv-sign-ins/finish") return json(201, APPROVED)
        posters.add(PosterAsked(path, request.headers["Authorization"]))
        return answer()
    }

    private fun started(): String {
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }
        val expires = format.format(Date(System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(10)))
        return """{"approveAt":"http://127.0.0.1/tv","code":"BDFG-HJKL","expiresAt":"$expires","pollAfter":1}"""
    }
}

private const val APPROVED = """{"credential":"credential-1","device":{"app":"android-tv","current":true,""" +
    """"id":"5eb97db7-0e14-4f7e-a883-38f7173f875f","lastUsedAt":"2026-12-04T18:04:11Z","name":"Test TV",""" +
    """"signedInAt":"2026-12-04T18:04:11Z"}}"""

private fun json(status: Int, body: String): MockResponse =
    MockResponse.Builder().code(status).addHeader("Content-Type", "application/json").body(body).build()
