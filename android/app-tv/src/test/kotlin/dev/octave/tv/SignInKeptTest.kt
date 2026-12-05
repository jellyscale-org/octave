package dev.octave.tv

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import dev.octave.session.ParsedAddress
import dev.octave.session.ServerAddress
import dev.octave.tv.signin.RememberedServer
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlinx.coroutines.runBlocking

// A build that keeps the sign-in in the device's protected store never says it forgets it.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P, application = KeptSignInApp::class)
class SignInKeptTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun aRestartShowsNoNote() {
        runBlocking {
            val address = (ServerAddress.parse("https://media.example.com") as ParsedAddress.Ready).address
            RememberedServer.of(ApplicationProvider.getApplicationContext()).keep(address)
        }
        compose.openWithRemote(compose.activityRule.scenario)
        ApplicationProvider.getApplicationContext<KeptSignInApp>().signIn.send(waiting())
        compose.waitForIdle()

        assertEquals("New code", compose.focusedName())
        assertEquals(0, compose.onAllNodes(hasText("Approve this TV again")).fetchSemanticsNodes().size)
    }
}
