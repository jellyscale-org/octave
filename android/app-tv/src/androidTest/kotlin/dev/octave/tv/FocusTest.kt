package dev.octave.tv

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.SystemClock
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
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

private const val PRESSES = 500
private const val MOVE_QUIET_MILLIS = 300L

// Select and Back can change the whole screen, so they get longer.
private const val SCREEN_QUIET_MILLIS = 1_000L

// The test holds its own copy of the design's values, as it does of the expected focus: pink, the near-black
// ground, the two text colours, and the TV's safe area and sizes in dp. Screenshots may be a shade off.
private const val PINK_RGB = 0xFD79B0
private const val GROUND_RGB = 0x101010
private const val TEXT_PRIMARY_RGB = 0xFDFDFE
private const val TEXT_SECONDARY_RGB = 0xC9CFE4
private const val SHADE = 4
private const val SAFE_SIDE = 48
private const val SAFE_FOOT = 540 - 27
private const val RING_MIDDLE = 3
private const val CAPTION_LEAST = 30

// A card's foot: its second line, starting below the title's descenders, with the title's last line above.
private const val SECOND_LINE = 17
private const val CAPTION_FOOT = 36
private const val RING_REACH = 4

// Pixels in a line's exact colour: fewer than even a year draws.
private const val LINE_LEAST = 30

// Android reports a small control at its 48 dp touch target, centred on what is drawn.
private const val TOUCH_TARGET = 48
private const val TAB_HEIGHT = 32
private const val AVATAR = 28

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

// The binding gate: no wrong, lost or invisible focus in three runs of 500 checked single taps.
@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 34)
class FocusTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val remote = Remote(instrumentation.uiAutomation)

    @Test fun firstRun() = run(seed = 1)

    @Test fun secondRun() = run(seed = 2)

    @Test fun thirdRun() = run(seed = 3)

    // Where a failed run's screenshot is left for focus-gate.sh to fetch. One run per process method.
    private var failureShot = ""

    private fun run(seed: Int) {
        failureShot = "focus-gate-failure-seed$seed.png"
        val oracle = HomeOracle()
        val random = Random(seed)
        val tour = ArrayDeque(tour())
        val history = ArrayDeque<String>()
        var taps = 0

        openOctave()
        check(oracle, MOVE_QUIET_MILLIS) { "seed $seed, at start" }

        while (taps < PRESSES) {
            // Held keys and bursts are extra: only individually checked single taps count towards 500.
            val step = tour.removeFirstOrNull() ?: randomStep(random, oracle)
            history.addLast(describe(step))
            if (history.size > 12) history.removeFirst()

            perform(step) { "seed $seed, tap $taps of $PRESSES\nlast steps: ${history.joinToString()}" }
            step.keys.forEach(oracle::press)
            check(oracle, quietAfter(step)) {
                "seed $seed, tap $taps of $PRESSES\nlast steps: ${history.joinToString()}"
            }
            if (step is Step.Tap) taps++
        }
        Log.i("FocusTest", "seed $seed: $taps checked single taps, no wrong, lost or clipped focus")
    }

    private fun openOctave() {
        val context = instrumentation.targetContext
        val intent = Intent()
            .setClassName(context.packageName, "dev.octave.tv.MainActivity")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        instrumentation.setInTouchMode(false)
        instrumentation.startActivitySync(intent)
    }

    // Every run first visits each row to its end, the whole top bar, every tab and the risky key pairs, then
    // goes at random.
    private fun tour(): List<Step> = buildList {
        HomeOracle.ROW_SIZES.forEach { size ->
            add(Step.Hold(KEYCODE_DPAD_RIGHT, size + 1))
            add(Step.Tap(KEYCODE_DPAD_LEFT))
            add(Step.Tap(KEYCODE_DPAD_DOWN))
        }
        addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN, KEYCODE_BACK, KEYCODE_DPAD_DOWN))
        // The top bar to its end, the account button, and back into the rows.
        add(Step.Tap(KEYCODE_DPAD_UP))
        add(Step.Hold(KEYCODE_DPAD_RIGHT, HomeOracle.BAR_SIZE + 1))
        addAll(taps(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN))
        // Films, then Shows, each walked to its short last row; then Home again, which opens it afresh.
        addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER))
        addAll(gridWalk(FILM_TITLES.size))
        addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER))
        addAll(gridWalk(SHOW_TITLES.size))
        addAll(taps(KEYCODE_DPAD_LEFT, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN))
        // Home chosen again while its rows are scrolled.
        HomeOracle.ROW_SIZES.asReversed().forEach { size ->
            add(Step.Hold(KEYCODE_DPAD_RIGHT, size))
            add(Step.Tap(KEYCODE_DPAD_UP))
        }
        add(Step.Tap(KEYCODE_DPAD_DOWN))
        add(Step.Hold(KEYCODE_DPAD_RIGHT, HomeOracle.ROW_SIZES.first()))
        addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN))
        // Pairs with nothing between their keys. Each starts where its note says.
        add(Step.Burst(List(5) { KEYCODE_DPAD_DOWN }))
        add(Step.Burst(listOf(KEYCODE_BACK, KEYCODE_DPAD_DOWN)))
        add(Step.Burst(listOf(KEYCODE_DPAD_DOWN, KEYCODE_BACK)))
        // From the top bar.
        add(Step.Burst(listOf(KEYCODE_DPAD_DOWN, KEYCODE_BACK)))
        add(Step.Tap(KEYCODE_DPAD_DOWN))
        add(Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_CENTER)))
        add(Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_RIGHT)))
        add(Step.Burst(listOf(KEYCODE_BACK, KEYCODE_DPAD_DOWN)))
        add(Step.Burst(List(4) { KEYCODE_DPAD_UP }))
        // From the top bar: choosing Home and moving on at once.
        add(Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_RIGHT)))
    }

    // From the grid's first card: along its first row, down past the end from the last column, along the last
    // row, up a row, then Back and Down to the same card, and Back to the top bar.
    private fun gridWalk(titles: Int): List<Step> = buildList {
        add(Step.Hold(KEYCODE_DPAD_RIGHT, 7))
        repeat(titles / 6 + 1) { add(Step.Tap(KEYCODE_DPAD_DOWN)) }
        add(Step.Tap(KEYCODE_DPAD_RIGHT))
        add(Step.Hold(KEYCODE_DPAD_LEFT, 6))
        addAll(taps(KEYCODE_DPAD_UP, KEYCODE_BACK, KEYCODE_DPAD_DOWN, KEYCODE_BACK))
    }

    private fun taps(vararg keys: Int): List<Step> = keys.map { Step.Tap(it) }

    private fun randomStep(random: Random, oracle: HomeOracle): Step {
        if (oracle.inBar) return randomBarStep(random, oracle)
        val roll = random.nextInt(100)
        if (roll < 66) return Step.Tap(oracle.movingKeys.random(random))
        if (roll < 76) return Step.Hold(DIRECTIONS.random(random), random.nextInt(3, 10))
        if (roll < 86) return Step.Burst(List(random.nextInt(3, 7)) { DIRECTIONS.random(random) })
        if (roll < 88) return Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_CENTER))
        if (roll < 92) return Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_RIGHT))
        if (roll < 96) return Step.Burst(listOf(KEYCODE_DPAD_DOWN, KEYCODE_BACK))
        return Step.Burst(listOf(KEYCODE_BACK, KEYCODE_DPAD_DOWN))
    }

    // Back on the top bar leaves Octave, so it only follows a Down that leaves the bar first.
    private fun randomBarStep(random: Random, oracle: HomeOracle): Step {
        if (oracle.hasContent && random.nextInt(100) < 15) {
            return Step.Burst(listOf(KEYCODE_DPAD_DOWN, KEYCODE_BACK))
        }
        return Step.Tap(oracle.movingKeys.random(random))
    }

    private fun perform(step: Step, context: () -> String) {
        when (step) {
            is Step.Tap -> tapChecked(step.key, context)
            is Step.Hold -> remote.hold(step.key, step.presses)
            // Nothing is read between a burst's keys, which would slow them down: focus is checked after the burst.
            is Step.Burst -> step.keys.forEach(remote::tap)
        }
    }

    // Sample focus immediately after any single key that is not a screen change.
    private fun tapChecked(key: Int, context: () -> String) {
        remote.tap(key)
        if (key == KEYCODE_DPAD_CENTER || key == KEYCODE_BACK) return
        if (remote.focusNow() != null) return
        failShowing(screenshot(), "LOST focus right after ${keyCodeToString(key)}\n${context()}")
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
        val screenshot = screenshot()
        val problem = problemWith(focused, oracle.expected, screenshot)
        if (problem == null) return screenshot.recycle()
        failShowing(screenshot, "$problem\nexpected ${oracle.expected}, focused $focused\n${context()}")
    }

    // Keeps the screenshot that failed the check: what was on screen may be gone a moment later.
    private fun failShowing(screenshot: Bitmap, message: String) {
        File(instrumentation.targetContext.filesDir, failureShot).outputStream()
            .use { screenshot.compress(Bitmap.CompressFormat.PNG, 100, it) }
        fail(message)
    }

    // The emulator can time out a capture once; a failed capture must never read as a passing ring.
    private fun screenshot(): Bitmap {
        repeat(3) {
            val bitmap = instrumentation.uiAutomation.takeScreenshot()
            if (bitmap != null) return bitmap
            SystemClock.sleep(100)
        }
        throw AssertionError("NO SCREENSHOT")
    }

    private fun problemWith(focused: Focused?, expected: Expected, screenshot: Bitmap): String? {
        val label = focused?.label?.toString() ?: return "LOST focus"
        if (!isNamed(label, expected)) return "WRONG focus"
        if (!focused.visible) return "INVISIBLE focus"
        return when (expected) {
            is Expected.Card -> problemWithCard(focused.bounds, expected, screenshot)
            is Expected.Tab -> problemWithTab(focused.bounds, screenshot)
            Expected.Account -> problemWithAccount(focused.bounds, screenshot)
        }
    }

    private fun isNamed(label: String, expected: Expected): Boolean {
        if (expected is Expected.Card) return label.startsWith("${expected.name}, ")
        return label == expected.name
    }

    // The reported bounds are cut to what is on screen, so anything smaller than its full size is clipped.
    private fun problemWithCard(bounds: Rect, card: Expected.Card, screenshot: Bitmap): String? {
        if (!isAbout(bounds.width(), card.width)) return "CLIPPED focus"
        if (bounds.height() < px(card.pictureHeight + CAPTION_LEAST)) return "CLIPPED focus"
        val safe = bounds.left >= px(SAFE_SIDE) && bounds.right <= screenshot.width - px(SAFE_SIDE)
        if (!safe || bounds.bottom > px(SAFE_FOOT)) return "OUTSIDE THE SAFE AREA"
        if (!ringIsVisible(screenshot, bounds, card)) return "NO VISIBLE FOCUS RING"
        return problemWithCaption(bounds, screenshot)
    }

    // All four edges of the ring, which is drawn outside the picture.
    private fun ringIsVisible(screenshot: Bitmap, bounds: Rect, card: Expected.Card): Boolean {
        val out = px(RING_MIDDLE)
        val foot = bounds.top + px(card.pictureHeight)
        val middle = (bounds.top + foot) / 2
        val points = listOf(
            bounds.left - out to middle,
            bounds.right + out to middle,
            bounds.centerX() to bounds.top - out,
            bounds.centerX() to foot + out,
        )
        return points.all { (x, y) -> isShade(screenshot.getPixel(x, y), PINK_RGB) }
    }

    // Focus leaves the words as they were: on the ground with no fill, the title in the primary colour and the
    // second line in the secondary one. The ring alone shows which card has focus.
    private fun problemWithCaption(bounds: Rect, screenshot: Bitmap): String? {
        val foot = bounds.bottom - px(CAPTION_FOOT)
        val secondTop = bounds.bottom - px(SECOND_LINE)
        val reach = px(RING_REACH)
        val caption = Rect(bounds.left - reach, foot, bounds.right + reach, bounds.bottom)
        val beside = screenshot.getPixel(bounds.left - px(2), bounds.bottom - px(2))
        if (!isShade(beside, GROUND_RGB) || count(screenshot, caption, PINK_RGB) > 0) return "CAPTION FILL"

        val titleLine = Rect(bounds.left, foot, bounds.right, secondTop)
        if (count(screenshot, titleLine, TEXT_PRIMARY_RGB) < LINE_LEAST) return "NO CAPTION TITLE"
        val secondLine = Rect(bounds.left, secondTop, bounds.right, bounds.bottom)
        if (count(screenshot, secondLine, TEXT_SECONDARY_RGB) < LINE_LEAST) return "NO SECONDARY SECOND LINE"
        if (count(screenshot, secondLine, TEXT_PRIMARY_RGB) > 0) return "SECOND LINE NOT SECONDARY"
        return null
    }

    private fun count(screenshot: Bitmap, area: Rect, wanted: Int): Int =
        (area.top until area.bottom).sumOf { y ->
            (area.left until area.right).count { x -> isShade(screenshot.getPixel(x, y), wanted) }
        }

    // A focused tab is a pink block.
    private fun problemWithTab(bounds: Rect, screenshot: Bitmap): String? {
        if (!isAbout(bounds.height(), TOUCH_TARGET)) return "CLIPPED focus"
        val above = px((TOUCH_TARGET - TAB_HEIGHT) / 2 + 2)
        if (!isFilled(screenshot, bounds, px(2), above)) return "NO VISIBLE FOCUS FILL"
        return null
    }

    // The avatar fills pink inside its larger target.
    private fun problemWithAccount(bounds: Rect, screenshot: Bitmap): String? {
        val whole = isAbout(bounds.width(), TOUCH_TARGET) && isAbout(bounds.height(), TOUCH_TARGET)
        if (!whole) return "CLIPPED focus"
        val inset = px((TOUCH_TARGET - AVATAR) / 2 + 2)
        if (!isFilled(screenshot, bounds, inset, inset)) return "NO VISIBLE FOCUS FILL"
        return null
    }

    // The middle of each edge, away from the words.
    private fun isFilled(screenshot: Bitmap, bounds: Rect, aside: Int, above: Int): Boolean {
        val points = listOf(
            bounds.left + aside to bounds.centerY(),
            bounds.right - aside to bounds.centerY(),
            bounds.centerX() to bounds.top + above,
            bounds.centerX() to bounds.bottom - above,
        )
        return points.all { (x, y) -> isShade(screenshot.getPixel(x, y), PINK_RGB) }
    }

    private fun isShade(pixel: Int, wanted: Int): Boolean = listOf(16, 8, 0).all { shift ->
        abs((pixel shr shift and 0xFF) - (wanted shr shift and 0xFF)) <= SHADE
    }

    private fun isAbout(pixels: Int, dp: Int) = abs(pixels - px(dp)) <= 1

    private fun px(dp: Int): Int {
        val density = instrumentation.targetContext.resources.displayMetrics.density
        return (dp * density).roundToInt()
    }
}
