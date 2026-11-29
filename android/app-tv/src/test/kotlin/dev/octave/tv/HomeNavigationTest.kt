package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.assertIsDisplayed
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
        compose.assertFocused("Saltmarsh Radio")
        compose.assertRingAroundFocus()
        assertPlateShows("Season 2, episode 4")
    }

    @Test
    fun eachRowKeepsItsPlaceAndStopsAtItsEnds() {
        // Far enough right that Continue watching scrolls.
        repeat(4) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Nine Winters North")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Nine Winters North")

        // A row is entered at its first card, not the nearest one.
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Velvet Interval")
        compose.assertRingAroundFocus()
        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("Velvet Interval")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)

        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Nine Winters North")
        compose.assertRingAroundFocus()
        assertPlateShows("A retired mapmaker")
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Neon Allotment")
    }

    @Test
    fun upReachesTheCurrentTabAndDownReturns() {
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Home")
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Marrow Point")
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
        compose.assertFocused("Harbour of Small Lights")

        // And with nothing drawn between the two presses.
        compose.press(KEYCODE_DPAD_DOWN)
        compose.pressTogether(KEYCODE_BACK, KEYCODE_DPAD_DOWN)
        compose.assertFocused("Harbour of Small Lights")
        compose.assertFocusedCaption()
    }

    @Test
    fun quickUpThenDownKeepsTheLowerRowInPlace() {
        compose.press(KEYCODE_DPAD_DOWN)
        val top = compose.focusedBounds().top

        compose.pressTogether(KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN)

        compose.assertFocused("Velvet Interval")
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
        compose.assertFocused("Velvet Interval")
        compose.assertFocusedCaption()
    }

    // In the focused row, below large text, the right edge may cut a caption; the picture still holds no cut words.
    @Test
    fun aCardTheRightEdgeCutsShowsItsCaption() = assertTheRightCutCardShowsItsCaption()

    @Test
    @Config(fontScale = 1.29f)
    fun justBelowLargeTextACardTheRightEdgeCutsShowsItsCaption() = assertTheRightCutCardShowsItsCaption()

    private fun assertTheRightCutCardShowsItsCaption() {
        val cut = compose.card("Nine Winters North").fetchSemanticsNode().boundsInRoot
        assertEquals("the card is not cut by the edge", SCREEN_WIDTH, cut.right, 0f)
        val screen = compose.screen()

        // The caption's lines are the foot of the card, drawn right up to the edge.
        val caption = cut.copy(top = cut.bottom - CAPTION_FOOT)
        screen.assertWords(caption)
        screen.assertNoWords(cut.copy(bottom = cut.top + SMALL_PICTURE_HEIGHT))
    }

    @Test
    fun aCardTheLeftEdgeCutsShowsNoWords() {
        // Far enough right that the first card is partly off the screen.
        repeat(4) { compose.press(KEYCODE_DPAD_RIGHT) }

        val cut = compose.card("Saltmarsh Radio").fetchSemanticsNode().boundsInRoot

        assertEquals("the card is not cut by the edge", 0f, cut.left, 0f)
        compose.screen().assertNoWords(cut)
    }

    @Test
    @Config(fontScale = 1.3f)
    fun atLargeTextTheCardPeekingAtTheRightShowsNoWords() {
        val peeking = compose.card("Harbour of Small Lights").fetchSemanticsNode().boundsInRoot

        assertEquals(SCREEN_WIDTH, peeking.right, 0f)
        compose.screen().assertNoWords(peeking)
    }

    @Test
    fun thePlateWaitsForFocusToRest() {
        compose.mainClock.autoAdvance = false
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.mainClock.advanceTimeBy(200)
        assertPlateNowShows("A night presenter")
        compose.onNode(hasText("Two ferry pilots", substring = true), true).assertDoesNotExist()

        compose.mainClock.advanceTimeBy(1_000)
        assertPlateNowShows("Two ferry pilots")
    }

    @Test
    fun screenReadersHearEachCardInFullWords() {
        val card = compose.card("Saltmarsh Radio")

        card.assertContentDescriptionEquals(
            "Saltmarsh Radio, no picture, season 2, episode 4, 38 minutes left",
        )
        card.assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo))
        compose.card("Under the Pylons")
            .assertContentDescriptionEquals("Under the Pylons, no picture, 2019, 1 hour 4 minutes left")
    }

    @Test
    fun theSameCardHasFocusAfterAndroidRebuildsTheScreen() {
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(2) { compose.press(KEYCODE_DPAD_RIGHT) }

        compose.activityRule.scenario.recreate()

        compose.assertFocused("Neon Allotment")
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
        // Here the posters give way to their captions.
        assertEveryCardStaysInTheSafeArea(posterWidth = SHRUNK_POSTER_WIDTH)

    // A picture narrower than its card is named, for the ring goes round the picture.
    private fun assertEveryCardStaysInTheSafeArea(posterWidth: Int? = null) {
        listOf(5 to null, 8 to posterWidth).forEach { (cards, pictureWidth) ->
            repeat(cards) { index ->
                if (index > 0) compose.press(KEYCODE_DPAD_RIGHT)
                compose.mainClock.advanceTimeBy(1_000)
                compose.waitForIdle()
                val foot = compose.focusedBounds().bottom
                assertTrue("card ${index + 1} of $cards ends at $foot", foot <= SAFE_FOOT)
                compose.assertFocusedCaption(pictureWidth)
            }
            compose.press(KEYCODE_DPAD_DOWN)
        }
    }

    @Test
    @Config(fontScale = 1.29f)
    fun justBelowLargeTextKeepsThePlate() {
        compose.onNode(hasTestTag("plate")).assertExists()
        compose.onNode(hasText("1 of 5")).assertDoesNotExist()
    }

    @Test
    @Config(fontScale = 1.3f)
    fun largeTextStartsAt130Percent() {
        compose.onNode(hasTestTag("plate")).assertDoesNotExist()
        compose.onNode(hasText("1 of 5")).assertIsDisplayed()
    }

    @Test
    @Config(fontScale = 2f)
    fun atLargeTextEachCardCarriesItsWholeWordsAndItsPlace() {
        compose.assertFocused("Saltmarsh Radio")
        compose.onNode(hasText("1 of 5")).assertIsDisplayed()

        compose.press(KEYCODE_DPAD_RIGHT)

        compose.assertFocused("Harbour of Small Lights")
        compose.assertRingAroundFocus(LARGE_PICTURE_WIDTH)
        compose.onNode(hasText("2 of 5")).assertIsDisplayed()
        compose.onNode(hasText("Two ferry pilots", substring = true), true).assertIsDisplayed()
        val screen = compose.screen()
        screen.assertWords(compose.focusedArea("card-title"))
        screen.assertWords(compose.focusedArea("card-facts"))
        // The row below shows its pictures only.
        val below = compose.card("Velvet Interval").fetchSemanticsNode().boundsInRoot
        screen.assertNoWords(below)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Velvet Interval")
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
        const val LARGE_PICTURE_WIDTH = 448
        const val SHRUNK_POSTER_WIDTH = 162
        const val SAFE_FOOT = 1080 - 54
        const val SCREEN_WIDTH = 1920f
        const val CAPTION_FOOT = 72

        // Less than a wide picture's height even once it has shrunk for bigger text.
        const val SMALL_PICTURE_HEIGHT = 140
    }
}
