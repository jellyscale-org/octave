package dev.octave.tv

import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Home at large text, from 130%, with a remote: each card is the plate for its title.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class HomeLargeTextTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun open() = compose.openWithRemote(compose.activityRule.scenario)

    // The next card peeks with its picture alone: its words start past the screen's edge.
    @Test
    @Config(fontScale = 1.3f)
    fun atLargeTextTheCardPeekingAtTheRightShowsNoWords() {
        val peeking = compose.card("Nine Winters North").fetchSemanticsNode().boundsInRoot
        assertEquals(SCREEN_WIDTH, peeking.right, 0f)

        val words = compose.onNode(hasTestTag("card-title") and hasAnyAncestor(control("Nine Winters North")), true)
        assertTrue("its words are on screen", words.fetchSemanticsNode().positionInRoot.x >= SCREEN_WIDTH)
    }

    @Test
    @Config(fontScale = 1.29f)
    fun justBelowLargeTextKeepsThePlate() {
        compose.onNode(hasTestTag("plate")).assertExists()
        compose.onNode(hasText("1 of 6")).assertDoesNotExist()
    }

    @Test
    @Config(fontScale = 1.3f)
    fun largeTextStartsAt130Percent() {
        compose.onNode(hasTestTag("plate")).assertDoesNotExist()
        compose.onNode(hasText("1 of 6")).assertIsDisplayed()
    }

    @Test
    @Config(fontScale = 2f)
    fun atLargeTextEachCardCarriesItsWholeWordsAndItsPlace() {
        compose.assertFocused("Saltmarsh Radio")
        compose.onNode(hasText("1 of 6")).assertIsDisplayed()

        compose.press(KEYCODE_DPAD_RIGHT)

        compose.assertFocused("Nine Winters North")
        compose.assertRingAroundFocus(LARGE_PICTURE_WIDTH)
        compose.onNode(hasText("2 of 6")).assertIsDisplayed()
        val screen = compose.screen()
        screen.assertWords(compose.focusedArea("card-title"))
        screen.assertWords(compose.focusedArea("card-facts"))
        // The row below shows its pictures only.
        assertShowsPictureAlone("The Long Quiet")

        // Entering it, its focused card becomes the plate for its title, with its words beside its picture.
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("The Long Quiet")
        compose.assertRingAroundFocus(LARGE_PICTURE_WIDTH)
        compose.onNode(hasText("1 of 17")).assertIsDisplayed()
        compose.screen().assertWords(compose.focusedArea("card-title"))
        // The row above has scrolled away.
        compose.card("Saltmarsh Radio").assertIsNotDisplayed()

        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Nine Winters North")
        compose.assertRingAroundFocus(LARGE_PICTURE_WIDTH)
    }

    private fun assertShowsPictureAlone(title: String) {
        compose.card(title).assertIsDisplayed()
        val words = hasTestTag("card-title") and hasAnyAncestor(control(title))
        compose.onNode(words, useUnmergedTree = true).assertDoesNotExist()
        compose.onNode(hasTestTag("card-caption") and hasAnyAncestor(control(title)), true).assertDoesNotExist()
    }

    private companion object {
        const val LARGE_PICTURE_WIDTH = 448
        const val SCREEN_WIDTH = 1920f
    }
}
