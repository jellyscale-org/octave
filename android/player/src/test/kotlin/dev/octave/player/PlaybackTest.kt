package dev.octave.player

import android.net.Uri
import android.os.Looper
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Authenticator
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLog
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Duration

private const val SECRET = "canary-5f3a9c"
private const val WAV_PCM = 1
private const val WAV_A_LAW = 6

// Sound only: Robolectric has no video decoder, and raw PCM needs none.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlaybackTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val server = MockWebServer()
    private val elsewhere = MockWebServer()
    private val seen = mutableListOf<PlayerState>()
    private lateinit var player: VideoPlayer

    // A careless app client: it follows redirects, answers challenges and holds a cookie.
    private val client = OkHttpClient.Builder()
        .followRedirects(true)
        .authenticator(Authenticator { _, response -> response.request.newBuilder().header("Authorization", "Bearer x").build() })
        .cookieJar(object : CookieJar {
            override fun loadForRequest(url: HttpUrl) = listOf(Cookie.Builder().name("session").value("x").domain(url.host).build())

            override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) = Unit
        })
        .build()

    @Before
    fun start() {
        server.start()
        elsewhere.start()
        player = VideoPlayer(RuntimeEnvironment.getApplication(), client)
        player.setListener { seen += it }
    }

    @After
    fun stop() {
        player.release()
        server.close()
        elsewhere.close()
    }

    @Test
    fun playsAnOriginalFileFromTheStartPositionToItsEnd() {
        // Twice: the file is read again to start part way in.
        repeat(2) { server.enqueue(file(wav(seconds = 3))) }

        player.load(Media(link("/film.wav"), startPositionMs = 2_000))
        waitUntil { player.state.phase == PlayerPhase.ENDED }

        val ready = seen.first { it.phase == PlayerPhase.READY }
        assertEquals(3_000L, ready.durationMs)
        assertTrue(ready.playWhenReady)
        assertNull(ready.pictureAspectRatio)
        assertTrue(player.positionMs() >= 2_000)
        assertNull(server.takeRequest().headers["Cookie"])
    }

    @Test
    fun pausesSeeksAndResumesALocalFile() {
        val local = folder.newFile("film.wav")
        local.writeBytes(wav(seconds = 10))

        player.load(Media(Uri.fromFile(local).toString()))
        player.pause()
        waitUntil { player.state.phase == PlayerPhase.READY }
        player.seekTo(4_000)
        waitUntil { player.state.phase == PlayerPhase.READY }
        assertFalse(player.state.playWhenReady)
        assertEquals(4_000L, player.positionMs())

        player.play()
        waitUntil { player.positionMs() > 4_000 }
    }

    @Test
    fun followsNoRedirectAndDoesNotAskAgain() {
        elsewhere.enqueue(file(wav(seconds = 1)))
        server.enqueue(MockResponse.Builder().code(302).addHeader("Location", elsewhere.url("/film.wav").toString()).build())

        player.load(Media(link("/film.wav")))
        waitUntil { player.state.phase == PlayerPhase.FAILED }

        assertEquals(PlayerFailure.SOURCE, player.state.failure)
        assertEquals(1, server.requestCount)
        assertEquals(0, elsewhere.requestCount)
    }

    @Test
    fun answersNoAuthenticationChallenge() {
        server.enqueue(MockResponse.Builder().code(401).addHeader("WWW-Authenticate", "Bearer").build())

        player.load(Media(link("/film.wav")))
        waitUntil { player.state.phase == PlayerPhase.FAILED }

        assertEquals(PlayerFailure.SOURCE, player.state.failure)
        assertEquals(1, server.requestCount)
    }

    @Test
    fun aNewLoadDropsTheLastEndOrFailureAtOnce() {
        server.enqueue(file(wav(seconds = 1)))
        server.enqueue(file(wav(seconds = 1)))
        player.load(Media(link("/film.wav")))
        waitUntil { player.state.phase == PlayerPhase.ENDED }

        player.load(Media("rtmp://example.invalid/film"))
        assertEquals(PlayerPhase.FAILED, player.state.phase)

        player.load(Media(link("/film.wav")))
        assertEquals(PlayerPhase.BUFFERING, player.state.phase)
        assertNull(player.state.failure)
        assertEquals(player.state, seen.last())

        waitUntil { player.state.phase == PlayerPhase.ENDED }
        player.load(Media(link("/film.wav")))
        assertEquals(PlayerPhase.BUFFERING, player.state.phase)
    }

    @Test
    fun reportsSoundTheDeviceCannotDecode() {
        server.enqueue(file(wav(seconds = 1, format = WAV_A_LAW)))

        player.load(Media(link("/film.wav")))
        waitUntil { player.state.phase == PlayerPhase.FAILED }

        assertEquals(PlayerFailure.DECODER_UNAVAILABLE, player.state.failure)
        assertFalse(player.state.playWhenReady)
    }

    @Test
    fun aFailureKeepsTheLinkOutOfTheLogAndTheNextLoadPlays() {
        server.enqueue(file(ByteArray(4_096) { 7 }))
        server.enqueue(file(wav(seconds = 1)))

        player.load(Media(link("/broken.wav")))
        waitUntil { player.state.phase == PlayerPhase.FAILED }
        assertEquals(PlayerFailure.MALFORMED_MEDIA, player.state.failure)

        player.load(Media(link("/film.wav")))
        waitUntil { player.state.phase == PlayerPhase.ENDED }
        assertNull(player.state.failure)

        val logged = ShadowLog.getLogs().joinToString("\n") { "${it.tag} ${it.msg} ${it.throwable?.stackTraceToString()}" }
        assertFalse(logged.contains(SECRET))
        assertFalse(Media(link("/film.wav")).toString().contains(SECRET))
    }

    @Test
    fun anUnreachableServerIsANetworkFailure() {
        val unreachable = link("/film.wav")
        server.close()

        player.load(Media(unreachable))
        waitUntil { player.state.phase == PlayerPhase.FAILED }

        assertEquals(PlayerFailure.NETWORK, player.state.failure)
    }

    @Test
    fun refusesAnyOtherKindOfLink() {
        player.load(Media("rtmp://example.invalid/$SECRET"))

        assertEquals(PlayerFailure.UNSUPPORTED, player.state.failure)
        assertEquals(PlayerPhase.FAILED, seen.last().phase)
    }

    private fun link(path: String) = server.url("$path?key=$SECRET").toString()

    private fun file(bytes: ByteArray) = MockResponse.Builder().body(Buffer().write(bytes)).build()

    // The player reports on the main looper, whose clock moves only when the test moves it.
    private fun waitUntil(condition: () -> Boolean) {
        val deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos()
        while (!condition()) {
            assertTrue("timed out in ${player.state}", System.nanoTime() < deadline)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(10))
            Thread.sleep(1)
        }
    }

    // Silence, 8 kHz mono: 16-bit for PCM, 8-bit for A-law.
    private fun wav(seconds: Int, format: Int = WAV_PCM): ByteArray {
        val rate = 8_000
        val frameBytes = if (format == WAV_PCM) 2 else 1
        val dataBytes = seconds * rate * frameBytes
        return ByteBuffer.allocate(44 + dataBytes).order(ByteOrder.LITTLE_ENDIAN)
            .put("RIFF".toByteArray()).putInt(36 + dataBytes).put("WAVE".toByteArray())
            .put("fmt ".toByteArray()).putInt(16)
            .putShort(format.toShort()).putShort(1).putInt(rate).putInt(rate * frameBytes)
            .putShort(frameBytes.toShort()).putShort((8 * frameBytes).toShort())
            .put("data".toByteArray()).putInt(dataBytes)
            .array()
    }
}
