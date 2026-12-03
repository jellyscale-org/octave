package dev.octave.tv

import android.view.KeyEvent
import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.robolectric.RuntimeEnvironment

private val ROWS = listOf(
    listOf("Saltmarsh Radio", "Nine Winters North", "Glasshouse", "Velvet Static", "Harbour Lights", "Signal Fires"),
    listOf(
        "The Long Quiet",
        "East of the Orchard",
        "Paper Lanterns",
        "Hum",
        "Copper Sky",
        "Midnight Laundromat",
        "Low Tide at Marrow Bay",
        "The Cartographer’s Daughter",
        "The Understudies",
        "Atlas of Small Things",
        "Ironwood",
        "Fieldwork",
        "Pip and the Paper Boats",
        "Crumb",
        "Tape 7",
        "Snow Day",
        "The Glass Sea",
    ),
)

// Where a viewer expects focus on Home: each row keeps its own place.
internal class ExpectedHome {
    var row = 0
    private var onTopBar = false
    private val places = IntArray(ROWS.size)
    val card get() = ROWS[row][places[row]]

    fun press(key: Int) {
        when (key) {
            KEYCODE_DPAD_LEFT -> places[row] = (places[row] - 1).coerceAtLeast(0)
            KEYCODE_DPAD_RIGHT -> places[row] = (places[row] + 1).coerceAtMost(ROWS[row].lastIndex)
            KEYCODE_DPAD_UP -> row = 0
            KEYCODE_DPAD_DOWN -> down()
            // Back goes to the top bar, from which Down returns to the first row.
            KEYCODE_BACK -> {
                onTopBar = true
                row = 0
            }
        }
    }

    private fun down() {
        row = if (onTopBar) 0 else 1
        onTopBar = false
    }
}

// Presses with nothing drawn between them on Home. Once drawing has caught up, focus is where slow presses would
// have put it, on a card wholly inside the safe area with its ring.
abstract class HomeQuickPresses(private val textScale: Float) {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    internal val expected = ExpectedHome()

    @Before
    fun open() {
        RuntimeEnvironment.setFontScale(textScale)
        compose.openWithRemote(compose.activityRule.scenario)
    }

    protected fun slow(vararg keys: Int) {
        keys.forEach { key ->
            compose.press(key)
            expected.press(key)
        }
    }

    protected fun quick(vararg keys: Int) {
        compose.pressTogether(*keys)
        keys.forEach(expected::press)
        assertSettled(keys.map(KeyEvent::keyCodeToString).toString())
    }

    // Presses one drawn frame apart, as from a stalled screen catching up or a very quick thumb.
    protected fun frameApart(vararg keys: Int) {
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        keys.forEach { key ->
            compose.runOnUiThread {
                compose.activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, key))
                compose.activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, key))
            }
            compose.mainClock.advanceTimeByFrame()
            expected.press(key)
        }
        compose.mainClock.autoAdvance = true
        assertSettled(keys.map(KeyEvent::keyCodeToString).toString() + " a frame apart")
    }

    protected fun assertSettled(where: String) {
        compose.waitForIdle()
        compose.assertFocused(expected.card)
        val bounds = compose.focusedBounds()
        val whole = bounds.width >= fullWidth() && bounds.left >= SAFE_SIDE && bounds.right <= SAFE_RIGHT
        assertTrue("$where: ${expected.card} is at $bounds", whole && bounds.bottom <= SAFE_FOOT)
        compose.assertRingAroundFocus(pictureWidth())
    }

    private fun isLarge() = textScale >= 1.3f

    // A card's whole width: one large card fills the safe area.
    private fun fullWidth(): Int {
        if (isLarge()) return SAFE_RIGHT - SAFE_SIDE
        if (expected.row == 0) return WIDE_CARD
        return POSTER_CARD
    }

    private fun pictureWidth(): Int? = if (isLarge()) LARGE_PICTURE else null

    private companion object {
        const val SAFE_SIDE = 96
        const val SAFE_RIGHT = 1920 - 96
        const val SAFE_FOOT = 1080 - 54
        const val WIDE_CARD = 352
        const val POSTER_CARD = 216
        const val LARGE_PICTURE = 448
    }
}
