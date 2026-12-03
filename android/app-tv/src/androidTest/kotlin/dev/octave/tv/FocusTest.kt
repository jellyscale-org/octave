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

// The test holds its own copy of the design's values, as it does of the expected focus: pink,
// the two text colours, and the TV's safe area and sizes in dp. Screenshots may be a shade off.
private const val PINK_RGB = 0xF29AC0
private const val TEXT_PRIMARY_RGB = 0xECE8E1
private const val TEXT_SECONDARY_RGB = 0xAAA59D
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

// Android reports a small control at its 48 dp touch target, centred on what is drawn: a tab 28 dp tall and at least
// as wide as the target, and the round account button 28 dp across.
private const val TOUCH_TARGET = 48
private const val TAB_HEIGHT = 28
private const val AVATAR = 28

// Rows in a sheet are this tall, and this far apart, top to top: a row and the gap after it.
private const val SHEET_ROW_HEIGHT = 36
private const val SHEET_ROW_PITCH = 40
private val CLOCK_TIME = Regex("""^\d{1,2}:\d{2}( ?[APap]\.?[Mm]\.?)?$""")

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

    // The middle of Any time when last checked, the times being below it.
    private var anyTimeMiddle: Int? = null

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
            oracle.settle()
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

    // Every run first opens a film's page and a show's from Home, then visits each row to its end, the whole top bar,
    // every tab, a page from each grid and the risky key pairs, then goes at random.
    private fun tour(): List<Step> = buildList {
        addAll(homePages())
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
        // Films, then Shows, each walked through its letters to its short last row, then through its filters, Sort
        // and both sheets; then Home again, which opens it afresh. Each walk ends on the top bar.
        addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER))
        addAll(filmFromFilms())
        addAll(gridWalk())
        addAll(controlsWalk(upsToFilters = 6))
        addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER))
        addAll(showsFromShows())
        addAll(gridWalk())
        addAll(controlsWalk(upsToFilters = 4))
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

    // From the grid's first card: along its first row into the letters, down them while the grid follows, Left to
    // choose one, then down to the short last row and along it into the letters, Back to its last card, up a row, Back
    // and Down to the same card, and Back to the top bar.
    private fun gridWalk(): List<Step> = buildList {
        add(Step.Hold(KEYCODE_DPAD_RIGHT, 7))
        addAll(List(7) { Step.Tap(KEYCODE_DPAD_DOWN) })
        add(Step.Tap(KEYCODE_DPAD_RIGHT))
        add(Step.Hold(KEYCODE_DPAD_LEFT, 6))
        addAll(List(5) { Step.Tap(KEYCODE_DPAD_DOWN) })
        addAll(List(3) { Step.Tap(KEYCODE_DPAD_RIGHT) })
        addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_UP, KEYCODE_BACK, KEYCODE_DPAD_DOWN, KEYCODE_BACK))
    }

    // From the top bar: down to the card left and up to the quick filters, through Finish by's sheet and Back, each
    // filter on and off with the short row's end entering the letters, Sort's sheet to Newest added, the letters in
    // that order left unchanged and entered again to choose one, switching back to title order, Sort's sheet closed by
    // Back, and Back to the top bar.
    private fun controlsWalk(upsToFilters: Int): List<Step> = buildList {
        add(Step.Tap(KEYCODE_DPAD_DOWN))
        addAll(List(upsToFilters) { Step.Tap(KEYCODE_DPAD_UP) })
        addAll(List(4) { Step.Tap(KEYCODE_DPAD_RIGHT) })
        add(Step.Tap(KEYCODE_DPAD_CENTER))
        addAll(List(6) { Step.Tap(KEYCODE_DPAD_DOWN) })
        addAll(List(5) { Step.Tap(KEYCODE_DPAD_UP) })
        addAll(taps(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_CENTER, KEYCODE_BACK))
        addAll(taps(KEYCODE_DPAD_LEFT, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_UP))
        addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN))
        addAll(List(4) { Step.Tap(KEYCODE_DPAD_RIGHT) })
        addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_UP, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_CENTER))
        addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER))
        addAll(List(6) { Step.Tap(KEYCODE_DPAD_RIGHT) })
        addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_RIGHT))
        addAll(List(3) { Step.Tap(KEYCODE_DPAD_DOWN) })
        add(Step.Tap(KEYCODE_DPAD_CENTER))
        addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_UP, KEYCODE_DPAD_CENTER, KEYCODE_BACK))
        addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_BACK, KEYCODE_BACK))
    }

    private fun taps(vararg keys: Int): List<Step> = keys.map { Step.Tap(it) }

    private fun times(count: Int, key: Int): List<Step> = List(count) { Step.Tap(key) }

    // From Continue watching's first card: Recently added's first film opens its page, quickly too, and Back returns
    // to the card; then a show of numbered episodes. It ends where it began.
    private fun homePages(): List<Step> = buildList {
        addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER))
        addAll(filmWalk(actions = 2))
        add(Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN)))
        add(Step.Burst(listOf(KEYCODE_BACK, KEYCODE_DPAD_RIGHT)))
        add(Step.Tap(KEYCODE_DPAD_LEFT))
        add(Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_BACK)))
        add(Step.Hold(KEYCODE_DPAD_RIGHT, 8))
        add(Step.Tap(KEYCODE_DPAD_CENTER))
        addAll(numberedShowWalk())
        add(Step.Hold(KEYCODE_DPAD_LEFT, 8))
        add(Step.Tap(KEYCODE_DPAD_UP))
    }

    // From a film's page on its first action: along the actions to both ends, the keys that do nothing there, quick
    // pairs, and Back to the card.
    private fun filmWalk(actions: Int): List<Step> = buildList {
        addAll(times(actions, KEYCODE_DPAD_DOWN))
        addAll(times(actions, KEYCODE_DPAD_UP))
        addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_CENTER))
        add(Step.Burst(listOf(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN)))
        add(Step.Burst(listOf(KEYCODE_DPAD_UP, KEYCODE_DPAD_UP)))
        add(Step.Tap(KEYCODE_BACK))
    }

    // From a show's page whose episodes are known by number, two seasons of six: Tonight to Stop after and back,
    // both seasons, held Down to the end of one, Down straight after Left, and Back a part at a time.
    private fun numberedShowWalk(): List<Step> = buildList {
        add(Step.Tap(KEYCODE_DPAD_DOWN))
        addAll(times(4, KEYCODE_DPAD_RIGHT))
        addAll(taps(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_UP))
        addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_DOWN))
        add(Step.Hold(KEYCODE_DPAD_DOWN, 8))
        addAll(taps(KEYCODE_DPAD_UP, KEYCODE_BACK))
        add(Step.Burst(listOf(KEYCODE_DPAD_LEFT, KEYCODE_DPAD_DOWN)))
        addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_BACK, KEYCODE_BACK))
    }

    // From Films' first card: Nine Winters North, the third row's last card, its page, and back to the first card.
    private fun filmFromFilms(): List<Step> = buildList {
        addAll(times(2, KEYCODE_DPAD_DOWN))
        addAll(times(5, KEYCODE_DPAD_RIGHT))
        add(Step.Tap(KEYCODE_DPAD_CENTER))
        addAll(filmWalk(actions = 3))
        addAll(times(5, KEYCODE_DPAD_LEFT))
        addAll(times(2, KEYCODE_DPAD_UP))
    }

    // From Shows' first card: Saltmarsh Radio, under way in its second season, then Orrery Lane, whose seven
    // seasons are a list, each page and back to the first card.
    private fun showsFromShows(): List<Step> = buildList {
        addAll(times(2, KEYCODE_DPAD_DOWN))
        addAll(times(4, KEYCODE_DPAD_RIGHT))
        add(Step.Tap(KEYCODE_DPAD_CENTER))
        addAll(showUnderWayWalk())
        addAll(times(4, KEYCODE_DPAD_LEFT))
        addAll(times(2, KEYCODE_DPAD_UP))
        add(Step.Tap(KEYCODE_DPAD_DOWN))
        addAll(times(5, KEYCODE_DPAD_RIGHT))
        add(Step.Tap(KEYCODE_DPAD_CENTER))
        addAll(manySeasonsWalk())
        addAll(times(5, KEYCODE_DPAD_LEFT))
        add(Step.Tap(KEYCODE_DPAD_UP))
    }

    // Tonight: two episodes, Stop after on, back up to the action; the list from the place to its end, the next
    // season and its rows, back along the tabs, Right and Down together into another season, and Back out.
    private fun showUnderWayWalk(): List<Step> = buildList {
        addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_RIGHT))
        addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_UP))
        addAll(times(3, KEYCODE_DPAD_DOWN))
        add(Step.Hold(KEYCODE_DPAD_DOWN, 5))
        addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN))
        addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_UP, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_LEFT))
        add(Step.Burst(listOf(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_DOWN)))
        addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_UP, KEYCODE_DPAD_UP, KEYCODE_BACK))
    }

    // The Season button's list to its end, a season chosen and its rows, the list opened again and closed with Back,
    // and Back out.
    private fun manySeasonsWalk(): List<Step> = buildList {
        addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER))
        add(Step.Hold(KEYCODE_DPAD_DOWN, 8))
        addAll(taps(KEYCODE_DPAD_UP, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_BACK))
        add(Step.Tap(KEYCODE_DPAD_CENTER))
        add(Step.Burst(listOf(KEYCODE_DPAD_UP, KEYCODE_DPAD_UP)))
        addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_UP, KEYCODE_DPAD_UP, KEYCODE_BACK))
    }

    private fun randomStep(random: Random, oracle: HomeOracle): Step {
        if (oracle.inBar) return randomBarStep(random, oracle)
        val roll = random.nextInt(100)
        if (roll < 66) return Step.Tap(oracle.movingKeys.random(random))
        if (roll < 76) return Step.Hold(DIRECTIONS.random(random), random.nextInt(3, 10))
        if (roll < 86) return Step.Burst(List(random.nextInt(3, 7)) { DIRECTIONS.random(random) })
        // Select in Finish by's sheet would choose a time.
        if (roll < 92 && !oracle.maySelect) return Step.Tap(oracle.movingKeys.random(random))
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
            is Expected.Control -> problemWithControl(focused, expected, screenshot)
            is Expected.Row -> problemWithRow(focused, expected, screenshot)
            is Expected.TimeRow -> problemWithTimeRow(focused, expected, screenshot)
        }
    }

    private fun isNamed(label: String, expected: Expected): Boolean = when (expected) {
        is Expected.Card -> label.startsWith("${expected.name}, ")
        is Expected.Row -> label.startsWith("${expected.name}, ")
        is Expected.TimeRow -> CLOCK_TIME.matches(label)
        else -> label == expected.name
    }

    // A control is reported at least as large as a touch target, shared with its neighbours, so what is drawn is
    // found from where its name is drawn: level with it, and across, for a control narrower than a touch target, at
    // its middle, else at the middle of the width reported. What is drawn must be whole inside the safe area, with the
    // ring on all four sides of it.
    private fun problemWithControl(focused: Focused, control: Expected.Control, screenshot: Bitmap): String? {
        val middleY = focused.content.centerY()
        val middleX = if (control.width != null) focused.content.centerX() else focused.bounds.centerX()
        val halfWidth = control.width?.let { px(it) / 2 } ?: (focused.bounds.width() / 2)
        val halfHeight = px(control.height) / 2
        val drawn = Rect(middleX - halfWidth, middleY - halfHeight, middleX + halfWidth, middleY + halfHeight)
        val safe = drawn.left >= px(SAFE_SIDE) && drawn.right <= screenshot.width - px(SAFE_SIDE)
        if (!safe || drawn.top < 0 || drawn.bottom > px(SAFE_FOOT)) return "OUTSIDE THE SAFE AREA"
        val ringed = isRinged(screenshot, drawn, halfWidth + px(RING_MIDDLE), halfHeight + px(RING_MIDDLE))
        if (!ringed) return "NO VISIBLE FOCUS RING"
        if (control.name == "Any time") anyTimeMiddle = middleY
        return null
    }

    // An episode row is drawn as large as it is reported, the ring round all four sides.
    private fun problemWithRow(focused: Focused, row: Expected.Row, screenshot: Bitmap): String? =
        problemWithControl(focused, Expected.Control(row.name, height = row.height), screenshot)

    // A time is the row-th below Any time: the right row, not only a time.
    private fun problemWithTimeRow(focused: Focused, time: Expected.TimeRow, screenshot: Bitmap): String? {
        val anyTime = anyTimeMiddle ?: return "WRONG focus: a time before Any time was seen"
        val expectedMiddle = anyTime + time.row * px(SHEET_ROW_PITCH)
        if (abs(focused.content.centerY() - expectedMiddle) > px(2)) return "WRONG focus: another time"
        return problemWithControl(focused, Expected.Control(time.name, height = SHEET_ROW_HEIGHT), screenshot)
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

    // The focused card must keep both its lines of words drawn, in whatever text colour.
    private fun problemWithCaption(bounds: Rect, screenshot: Bitmap): String? {
        val foot = bounds.bottom - px(CAPTION_FOOT)
        val secondTop = bounds.bottom - px(SECOND_LINE)
        val titleLine = Rect(bounds.left, foot, bounds.right, secondTop)
        if (!hasWords(screenshot, titleLine)) return "NO CAPTION TITLE"
        val secondLine = Rect(bounds.left, secondTop, bounds.right, bounds.bottom)
        if (!hasWords(screenshot, secondLine)) return "NO CAPTION SECOND LINE"
        return null
    }

    private fun hasWords(screenshot: Bitmap, area: Rect): Boolean =
        listOf(TEXT_PRIMARY_RGB, TEXT_SECONDARY_RGB).sumOf { count(screenshot, area, it) } >= LINE_LEAST

    private fun count(screenshot: Bitmap, area: Rect, wanted: Int): Int =
        (area.top until area.bottom).sumOf { y ->
            (area.left until area.right).count { x -> isShade(screenshot.getPixel(x, y), wanted) }
        }

    // A focused tab has the ring round it, outside its full width and its drawn height.
    private fun problemWithTab(bounds: Rect, screenshot: Bitmap): String? {
        if (!isAbout(bounds.height(), TOUCH_TARGET)) return "CLIPPED focus"
        val out = px(TAB_HEIGHT / 2 + RING_MIDDLE)
        val sides = px(RING_MIDDLE)
        if (!isRinged(screenshot, bounds, bounds.width() / 2 + sides, out)) return "NO VISIBLE FOCUS RING"
        return null
    }

    // The round avatar has the ring round it, inside its larger target.
    private fun problemWithAccount(bounds: Rect, screenshot: Bitmap): String? {
        val whole = isAbout(bounds.width(), TOUCH_TARGET) && isAbout(bounds.height(), TOUCH_TARGET)
        if (!whole) return "CLIPPED focus"
        val out = px(AVATAR / 2 + RING_MIDDLE)
        if (!isRinged(screenshot, bounds, out, out)) return "NO VISIBLE FOCUS RING"
        return null
    }

    // The middle of each edge of a ring centred on the bounds, `across` and `down` from its centre.
    private fun isRinged(screenshot: Bitmap, bounds: Rect, across: Int, down: Int): Boolean {
        val points = listOf(
            bounds.centerX() - across to bounds.centerY(),
            bounds.centerX() + across to bounds.centerY(),
            bounds.centerX() to bounds.centerY() - down,
            bounds.centerX() to bounds.centerY() + down,
        )
        return points.all { (column, line) -> isShade(screenshot.getPixel(column, line), PINK_RGB) }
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
