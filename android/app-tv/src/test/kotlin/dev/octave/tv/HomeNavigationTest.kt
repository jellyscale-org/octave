package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import dev.octave.tv.ui.theme.OctaveColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// What a viewer with a remote sees on Home, written from docs/design/screens/05-home.md.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class HomeNavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun open() = compose.openWithRemote(compose.activityRule.scenario)

    @Test
    fun opensOnTheFirstCardWithAVisibleRing() {
        assertFocused("Saltmarsh Radio")
        assertRingAroundFocus()
        assertPlateShows("Season 2, episode 4")
    }

    @Test
    fun eachRowKeepsItsPlaceAndStopsAtItsEnds() {
        // Far enough right that Continue watching scrolls.
        repeat(4) { compose.press(KEYCODE_DPAD_RIGHT) }
        assertFocused("Nine Winters North")
        compose.press(KEYCODE_DPAD_RIGHT)
        assertFocused("Nine Winters North")

        // A row is entered at its first card, not the nearest one.
        compose.press(KEYCODE_DPAD_DOWN)
        assertFocused("Velvet Interval")
        assertRingAroundFocus()
        compose.press(KEYCODE_DPAD_LEFT)
        assertFocused("Velvet Interval")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)

        compose.press(KEYCODE_DPAD_UP)
        assertFocused("Nine Winters North")
        assertRingAroundFocus()
        assertPlateShows("A retired mapmaker")
        compose.press(KEYCODE_DPAD_DOWN)
        assertFocused("Neon Allotment")
    }

    @Test
    fun upReachesTheCurrentTabAndDownReturns() {
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        assertFocused("Home")
        compose.press(KEYCODE_DPAD_DOWN)
        assertFocused("Marrow Point")
    }

    @Test
    fun choosingATabKeepsFocusThereAndChoosingHomeOpensItAfresh() {
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)
        assertFocused("Films")
        compose.press(KEYCODE_DPAD_DOWN)
        assertFocused("Films")

        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_CENTER)
        assertFocused("Saltmarsh Radio")
    }

    @Test
    fun backGoesToTheTopBarAndASecondBackLeaves() {
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_BACK)
        assertFocused("Home")
        // Scrolled back to the top: Continue watching sits under the plate again.
        compose.onNode(hasText("Continue watching")).assertIsDisplayed()
        assertFalse(compose.activity.isFinishing)

        compose.press(KEYCODE_BACK)
        assertTrue(compose.activity.isFinishing)
    }

    @Test
    @Config(fontScale = 2f)
    fun atLargeTextEachCardCarriesItsWholeWordsAndItsPlace() {
        assertFocused("Saltmarsh Radio")
        compose.onNode(hasText("1 of 5")).assertIsDisplayed()

        compose.press(KEYCODE_DPAD_RIGHT)

        assertFocused("Harbour of Small Lights")
        assertRingAroundFocus(LARGE_PICTURE_WIDTH)
        compose.onNode(hasText("2 of 5")).assertIsDisplayed()
        compose.onNode(hasText("Two ferry pilots", substring = true), true).assertIsDisplayed()
        compose.press(KEYCODE_DPAD_DOWN)
        assertFocused("Velvet Interval")
    }

    private fun assertFocused(text: String) {
        compose.onNode(hasText(text) and hasClickAction()).assertIsFocused()
    }

    // The plate follows once focus has rested, then crossfades.
    private fun assertPlateShows(words: String) {
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNode(hasText(words, substring = true) and hasAnyAncestor(hasTestTag("plate")), true)
            .assertIsDisplayed()
    }

    // The ring is drawn outside the focused card's picture, which starts at the card's top left corner:
    // 6 px out is the middle of the ring on the top and both sides. A large card is wider than its picture.
    private fun assertRingAroundFocus(pictureWidth: Int? = null) {
        val card = compose.onNode(isFocused()).fetchSemanticsNode().boundsInRoot
        val screen = compose.onRoot().captureToImage().asAndroidBitmap()
        val ring = OctaveColors.focusRing.toArgb()
        val right = pictureWidth?.let { card.left + it } ?: card.right
        val edges = listOf(
            card.left + 40 to card.top - RING_MIDDLE,
            card.left - RING_MIDDLE to card.top + 40,
            right + RING_MIDDLE to card.top + 40,
        )
        edges.forEach { (x, y) ->
            assertEquals("ring at $x, $y", ring, screen.getPixel(x.toInt(), y.toInt()))
        }
    }

    private companion object {
        const val RING_MIDDLE = 6
        const val LARGE_PICTURE_WIDTH = 448
    }
}
