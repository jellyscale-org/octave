package dev.octave.tv

import android.view.KeyEvent
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

// Quick Left and Right along Home's rows, at default text only: from 130%, quick presses can still leave a card
// cut off or land beside it, as Compose's own scrolling of a row does.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = TV_1080P)
class HomeSidewaysQuickPressTest : HomeQuickPresses(textScale = 1f) {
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
            assertSettled("burst $burst ${pressed.map(KeyEvent::keyCodeToString)}")
        }
    }
}
