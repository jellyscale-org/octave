package dev.octave.tv

import android.graphics.Bitmap
import android.view.KeyEvent
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import dev.octave.tv.ui.theme.OctaveColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CARDS = 40
private const val INSET = 96f
private const val CAPTION_FOOT = 72

// Fewer pixels than even a year draws in its exact colour.
private const val SHOWN = 30

// Quick enough that each press lands while the row still glides from the last.
private const val TAP_FRAMES = 9
private const val TAPS = 12
private const val SETTLE_FRAMES = 90

// A card as drawn in one frame: where it is on screen and how many pixels of words its caption draws.
private data class Seen(val title: String, val left: Float, val right: Float, val words: Int)

// In the focused row a caption stays shown from when it appears until its card leaves at the start: never while
// it passes the right margin, and never as the row moves under it.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class HomeEdgeCaptionTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun noCaptionBlinksAsRightIsPressedAgainAndAgain() {
        compose.showToRemote(compose.activityRule.scenario, longRowHome(CARDS))
        val frames = mutableListOf<List<Seen>>()
        repeat(TAPS) {
            compose.send(KeyEvent(KeyEvent.ACTION_DOWN, KEYCODE_DPAD_RIGHT))
            compose.send(KeyEvent(KeyEvent.ACTION_UP, KEYCODE_DPAD_RIGHT))
            repeat(TAP_FRAMES) { frames += compose.drawn { compose.cards() } }
        }
        repeat(SETTLE_FRAMES) { frames += compose.drawn { compose.cards() } }
        assertNoCaptionVanishes(frames)
    }

    @Test
    fun noCaptionBlinksAsRightIsHeld() {
        val home = longRowHome(CARDS)
        compose.showToRemote(compose.activityRule.scenario, home)
        val frames = compose.holdWatching(KEYCODE_DPAD_RIGHT, presses = 25, everyMillis = 50) { compose.cards() }
        assertNoCaptionVanishes(frames)
    }

    // A screen a little wider than 1080p's leaves a poster at rest wholly on screen, in the right margin.
    @Test
    @Config(qualifiers = "w1040dp-h585dp-land-television-xhdpi-notouch-dpad")
    fun aCardAtRestInTheRightMarginShowsItsCaption() {
        compose.showToRemote(compose.activityRule.scenario, longRowHome(CARDS))
        compose.mainClock.advanceTimeByFrame()
        val screenWidth = compose.onRoot().fetchSemanticsNode().boundsInRoot.right
        val inMargin = compose.cards().single { it.left < screenWidth - INSET && it.right > screenWidth - INSET }
        assertTrue("$inMargin is cut by the edge", inMargin.right < screenWidth)
        assertTrue("$inMargin shows no caption", inMargin.words > SHOWN)
    }

    private fun assertNoCaptionVanishes(frames: List<List<Seen>>) {
        frames.zipWithNext().forEachIndexed { index, (before, after) ->
            val shown = before.filter { it.words > SHOWN }.map { it.title }.toSet()
            val vanished = after.filter { it.title in shown && it.left >= INSET && it.words == 0 }
            assertEquals("captions gone in frame ${index + 1}", emptyList<Seen>(), vanished)
        }
    }
}

private val anyCard = hasContentDescription("Poster ", substring = true) and hasClickAction()

// Every card laid out in the row, with the words drawn in its caption, which is the foot of the card.
private fun AndroidComposeTestRule<*, ComponentActivity>.cards(): List<Seen> {
    val screen = onRoot().captureToImage().asAndroidBitmap()
    return onAllNodes(anyCard).fetchSemanticsNodes().map { node ->
        val title = node.config.getOrNull(SemanticsProperties.ContentDescription)?.single().orEmpty()
        val card = node.boundsInRoot
        Seen(title.substringBefore(","), card.left, card.right, screen.words(card.copy(top = card.bottom - CAPTION_FOOT)))
    }
}

private fun Bitmap.words(area: Rect): Int =
    count(area, OctaveColors.textPrimary) + count(area, OctaveColors.textSecondary)
