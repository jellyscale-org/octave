package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Every control on a film's and a show's page reached with the remote, whole inside the safe area and ringed, at each
// text size the TV offers and at 200%: nothing is lost at large text.
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class PageTextSizeTest(private val textScale: Float) {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val large get() = textScale >= LARGE_TEXT

    @Before
    fun open() {
        RuntimeEnvironment.setFontScale(textScale)
        compose.openWithRemote(compose.activityRule.scenario)
        compose.setTheEvening()
    }

    @After
    fun restore() = restoreTheClock()

    @Test
    fun everyActionOnAFilmsPageIsReachedWhole() {
        compose.openNineWintersNorth(large)

        listOf("Resume from 1 hour 16 minutes", "Start over", "Subtitles and audio").forEachIndexed { index, action ->
            if (index > 0) compose.press(KEYCODE_DPAD_DOWN)
            assertFocusedWhole(action)
        }
        compose.press(KEYCODE_BACK)
        compose.assertFocused("Nine Winters North")
    }

    @Test
    fun everyControlOnAShowsPageIsReachedWhole() {
        compose.openSaltmarshRadio(large)

        assertFocusedWhole("Resume S2 E4")
        compose.press(KEYCODE_DPAD_DOWN)
        listOf("1 episode", "2 episodes", "3 episodes", "Stop after E4").forEachIndexed { index, control ->
            if (index > 0) compose.press(KEYCODE_DPAD_RIGHT)
            assertFocusedWhole(control)
        }
        // Left and Right go through Tonight in order, wherever it wraps; Down leaves it from its last line.
        repeat(3) { compose.press(KEYCODE_DPAD_LEFT) }
        assertFocusedWhole("1 episode")
        val stopAfterTop = compose.card("Stop after E4").fetchSemanticsNode().boundsInRoot.top
        val wrapped = stopAfterTop >= compose.focusedBounds().bottom
        compose.press(KEYCODE_DPAD_DOWN)
        if (wrapped) {
            assertFocusedWhole("Stop after E4")
            compose.press(KEYCODE_DPAD_DOWN)
        }
        assertFocusedWhole("Season 2")
        compose.press(KEYCODE_DPAD_RIGHT)
        assertFocusedWhole("Season 3")
        repeat(2) { compose.press(KEYCODE_DPAD_LEFT) }
        assertFocusedWhole("Season 1")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_DOWN)
        val rows = listOf("4, The Night Ferry", "5, Interference", "6, Last Request", "7, Low Pressure")
        rows.forEachIndexed { index, row ->
            if (index > 0) compose.press(KEYCODE_DPAD_DOWN)
            assertFocusedWhole(row)
        }
        repeat(3) { compose.press(KEYCODE_DPAD_UP) }
        assertFocusedWhole("4, The Night Ferry")
        compose.press(KEYCODE_BACK)
        assertFocusedWhole("Season 2")
        compose.press(KEYCODE_DPAD_UP)
        assertFocusedWhole("1 episode")
    }

    private fun assertFocusedWhole(name: String) {
        compose.assertFocused(name)
        compose.assertFocusedInsideTheSafeArea("$name at ${textScale * 100}%")
        compose.assertRingAroundControl()
    }

    companion object {
        private const val LARGE_TEXT = 1.3f

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "text at {0}")
        fun textScales() = listOf(1.15f, 1.29f, 1.3f, 2f)
    }
}
