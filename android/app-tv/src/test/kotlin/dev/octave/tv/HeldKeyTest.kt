package dev.octave.tv

import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

private const val CARDS = 40
private const val PRESSES = 25

// The most the row moves in one frame, measured frame by frame. Holding a key must do no worse. At default text
// these are what Compose's own bring-into-view scrolling did; where one card fills the row, that left the focused
// card off screen, so they are what keeping it in sight takes.
data class Smoothness(
    val everyMillis: Int,
    val textScale: Float,
    val stride: Int,
    val largestStep: Int,
) {
    override fun toString() = "a repeat every $everyMillis ms, text at $textScale"
}

// Left or Right held on a long row of Home.
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class HeldKeyTest(private val smooth: Smoothness) {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun aHeldKeyGlidesAlongALongRow() {
        RuntimeEnvironment.setFontScale(smooth.textScale)
        val home = longRowHome(CARDS)
        compose.showToRemote(compose.activityRule.scenario, home)

        val right = compose.hold(home, KEYCODE_DPAD_RIGHT, PRESSES, smooth.everyMillis, smooth.stride)
        assertGlides("right", right, card = PRESSES)
        val left = compose.hold(home, KEYCODE_DPAD_LEFT, PRESSES, smooth.everyMillis, smooth.stride)
        assertGlides("left", left, card = 0)
    }

    private fun assertGlides(way: String, frames: List<Frame>, card: Int) {
        val steps = frames.zipWithNext { before, after -> abs(after.scroll - before.scroll) }
        val largest = steps.max()
        assertTrue("$way moved $largest px in a frame", largest <= smooth.largestStep)
        // Never so little of the focused card that its ring does not show.
        val outOfSight = frames.count { it.visible < RING_REACH }
        assertEquals("$way frames with focus out of sight", 0, outOfSight)

        // From the first frame that scrolls to the last while the key is held, the row never stands still.
        val held = steps.take(frames.count { it.held } - 1)
        val scrolling = held.drop(held.indexOfFirst { it > 0 })
        assertEquals("$way stood still while the key was held: $held", 0, scrolling.count { it == 0 })

        val last = frames.last()
        assertEquals("$way ended on another card", card, last.card)
        assertTrue("$way ended with the card cut: $last", last.visible >= smooth.stride - GUTTER)
    }

    companion object {
        private const val GUTTER = 32
        private const val RING_REACH = 8
        private const val POSTER_STRIDE = 248

        // One large card and its gutter.
        private const val LARGE_STRIDE = 1760

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun measured(): List<Smoothness> = listOf(
            Smoothness(50, 1f, POSTER_STRIDE, largestStep = 90),
            Smoothness(83, 1f, POSTER_STRIDE, largestStep = 68),
            Smoothness(100, 1f, POSTER_STRIDE, largestStep = 63),
            Smoothness(50, 2f, LARGE_STRIDE, largestStep = 1085),
            Smoothness(100, 2f, LARGE_STRIDE, largestStep = 549),
        )
    }
}
