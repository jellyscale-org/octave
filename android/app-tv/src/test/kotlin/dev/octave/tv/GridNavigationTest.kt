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

        compose.assertFocused("Bumper Cars")
        compose.assertFocusedCaption()
        compose.onNode(hasText("39 films")).assertIsDisplayed()
        compose.onNode(hasText("Sort: Title, A to Z")).assertIsDisplayed()
        compose.onNode(hasText("Jump to a letter")).assertIsDisplayed()
    }

    // Leading articles are ignored: The Long Quiet files under L, after Lantern Ferry.
    @Test
    fun filmsAreInTitleOrderWithLeadingArticlesIgnored() {
        compose.openFilms()

        FILMS_BY_TITLE.forEachIndexed { index, title ->
            compose.card(title).assert(SemanticsMatcher("is at ${index / 6}, ${index % 6}") {
                val place = it.config.getOrNull(SemanticsProperties.CollectionItemInfo)
                place?.rowIndex == index / 6 && place.columnIndex == index % 6
            })
            if (index % 6 == 5) compose.press(KEYCODE_DPAD_DOWN)
        }
    }

    @Test
    fun showsSayANewEpisodeOrElseTheNumberOfSeasons() {
        compose.openShows()

        compose.assertFocused("Atlas of Small Things")
        compose.onNode(hasText("27 shows")).assertIsDisplayed()
        compose.card("Atlas of Small Things").assertContentDescriptionEquals("Atlas of Small Things, 1 season")
        compose.card("Fieldwork").assertContentDescriptionEquals("Fieldwork, 3 seasons")
        compose.card("Kettle Hill Dispatch")
            .assertContentDescriptionEquals("Kettle Hill Dispatch, no picture, New episode")
    }

    // A card's name joins the title, its facts and the time left.
    @Test
    fun aStartedFilmSaysTheTimeLeft() {
        compose.openFilms()

        compose.card("Glasshouse").assertContentDescriptionEquals("Glasshouse, 2024, 51 minutes left")
    }

    @Test
    fun aCutTitleIsStillReadWholeInAGridOfRowsAndColumns() {
        compose.openFilms()
        repeat(5) { compose.press(KEYCODE_DPAD_DOWN) }
        repeat(2) { compose.press(KEYCODE_DPAD_RIGHT) }

        compose.assertFocused(LONG_FILM)
        compose.card(LONG_FILM)
            .assertContentDescriptionEquals("$LONG_FILM, no picture, 2013")
            .assert(SemanticsMatcher("is in the sixth row, third column") {
                val place = it.config.getOrNull(SemanticsProperties.CollectionItemInfo)
                place?.rowIndex == 5 && place.columnIndex == 2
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
        compose.assertFocused("Bumper Cars")
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Glasshouse")

        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused(ROW_TWO_END)
        repeat(6) { compose.press(KEYCODE_DPAD_LEFT) }
        compose.assertFocused(ROW_TWO_START)
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Bumper Cars")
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
        // The short row's last card is not in the last column: Right goes nowhere.
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused(LAST_FILM)

        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused(LONG_FILM)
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
        compose.screen().assertNoWords(compose.card(ROW_TWO_START).fetchSemanticsNode().boundsInRoot)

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
        compose.assertFocused("Bumper Cars")
    }

    @Test
    @Config(fontScale = 1.29f)
    fun everyRowStaysInTheSafeAreaJustBelowLargeText() {
        compose.openFilms()

        repeat(7) {
            assertTrue(compose.focusedBounds().bottom <= SAFE_FOOT)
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

    // Up from the grid reaches the quick filters, then Sort, then the screen's own tab. Down from the tab returns to
    // what had focus last, Sort, and Down from there to the filters and the card left.
    @Test
    fun upFromTheFirstRowReachesTheFiltersSortAndTheTabAndDownComesBack() {
        compose.openFilms()
        repeat(4) { compose.press(KEYCODE_DPAD_RIGHT) }

        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("All")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Sort: Title, A to Z")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Films")
        // Moving along the tabs changes nothing.
        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("Sort: Title, A to Z")

        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("All")
        compose.press(KEYCODE_DPAD_DOWN)
        compose.assertFocused("The Glass Sea")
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

        compose.assertFocused("Thistle and Tram")
        compose.assertFocusedCaption()
    }

    // From the quick filters, Sort or Jump to a letter, Back returns to the card left, not to the top bar.
    @Test
    fun backFromTheControlsAboveReturnsToTheGrid() {
        compose.openFilms()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("All")
        compose.press(KEYCODE_DPAD_RIGHT)

        compose.press(KEYCODE_BACK)
        compose.assertFocused("The Cartographer’s Daughter")

        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Jump to a letter")
        compose.press(KEYCODE_BACK)
        compose.assertFocused("The Cartographer’s Daughter")
        assertFalse(compose.activity.isFinishing)
    }

    // The quick filters and the buttons stop at their ends; Right never jumps from the filters to the letters.
    @Test
    fun theControlsAboveTheGridStopAtTheirEnds() {
        compose.openFilms()
        compose.press(KEYCODE_DPAD_UP)

        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("All")
        repeat(4) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Finish by: any time")

        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Sort: Title, A to Z")
        compose.press(KEYCODE_DPAD_LEFT)
        compose.assertFocused("Sort: Title, A to Z")
        repeat(2) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Jump to a letter")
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
        compose.assertFocused("Atlas of Small Things")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_BACK)

        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused(ROW_THREE_SECOND)
        compose.assertFocusedCaption()

        compose.press(KEYCODE_BACK)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("Crumb")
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
        compose.press(KEYCODE_BACK)

        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused("The Cartographer’s Daughter")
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
        compose.assertFocused("Bumper Cars")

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
        compose.assertFocusedCaption()
    }

    private companion object {
        const val ROW_TWO_START = "Grandad’s 80th"
        const val ROW_TWO_END = "Lantern Ferry"
        const val ROW_THREE_START = "The Long Quiet"
        const val ROW_THREE_SECOND = "Low Tide at Marrow Bay"
        const val ROW_FIVE_SECOND = "Seventh Tide"
    }
}

internal fun AndroidComposeTestRule<*, MainActivity>.openFilms() = openTab(1)

internal fun AndroidComposeTestRule<*, MainActivity>.openShows() = openTab(2)

private fun AndroidComposeTestRule<*, MainActivity>.openTab(right: Int) {
    press(KEYCODE_DPAD_UP)
    repeat(right) { press(KEYCODE_DPAD_RIGHT) }
    press(KEYCODE_DPAD_CENTER)
}
