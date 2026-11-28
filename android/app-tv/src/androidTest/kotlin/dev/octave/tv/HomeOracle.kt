package dev.octave.tv

import android.view.KeyEvent

// What a viewer expects to have focus. Written from the intended behaviour, sharing nothing with the screens.
internal class HomeOracle {
    private enum class Area { BAR, ROWS, DETAILS }

    private var area = Area.ROWS
    private var row = 0
    private var tab = 0
    private var button = 0

    // Every row keeps its own place.
    private val columns = IntArray(ROW_LENGTHS.size)

    val inBar get() = area == Area.BAR
    val inDetails get() = area == Area.DETAILS

    // Keys that change what a viewer expects to have focus, so checked taps mostly move focus.
    val movingKeys: List<Int>
        get() = when (area) {
            Area.BAR -> buildList {
                if (tab > 0) add(KeyEvent.KEYCODE_DPAD_LEFT)
                if (tab < TABS - 1) add(KeyEvent.KEYCODE_DPAD_RIGHT)
                add(KeyEvent.KEYCODE_DPAD_DOWN)
            }
            Area.ROWS -> buildList {
                if (columns[row] > 0) add(KeyEvent.KEYCODE_DPAD_LEFT)
                if (columns[row] < ROW_LENGTHS[row] - 1) add(KeyEvent.KEYCODE_DPAD_RIGHT)
                if (row < ROW_LENGTHS.lastIndex) add(KeyEvent.KEYCODE_DPAD_DOWN)
                add(KeyEvent.KEYCODE_DPAD_UP)
                add(KeyEvent.KEYCODE_BACK)
                add(KeyEvent.KEYCODE_DPAD_CENTER)
            }
            Area.DETAILS -> buildList {
                if (button > 0) add(KeyEvent.KEYCODE_DPAD_LEFT)
                if (button < BUTTONS - 1) add(KeyEvent.KEYCODE_DPAD_RIGHT)
                add(KeyEvent.KEYCODE_BACK)
            }
        }

    val expected: String
        get() = when (area) {
            Area.BAR -> "tab $tab"
            Area.ROWS -> card()
            Area.DETAILS -> "${card()} button $button"
        }

    private fun card() = "row $row card ${columns[row]}"

    fun press(key: Int) = when (area) {
        Area.BAR -> pressInBar(key)
        Area.ROWS -> pressInRows(key)
        Area.DETAILS -> pressInDetails(key)
    }

    private fun pressInBar(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> tab = (tab - 1).coerceAtLeast(0)
            KeyEvent.KEYCODE_DPAD_RIGHT -> tab = (tab + 1).coerceAtMost(TABS - 1)
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                area = Area.ROWS
                row = 0
            }
        }
    }

    private fun pressInRows(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> columns[row] = (columns[row] - 1).coerceAtLeast(0)
            KeyEvent.KEYCODE_DPAD_RIGHT -> columns[row] = (columns[row] + 1).coerceAtMost(ROW_LENGTHS[row] - 1)
            KeyEvent.KEYCODE_DPAD_DOWN -> row = (row + 1).coerceAtMost(ROW_LENGTHS.lastIndex)
            KeyEvent.KEYCODE_DPAD_UP -> up()
            KeyEvent.KEYCODE_BACK -> enterBar()
            KeyEvent.KEYCODE_DPAD_CENTER -> {
                area = Area.DETAILS
                button = 0
            }
        }
    }

    private fun up() {
        if (row == 0) return enterBar()
        row -= 1
    }

    private fun enterBar() {
        area = Area.BAR
        tab = 0
    }

    private fun pressInDetails(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> button = (button - 1).coerceAtLeast(0)
            KeyEvent.KEYCODE_DPAD_RIGHT -> button = (button + 1).coerceAtMost(BUTTONS - 1)
            KeyEvent.KEYCODE_BACK -> area = Area.ROWS
        }
    }

    companion object {
        val ROW_LENGTHS = listOf(12, 1, 8, 3, 20, 5, 2, 9)
        private const val TABS = 5
        private const val BUTTONS = 3
    }
}
