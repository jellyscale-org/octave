package dev.octave.tv

import android.view.KeyEvent
import android.view.KeyEvent.KEYCODE_BACK
import android.view.KeyEvent.KEYCODE_DPAD_CENTER
import android.view.KeyEvent.KEYCODE_DPAD_DOWN
import android.view.KeyEvent.KEYCODE_DPAD_LEFT
import android.view.KeyEvent.KEYCODE_DPAD_RIGHT
import android.view.KeyEvent.KEYCODE_DPAD_UP

// What a viewer expects to have focus in Settings. Written from the intended behaviour (screen 08, B1 to B4 and B14,
// and the TV supplement's N4) with its own copy of the names: it shares nothing with the app.
private val GROUPS = listOf("Playback", "About Octave")
private const val PLAYBACK = 0
private val STEPS = listOf(5, 10, 30)
private val LICENCES = listOf(
    "Octave, GNU General Public License 3.0 or later",
    "FFmpeg 7.1.6, GNU Lesser General Public License 2.1 or later",
    "Android Jetpack, with Compose, Media3 and DataStore, Apache License 2.0",
    "Kotlin and its kotlinx libraries, Apache License 2.0",
    "Guava, Apache License 2.0",
    "OkHttp and Okio, Apache License 2.0",
    "Protocol Buffers, inside DataStore, BSD 3-Clause License",
    "Public Suffix List, inside OkHttp, Mozilla Public License 2.0",
    "Geist, SIL Open Font License 1.1",
    "Geist Serif, SIL Open Font License 1.1",
)

private const val ROW_HEIGHT = 36

private enum class SettingsLevel { Groups, Settings, Choices, Licences, Text }

internal class SettingsOracle {
    private var level = SettingsLevel.Groups
    private var group = PLAYBACK
    private var setting = 0
    private var choice = 0
    private var licence = 0

    val expected: Expected
        get() = when (level) {
            SettingsLevel.Groups -> row(GROUPS[group])
            SettingsLevel.Settings -> row(settingName())
            SettingsLevel.Choices -> row("${STEPS[choice]} seconds")
            // A name and its licence, taller than a touch target: reported as drawn.
            SettingsLevel.Licences -> Expected.Block(LICENCES[licence])
            // A licence's text is read after its name.
            SettingsLevel.Text -> Expected.Block("${LICENCES[licence]}. ")
        }

    // A row of one line, 36 dp tall, which Android reports at its 48 dp touch target. Read by its start: a setting's
    // help follows its value.
    private fun row(name: String) = Expected.Control(name, height = ROW_HEIGHT, named = Naming.Start)

    private fun settingName(): String {
        if (group == PLAYBACK && setting == 0) return "Play the next episode by itself, ${if (autoplay) "On" else "Off"}"
        if (group == PLAYBACK) return "Skip back and forward by, $step seconds"
        if (setting == 0) return "Version, "
        return "Licences"
    }

    // Answers whether focus went up to the account button.
    fun press(key: Int): Boolean = when (level) {
        SettingsLevel.Groups -> pressInGroups(key)
        SettingsLevel.Settings -> pressInSettings(key)
        SettingsLevel.Choices -> pressInList(key, STEPS.lastIndex, { choice }, { choice = it }) {
            step = STEPS[choice]
            level = SettingsLevel.Settings
        }
        SettingsLevel.Licences -> pressInLicences(key)
        SettingsLevel.Text -> pressInText(key)
    }

    private fun pressInGroups(key: Int): Boolean {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> {
                if (group == 0) return true
                group -= 1
                setting = 0
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> if (group < GROUPS.lastIndex) {
                group += 1
                setting = 0
            }
            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_CENTER -> {
                setting = 0
                level = SettingsLevel.Settings
            }
            KeyEvent.KEYCODE_BACK -> return true
        }
        return false
    }

    private fun pressInSettings(key: Int): Boolean {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> {
                if (setting == 0) return true
                setting -= 1
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> setting = 1
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_BACK -> level = SettingsLevel.Groups
            KeyEvent.KEYCODE_DPAD_CENTER -> select()
        }
        return false
    }

    private fun select() {
        if (group == PLAYBACK && setting == 0) {
            autoplay = !autoplay
            return
        }
        if (group == PLAYBACK) {
            choice = STEPS.indexOf(step)
            level = SettingsLevel.Choices
            return
        }
        if (setting == 0) return
        licence = 0
        level = SettingsLevel.Licences
    }

    // A list opened from the left: Left and Back return to what opened it, unchanged.
    private fun pressInList(key: Int, last: Int, at: () -> Int, move: (Int) -> Unit, choose: () -> Unit): Boolean {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> move((at() - 1).coerceAtLeast(0))
            KeyEvent.KEYCODE_DPAD_DOWN -> move((at() + 1).coerceAtMost(last))
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_BACK -> level = SettingsLevel.Settings
            KeyEvent.KEYCODE_DPAD_CENTER -> choose()
        }
        return false
    }

    // The licences are the left pane, each one's text beside it: Right and Select enter the text, Left goes nowhere.
    private fun pressInLicences(key: Int): Boolean {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> licence = (licence - 1).coerceAtLeast(0)
            KeyEvent.KEYCODE_DPAD_DOWN -> licence = (licence + 1).coerceAtMost(LICENCES.lastIndex)
            KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_CENTER -> level = SettingsLevel.Text
            KeyEvent.KEYCODE_BACK -> level = SettingsLevel.Settings
        }
        return false
    }

    // Up and Down scroll the text; focus stays on it.
    private fun pressInText(key: Int): Boolean {
        if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_BACK) level = SettingsLevel.Licences
        return false
    }

    companion object {
        // Kept on the device, so they last from one run to the next. The gate starts from cleared app data, at the
        // defaults.
        private var autoplay = true
        private var step = 10
    }
}

// From Settings' first group: the groups and the account button above them; the next episode switched off and on;
// the skip step's list along and out unchanged, 30 seconds chosen, then 10 again; Version; every licence, the last
// one's text scrolled, FFmpeg's text; out to the account button by Up and by Back, then Back from the top bar to
// Home, on the account button.
internal fun settingsWalk(): List<Step> = buildList {
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_UP, KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN))
    addAll(taps(KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_CENTER))
    add(Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_CENTER)))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_UP, KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_LEFT, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN))
    addAll(taps(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_CENTER, KEYCODE_DPAD_UP, KEYCODE_DPAD_CENTER))
    add(Step.Burst(listOf(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_CENTER)))
    addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_RIGHT, KEYCODE_DPAD_CENTER))
    addAll(taps(KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_CENTER))
    add(Step.Hold(KEYCODE_DPAD_DOWN, 11))
    addAll(taps(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_UP, KEYCODE_DPAD_LEFT))
    addAll(List(8) { Step.Tap(KEYCODE_DPAD_UP) })
    addAll(taps(KEYCODE_DPAD_CENTER, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_DOWN, KEYCODE_BACK))
    addAll(taps(KEYCODE_BACK, KEYCODE_DPAD_UP, KEYCODE_DPAD_UP, KEYCODE_DPAD_DOWN, KEYCODE_DPAD_LEFT))
    addAll(taps(KEYCODE_BACK, KEYCODE_BACK))
}
