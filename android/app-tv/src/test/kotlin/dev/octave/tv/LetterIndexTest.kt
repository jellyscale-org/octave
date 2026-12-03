package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// The letter index and Jump to a letter, written from screen 02's B5 and B18 and the TV supplement's F5 and F6.
// Films has titles under every letter but A, D, F, X and Z; the one title in another script files under #.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class LetterIndexTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Before
    fun open() {
        compose.openWithRemote(compose.activityRule.scenario)
        compose.openFilms()
    }

    // Right from the last column enters the letters at the current one; Right there does nothing.
    @Test
    fun rightFromTheLastColumnEntersTheLettersAtTheCurrentOne() {
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.assertFocused("Glasshouse")

        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Jump to G")
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Jump to G")
    }

    // Letters with no titles are skipped, and Up and Down stop at the ends.
    @Test
    fun upAndDownSkipLettersWithoutTitlesAndStopAtTheEnds() {
        enterAtB()

        listOf("C", "E", "G").forEach { letter ->
            compose.press(KEYCODE_DPAD_DOWN)
            compose.assertFocused("Jump to $letter")
        }
        repeat(4) { compose.press(KEYCODE_DPAD_UP) }
        compose.assertFocused("Jump to #")
        compose.press(KEYCODE_DPAD_UP)
        compose.assertFocused("Jump to #")
        repeat(25) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("Jump to Y")
    }

    // In title order the grid follows the letters, so the first title under one is in view.
    @Test
    fun theGridFollowsTheLetters() {
        enterAtB()
        // C, E, G, H, I, J, K, L, M.
        repeat(9) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.assertFocused("Jump to M")

        val card = compose.card("Midnight Laundromat").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue("the card is at $card", card.top >= 0 && card.bottom <= SAFE_FOOT)
    }

    @Test
    fun selectFocusesTheFirstTitleUnderTheLetter() {
        enterAtB()
        repeat(9) { compose.press(KEYCODE_DPAD_DOWN) }

        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused("Midnight Laundromat")
        compose.assertFocusedCaption()
    }

    // The first title under L is Lantern Ferry: The Long Quiet files under L too, after it.
    @Test
    fun leftAlsoChooses() {
        enterAtB()
        // C, E, G, H, I, J, K, L.
        repeat(8) { compose.press(KEYCODE_DPAD_DOWN) }

        compose.press(KEYCODE_DPAD_LEFT)

        compose.assertFocused("Lantern Ferry")
        compose.assertFocusedCaption()
    }

    @Test
    fun backReturnsToTheCardLeft() {
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.press(KEYCODE_DPAD_RIGHT)
        repeat(6) { compose.press(KEYCODE_DPAD_DOWN) }

        compose.press(KEYCODE_BACK)

        compose.assertFocused("Glasshouse")
        compose.assertFocusedCaption()
    }

    // Jump to a letter is always there and enters the letters at the current one.
    @Test
    fun jumpToALetterEntersAtTheCurrentLetter() {
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        repeat(2) { compose.press(KEYCODE_DPAD_UP) }
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Jump to a letter")

        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused("Jump to C")
    }

    // In another order, the letters start at the first with titles, and choosing one switches to title order and says
    // so under the count.
    @Test
    fun inAnotherOrderChoosingALetterSwitchesToTitleOrder() {
        sortByNewest()
        repeat(2) { compose.press(KEYCODE_DPAD_UP) }
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("Jump to #")
        // B, C, E, G, H, I, J, K, L, M, N.
        repeat(11) { compose.press(KEYCODE_DPAD_DOWN) }

        compose.press(KEYCODE_DPAD_CENTER)

        compose.assertFocused("Neon Allotment")
        compose.onNode(hasText("Sort: Title, A to Z")).assertIsDisplayed()
        compose.onNode(hasText("Sorted by title, A to Z, to jump to N.")).assertIsDisplayed()
        // Until the next change.
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.onNode(hasText("Sorted by title, A to Z, to jump to N.")).assertDoesNotExist()
    }

    // In another order, Left leaves the letters as Back does, changing nothing.
    @Test
    fun inAnotherOrderLeftLeavesTheLettersUnchanged() {
        sortByNewest()
        repeat(5) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.assertFocused("Jump to #")
        compose.press(KEYCODE_DPAD_DOWN)

        compose.press(KEYCODE_DPAD_LEFT)

        compose.assertFocused("Midnight Laundromat")
        compose.onNode(hasText("Sort: Newest added")).assertIsDisplayed()
    }

    // The letters follow the filters in use: only letters with titles shown can take focus.
    @Test
    fun theLettersFollowTheFilters() {
        compose.press(KEYCODE_DPAD_UP)
        repeat(2) { compose.press(KEYCODE_DPAD_RIGHT) }
        compose.press(KEYCODE_DPAD_CENTER)
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("Jump to G")

        listOf("N", "R", "V", "V").forEach { letter ->
            compose.press(KEYCODE_DPAD_DOWN)
            compose.assertFocused("Jump to $letter")
        }
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("Velvet Static")
    }

    // From Bumper Cars, the first card: Jump to a letter enters at its letter.
    private fun enterAtB() {
        repeat(2) { compose.press(KEYCODE_DPAD_UP) }
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused("Jump to B")
    }

    private fun sortByNewest() {
        repeat(2) { compose.press(KEYCODE_DPAD_UP) }
        compose.press(KEYCODE_DPAD_CENTER)
        repeat(2) { compose.press(KEYCODE_DPAD_DOWN) }
        compose.press(KEYCODE_DPAD_CENTER)
        compose.assertFocused(FILMS_NEWEST.first())
    }
}
