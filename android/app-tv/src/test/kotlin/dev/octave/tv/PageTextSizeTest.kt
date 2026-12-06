package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Every control on a film's and a show's page reached with the remote, whole inside the safe area and ringed, at each
// text size the TV offers and at 200%: nothing is lost at large text.
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class PageTextSizeTest(private val textScale: Float) {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val large get() = textScale >= LARGE_TEXT

    @Before
    fun open() {
        RuntimeEnvironment.setFontScale(textScale)
        compose.openWithRemote(compose.activityRule.scenario)
        compose.setTheEvening()
    }

    @After
    fun restore() = restoreTheClock()

    @Test
    fun everyControlOnAFilmsPageIsReachedWhole() {
        compose.openNineWintersNorth(large)

        val rows = listOf(
            "Audio, English 5.1, original", "Subtitles, Off", "Version, 4K HDR, original", "Quality, Automatic",
        )
        // On the stage the round buttons sit beside Resume and the choices run Left and Right; from 130% each has
        // its own line.
        val along = if (large) KEYCODE_DPAD_DOWN else KEYCODE_DPAD_RIGHT
        assertFocusedWhole(RESUME)
        compose.press(along)
        assertFocusedWhole("Watched")
        compose.press(KEYCODE_DPAD_RIGHT)
        assertFocusedWhole("More")
        compose.press(KEYCODE_DPAD_CENTER)
        settle()
        assertFocusedWhole("Start over")
        compose.press(KEYCODE_BACK)
        if (large) compose.press(KEYCODE_DPAD_LEFT)
        rows.forEachIndexed { index, row ->
            compose.press(if (index == 0) KEYCODE_DPAD_DOWN else along)
            settle()
            assertFocusedWhole(row, roomHangs = !large)
        }

        // Below the stage, Cast and crew as one item, which opens About; Up returns to the first choice.
        if (!large) {
            compose.press(KEYCODE_DPAD_DOWN)
            settle()
            assertFocusedWhole("Cast and crew. Ingrid Hale, Maren Voss")
            compose.press(KEYCODE_DPAD_CENTER)
            assertAbout()
            compose.press(KEYCODE_BACK)
            compose.press(KEYCODE_DPAD_UP)
            settle()
            assertFocusedWhole(rows.first(), roomHangs = true)
        }

        // From 130% the people and facts follow the rows as a block, and open About.
        if (large) {
            compose.press(KEYCODE_DPAD_DOWN)
            settle()
            assertTrue(compose.focusedName().startsWith("Ingrid Hale, Maren Voss"))
            compose.assertFocusedInsideTheSafeArea("the people and facts at ${textScale * 100}%")
            compose.press(KEYCODE_DPAD_CENTER)
            assertAbout()
            compose.press(KEYCODE_BACK)
            compose.press(KEYCODE_DPAD_UP)
            settle()
        }

        // A menu shows every value whole, beside its row.
        if (large) repeat(rows.size - 1) { compose.press(KEYCODE_DPAD_UP) }
        compose.press(KEYCODE_DPAD_CENTER)
        listOf("English 5.1, original", "English stereo", "English, audio description", "French 5.1").forEachIndexed {
                index, value ->
            if (index > 0) compose.press(KEYCODE_DPAD_DOWN)
            assertFocusedWhole(value)
        }
        compose.press(KEYCODE_BACK)
        assertTrue(compose.focusedName().startsWith("Audio"))

        // Above Resume, past the watched button: the description's More and About; from 130% the description as a
        // block where it doesn't all show above Resume, as at 200%; at 130% it all shows, so Up stays on Resume.
        repeat(3) { compose.press(KEYCODE_DPAD_UP) }
        settle()
        if (textScale >= LARGEST_TEXT) {
            assertTrue(compose.focusedName().startsWith("A surveyor sent to map"))
            compose.assertFocusedInsideTheSafeArea("the description at ${textScale * 100}%")
            compose.press(KEYCODE_DPAD_CENTER)
            assertAbout()
            compose.press(KEYCODE_BACK)
            compose.press(KEYCODE_BACK)
        } else if (large) {
            assertFocusedWhole(RESUME)
        } else {
            assertFocusedWhole("More")
            compose.press(KEYCODE_DPAD_CENTER)
            assertAbout()
            compose.press(KEYCODE_BACK)
            compose.press(KEYCODE_DPAD_DOWN)
        }
        assertFocusedWhole(RESUME)
        compose.press(KEYCODE_BACK)
        compose.assertFocused("Nine Winters North")
    }

    @Test
    fun everyControlOnAShowsPageIsReachedWhole() {
        compose.openSaltmarshRadio(large)

        assertFocusedWhole("Resume episode 4, 22 minutes left, ends at 22:02")
        if (large) walkTheLargeShowPage() else walkTheShowStage()
    }

    // The stage: the watched button beside Resume, the choices along a row, then the tabs and the cards below it.
    private fun walkTheShowStage() {
        compose.press(KEYCODE_DPAD_RIGHT)
        assertFocusedWhole("Watched")
        compose.press(KEYCODE_DPAD_DOWN)
        listOf("Audio, English 5.1, original", "Subtitles, Off", "Quality, Automatic").forEachIndexed { index, choice ->
            if (index > 0) compose.press(KEYCODE_DPAD_RIGHT)
            assertFocusedWhole(choice, roomHangs = true)
        }
        compose.press(KEYCODE_DPAD_LEFT)
        assertSubtitlesMenuWhole()

        compose.press(KEYCODE_DPAD_DOWN)
        settle()
        assertFocusedWhole("Season 2", roomHangs = true)
        compose.press(KEYCODE_DPAD_RIGHT)
        assertFocusedWhole("Season 3", roomHangs = true)
        repeat(2) { compose.press(KEYCODE_DPAD_LEFT) }
        assertFocusedWhole("Season 1", roomHangs = true)
        compose.press(KEYCODE_DPAD_RIGHT)
        settle()

        compose.press(KEYCODE_DPAD_DOWN)
        val cards = listOf("4, The Night Ferry", "5, Interference", "6, Last Request", "7, Low Pressure")
        cards.forEachIndexed { index, card ->
            if (index > 0) compose.press(KEYCODE_DPAD_RIGHT)
            settle()
            assertEpisodeWhole(card)
        }
        repeat(3) { compose.press(KEYCODE_DPAD_LEFT) }
        settle()
        assertEpisodeMenuWhole()
        compose.press(KEYCODE_BACK)
        settle()
        assertFocusedWhole("Resume episode 4")
    }

    // From 130%, one column: the rows under Resume, then the episodes, with the seasons at their right.
    private fun walkTheLargeShowPage() {
        listOf("Audio, English 5.1, original", "Subtitles, Off", "Quality, Automatic").forEach { row ->
            compose.press(KEYCODE_DPAD_DOWN)
            assertFocusedWhole(row)
        }
        compose.press(KEYCODE_DPAD_UP)
        assertSubtitlesMenuWhole()

        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_DOWN)
        val rows = listOf("4, The Night Ferry", "5, Interference", "6, Last Request", "7, Low Pressure")
        rows.forEachIndexed { index, row ->
            if (index > 0) compose.press(KEYCODE_DPAD_DOWN)
            settle()
            assertEpisodeWhole(row)
        }

        compose.press(KEYCODE_DPAD_RIGHT)
        settle()
        assertFocusedWhole("Season 2")
        compose.press(KEYCODE_DPAD_DOWN)
        assertFocusedWhole("Season 3")
        repeat(2) { compose.press(KEYCODE_DPAD_UP) }
        assertFocusedWhole("Season 1")
        compose.press(KEYCODE_DPAD_DOWN)
        settle()

        compose.press(KEYCODE_DPAD_LEFT)
        settle()
        assertEpisodeMenuWhole()
        compose.press(KEYCODE_BACK)
        settle()
        assertFocusedWhole("Season 2")
    }

    // From Subtitles: its menu's values, then Back to it.
    private fun assertSubtitlesMenuWhole() {
        compose.press(KEYCODE_DPAD_CENTER)
        listOf("Off", "English", "English for deaf and hard of hearing").forEachIndexed { index, value ->
            if (index > 0) compose.press(KEYCODE_DPAD_DOWN)
            assertFocusedWhole(value)
        }
        compose.press(KEYCODE_BACK)
    }

    // The episode menu, held open from the viewer's place; Back returns to it.
    private fun assertEpisodeMenuWhole() {
        assertEpisodeWhole("4, The Night Ferry")
        compose.holdSelect()
        assertFocusedWhole("Resume")
        repeat(3) { compose.press(KEYCODE_DPAD_DOWN) }
        assertFocusedWhole("Episode page")
        compose.press(KEYCODE_BACK)
        settle()
        assertEpisodeWhole("4, The Night Ferry")
    }

    // An episode: from 130% a row, ringed all round; below it a card, ringed round its still.
    private fun assertEpisodeWhole(name: String) {
        if (large) return assertFocusedWhole(name)
        assertTrue("$name, focused ${compose.focusedName()}", compose.focusedName().startsWith(name))
        compose.assertFocusedInsideTheSafeArea("$name at ${textScale * 100}%")
        compose.assertRingAroundFocus(STILL_WIDTH)
    }

    private fun settle() = compose.mainClock.advanceTimeBy(SETTLE)

    // About, read as one block with the whole description and where the facts come from, inside the safe area.
    private fun assertAbout() {
        val where = "About at ${textScale * 100}%, focused ${compose.focusedName()}"
        assertTrue(where, compose.focusedName().startsWith("A surveyor sent to map"))
        assertTrue(where, compose.focusedName().endsWith(SOURCES))
        compose.assertFocusedInsideTheSafeArea(where)
    }

    private fun assertFocusedWhole(name: String, roomHangs: Boolean = false) {
        assertTrue("$name, focused ${compose.focusedName()}", compose.focusedName().startsWith(name))
        assertWhole(name, roomHangs)
    }

    private fun assertWhole(name: String, roomHangs: Boolean) {
        val where = "$name at ${textScale * 100}%, focused ${compose.focusedName()}"
        compose.assertFocusedInsideTheSafeArea(where, roomHangs)
        try {
            compose.assertRingAroundControl()
        } catch (unringed: AssertionError) {
            throw AssertionError("$where: ${unringed.message}", unringed)
        }
    }

    companion object {
        private const val RESUME = "Resume, 1 hour 12 minutes left, ends at 22:52"
        private const val LARGE_TEXT = 1.3f
        private const val LARGEST_TEXT = 2f
        private const val SOURCES = "Facts and pictures come from your server, which may take them from TMDB."
        private const val SETTLE = 1_000L

        // An episode card's still, which its ring goes round.
        private const val STILL_WIDTH = 344

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "text at {0}")
        fun textScales() = listOf(1.15f, 1.29f, 1.3f, 2f)
    }
}
