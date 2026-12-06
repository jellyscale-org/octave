package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// A film's page with the remote, written from the TV supplement's film page (browse.md, FP1 to FP13) and screen 04,
// on the evening the Finish by tests are set in: 21:40. Nine Winters North has a place 1 h 12 min from its end, two
// versions, and its people and lighter qualities in the debug build's Sample features.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class FilmPageTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private lateinit var clock: TestClock

    @Before
    fun open() {
        compose.openWithRemote(compose.activityRule.scenario)
        clock = compose.setTheEvening()
    }

    @After
    fun restore() = restoreTheClock()

    // Resume carries the place: its second line is the time left and when it ends, and a screen reader hears both
    // lines and reads the ring as how far they got. When it ends is on the button, not the fact line.
    @Test
    fun aFilmWithAPlaceOpensOnResumeCarryingThatPlace() {
        compose.openNineWintersNorth()

        assertEquals(RESUME, compose.focusedName())
        compose.onNode(hasText("Resume")).assertIsDisplayed()
        compose.onNode(hasText("1 h 12 min left, ends at 22:52")).assertIsDisplayed()
        assertEquals(0.51f, compose.focusedProgress()?.current)
        compose.assertRingAroundControl()
        compose.onNode(hasText("2021, 2 h 28 min")).assertIsDisplayed()
        compose.onNode(hasText("From 1:16:00", substring = true)).assertDoesNotExist()
        compose.onNode(hasContentDescription("Age rating 12")).assertIsDisplayed()
    }

    @Test
    fun whenItEndsMovesOnWithTheClock() {
        compose.openNineWintersNorth()

        clock.now += MINUTE
        compose.mainClock.advanceTimeBy(MINUTE)

        compose.onNode(hasText("1 h 12 min left, ends at 22:53")).assertIsDisplayed()
        assertEquals("Resume, 1 hour 12 minutes left, ends at 22:53", compose.focusedName())
    }

    // Up reaches the description's More; Down runs from Resume through the watched button and the choice rows, each
    // named with its value, and stops at the last; Up from Audio returns to the watched button, then Resume. Left
    // and Right on a row do nothing.
    @Test
    fun upAndDownRunFromTheDescriptionsMoreThroughTheChoiceRows() {
        compose.openNineWintersNorth()

        compose.press(KEYCODE_DPAD_UP)
        assertEquals("More", compose.focusedName())
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_UP)
        assertEquals("More", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals(RESUME, compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Watched", compose.focusedName())
        ROWS.forEach { row ->
            compose.press(KEYCODE_DPAD_DOWN)
            assertEquals(row, compose.focusedName())
            compose.assertRingAroundControl()
            compose.assertFocusedInsideTheSafeArea(row)
        }
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_LEFT)
        assertEquals(ROWS.last(), compose.focusedName())

        repeat(ROWS.size) { compose.press(KEYCODE_DPAD_UP) }
        assertEquals("Watched", compose.focusedName())
        compose.press(KEYCODE_DPAD_UP)
        assertEquals(RESUME, compose.focusedName())
    }

    // Resume sits on its own line, so Left and Right leave it where it is; under it the watched button and More sit
    // in one row, Up from either returning to Resume and Down reaching the choice rows. Focus moving on and off
    // Resume moves nothing: only the ring comes and goes.
    @Test
    fun resumeHasItsOwnLineWithTheWatchedButtonAndMoreUnderIt() {
        compose.openNineWintersNorth()
        val resume = compose.focusedBounds()

        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_LEFT)
        assertEquals(RESUME, compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Watched", compose.focusedName())
        compose.assertRingAroundControl()
        val watched = compose.focusedBounds()
        assertTrue("the watched button is under Resume", watched.top > resume.bottom)
        assertEquals(resume, compose.onNode(hasContentDescription(RESUME)).fetchSemanticsNode().boundsInRoot)
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("More", compose.focusedName())
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("More", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals(ROWS.first(), compose.focusedName())

        compose.press(KEYCODE_DPAD_UP)
        assertEquals("Watched", compose.focusedName())
        assertEquals(watched, compose.focusedBounds())
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        assertEquals(RESUME, compose.focusedName())
        assertEquals(resume, compose.focusedBounds())
    }

    // A row's menu opens beside it on the value in use; Select chooses and closes on the row, which shows the new
    // value; Back closes it unchanged.
    @Test
    fun aChoiceOpensItsMenuBesideItsRow() {
        compose.openNineWintersNorth()
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        val row = compose.focusedBounds()

        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("English 5.1, original", compose.focusedName())
        compose.onNode(isFocused()).assertIsSelected()
        compose.assertRingAroundControl()
        assertTrue(compose.focusedBounds().left > row.right)
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("English 5.1, original", compose.focusedName())
        repeat(5) { compose.press(KEYCODE_DPAD_DOWN) }
        assertEquals("French 5.1", compose.focusedName())
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_CENTER)

        assertEquals("Audio, English stereo", compose.focusedName())
        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("English stereo", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_BACK)
        assertEquals("Audio, English stereo", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Subtitles, Off", compose.focusedName())
    }

    // Quality offers Automatic, the original with its picture, then each lighter step, each with what it means; a
    // step chosen shows on the row (the TV supplement, QU1 and QU2). Quality to 1080p is 9 presses from Resume.
    @Test
    fun qualityOffersAutomaticTheOriginalAndLighterSteps() {
        compose.openNineWintersNorth()
        repeat(5) { compose.press(KEYCODE_DPAD_DOWN) }
        assertEquals("Quality, Automatic", compose.focusedName())

        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("Automatic, The original when this TV and connection allow", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Original, 4K HDR, As the file is", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("1080p, Lighter, for a slower connection", compose.focusedName())
        compose.press(KEYCODE_DPAD_CENTER)

        assertEquals("Quality, 1080p", compose.focusedName())
        compose.press(KEYCODE_DPAD_UP)
        assertEquals("Version, 4K HDR, original", compose.focusedName())
    }

    @Test
    fun backReturnsToTheCardWithTheFiltersKept() {
        compose.openFilms()
        compose.press(KEYCODE_DPAD_UP)
        repeat(2) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.press(KEYCODE_DPAD_CENTER)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Nine Winters North")

        compose.press(KEYCODE_DPAD_CENTER)
        compose.press(KEYCODE_BACK)

        compose.assertFocused("Nine Winters North")
        compose.assertFocusedCaption()
        compose.onNode(hasText("4 of 39 films")).assertIsDisplayed()
    }

    // Recently added opens a page; Back comes back to the same card, the row scrolled as it was. A film not started
    // plays from the start, has nothing for More to hold, and shows only what is reported: without people, the facts
    // under the picture are the file's.
    @Test
    fun homeOpensAPageAndBackReturnsToTheSameCard() {
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Midnight Laundromat")
        val before = compose.focusedBounds()

        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("Play, Ends at 23:14", compose.focusedName())
        assertNull("Play has no place to show", compose.focusedProgress())
        compose.onNode(hasText("Ends at 23:14")).assertIsDisplayed()
        compose.onNode(hasText("2021, 1 h 34 min")).assertIsDisplayed()
        listOf("Start over", "Cast and crew", "Genre", "Version", "Quality").forEach {
            compose.onNode(hasText(it)).assertDoesNotExist()
        }
        compose.onNode(hasText("Audio in this film")).assertIsDisplayed()
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Watched", compose.focusedName())
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("Watched", compose.focusedName())
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        assertEquals("Subtitles, Off", compose.focusedName())
        compose.press(KEYCODE_BACK)

        compose.assertFocused("Midnight Laundromat")
        assertEquals(before, compose.focusedBounds())
        compose.assertRingAroundFocus()
    }

    // On Continue watching Select resumes, which needs the player: it opens no page.
    @Test
    fun continueWatchingOpensNoPage() {
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused("Nine Winters North")
        compose.onNode(hasText("Mark watched")).assertDoesNotExist()
    }

    // A watched film plays from the start, its watched button on, and starts with the subtitles picked before. Its
    // original title shows under the picture.
    @Test
    fun aWatchedFilmShowsItsButtonOn() {
        compose.openFilms()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(3) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Moth and Meridian")
        compose.press(KEYCODE_DPAD_CENTER)

        assertTrue(compose.focusedName(), compose.focusedName().startsWith("Play, Ends at "))
        compose.onNode(hasText("Watched")).assertIsDisplayed()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.onNode(isFocused()).assertIsOn()
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        assertEquals("Subtitles, English", compose.focusedName())
        compose.onNode(hasText("蛾と子午線")).assertIsDisplayed()
    }

    // A file with one sound track and no subtitles has nothing to choose: Select opens no menu.
    @Test
    fun aRowWithNothingToChooseOpensNoMenu() {
        compose.openFilms()
        repeat(4) { compose.press(KEYCODE_DPAD_DOWN) }
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Tape 7")
        compose.press(KEYCODE_DPAD_CENTER)

        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        assertEquals("Audio, English stereo, original", compose.focusedName())
        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("Audio, English stereo, original", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Subtitles, None in this file", compose.focusedName())
        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("Subtitles, None in this file", compose.focusedName())
    }

    // Presses that arrive before the page is drawn act on it; a held Down stops at the last row, and the page
    // doesn't move.
    @Test
    fun quickAndHeldPressesLandWhereTheyLead() {
        compose.openFilms()
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }

        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN)
        assertEquals("Subtitles, Off", compose.focusedName())
        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER)
        assertEquals("Subtitles, English", compose.focusedName())
        val title = compose.onNode(hasText("Nine Winters North")).fetchSemanticsNode().boundsInRoot

        compose.pressTogether(*IntArray(8) { KEYCODE_DPAD_DOWN })
        assertEquals(ROWS.last(), compose.focusedName())
        assertEquals(title, compose.onNode(hasText("Nine Winters North")).fetchSemanticsNode().boundsInRoot)
        compose.pressTogether(KEYCODE_BACK, KEYCODE_DPAD_LEFT)
        compose.assertFocused("Neon Allotment")
    }

    // How far the viewer got, as the focused control gives it to assistive technology.
    private fun AndroidComposeTestRule<*, *>.focusedProgress(): ProgressBarRangeInfo? =
        onNode(isFocused()).fetchSemanticsNode().config.getOrNull(SemanticsProperties.ProgressBarRangeInfo)

    private companion object {
        const val MINUTE = 60_000L
        const val RESUME = "Resume, 1 hour 12 minutes left, ends at 22:52"
        val ROWS = listOf(
            "Audio, English 5.1, original",
            "Subtitles, Off",
            "Version, 4K HDR, original",
            "Quality, Automatic",
        )
    }
}
