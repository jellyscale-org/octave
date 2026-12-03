package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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

// A show's page with the remote, written from docs/design/screens/03-seasons-and-episodes.md and the TV
// supplement's Tonight, on the evening the Finish by tests are set in: 21:40. The viewer is 22 minutes from the end of
// Season 2's fourth episode.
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

        compose.assertFocused("Resume S2 E4")
        compose.assertRingAroundControl()
        compose.onNode(hasText("22 min left")).assertIsDisplayed()
        compose.onNode(hasText("E4, finished by 22:02")).assertIsDisplayed()
        compose.card("Season 2").assertIsSelected()
        compose.onNode(hasText("7 episodes")).assertIsDisplayed()
    }

    // Choosing how many episodes says which and when they finish, and Stop after names the last; neither moves focus.
    @Test
    fun tonightChoosesEpisodesAndStopAfterNamesTheLast() {
        compose.openSaltmarshRadio()

        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("1 episode")
        compose.card("1 episode").assertIsSelected()
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused("2 episodes")
        compose.card("2 episodes").assertIsSelected()
        compose.onNode(hasText("E4 and E5, finished by 22:56")).assertIsDisplayed()

        repeat(2) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Stop after E5")
        compose.card("Stop after E5").assertIsOff()
        compose.press(KEYCODE_DPAD_CENTER)
        compose.card("Stop after E5").assertIsOn()
        compose.assertFocused("Stop after E5")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Stop after E5")
        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("3 episodes")

        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Resume S2 E4")
    }

    // Down reaches the seasons, then the list at the viewer's place; Back steps out a part at a time.
    @Test
    fun downEntersTheListAtThePlaceAndBackStepsOut() {
        compose.openSaltmarshRadio()

        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("Season 2")
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("4, The Night Ferry")
        assertEquals(
            "4, The Night Ferry, 22 minutes left, ends at 22:02, you stopped here",
            compose.focusedName(),
        )
        compose.assertRingAroundControl()
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("6, Last Request")
        compose.assertRingAroundControl()
        compose.assertFocusedInsideTheSafeArea("the sixth episode")

        compose.press(KEYCODE_BACK)
        compose.assertFocused("Season 2")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("1 episode")
        compose.press(KEYCODE_BACK)
        compose.assertFocused("Saltmarsh Radio")
        compose.assertFocusedCaption()
    }

    // The list keeps the row after the focused one in view; at the last row Down does nothing.
    @Test
    fun heldDownStopsAtTheLastEpisodeInView() {
        compose.openSaltmarshRadio()
        repeat(3) { compose.press(KEYCODE_DPAD_DOWN) }

        compose.pressTogether(*IntArray(8) { KEYCODE_DPAD_DOWN })

        compose.assertFocused("7, Low Pressure")
        compose.assertRingAroundControl()
        compose.assertFocusedInsideTheSafeArea("the last episode")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("6, Last Request")
        compose.assertFocusedInsideTheSafeArea("the sixth episode")
    }

    // On the seasons Left and Right move at once and the list follows once focus rests; Down before then enters the
    // new season at once.
    @Test
    fun movingAlongTheSeasonsChangesTheListOnceFocusRests() {
        compose.openSaltmarshRadio()
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }

        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Season 3")
        compose.mainClock.advanceTimeBy(DWELL)
        compose.card("Season 3").assertIsSelected()
        compose.onNode(hasText("2 episodes")).assertIsDisplayed()

        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("1, New Frequency")
        compose.onNode(hasText("New, 55 min")).assertIsDisplayed()
    }

    @Test
    fun downStraightAfterMovingAlongTheSeasonsEntersTheNewOne() {
        compose.openSaltmarshRadio()
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }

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

        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_RIGHT)
        compose.assertFocused("2 episodes")

        compose.pressTogether(KEYCODE_BACK, KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Signal Fires")
        compose.assertFocusedCaption()

        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_BACK, KEYCODE_DPAD_LEFT)
        compose.assertFocused("Saltmarsh Radio")
    }

    // A show not started plays its first episode; its episodes are known by number alone.
    @Test
    fun aShowNotStartedPlaysItsFirstEpisode() {
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(8) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("The Understudies")
        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused("Play S1 E1")
        repeat(3) { compose.press(KEYCODE_DPAD_DOWN) }
        assertEquals("1, Episode 1, 44 min", compose.focusedName())
    }

    // With more than five seasons a Season button opens their list, on the season listed.
    @Test
    fun aShowWithManySeasonsListsThemInASheet() {
        compose.openShows()
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Orrery Lane")
        compose.press(KEYCODE_DPAD_CENTER)

        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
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

    // At large text the preview gives way, and once focus is in the list the title and action scroll away, the
    // seasons staying above it.
    @Test
    @Config(fontScale = 2f)
    fun atTheLargestTextTheTitleScrollsAwayInTheList() {
        compose.openSaltmarshRadio(large = true)
        compose.onNode(hasText("Saltmarsh Radio")).assertIsDisplayed()

        repeat(3) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("4, The Night Ferry")
        compose.onNode(hasText("Saltmarsh Radio")).assertIsNotDisplayed()
        compose.card("Season 2").assertIsDisplayed()
        compose.assertFocusedInsideTheSafeArea("the place")
        // The focused row carries its note.
        compose.onNode(hasText(NIGHT_FERRY_NOTE)).assertIsDisplayed()
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("3, The Lighthouse Keeper")
        compose.onNode(hasText("Saltmarsh Radio")).assertIsNotDisplayed()

        compose.press(KEYCODE_BACK)
        compose.assertFocused("Season 2")
        compose.onNode(hasText("Saltmarsh Radio")).assertIsDisplayed()
        assertTrue(compose.focusedBounds().bottom <= SAFE_FOOT)
    }

    private companion object {
        // The dwell, and a little more.
        const val DWELL = 300L
        const val NIGHT_FERRY_NOTE =
            "The night ferry hasn’t run in twenty years. Tonight someone is waiting for it on the slipway."
    }
}
