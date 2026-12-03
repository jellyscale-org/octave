package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// A film's page with the remote, written from docs/design/screens/04-title-details.md and the TV supplement's
// Before you press play, on the evening the Finish by tests are set in: 21:40.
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
        compose.onNode(hasText("1 h 12 min left")).assertIsDisplayed()
    }

    // Each fact once: when it ends from the viewer's place, and the sound and subtitles it starts with. Nothing the
    // server does not serve yet, such as a genre or how the picture will play.
    @Test
    fun beforeYouPressPlaySaysWhenItEndsAndHowItWillSound() {
        compose.openNineWintersNorth()

        compose.onNode(hasText("Before you press play")).assertIsDisplayed()
        compose.onNode(hasContentDescription("Ends at, 22:52, from your place")).assertIsDisplayed()
        compose.onNode(hasContentDescription("Audio, English 5.1, original")).assertIsDisplayed()
        compose.onNode(hasContentDescription("Subtitles, Off")).assertIsDisplayed()
        listOf("Genre", "Picture", "Age rating").forEach { compose.onNode(hasText(it)).assertDoesNotExist() }
    }

    @Test
    fun whenItEndsMovesOnWithTheClock() {
        compose.openNineWintersNorth()

        clock.now += MINUTE
        compose.mainClock.advanceTimeBy(MINUTE)

        compose.onNode(hasContentDescription("Ends at, 22:53, from your place")).assertIsDisplayed()
    }

    @Test
    fun upAndDownMoveAlongTheActionsAndStopAtTheEnds() {
        compose.openNineWintersNorth()

        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Resume from 1 hour 16 minutes")
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Start over")
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Subtitles and audio")
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Subtitles and audio")
        // The picture isn't focusable.
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Subtitles and audio")
        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("Subtitles and audio")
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

    // Recently added opens a page; Back comes back to the same card, the row scrolled as it was.
    @Test
    fun homeOpensAPageAndBackReturnsToTheSameCard() {
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Midnight Laundromat")
        val before = compose.focusedBounds()

        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("Play", compose.focusedName())
        compose.onNode(hasText("Start over")).assertDoesNotExist()
        compose.onNode(hasContentDescription("Ends at, 23:14, if you start now")).assertIsDisplayed()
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
        compose.onNode(hasText("Before you press play")).assertDoesNotExist()
    }

    @Test
    fun aWatchedFilmPlaysFromTheStartAndNamesItsOriginalTitle() {
        compose.openFilms()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(3) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Moth and Meridian")
        compose.press(KEYCODE_DPAD_CENTER)

        assertEquals("Play", compose.focusedName())
        compose.onNode(hasText("Start over")).assertDoesNotExist()
        compose.onNode(hasContentDescription("Original title, 蛾と子午線")).assertIsDisplayed()
        compose.onNode(hasContentDescription("Audio, Japanese 5.1, original")).assertIsDisplayed()
        compose.onNode(hasContentDescription("Subtitles, English")).assertIsDisplayed()
    }

    // A note too long for its lines ends with More, after the actions; it opens the whole note, and Back returns.
    @Test
    fun aCutNoteOpensWholeFromMore() {
        compose.openFilms()
        repeat(5) { compose.press(KEYCODE_DPAD_DOWN) }
        repeat(2) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused(LONG_FILM)
        compose.press(KEYCODE_DPAD_CENTER)
        // The title is whole, set smaller, so the actions stay in view.
        compose.onNode(hasText(LONG_FILM)).assertIsDisplayed()
        compose.assertFocusedInsideTheSafeArea("Play")

        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("More")
        compose.assertRingAroundControl()
        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals(true, compose.focusedName().startsWith("For one winter the harbour clock"))
        compose.press(KEYCODE_DPAD_LEFT)
        assertEquals(true, compose.focusedName().startsWith("For one winter the harbour clock"))

        compose.press(KEYCODE_BACK)
        compose.assertFocused("More")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Subtitles and audio")
        compose.press(KEYCODE_BACK)
        compose.assertFocused(LONG_FILM)
    }

    // At 200% the note and facts don't fit: Down past the actions focuses them as one block, Down scrolls it, and
    // Left or Back returns to the action that was focused.
    @Test
    @Config(fontScale = 2f)
    fun atTheLargestTextTheWordsScrollAsOneBlock() {
        compose.openNineWintersNorth(large = true)
        compose.onNode(hasText("Before you press play")).assertExists()

        repeat(3) { compose.press(KEYCODE_DPAD_DOWN) }
        val block = compose.focusedBounds()
        compose.assertRingAroundControl()
        val facts = compose.onNode(hasText("Before you press play")).fetchSemanticsNode().boundsInRoot.top
        compose.press(KEYCODE_DPAD_DOWN)
        assertNotEquals(facts, compose.onNode(hasText("Before you press play")).fetchSemanticsNode().boundsInRoot.top)
        assertEquals(block, compose.focusedBounds())

        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("Subtitles and audio")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_BACK)
        compose.assertFocused("Subtitles and audio")
        compose.press(KEYCODE_BACK)
        compose.assertFocused("Nine Winters North")
    }

    private companion object {
        const val MINUTE = 60_000L
    }
}
