package dev.octave.tv

import android.view.KeyEvent
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Renders to build/screenshots/ for a person to look at, at 1920x1080.
// shortcut: always records, so nothing is compared; commit references once the owner has approved the screen.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class HomeScreenshotTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun open() = compose.openWithRemote(compose.activityRule.scenario)

    @Test
    fun opening() = capture("home-opening")

    @Test
    fun recentlyAdded() {
        compose.press(KeyEvent.KEYCODE_DPAD_DOWN)
        capture("home-recently-added")
    }

    @Test
    @Config(fontScale = 1.15f)
    fun above() = capture("home-text-115")

    // The largest ordinary layout, on the taller row.
    @Test
    @Config(fontScale = 1.29f)
    fun justBelowLargeRecentlyAdded() {
        compose.press(KeyEvent.KEYCODE_DPAD_DOWN)
        repeat(4) { compose.press(KeyEvent.KEYCODE_DPAD_RIGHT) }
        capture("home-text-129-recently-added")
    }

    @Test
    @Config(fontScale = 1.3f)
    fun large() = capture("home-text-130")

    @Test
    @Config(fontScale = 2f)
    fun largest() = capture("home-text-200")

    @Test
    @Config(fontScale = 2f)
    fun largestRecentlyAdded() {
        compose.press(KeyEvent.KEYCODE_DPAD_DOWN)
        capture("home-text-200-recently-added")
    }

    @Test
    @Config(fontScale = 2f)
    fun largestAlongARow() {
        repeat(2) { compose.press(KeyEvent.KEYCODE_DPAD_RIGHT) }
        capture("home-text-200-third-card")
    }

    @Test
    fun alongARow() {
        repeat(4) { compose.press(KeyEvent.KEYCODE_DPAD_RIGHT) }
        compose.mainClock.advanceTimeBy(1_000)
        capture("home-fifth-card")
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        compose.onRoot().captureRoboImage(
            "build/screenshots/$name.png",
            roborazziOptions = RoborazziOptions(taskType = RoborazziTaskType.Record),
        )
    }
}
