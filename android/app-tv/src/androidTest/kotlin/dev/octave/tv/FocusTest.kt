package dev.octave.tv

import android.content.Intent
import android.util.Log
import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP
import android.view.KeyEvent.keyCodeToString
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs
import kotlin.random.Random

private const val PRESSES = 500
private const val MOVE_QUIET_MILLIS = 300L

// Opening and closing a title cross-fades for 700 ms.
private const val SCREEN_QUIET_MILLIS = 1_000L

private val DIRECTIONS = listOf(KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_RIGHT)

private sealed interface Step {
    val keys: List<Int>

    data class Tap(val key: Int) : Step {
        override val keys = listOf(key)
    }

    data class Hold(val key: Int, val presses: Int) : Step {
        override val keys = List(presses) { key }
    }

    // Separate presses with no pause between them.
    data class Burst(override val keys: List<Int>) : Step
}

// The binding gate: no wrong, lost or invisible focus in three runs of 500 presses.
@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 34)
class FocusTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val remote = Remote(instrumentation.uiAutomation)

    @Test fun firstRun() = run(seed = 1)

    @Test fun secondRun() = run(seed = 2)

    @Test fun thirdRun() = run(seed = 3)

    private fun run(seed: Int) {
        val oracle = HomeOracle()
        val random = Random(seed)
        val tour = ArrayDeque(tour())
        val history = ArrayDeque<String>()
        var pressed = 0

        openHarness()
        check(oracle, MOVE_QUIET_MILLIS) { "seed $seed, at start" }

        while (pressed < PRESSES) {
            val step = fit(tour.removeFirstOrNull() ?: randomStep(random, oracle), PRESSES - pressed)
            history.addLast(describe(step))
            if (history.size > 12) history.removeFirst()

            perform(step)
            step.keys.forEach(oracle::press)
            pressed += step.keys.size

            check(oracle, quietAfter(step)) { "seed $seed, press $pressed\nlast steps: ${history.joinToString()}" }
        }
        Log.i("FocusTest", "seed $seed: $pressed presses, no wrong, lost or clipped focus")
    }

    private fun openHarness() {
        val context = instrumentation.targetContext
        val intent = Intent()
            .setClassName(context.packageName, "dev.octave.tv.harness.HarnessActivity")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        instrumentation.setInTouchMode(false)
        instrumentation.startActivitySync(intent)
    }

    // Every run first visits each row to its end, the top bar and a title, then goes at random.
    private fun tour(): List<Step> = buildList {
        HomeOracle.ROW_LENGTHS.forEach { length ->
            add(Step.Hold(KEYCODE_DPAD_RIGHT, length + 1))
            add(Step.Tap(KEYCODE_DPAD_LEFT))
            add(Step.Tap(KEYCODE_DPAD_DOWN))
        }
        add(Step.Tap(KEYCODE_DPAD_CENTER))
        add(Step.Tap(KEYCODE_DPAD_RIGHT))
        add(Step.Tap(KEYCODE_BACK))
        add(Step.Hold(KEYCODE_DPAD_UP, HomeOracle.ROW_LENGTHS.size))
        add(Step.Tap(KEYCODE_DPAD_RIGHT))
        add(Step.Tap(KEYCODE_DPAD_DOWN))
        add(Step.Burst(List(5) { KEYCODE_DPAD_DOWN }))
        add(Step.Tap(KEYCODE_BACK))
        add(Step.Tap(KEYCODE_DPAD_DOWN))
    }

    private fun randomStep(random: Random, oracle: HomeOracle): Step {
        if (oracle.inDetails) return Step.Tap((DIRECTIONS + KEYCODE_BACK + KEYCODE_BACK).random(random))
        val roll = random.nextInt(100)
        if (roll < 45) return Step.Tap(DIRECTIONS.random(random))
        if (roll < 65) return Step.Hold(DIRECTIONS.random(random), random.nextInt(3, 13))
        if (roll < 85) return Step.Burst(List(random.nextInt(3, 9)) { DIRECTIONS.random(random) })
        if (roll < 93) return Step.Tap(KEYCODE_DPAD_CENTER)
        // Back from the top bar leaves the app.
        if (oracle.inBar) return Step.Tap(KEYCODE_DPAD_DOWN)
        return Step.Tap(KEYCODE_BACK)
    }

    private fun fit(step: Step, left: Int): Step {
        if (step.keys.size <= left) return step
        return Step.Burst(step.keys.take(left))
    }

    private fun perform(step: Step) = when (step) {
        is Step.Tap -> remote.tap(step.key)
        is Step.Hold -> remote.hold(step.key, step.presses)
        is Step.Burst -> step.keys.forEach(remote::tap)
    }

    private fun quietAfter(step: Step): Long {
        val changesScreen = step.keys.any { it == KEYCODE_DPAD_CENTER || it == KEYCODE_BACK }
        if (changesScreen) return SCREEN_QUIET_MILLIS
        return MOVE_QUIET_MILLIS
    }

    private fun describe(step: Step): String {
        val names = step.keys.map { keyCodeToString(it).removePrefix("KEYCODE_").removePrefix("DPAD_") }
        return when (step) {
            is Step.Tap -> names.first()
            is Step.Hold -> "hold ${names.first()} x${step.presses}"
            is Step.Burst -> "burst $names"
        }
    }

    private fun check(oracle: HomeOracle, quietMillis: Long, context: () -> String) {
        val focused = remote.settledFocus(quietMillis)
        val problem = problemWith(focused, oracle.expected) ?: return
        fail("$problem\nexpected ${oracle.expected}, focused $focused\n${context()}")
    }

    private fun problemWith(focused: Focused?, expected: String): String? {
        if (focused?.label == null) return "LOST focus"
        if (focused.label != expected) return "WRONG focus"
        if (!focused.visible) return "INVISIBLE focus"
        // The reported bounds are cut to what is on screen, so anything smaller than its full size is clipped.
        val (width, height) = sizeInDp(expected)
        val density = instrumentation.targetContext.resources.displayMetrics.density
        val wholeWidth = abs(focused.bounds.width() - width * density) <= 1
        val wholeHeight = abs(focused.bounds.height() - height * density) <= 1
        if (wholeWidth && wholeHeight) return null
        return "CLIPPED focus"
    }

    private fun sizeInDp(label: String): Pair<Int, Int> {
        if (label.startsWith("tab")) return 120 to 48
        if (label.contains("button")) return 160 to 48
        return 160 to 90
    }
}
