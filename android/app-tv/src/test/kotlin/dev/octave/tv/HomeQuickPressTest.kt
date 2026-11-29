package dev.octave.tv

import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

private val ROWS = listOf(
    listOf("Saltmarsh Radio", "Harbour of Small Lights", "Marrow Point", "Under the Pylons", "Nine Winters North"),
    listOf(
        "Velvet Interval",
        "Low Orbit Café",
        "Neon Allotment",
        "Blossom Freight",
        "The Tideline Choir",
        "Amber Crossing",
        "Moth and Meridian",
        "Rust Valley Lullaby",
    ),
)

// Where a viewer expects focus on Home: each row keeps its own place.
private class Expected {
    var row = 0
    private var onTopBar = false
    val places = IntArray(ROWS.size)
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

// Presses with nothing drawn between them on Home, at default and at the largest text. Once drawing has caught
// up, focus is where slow presses would have put it, on a card wholly inside the safe area with its ring.
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class HomeQuickPressTest(private val textScale: Float) {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val expected = Expected()

    @Before
    fun open() {
        RuntimeEnvironment.setFontScale(textScale)
        compose.openWithRemote(compose.activityRule.scenario)
    }

    @Test
    fun quickRightThenLeft() {
        slow(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT)
        quick(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_LEFT)
    }

    @Test
    fun quickLeftTwiceThenRightTwice() {
        slow(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT)
        quick(KEYCODE_DPAD_LEFT, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT)
    }

    @Test
    fun quickLeftThenRightAtTheEndOfARow() {
        slow(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT)
        quick(KEYCODE_DPAD_LEFT, KEYCODE_DPAD_RIGHT)
    }

    @Test
    fun quickRightDownUpReturnsToTheNewCard() = quick(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_UP)

    @Test
    fun quickRightBackDownReturnsToTheNewCard() = quick(KEYCODE_DPAD_RIGHT, KEYCODE_BACK, KEYCODE_DPAD_DOWN)

    @Test
    fun quickDownRightUpDownKeepsTheLowerRowsNewCard() =
        quick(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN)

    // Seeded, and nothing here waits on a clock of its own, so every run presses the same keys.
    @Test
    fun randomBursts() {
        val random = Random(1)
        val keys = listOf(
            KEYCODE_DPAD_LEFT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN,
        )

        repeat(60) { burst ->
            val pressed = mutableListOf<Int>()
            repeat(random.nextInt(2, 6)) {
                var key = keys.random(random)
                // Up from the first row would leave the rows.
                if (key == KEYCODE_DPAD_UP && expected.row == 0) key = KEYCODE_DPAD_DOWN
                pressed += key
                expected.press(key)
            }
            compose.pressTogether(*pressed.toIntArray())
            assertSettled("burst $burst ${pressed.map(android.view.KeyEvent::keyCodeToString)}")
        }
    }

    private fun slow(vararg keys: Int) {
        keys.forEach { key ->
            compose.press(key)
            expected.press(key)
        }
    }

    private fun quick(vararg keys: Int) {
        compose.pressTogether(*keys)
        keys.forEach(expected::press)
        assertSettled(keys.map(android.view.KeyEvent::keyCodeToString).toString())
    }

    private fun assertSettled(where: String) {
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

    companion object {
        const val SAFE_SIDE = 96
        const val SAFE_RIGHT = 1920 - 96
        const val SAFE_FOOT = 1080 - 54
        const val WIDE_CARD = 352
        const val POSTER_CARD = 216
        const val LARGE_PICTURE = 448

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "text at {0}")
        fun textScales(): List<Array<Any>> = listOf(arrayOf<Any>(1f), arrayOf<Any>(2f))
    }
}
