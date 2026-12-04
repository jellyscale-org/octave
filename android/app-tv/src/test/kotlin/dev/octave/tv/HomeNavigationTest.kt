package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.semantics.SemanticsActions
import android.text.format.DateFormat
import androidx.test.core.app.ApplicationProvider
import java.util.Date
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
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

// What a viewer with a remote sees on Home, written from octave-docs: docs/design/screens/05-home.md.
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
        compose.assertFocused("Saltmarsh Radio")
        compose.assertRingAroundFocus()
        assertPlateShows("Season 2, episode 4: The Night Ferry")
    }

    // Where the running time is known, the plate says when the title ends if it is started now.
    @Test
    fun thePlateSaysWhenTheTitleEnds() {
        compose.mainClock.advanceTimeBy(1_000)
        assertPlateShowsOneOf(endings("22 min left", minutes = 22))

        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.mainClock.advanceTimeBy(1_000)
        assertPlateShowsOneOf(endings("2 h 4 min", minutes = 124))
    }

    @Test
    fun aShowWithoutARunningTimeSaysNoEnd() {
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(8) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("The Understudies")
        assertPlateShows("Show, 2 seasons")
        compose.onNode(hasText("ends at", substring = true) and hasAnyAncestor(hasTestTag("plate")), true)
            .assertDoesNotExist()
    }

    @Test
    fun eachRowKeepsItsPlaceAndStopsAtItsEnds() {
        // Far enough right that Continue watching scrolls.
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Signal Fires")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Signal Fires")

        // A row is entered at its first card, not the nearest one.
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("The Long Quiet")
        compose.assertRingAroundFocus()
        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("The Long Quiet")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)

        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Signal Fires")
        compose.assertRingAroundFocus()
        assertPlateShows("When every network")
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Paper Lanterns")
    }

    @Test
    fun upReachesTheCurrentTabAndDownReturns() {
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Home")
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Glasshouse")
    }

    @Test
    fun choosingATabKeepsFocusThereAndChoosingHomeOpensItAfresh() {
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        repeat(3) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("Search")
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Search")

        repeat(3) { compose.press(KEYCODE_DPAD_LEFT) }
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("Saltmarsh Radio")
    }

    @Test
    fun backGoesToTheTopBarAndASecondBackLeaves() {
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_BACK)
        compose.assertFocused("Home")
        // Scrolled back to the top: Continue watching sits under the plate again.
        compose.onNode(hasText("Continue watching")).assertIsDisplayed()
        assertFalse(compose.activity.isFinishing)

        compose.press(KEYCODE_BACK)
        assertTrue(compose.activity.isFinishing)
    }

    @Test
    fun quickBackAfterDownStaysInOctave() {
        compose.pressTogether(KEYCODE_DPAD_DOWN, KEYCODE_BACK)

        compose.assertFocused("Home")
        assertFalse(compose.activity.isFinishing)
    }

    @Test
    fun quickBackAfterDownFromTheTopBarReturnsThere() {
        compose.press(KEYCODE_DPAD_UP)

        compose.pressTogether(KEYCODE_DPAD_DOWN, KEYCODE_BACK)

        compose.assertFocused("Home")
        assertFalse(compose.activity.isFinishing)
    }

    @Test
    fun quickBackAfterUpToTheTopBarLeaves() {
        compose.pressTogether(KEYCODE_DPAD_UP, KEYCODE_BACK)

        assertTrue(compose.activity.isFinishing)
    }

    @Test
    fun downAfterBackFromALowerRowEntersTheFirstRow() {
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_BACK)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Nine Winters North")

        // And with nothing drawn between the two presses.
        compose.press(KEYCODE_DPAD_DOWN)
        compose.pressTogether(KEYCODE_BACK, KEYCODE_DPAD_DOWN)
        compose.assertFocused("Nine Winters North")
        compose.assertFocusedCaption()
    }

    @Test
    fun quickUpThenDownKeepsTheLowerRowInPlace() {
        compose.press(KEYCODE_DPAD_DOWN)
        val top = compose.focusedBounds().top

        compose.pressTogether(KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN)

        compose.assertFocused("The Long Quiet")
        assertEquals(top, compose.focusedBounds().top, 1f)
        compose.assertFocusedCaption()
    }

    @Test
    fun theFocusedCardIsOnScreenAtOnceGoingUpARow() {
        compose.press(KEYCODE_DPAD_DOWN)
        compose.mainClock.autoAdvance = false

        compose.press(KEYCODE_DPAD_UP)
        compose.mainClock.advanceTimeByFrame()

        compose.card("Saltmarsh Radio").assertIsDisplayed()
    }

    @Test
    fun choosingHomeAgainKeepsTheCardsWords() {
        // Both rows scrolled until their first cards are cut.
        repeat(4) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(7) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.press(KEYCODE_BACK)
        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused("Saltmarsh Radio")
        compose.assertFocusedCaption()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("The Long Quiet")
        compose.assertFocusedCaption()
    }

    // In the focused row, below large text, the right edge may cut a caption; the picture still holds no words.
    @Test
    fun aCardTheRightEdgeCutsShowsItsCaption() = assertTheRightCutCardShowsItsCaption()

    @Test
    @Config(fontScale = 1.29f)
    fun justBelowLargeTextACardTheRightEdgeCutsShowsItsCaption() = assertTheRightCutCardShowsItsCaption()

    private fun assertTheRightCutCardShowsItsCaption() {
        val cut = compose.card("Harbour Lights").fetchSemanticsNode().boundsInRoot
        assertEquals("the card is not cut by the edge", SCREEN_WIDTH, cut.right, 0f)

        // The caption's lines are the foot of the card, drawn right up to the edge; none are drawn on the picture.
        val screen = compose.screen()
        screen.assertWords(cut.copy(top = cut.bottom - CAPTION_FOOT))
        val picture = hasTestTag("card-picture") and hasAnyAncestor(control("Harbour Lights"))
        screen.assertNoWords(compose.onNode(picture, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot)
    }

    @Test
    fun aCardTheLeftEdgeCutsShowsItsCaption() {
        // Far enough right that the second card is partly off the screen.
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }

        val cut = compose.card("Nine Winters North").fetchSemanticsNode().boundsInRoot

        assertEquals("the card is not cut by the edge", 0f, cut.left, 0f)
        compose.screen().assertWords(cut.copy(top = cut.bottom - CAPTION_FOOT))
    }

    @Test
    fun thePlateWaitsForFocusToRest() {
        compose.mainClock.autoAdvance = false
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.mainClock.advanceTimeBy(200)
        assertPlateNowShows("A late-night presenter")
        compose.onNode(hasText("A surveyor sent", substring = true), true).assertDoesNotExist()

        compose.mainClock.advanceTimeBy(1_000)
        assertPlateNowShows("A surveyor sent")
    }

    @Test
    fun screenReadersHearEachCardInFullWords() {
        val card = compose.card("Saltmarsh Radio")

        card.assertContentDescriptionEquals("Saltmarsh Radio, season 2, episode 4, 22 minutes left")
        card.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
        // Select resumes it, as the play mark on its picture shows.
        card.assert(SemanticsMatcher("Select resumes") { it.config[SemanticsActions.OnClick].label == "Resume" })
        compose.card("Nine Winters North")
            .assertContentDescriptionEquals("Nine Winters North, 2021, 1 hour 12 minutes left")

        // A title with no picture says so.
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(16) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.card("The Glass Sea").assertContentDescriptionEquals("The Glass Sea, no picture, 2020")
        compose.card("The Glass Sea")
            .assert(SemanticsMatcher("Select opens it") { it.config[SemanticsActions.OnClick].label == null })
    }

    @Test
    fun theSameCardHasFocusAfterAndroidRebuildsTheScreen() {
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(2) { compose.press(KEYCODE_DPAD_RIGHT) }

        compose.activityRule.scenario.recreate()

        compose.assertFocused("Paper Lanterns")
        compose.assertFocusedCaption()
    }

    // The spec keeps text and controls 54 px clear of the foot of the 1080 px screen.
    @Test
    fun everyFocusedCardStaysInTheSafeArea() = assertEveryCardStaysInTheSafeArea()

    @Test
    @Config(fontScale = 1.15f)
    fun everyFocusedCardStaysInTheSafeAreaWithSlightlyBiggerText() = assertEveryCardStaysInTheSafeArea()

    @Test
    @Config(fontScale = 1.29f)
    fun everyFocusedCardStaysInTheSafeAreaJustBelowLargeText() =
        // Here the pictures give way to their captions; the ring goes round the picture, however narrow.
        assertEveryCardStaysInTheSafeArea()

    private fun assertEveryCardStaysInTheSafeArea() {
        listOf(6, 17).forEach { cards ->
            repeat(cards) { index ->
                if (index > 0) compose.press(KEYCODE_DPAD_RIGHT)
                compose.mainClock.advanceTimeBy(1_000)
                compose.waitForIdle()
                val foot = compose.focusedBounds().bottom
                assertTrue("card ${index + 1} of $cards ends at $foot", foot <= SAFE_FOOT)
                compose.assertFocusedCaption()
            }
            compose.press(KEYCODE_DPAD_DOWN)
        }
    }

    // The time and when it ends, as the device shows clock times: counted from this minute or the one before, in
    // case the minute turned since the plate was drawn.
    private fun endings(length: String, minutes: Int): List<String> {
        val format = DateFormat.getTimeFormat(ApplicationProvider.getApplicationContext())
        val ends = System.currentTimeMillis() + minutes * 60_000L
        return listOf(ends, ends - 60_000L).map { "$length, ends at ${format.format(Date(it))}" }
    }

    private fun assertPlateShowsOneOf(lines: List<String>) {
        val anyLine = lines.map { hasText(it) }.reduce { either, other -> either or other }
        compose.onNode(anyLine and hasAnyAncestor(hasTestTag("plate")), true).assertIsDisplayed()
    }

    // The plate follows once focus has rested, then crossfades.
    private fun assertPlateShows(words: String) {
        compose.mainClock.advanceTimeBy(1_000)
        assertPlateNowShows(words)
    }

    private fun assertPlateNowShows(words: String) {
        compose.onNode(hasText(words, substring = true) and hasAnyAncestor(hasTestTag("plate")), true)
            .assertIsDisplayed()
    }

    private companion object {
        const val SAFE_FOOT = 1080 - 54
        const val SCREEN_WIDTH = 1920f
        const val CAPTION_FOOT = 72
    }
}
