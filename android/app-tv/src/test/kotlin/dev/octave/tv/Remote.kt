package dev.octave.tv

import android.view.KeyEvent
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import dev.octave.tv.sample.SamplePictures
import kotlin.coroutines.EmptyCoroutineContext

// A 1080p Android TV: 960x540 dp at xhdpi.
const val TV_1080P = "w960dp-h540dp-land-television-xhdpi-notouch-dpad"

// A TV is never in touch mode, where nothing clickable can take focus. Robolectric's window starts in it, so
// Octave is opened again once it is off.
internal fun AndroidComposeTestRule<*, MainActivity>.openWithRemote(scenario: ActivityScenario<MainActivity>) {
    drawPicturesInStep()
    InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
    scenario.recreate()
    waitForIdle()
}

// Pictures are decoded as they are asked for, so each frame a test reads is drawn alike, whatever the machine.
internal fun drawPicturesInStep() {
    SamplePictures.decodeContext = EmptyCoroutineContext
}

// One press of a remote key, sent to the window as Android sends it.
internal fun AndroidComposeTestRule<*, MainActivity>.press(key: Int) = pressTogether(key)

// Presses with nothing drawn between them, as from a quick thumb.
internal fun AndroidComposeTestRule<*, MainActivity>.pressTogether(vararg keys: Int) {
    waitForIdle()
    runOnUiThread {
        keys.forEach { key ->
            activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, key))
            activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, key))
        }
    }
    waitForIdle()
}
