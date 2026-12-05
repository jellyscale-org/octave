package dev.octave.session

import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Dns
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.net.InetAddress

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KeptSignInsTest : SignInFixture() {
    private val server = MockWebServer()

    @Before
    fun start() = server.start(InetAddress.getByName("127.0.0.1"), 0)

    @After
    fun stop() = server.close()

    @Test
    fun aSignInOutlastsTheAppAndStillSignsItsRequests() {
        val signIns = SignIns.opened(store)
        signIns.add(serverAddress(), SECRET, Dns.SYSTEM)
        server.enqueue(MockResponse.Builder().body("{}").build())

        val restored = SignIns.opened(openStore()).signedIn.value.single()
        restored.get("/api/v1/films")

        assertEquals("Bearer $SECRET", server.takeRequest().headers["Authorization"])
        assertTrue(ApprovalSignIn("Test TV", signIns).keepsSignIn)
        assertFalse(ApprovalSignIn("Test TV", SignIns()).keepsSignIn)
    }

    @Test
    fun signingOutForgetsOnlyThatSignInAfterARestart() {
        val signIns = SignIns.opened(store)
        val first = signIns.add(serverAddress(), "first-credential", Dns.SYSTEM)
        signIns.add(serverAddress(), "second-credential", Dns.SYSTEM)
        server.enqueue(MockResponse.Builder().code(204).build())

        first.signOut()

        assertEquals(listOf("second-credential"), openStore().load().map { it.credential })
    }

    @Test
    fun theLastSignOutLeavesNothingKept() {
        val signIns = SignIns.opened(store)
        val only = signIns.add(serverAddress(), SECRET, Dns.SYSTEM)
        server.close()

        only.signOut()

        assertFalse(file.exists())
        assertTrue(keys.held.isEmpty())
        assertTrue(SignIns.opened(openStore()).signedIn.value.isEmpty())
    }

    @Test
    fun aSignOutWhoseRestCannotBeKeptLeavesNoSignInReadable() {
        val signIns = SignIns.opened(store)
        val first = signIns.add(serverAddress(), "first-credential", Dns.SYSTEM)
        signIns.add(serverAddress(), "second-credential", Dns.SYSTEM)
        val old = file.readBytes()
        server.close()
        syncFails = true

        first.signOut()

        // A power cut may bring back the file from before the sign-out, without its key.
        file.writeBytes(old)
        assertTrue(openStore().load().isEmpty())
        assertEquals(1, signIns.signedIn.value.size)
    }

    @Test
    fun aSignInTheStoreCannotKeepLastsUntilTheAppEnds() {
        val signIns = SignIns.opened(store)
        keys.createFails = true

        signIns.add(serverAddress(), SECRET, Dns.SYSTEM)

        assertEquals(1, signIns.signedIn.value.size)
        assertTrue(SignIns.opened(openStore()).signedIn.value.isEmpty())
    }

    private fun serverAddress(): ServerAddress = address(server.url("/").toString())
}
