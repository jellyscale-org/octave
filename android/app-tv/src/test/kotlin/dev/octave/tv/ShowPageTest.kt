package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// A show's page with the remote, written from the TV supplement's show page B (browse.md, SP1 to SP13) and screen 03,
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

    @Test
    fun aShowUnderWayOpensOnTheEpisodeItResumes() {
        compose.openSaltmarshRadio()

        assertEquals("Resume episode 4, 22 minutes left, ends at 22:02", compose.focusedName())
        compose.assertRingAroundControl()
        compose.onAllNodes(hasText("22 min left, ends at 22:02")).onFirst().assertIsDisplayed()
        compose.card("Season 2").assertIsSelected()
        compose.onNode(hasText("7 episodes")).assertIsDisplayed()
    }

    // Stop after is one choice, Off as the page opens. Its menu opens over the list; a count shows when it ends on
    // the row, and the episode it stops after says so.
    @Test
    fun stopAfterShowsTheFinishTimeOfThePick() {
        compose.openSaltmarshRadio()
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Stop after, Off, Plays on", compose.focusedName())
        compose.assertRingAroundControl()
        val row = compose.focusedBounds()

        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("Off, Plays on, one episode after another", compose.focusedName())
        assertTrue(compose.focusedBounds().left > row.right)
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("1 episode, ends at 22:02, Stops after episode 4", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("2 episodes, ends at 22:56, Stops after episode 5", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("3 episodes, ends at 23:47, Stops after episode 6", compose.focusedName())
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_CENTER)

        assertEquals("Stop after, 2 episodes, Ends at 22:56", compose.focusedName())
        compose.onNode(hasText("Ends at 22:56")).assertIsDisplayed()
        compose.onNode(hasContentDescription("5, Interference, 54 min, Stops after this one", substring = true))
            .assertExists()
        compose.press(KEYCODE_DPAD_CENTER)
        compose.press(KEYCODE_BACK)
        assertEquals("Stop after, 2 episodes, Ends at 22:56", compose.focusedName())
    }

    // Up and Down run along the left column; Right from any of it enters the list at the viewer's place, and Left
    // from the list returns to the control left. A row's More is one Right further.
    @Test
    fun theColumnAndTheListBesideIt() {
        compose.openSaltmarshRadio()

        compose.press(KEYCODE_DPAD_UP)
        assertEquals("More", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(3) { compose.press(KEYCODE_DPAD_DOWN) }
        assertEquals("Subtitles, Off", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Subtitles, Off", compose.focusedName())

        compose.press(KEYCODE_DPAD_RIGHT)
        assertTrue(compose.focusedName().startsWith("4, The Night Ferry, 22 minutes left, ends at 22:02, you stopped"))
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("More, The Night Ferry", compose.focusedName())
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("More, The Night Ferry", compose.focusedName())
        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_LEFT)
        assertEquals("Subtitles, Off", compose.focusedName())
    }

    // Up from the first row reaches the seasons; along them, the show's More ends the line and Left from the first
    // season returns to the column; Down from the seasons enters the list.
    @Test
    fun theSeasonsLineEndsWithTheShowsMore() {
        compose.openSaltmarshRadio()
        compose.press(KEYCODE_DPAD_RIGHT)
        repeat(3) { compose.press(KEYCODE_DPAD_UP) }
        compose.assertFocused("1, Back on Air")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Season 2")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Season 2")

        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("More", compose.focusedName())
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("More", compose.focusedName())
        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("Season 3")
        repeat(3) { compose.press(KEYCODE_DPAD_LEFT) }
        assertEquals("Resume episode 4, 22 minutes left, ends at 22:02", compose.focusedName())
    }

    // Down reaches the list at the viewer's place; Back steps out a part at a time.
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
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("4, The Night Ferry")
        compose.press(KEYCODE_DPAD_RIGHT)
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

    // On the seasons Left and Right move at once and the list follows once focus rests. With another season listed,
    // the action names its season.
    @Test
    fun movingAlongTheSeasonsChangesTheListOnceFocusRests() {
        compose.openSaltmarshRadio()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_BACK)

        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Season 3")
        compose.mainClock.advanceTimeBy(DWELL)
        compose.card("Season 3").assertIsSelected()
        compose.onNode(hasText("2 episodes")).assertIsDisplayed()
        compose.onNode(hasText("Resume season 2, episode 4")).assertIsDisplayed()

        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("1, New Frequency")
        compose.onNode(hasText("New, 55 min")).assertIsDisplayed()
    }

    @Test
    fun downStraightAfterMovingAlongTheSeasonsEntersTheNewOne() {
        compose.openSaltmarshRadio()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_BACK)

        compose.pressTogether(KEYCODE_DPAD_LEFT, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN)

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
        assertEquals("Audio, English 5.1, original", compose.focusedName())
        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER)
        assertEquals("Audio, English stereo", compose.focusedName())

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

        assertEquals("Play episode 1", compose.focusedName())
        compose.onNode(hasText("44 min, ends at 22:24")).assertIsDisplayed()
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("1, Episode 1, 44 min", compose.focusedName())
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Season 2")
    }

    // With more than five seasons a Season button opens their list, on the season listed.
    @Test
    fun aShowWithManySeasonsListsThemInASheet() {
        compose.openShows()
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Orrery Lane")
        compose.press(KEYCODE_DPAD_CENTER)

        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Season 1, 7 seasons")
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("Season 1, 6 episodes")
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused("Season 2, 7 seasons")
        compose.press(KEYCODE_DPAD_CENTER)
        compose.press(KEYCODE_BACK)
        compose.assertFocused("Season 2, 7 seasons")
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("1, Episode 1, 47 min", compose.focusedName())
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

    // At large text the picture gives way and the page is one column: Down from Subtitles reaches the seasons, and
    // once focus is in the list the column scrolls away, the seasons staying above it.
    @Test
    @Config(fontScale = 2f)
    fun atTheLargestTextTheColumnScrollsAwayInTheList() {
        compose.openSaltmarshRadio(large = true)
        compose.onNode(hasText("Saltmarsh Radio")).assertIsDisplayed()

        repeat(4) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("Season 2")
        compose.assertFocusedInsideTheSafeArea("the seasons")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("Season 2")
        compose.press(KEYCODE_DPAD_UP)
        assertEquals("Subtitles, Off", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)

        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("4, The Night Ferry")
        compose.onNode(hasText("Saltmarsh Radio")).assertIsNotDisplayed()
        compose.card("Season 2").assertIsDisplayed()
        compose.assertFocusedInsideTheSafeArea("the place")
        compose.onNode(hasText(NIGHT_FERRY_NOTE)).assertIsDisplayed()
        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("4, The Night Ferry")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("3, The Lighthouse Keeper")
        compose.assertFocusedInsideTheSafeArea("the third episode")

        compose.press(KEYCODE_BACK)
        compose.assertFocused("Season 2")
        compose.assertFocusedInsideTheSafeArea("the seasons")
    }

    private companion object {
        // The dwell, and a little more.
        const val DWELL = 300L
        const val NIGHT_FERRY_NOTE =
            "The night ferry hasn’t run in twenty years. Tonight someone is waiting for it on the slipway."
        const val NOTE_ENDING = "starts receiving calls from someone who should not be alive."
    }
}
