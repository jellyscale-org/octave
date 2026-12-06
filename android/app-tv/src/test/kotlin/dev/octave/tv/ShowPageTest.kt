package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.text.TextLayoutResult
import org.junit.After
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

// A show's page with the remote, written from the TV supplement's show page (browse.md, SP1 to SP13) and screen 03,
// on the evening the Finish by tests are set in: 21:40. The viewer is 22 minutes from the end of Season 2's fourth
// episode; the fifth runs 54 minutes and the sixth 51.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class ShowPageTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun open() {
        compose.openWithRemote(compose.activityRule.scenario)
        compose.setTheEvening()
    }

    @After
    fun restore() = restoreTheClock()

    // The seasons at the right each say their state: watched, how many episodes, or how many are new.
    @Test
    fun aShowUnderWayOpensOnTheEpisodeItResumes() {
        compose.openSaltmarshRadio()

        assertEquals(RESUME, compose.focusedName())
        compose.assertRingAroundControl()
        compose.onAllNodes(hasText("22 min left, ends at 22:02")).onFirst().assertIsDisplayed()
        compose.card("Season 2").assertIsSelected()
        compose.card("Season 1, Watched").assertIsDisplayed()
        compose.card("Season 2, 7 episodes").assertIsDisplayed()
        compose.card("Season 3, 2 new").assertIsDisplayed()
    }

    // Up and Down run along the details; Right from any of them enters the episodes at the viewer's place, and Left
    // from an episode returns to the control left.
    @Test
    fun theDetailsAndTheEpisodesBesideThem() {
        compose.openSaltmarshRadio()

        compose.press(KEYCODE_DPAD_UP)
        assertEquals("More", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        listOf("Audio, English 5.1, original", "Subtitles, Off", "Quality, Automatic").forEach { row ->
            compose.press(KEYCODE_DPAD_DOWN)
            assertEquals(row, compose.focusedName())
        }
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Quality, Automatic", compose.focusedName())

        compose.press(KEYCODE_DPAD_RIGHT)
        assertTrue(compose.focusedName().startsWith("4, The Night Ferry, 22 minutes left, ends at 22:02, you stopped"))
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_LEFT)
        assertEquals("Quality, Automatic", compose.focusedName())
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("4, The Night Ferry")
    }

    // Right from an episode reaches the open season; Down moves along the seasons and the episodes follow once focus
    // rests, the action then naming its season; Left enters the season focused at its first episode (3 presses from
    // episode 6). From the seasons, Left into the open one returns to the viewer's place.
    @Test
    fun theSeasonsAtTheRight() {
        compose.openSaltmarshRadio()
        compose.press(KEYCODE_DPAD_RIGHT)
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("6, Last Request")

        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Season 2")
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Season 2")
        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("4, The Night Ferry")

        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Season 3")
        compose.mainClock.advanceTimeBy(DWELL)
        compose.card("Season 3").assertIsSelected()
        compose.onNode(hasText("Resume season 2, episode 4")).assertIsDisplayed()
        compose.onNode(hasText("New, 55 min")).assertIsDisplayed()
        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("1, New Frequency")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("1, New Frequency")
    }

    // The show's More would hold only Remove from Continue watching, which the server can't carry out yet, so it
    // doesn't show: Down from the last season does nothing.
    @Test
    fun noShowsMoreWhileItWouldHoldNothing() {
        compose.openSaltmarshRadio()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)
        repeat(3) { compose.press(KEYCODE_DPAD_DOWN) }

        compose.assertFocused("Season 3")
        compose.onNode(hasContentDescription("More")).assertDoesNotExist()
    }

    // Back from an episode reaches the open season; Back from the seasons leaves the page.
    @Test
    fun backStepsOutAPartAtATime() {
        compose.openSaltmarshRadio()
        compose.press(KEYCODE_DPAD_RIGHT)
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("6, Last Request")
        compose.assertRingAroundControl()
        compose.assertFocusedInsideTheSafeArea("the sixth episode")

        compose.press(KEYCODE_BACK)
        compose.assertFocused("Season 2")
        compose.press(KEYCODE_BACK)
        compose.assertFocused("Saltmarsh Radio")
        compose.assertFocusedCaption()
    }

    // The list keeps the row after the focused one in view; at the last row Down does nothing.
    @Test
    fun heldDownStopsAtTheLastEpisodeInView() {
        compose.openSaltmarshRadio()
        compose.press(KEYCODE_DPAD_RIGHT)

        compose.pressTogether(*IntArray(8) { KEYCODE_DPAD_DOWN })

        compose.assertFocused("7, Low Pressure")
        compose.assertRingAroundControl()
        compose.assertFocusedInsideTheSafeArea("the last episode")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("6, Last Request")
        compose.assertFocusedInsideTheSafeArea("the sixth episode")
    }

    // Right and Down straight after one another enter the season focused once it is listed.
    @Test
    fun leftStraightAfterMovingAlongTheSeasonsEntersTheNewOne() {
        compose.openSaltmarshRadio()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)

        compose.pressTogether(KEYCODE_DPAD_UP, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_DOWN)

        compose.assertFocused("2, The Shipping Forecast")
        compose.card("Season 1").assertIsSelected()
    }

    // Presses that arrive before the page is drawn act on the page, and those before the screen left is back act
    // there.
    @Test
    fun quickPressesActInTheOrderTheyArrive() {
        compose.openShows()
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        repeat(4) { compose.press(KEYCODE_DPAD_RIGHT) }

        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN)
        assertEquals("Subtitles, Off", compose.focusedName())
        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER)
        assertEquals("Subtitles, English", compose.focusedName())

        compose.pressTogether(KEYCODE_BACK, KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Signal Fires")
        compose.assertFocusedCaption()

        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_BACK, KEYCODE_DPAD_LEFT)
        compose.assertFocused("Saltmarsh Radio")
    }

    // A show not started plays its first episode; its episodes are known by number alone, and it isn't on Continue
    // watching, so it has no More of its own.
    @Test
    fun aShowNotStartedPlaysItsFirstEpisode() {
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(8) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("The Understudies")
        compose.press(KEYCODE_DPAD_CENTER)

        assertEquals("Play episode 1, Ends at 22:24", compose.focusedName())
        compose.onNode(hasText("Ends at 22:24")).assertIsDisplayed()
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("1, Episode 1, 44 min", compose.focusedName())
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Season 1")
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("Season 2")
    }

    // Seven seasons all sit at the right; the last is reached whole inside the safe area.
    @Test
    fun aShowWithManySeasonsListsThemAll() {
        compose.openShows()
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Orrery Lane")
        compose.press(KEYCODE_DPAD_CENTER)

        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Season 1, 6 episodes")
        repeat(6) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("Season 7")
        compose.assertRingAroundControl()
        compose.assertFocusedInsideTheSafeArea("the seventh season")
        compose.press(KEYCODE_DPAD_LEFT)
        assertEquals("1, Episode 1, 47 min", compose.focusedName())
        compose.card("Season 7").assertIsSelected()
    }

    // The note's More opens the whole note in a side sheet; Back returns to More.
    @Test
    fun theNotesMoreOpensTheWholeNote() {
        compose.openSaltmarshRadio()
        compose.press(KEYCODE_DPAD_UP)

        compose.press(KEYCODE_DPAD_CENTER)
        assertTrue(compose.focusedName().startsWith("A late-night presenter"))
        compose.onAllNodes(hasText(NOTE_ENDING, substring = true)).onLast().assertIsDisplayed()
        compose.press(KEYCODE_DPAD_LEFT)
        assertTrue(compose.focusedName().startsWith("A late-night presenter"))
        compose.press(KEYCODE_BACK)
        assertEquals("More", compose.focusedName())
    }

    // At large text the picture gives way and the page is one column: Down from Quality reaches the episodes at the
    // viewer's place; once focus is in them the details scroll away, the seasons staying at their right.
    @Test
    @Config(fontScale = 2f)
    fun atTheLargestTextTheDetailsScrollAwayInTheList() {
        compose.openSaltmarshRadio(large = true)
        compose.onNode(hasText("Saltmarsh Radio")).assertIsDisplayed()

        repeat(4) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("4, The Night Ferry")
        compose.onNode(hasText("Saltmarsh Radio")).assertIsNotDisplayed()
        compose.card("Season 2").assertIsDisplayed()
        compose.assertFocusedInsideTheSafeArea("the place")
        compose.onNode(hasText(NIGHT_FERRY_NOTE)).assertIsDisplayed()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Season 2")
        compose.assertFocusedInsideTheSafeArea("the seasons")
        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("3, The Lighthouse Keeper")
        compose.assertFocusedInsideTheSafeArea("the third episode")

        compose.press(KEYCODE_DPAD_LEFT)
        assertEquals("Quality, Automatic", compose.focusedName())
        compose.assertFocusedInsideTheSafeArea("Quality")
    }

    // At the largest text the action, naming its season while another is open, wraps inside the play button rather
    // than being cut, and the button stays whole inside the safe area.
    @Test
    @Config(fontScale = 2f)
    fun atTheLargestTextALongActionIsNeverCut() {
        compose.openSaltmarshRadio(large = true)
        repeat(4) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Season 3")
        compose.mainClock.advanceTimeBy(DWELL)
        repeat(2) { compose.press(KEYCODE_DPAD_LEFT) }
        assertEquals("Quality, Automatic", compose.focusedName())

        repeat(3) { compose.press(KEYCODE_DPAD_UP) }
        compose.mainClock.advanceTimeBy(SETTLE)

        assertEquals("Resume season 2, episode 4, 22 minutes left, ends at 22:02", compose.focusedName())
        compose.assertFocusedInsideTheSafeArea("Resume")
        compose.assertRingAroundControl()
        val button = compose.focusedBounds()
        listOf("Resume season 2, episode 4", "22 min left, ends at 22:02").forEach { words ->
            val node = compose.onNode(hasText(words), useUnmergedTree = true).fetchSemanticsNode()
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            val layout = layouts.single()
            assertFalse("$words is cut short", layout.isLineEllipsized(layout.lineCount - 1))
            assertFalse("$words is cut at its foot", layout.didOverflowHeight)
            assertTrue("$words is inside the button", button.contains(node.boundsInRoot.topLeft))
            assertTrue("$words is inside the button", button.contains(node.boundsInRoot.bottomRight - Offset(1f, 1f)))
        }
    }

    private companion object {
        const val RESUME = "Resume episode 4, 22 minutes left, ends at 22:02"

        // The dwell, and a little more.
        const val DWELL = 300L
        const val SETTLE = 1_000L
        const val NIGHT_FERRY_NOTE =
            "The night ferry hasn’t run in twenty years. Tonight someone is waiting for it on the slipway."
        const val NOTE_ENDING = "starts receiving calls from someone who should not be alive."
    }
}
