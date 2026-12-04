package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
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

// A film's page with the remote, written from the TV supplement's film page (browse.md, FP1 to FP13) and screen 04,
// on the evening the Finish by tests are set in: 21:40. Nine Winters North has a place 1 h 12 min from its end, two
// versions, and its people in the debug build's Sample features.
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

    @Test
    fun aFilmWithAPlaceOpensOnResumeFromThatPlace() {
        compose.openNineWintersNorth()

        assertEquals("Resume from 1 hour 16 minutes", compose.focusedName())
        compose.onNode(hasText("Resume from 1:16:00")).assertIsDisplayed()
        compose.assertRingAroundControl()
        compose.onNode(hasText("1 h 12 min left, ends at 22:52")).assertIsDisplayed()
    }

    @Test
    fun whenItEndsMovesOnWithTheClock() {
        compose.openNineWintersNorth()

        clock.now += MINUTE
        compose.mainClock.advanceTimeBy(MINUTE)

        compose.onNode(hasText("1 h 12 min left, ends at 22:53")).assertIsDisplayed()
    }

    // Up reaches the description's More; Down runs through Resume and the choice rows, each named with its value,
    // to About, which comes to the top of the safe area; Up from About returns to the row left.
    @Test
    fun upAndDownRunFromTheDescriptionsMoreToAbout() {
        compose.openNineWintersNorth()

        compose.press(KEYCODE_DPAD_UP)
        assertEquals("More", compose.focusedName())
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_UP)
        assertEquals("More", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        listOf("Audio, English 5.1, original", "Subtitles, Off", "Version, 4K HDR, original").forEach { row ->
            compose.press(KEYCODE_DPAD_DOWN)
            assertEquals(row, compose.focusedName())
            compose.assertRingAroundControl()
        }

        compose.press(KEYCODE_DPAD_DOWN)
        assertTrue(compose.focusedName().startsWith("Cast and crew. Ingrid Hale, Maren Voss. "))
        assertTrue(compose.focusedName().contains("Ama Owusu, Kari, no photo"))
        compose.assertRingAroundControl()
        compose.assertFocusedInsideTheSafeArea("About")
        compose.press(KEYCODE_DPAD_DOWN)
        assertTrue(compose.focusedName().startsWith("Cast and crew."))
        compose.press(KEYCODE_DPAD_UP)
        assertEquals("Version, 4K HDR, original", compose.focusedName())
        compose.assertFocusedInsideTheSafeArea("Version")
    }

    // Right reaches the tiles; Up does nothing, as the picture isn't focusable; Left from the first returns to the
    // play group's control left, and Right goes back to the tile last focused.
    @Test
    fun theTilesSitBesideThePlayGroup() {
        compose.openNineWintersNorth()
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }

        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("Start over", compose.focusedName())
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("Mark as watched", compose.focusedName())
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("More", compose.focusedName())
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        assertEquals("More", compose.focusedName())
        compose.assertRingAroundControl()

        repeat(3) { compose.press(KEYCODE_DPAD_LEFT) }
        assertEquals("Subtitles, Off", compose.focusedName())
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("Start over", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertTrue(compose.focusedName().startsWith("Cast and crew."))
        compose.press(KEYCODE_BACK)
        assertEquals("Start over", compose.focusedName())
    }

    // A row's menu opens beside it on the value in use; Select chooses and closes on the row, which shows the new
    // value; Back closes it unchanged.
    @Test
    fun aChoiceOpensItsMenuBesideItsRow() {
        compose.openNineWintersNorth()
        compose.press(KEYCODE_DPAD_DOWN)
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

    // The description's More opens About, at the whole description; Back returns to More, then leaves.
    @Test
    fun theDescriptionsMoreOpensAbout() {
        compose.openNineWintersNorth()
        compose.press(KEYCODE_DPAD_UP)

        compose.press(KEYCODE_DPAD_CENTER)
        assertTrue(compose.focusedName().startsWith("Cast and crew."))
        assertTrue(compose.focusedName().contains(WHOLE_ENDING))
        compose.assertFocusedInsideTheSafeArea("About")
        compose.press(KEYCODE_BACK)
        assertEquals("More", compose.focusedName())
        compose.press(KEYCODE_BACK)
        compose.assertFocused("Nine Winters North")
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
    // plays from the start and has no Start over; what isn't reported, such as its people, isn't shown.
    @Test
    fun homeOpensAPageAndBackReturnsToTheSameCard() {
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Midnight Laundromat")
        val before = compose.focusedBounds()

        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("Play", compose.focusedName())
        compose.onNode(hasText("1 h 34 min, ends at 23:14")).assertIsDisplayed()
        listOf("Start over", "Cast and crew", "Genre", "Age rating", "Version").forEach {
            compose.onNode(hasText(it)).assertDoesNotExist()
        }
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("Mark as watched", compose.focusedName())
        compose.press(KEYCODE_DPAD_LEFT)
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        assertEquals("Subtitles, Off", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertTrue(compose.focusedName().startsWith("About this film."))
        compose.press(KEYCODE_BACK)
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
        compose.onNode(hasText("About this film")).assertDoesNotExist()
    }

    // A watched film plays from the start, offers Mark as not watched, and starts with the subtitles picked before.
    @Test
    fun aWatchedFilmOffersMarkAsNotWatched() {
        compose.openFilms()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(3) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Moth and Meridian")
        compose.press(KEYCODE_DPAD_CENTER)

        assertEquals("Play", compose.focusedName())
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("Mark as not watched", compose.focusedName())
        compose.press(KEYCODE_DPAD_LEFT)
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        assertEquals("Subtitles, English", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertTrue(compose.focusedName().contains("Original title, 蛾と子午線"))
    }

    // A file with one sound track and no subtitles has nothing to choose: Select opens no menu.
    @Test
    fun aRowWithNothingToChooseOpensNoMenu() {
        compose.openFilms()
        repeat(4) { compose.press(KEYCODE_DPAD_DOWN) }
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Tape 7")
        compose.press(KEYCODE_DPAD_CENTER)

        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Audio, English stereo, original", compose.focusedName())
        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("Audio, English stereo, original", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Subtitles, None in this file", compose.focusedName())
        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("Subtitles, None in this file", compose.focusedName())
    }

    // Presses that arrive before the page is drawn act on it; a held Down runs to About and stops there.
    @Test
    fun quickAndHeldPressesLandWhereTheyLead() {
        compose.openFilms()
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }

        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN)
        assertEquals("Subtitles, Off", compose.focusedName())
        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER)
        assertEquals("Subtitles, English", compose.focusedName())

        compose.pressTogether(*IntArray(8) { KEYCODE_DPAD_DOWN })
        assertTrue(compose.focusedName().startsWith("Cast and crew."))
        compose.assertFocusedInsideTheSafeArea("About")
        compose.pressTogether(KEYCODE_BACK, KEYCODE_BACK, KEYCODE_DPAD_LEFT)
        compose.assertFocused("Neon Allotment")
    }

    // At 200% the page is one column: Up from Resume reads the description as a block, Down scrolls it and from its
    // last line returns; Down from the last choice row reaches the tiles, then About.
    @Test
    @Config(fontScale = 2f)
    fun atTheLargestTextThePageIsOneColumn() {
        compose.openNineWintersNorth(large = true)

        compose.press(KEYCODE_DPAD_UP)
        assertTrue(compose.focusedName().startsWith("A surveyor sent to map"))
        compose.assertRingAroundControl()
        val block = compose.focusedBounds()
        var downs = 0
        while (compose.focusedName().startsWith("A surveyor") && downs < MOST_LINES) {
            compose.press(KEYCODE_DPAD_DOWN)
            downs++
        }
        // It scrolled at least a line before Down left it.
        assertTrue(downs > 1)
        assertEquals("Resume from 1 hour 16 minutes", compose.focusedName())
        compose.press(KEYCODE_DPAD_UP)
        assertEquals(block, compose.focusedBounds())
        compose.press(KEYCODE_BACK)
        assertEquals("Resume from 1 hour 16 minutes", compose.focusedName())

        repeat(4) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.mainClock.advanceTimeBy(SETTLE)
        assertEquals("Start over", compose.focusedName())
        compose.assertFocusedInsideTheSafeArea("Start over")
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_UP)
        compose.mainClock.advanceTimeBy(SETTLE)
        assertEquals("Version, 4K HDR, original", compose.focusedName())
        compose.assertFocusedInsideTheSafeArea("Version")
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.mainClock.advanceTimeBy(SETTLE)
        assertTrue(compose.focusedName().startsWith("Cast and crew."))
        compose.assertFocusedInsideTheSafeArea("About")
        compose.press(KEYCODE_BACK)
        compose.press(KEYCODE_BACK)
        compose.assertFocused("Nine Winters North")
    }

    private companion object {
        const val MINUTE = 60_000L
        const val SETTLE = 1_000L
        const val MOST_LINES = 30
        const val WHOLE_ENDING = "the only one left who remembers the route."
    }
}
