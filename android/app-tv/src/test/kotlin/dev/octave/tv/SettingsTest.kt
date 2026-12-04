package dev.octave.tv

import android.view.KeyEvent
import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import dev.octave.tv.player.Players
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

private const val AUTOPLAY = "Play the next episode by itself"
private const val SKIP_STEP = "Skip back and forward by"

// Settings with the remote, written from screen 08 (its commonest tasks, B1 to B4, B13 and B14) and the TV
// supplement's N4 and N5.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class SettingsTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val players = mutableListOf<FakePlayer>()
    private val madeBefore = Players.make

    @Before
    fun open() {
        Players.make = { FakePlayer().also { players += it } }
        compose.openWithRemote(compose.activityRule.scenario)
        compose.setTheEvening()
    }

    @After
    fun restore() {
        Players.make = madeBefore
        restoreTheClock()
    }

    @Test
    fun theAccountButtonOpensSettingsOnPlaybackWithItsSettingsShowing() {
        compose.openSettings()

        assertEquals("Playback", compose.focusedName())
        // The group's row and the pane of its settings, named by the group.
        assertEquals(2, compose.onAllNodes(hasContentDescription("Playback")).fetchSemanticsNodes().size)
        // The top bar starts with Home: no wordmark.
        compose.onNode(hasContentDescription("Octave")).assertDoesNotExist()
        compose.onNode(hasContentDescription("$AUTOPLAY, On", substring = true)).assertIsDisplayed()
        compose.onNode(hasContentDescription("$SKIP_STEP, 10 seconds")).assertIsDisplayed()
    }

    // Screen 08's commonest task: Down, Right, Select from the first group; here the TV's first group is Playback.
    @Test
    fun theNextEpisodeTurnsOffInPlaceAndStaysOffAfterOctaveIsRebuilt() {
        compose.openSettings()

        compose.press(KEYCODE_DPAD_RIGHT)
        assertTrue(compose.focusedName().startsWith("$AUTOPLAY, On, A countdown shows first"))
        compose.onNode(hasText("A countdown shows first", substring = true)).assertIsDisplayed()
        compose.press(KEYCODE_DPAD_CENTER)
        compose.waitUntil(WAIT_MS) { compose.focusedName().startsWith("$AUTOPLAY, Off") }
        // Kept on the device.
        val kept = File(compose.activity.filesDir, "datastore/playback.preferences_pb")
        assertTrue(kept.isFile && kept.length() > 0)

        compose.activityRule.scenario.recreate()
        compose.waitForIdle()
        compose.openSettings()
        compose.onNode(hasContentDescription("$AUTOPLAY, Off", substring = true)).assertIsDisplayed()
    }

    // Saving fails: the switch keeps its old value, and the reason shows under the list.
    @Test
    fun aChoiceThatCannotBeKeptLeavesTheOldValueAndSaysWhy() {
        val folder = File(compose.activity.filesDir, "datastore")
        folder.mkdirs()
        assertTrue(folder.setWritable(false))
        try {
            compose.openSettings()
            compose.press(KEYCODE_DPAD_RIGHT)
            compose.press(KEYCODE_DPAD_CENTER)
            compose.waitUntil(WAIT_MS) {
                compose.onAllNodes(hasText("Something went wrong in Octave. Try again.")).fetchSemanticsNodes().isNotEmpty()
            }
            assertTrue(compose.focusedName().startsWith("$AUTOPLAY, On"))
        } finally {
            folder.setWritable(true)
        }
    }

    @Test
    fun aChosenSkipStepIsCheckedAndTheBackOfTheListChangesNothing() {
        compose.openSettings()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_DOWN)

        // The step in use is checked and focused, and a screen reader hears it is the one selected.
        compose.press(KEYCODE_DPAD_CENTER)
        assertEquals("10 seconds", compose.focusedName())
        compose.onNode(isFocused()).assertIsSelected()
        compose.onNode(hasContentDescription("5 seconds")).assertIsNotSelected()
        assertEquals(2, compose.onAllNodes(hasContentDescription(SKIP_STEP)).fetchSemanticsNodes().size)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_BACK)
        assertEquals("$SKIP_STEP, 10 seconds", compose.focusedName())

        compose.press(KEYCODE_DPAD_CENTER)
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_LEFT)
        assertEquals("$SKIP_STEP, 10 seconds", compose.focusedName())

        compose.press(KEYCODE_DPAD_CENTER)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.waitUntil(WAIT_MS) { compose.focusedName() == "$SKIP_STEP, 30 seconds" }
    }

    @Test
    fun thePlayerSkipsByTheStepChosenAndShowsItsPair() {
        compose.openSettings()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.waitUntil(WAIT_MS) { compose.focusedName() == "$SKIP_STEP, 5 seconds" }
        repeat(3) { compose.press(KEYCODE_BACK) }
        compose.press(KEYCODE_DPAD_DOWN)

        // Films, Nine Winters North, Resume.
        compose.openNineWintersNorth()
        compose.press(KEYCODE_DPAD_CENTER)
        compose.waitUntil(WAIT_MS) { players.isNotEmpty() }
        compose.waitForIdle()
        val start = players.last().position
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals(start + 5_000, players.last().position)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.onNode(hasContentDescription("Forward 5 seconds")).assertIsDisplayed()
        compose.onNode(hasContentDescription("Back 5 seconds")).assertIsDisplayed()
    }

    // Back steps out a part at a time: the settings, the groups, the account button, then the screen Settings was
    // opened from, still on the account button.
    @Test
    fun backStepsOutAPartAtATimeToTheAccountButtonOnHome() {
        compose.openSettings()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_RIGHT)
        assertEquals("Version, 0.1.0", compose.focusedName())

        compose.press(KEYCODE_BACK)
        assertEquals("About Octave", compose.focusedName())
        compose.press(KEYCODE_BACK)
        assertEquals("Account", compose.focusedName())
        compose.press(KEYCODE_BACK)
        compose.waitForIdle()
        assertEquals("Account", compose.focusedName())
        compose.onNode(hasContentDescription("Playback")).assertDoesNotExist()

        // Down goes into Home again.
        compose.press(KEYCODE_DPAD_DOWN)
        assertTrue(compose.focusedName().startsWith("Saltmarsh Radio"))
    }

    // Up from the first line lands on the account button; Down returns to where focus was.
    @Test
    fun upFromTheFirstLineReachesTheAccountButtonAndDownComesBack() {
        compose.openSettings()
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_UP)
        assertEquals("Account", compose.focusedName())
        compose.press(KEYCODE_DPAD_DOWN)
        assertTrue(compose.focusedName().startsWith(AUTOPLAY))

        // A tab chosen from Settings' top bar opens it.
        compose.press(KEYCODE_DPAD_UP)
        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_LEFT)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.waitForIdle()
        compose.onNode(hasContentDescription("Playback")).assertDoesNotExist()
        assertNotEquals("Account", compose.focusedName())
    }

    // Leaving a licence's text, focus stays in Settings in the same step, before the list it returns to is drawn.
    @Test
    fun focusIsNeverLostBetweenOneLevelAndTheNext() {
        compose.openSettings()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_CENTER)
        compose.press(KEYCODE_DPAD_CENTER)
        assertTrue(compose.focusedName().startsWith("Octave, GNU General Public License"))

        compose.mainClock.autoAdvance = false
        compose.runOnUiThread {
            compose.activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KEYCODE_DPAD_LEFT))
            compose.activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KEYCODE_DPAD_LEFT))
        }
        assertEquals(1, compose.onAllNodes(isFocused()).fetchSemanticsNodes().size)

        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals("Octave, GNU General Public License 3.0 or later", compose.focusedName())
    }

    @Test
    fun everyLicenceOpensItsWholeTextWhichScrolls() {
        compose.openSettings()
        compose.press(KEYCODE_DPAD_DOWN)
        compose.press(KEYCODE_DPAD_RIGHT)
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals("Licences", compose.focusedName())
        compose.press(KEYCODE_DPAD_CENTER)

        val licences = listOf(
            "Octave, GNU General Public License 3.0 or later" to "Octave is free software",
            "FFmpeg 7.1.6, GNU Lesser General Public License 2.1 or later" to "This app contains FFmpeg 7.1.6",
            "Android Jetpack, with Compose, Media3 and DataStore, Apache License 2.0" to "Android Jetpack (AndroidX)",
            "Kotlin and its kotlinx libraries, Apache License 2.0" to "The Kotlin standard library",
            "Guava, Apache License 2.0" to "Guava: Google Core Libraries",
            "OkHttp, Apache License 2.0" to "OkHttp.",
            "Protocol Buffers, inside DataStore, BSD 3-Clause License" to "Copyright 2008 Google Inc.",
            "Public Suffix List, inside OkHttp, Mozilla Public License 2.0" to "The Public Suffix List, which OkHttp",
            "Geist, SIL Open Font License 1.1" to "Copyright 2024 The Geist Project Authors",
            "Geist Serif, SIL Open Font License 1.1" to "Copyright 2026 The Geist Project Authors",
        )
        licences.forEachIndexed { index, (name, start) ->
            if (index > 0) compose.press(KEYCODE_DPAD_DOWN)
            assertEquals(name, compose.focusedName())
            compose.press(KEYCODE_DPAD_CENTER)
            assertTrue(compose.focusedName(), compose.focusedName().startsWith("$name. $start"))
            compose.press(KEYCODE_DPAD_LEFT)
            assertEquals(name, compose.focusedName())
        }

        // The FFmpeg notice, then the whole LGPL, a screenful at a time.
        repeat(licences.size - 2) { compose.press(KEYCODE_DPAD_UP) }
        compose.press(KEYCODE_DPAD_CENTER)
        assertTrue(compose.focusedName().endsWith("That's all there is to it!"))
        assertEquals(0f, compose.focusedScroll())
        compose.press(KEYCODE_DPAD_DOWN)
        val screenful = compose.focusedScroll()
        assertTrue("scrolled $screenful", screenful > 0f)
        compose.press(KEYCODE_DPAD_DOWN)
        assertEquals(2 * screenful, compose.focusedScroll(), 1f)
        compose.press(KEYCODE_DPAD_UP)
        assertEquals(screenful, compose.focusedScroll(), 1f)

        // Back out to the licences, About's settings, the groups.
        compose.press(KEYCODE_BACK)
        assertTrue(compose.focusedName().startsWith("FFmpeg"))
        compose.press(KEYCODE_BACK)
        assertEquals("Licences", compose.focusedName())
        compose.press(KEYCODE_BACK)
        assertEquals("About Octave", compose.focusedName())
    }
}

// How far the focused words have scrolled, in pixels.
private fun AndroidComposeTestRule<*, *>.focusedScroll(): Float =
    onNode(isFocused()).fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange].value()

// From Home's opening focus: Up, Right past Films, Shows and Search to the account button, Select.
internal fun AndroidComposeTestRule<*, MainActivity>.openSettings() {
    press(KEYCODE_DPAD_UP)
    repeat(4) { press(KEYCODE_DPAD_RIGHT) }
    assertEquals("Account", focusedName())
    press(KEYCODE_DPAD_CENTER)
}

private const val WAIT_MS = 5_000L
