package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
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

// What a viewer with a remote sees on Films and Shows, written from docs/design/screens/02-films-and-shows.md
// and the TV supplement's focus rules.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class GridNavigationTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun open() = compose.openWithRemote(compose.activityRule.scenario)

    @Test
    fun filmsOpensOnItsFirstCardWithItsHeadingAndCount() {
        compose.openFilms()

        compose.assertFocused("Amber Crossing")
        compose.assertRingAroundFocus()
        compose.assertFocusedCaption()
        compose.onNode(hasText("39 films")).assertIsDisplayed()
    }

    @Test
    fun showsSayANewEpisodeOrElseTheNumberOfSeasons() {
        compose.openShows()

        compose.assertFocused("Almanac of Small Harbours")
        compose.onNode(hasText("27 shows")).assertIsDisplayed()
        compose.card("Almanac of Small Harbours")
            .assertContentDescriptionEquals("Almanac of Small Harbours, no picture, 3 seasons")
        compose.card("The Brass Meadow").assertContentDescriptionEquals("The Brass Meadow, no picture, 1 season")
        compose.card("Cold Frame Society")
            .assertContentDescriptionEquals("Cold Frame Society, no picture, New episode")
    }

    @Test
    fun aCutTitleIsStillReadWholeInAGridOfRowsAndColumns() {
        compose.openFilms()
        compose.press(KEYCODE_DPAD_DOWN)
        repeat(2) { compose.press(KEYCODE_DPAD_RIGHT) }

        compose.card(LONG_TITLE)
            .assertContentDescriptionEquals("$LONG_TITLE, no picture, 2013")
            .assert(SemanticsMatcher("is in the second row, third column") {
                val place = it.config.getOrNull(SemanticsProperties.CollectionItemInfo)
                place?.rowIndex == 1 && place.columnIndex == 2
            })
        val grid = compose.onNode(
            hasContentDescription("Films") and SemanticsMatcher.keyIsDefined(SemanticsProperties.CollectionInfo),
        ).fetchSemanticsNode().config[SemanticsProperties.CollectionInfo]
        assertEquals(7, grid.rowCount)
        assertEquals(6, grid.columnCount)
    }

    @Test
    fun sixToARowAndFocusNeverWraps() {
        compose.openFilms()

        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("Amber Crossing")
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Brine and Clockwork")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Brine and Clockwork")

        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused(ROW_TWO_END)
        // Right stops at a lower row's end too, never jumping up a row, and Left at its start.
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused(ROW_TWO_END)
        repeat(6) { compose.press(KEYCODE_DPAD_LEFT) }
        compose.assertFocused(ROW_TWO_START)
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Amber Crossing")
    }

    @Test
    fun aCardWithNoneBelowGoesToTheLastCardOfTheNextRow() {
        compose.openFilms()
        // The last full row's fifth and sixth cards, above a last row of three.
        repeat(5) { compose.press(KEYCODE_DPAD_DOWN) }
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("A Weathervane for Ida")

        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused(LAST_FILM)
        compose.assertFocusedCaption()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused(LAST_FILM)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused(LAST_FILM)

        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("The Tin Observatory")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused(LAST_FILM)
    }

    @Test
    fun theLastRowHasNoCardBelow() {
        compose.openFilms()
        repeat(6) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("Winter Allotment")

        compose.press(KEYCODE_DPAD_DOWN)

        compose.assertFocused("Winter Allotment")
    }

    // The spec keeps one whole row in view, with the next peeking below it and showing no captions.
    @Test
    fun theGridScrollsAWholeRowAtATimeAndTheRowBelowShowsNoWords() {
        compose.openFilms()
        val firstRowTop = compose.focusedBounds().top
        compose.screen().assertNoWords(compose.card("Cartographer of Fog").fetchSemanticsNode().boundsInRoot)

        repeat(6) { row ->
            assertFocusedCardIsWhole(firstRowTop, "row ${row + 1}")
            compose.press(KEYCODE_DPAD_DOWN)
        }
        assertFocusedCardIsWhole(firstRowTop, "last row")
        compose.onNode(hasText("39 films")).assertIsDisplayed()

        repeat(6) { row ->
            compose.press(KEYCODE_DPAD_UP)
            assertFocusedCardIsWhole(firstRowTop, "going up ${row + 1}")
        }
        compose.assertFocused("Amber Crossing")
    }

    @Test
    @Config(fontScale = 1.29f)
    fun everyRowStaysInTheSafeAreaJustBelowLargeText() {
        compose.openFilms()

        repeat(7) {
            assertTrue(compose.focusedBounds().bottom <= SAFE_FOOT)
            compose.assertRingAroundFocus()
            compose.assertFocusedCaption()
            compose.press(KEYCODE_DPAD_DOWN)
        }
    }

    @Test
    fun theRowAboveIsOnScreenAtOnceGoingUp() {
        compose.openFilms()
        repeat(3) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.mainClock.autoAdvance = false

        compose.press(KEYCODE_DPAD_UP)
        compose.mainClock.advanceTimeByFrame()

        compose.card(ROW_THREE_START).assertIsDisplayed()
    }

    @Test
    fun upFromTheFirstRowReachesTheScreensOwnTabAndDownReturns() {
        compose.openFilms()
        repeat(4) { compose.press(KEYCODE_DPAD_RIGHT) }

        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Films")
        // Moving along the tabs changes nothing, and Down returns to this screen's card.
        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_DOWN)

        compose.assertFocused("A Borrowed Lantern")
    }

    @Test
    fun backGoesToTheTopBarThenDownReturnsToTheSameCard() {
        compose.openShows()
        repeat(3) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.press(KEYCODE_DPAD_RIGHT)

        compose.press(KEYCODE_BACK)
        compose.assertFocused("Shows")
        assertFalse(compose.activity.isFinishing)
        compose.press(KEYCODE_DPAD_DOWN)

        compose.assertFocused("Sixpenny Observatory")
        compose.assertFocusedCaption()
    }

    @Test
    fun aSecondBackLeaves() {
        compose.openFilms()
        compose.press(KEYCODE_BACK)

        compose.press(KEYCODE_BACK)

        assertTrue(compose.activity.isFinishing)
    }

    @Test
    fun filmsAndShowsEachKeepTheirCardWhileAway() {
        compose.openFilms()
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_BACK)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("Almanac of Small Harbours")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_BACK)

        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused(ROW_THREE_SECOND)
        compose.assertFocusedCaption()

        compose.press(KEYCODE_BACK)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("The Brass Meadow")
    }

    @Test
    fun theCardIsKeptThroughHome() {
        compose.openFilms()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_BACK)
        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("Saltmarsh Radio")

        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused(ROW_TWO_START)
    }

    @Test
    fun choosingTheTabOfTheScreenShownReturnsToItsCard() {
        compose.openFilms()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)

        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused("The Anchorite’s Garden")
    }

    @Test
    fun theSameCardHasFocusAfterAndroidRebuildsTheScreen() {
        compose.openFilms()
        repeat(4) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.press(KEYCODE_DPAD_RIGHT)

        compose.activityRule.scenario.recreate()

        compose.assertFocused(ROW_FIVE_SECOND)
        compose.assertFocusedCaption()
    }

    @Test
    fun quickPressesNeverLeaveFocusOffScreenOrLeaveOctave() {
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.pressTogether(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN)
        compose.assertFocused("Amber Crossing")

        compose.pressTogether(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN)
        assertTrue(compose.focusedBounds().bottom <= SAFE_FOOT)
        compose.assertFocusedCaption()

        compose.pressTogether(KEYCODE_DPAD_DOWN, KEYCODE_BACK)
        compose.assertFocused("Films")
        assertFalse(compose.activity.isFinishing)
    }

    // The row above has not scrolled away yet, and its cards reach further right than the short last row.
    @Test
    fun aQuickRightAtTheEndOfTheShortLastRowStaysThere() {
        compose.openFilms()
        repeat(5) { compose.press(KEYCODE_DPAD_DOWN) }
        repeat(2) { compose.press(KEYCODE_DPAD_RIGHT) }

        compose.pressTogether(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_RIGHT)

        compose.assertFocused(LAST_FILM)
    }

    private fun assertFocusedCardIsWhole(top: Float, where: String) {
        val bounds = compose.focusedBounds()
        assertEquals("$where: top", top, bounds.top, 1f)
        assertTrue("$where ends at ${bounds.bottom}", bounds.bottom <= SAFE_FOOT)
        compose.assertRingAroundFocus()
        compose.assertFocusedCaption()
    }

    private companion object {
        const val SAFE_FOOT = 1080 - 54
        const val LONG_TITLE =
            "The Complete and Unabridged Account of the Winter the Harbour Clock Ran Backwards"
        const val LAST_FILM = "潮見坂の郵便番号"
        const val ROW_TWO_START = "Cartographer of Fog"
        const val ROW_TWO_END = "The Eleventh Lighthouse"
        const val ROW_THREE_START = "Fallow Year"
        const val ROW_THREE_SECOND = "Gannet Hours"
        const val ROW_FIVE_SECOND = "The Paper Orchard"
    }
}

internal fun AndroidComposeTestRule<*, MainActivity>.openFilms() = openTab(1)

internal fun AndroidComposeTestRule<*, MainActivity>.openShows() = openTab(2)

private fun AndroidComposeTestRule<*, MainActivity>.openTab(right: Int) {
    press(KEYCODE_DPAD_UP)
    repeat(right) { press(KEYCODE_DPAD_RIGHT) }
    press(KEYCODE_DPAD_CENTER)
}
