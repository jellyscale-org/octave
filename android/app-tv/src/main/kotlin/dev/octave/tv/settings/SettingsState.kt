package dev.octave.tv.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import dev.octave.design.R as SharedR

internal enum class Setting { Autoplay, SkipStep, Version, Licences }

// The groups, in screen 08's order, with only what the TV can offer today: Subtitles and audio waits for
// jellyscale's start languages, Home for its rows, Account for signing in.
internal enum class Group(@StringRes val heading: Int, val settings: List<Setting>) {
    Playback(SharedR.string.heading_playback, listOf(Setting.Autoplay, Setting.SkipStep)),
    About(SharedR.string.heading_about_octave, listOf(Setting.Version, Setting.Licences)),
}

// How deep the viewer is. Groups and Settings show the groups beside the focused group's settings (screen 08, B2);
// Choices moves the group's settings to the left pane and shows the choices on the right (B4); Licences and Text
// show the licences beside the focused licence's text, as the groups show their settings.
internal enum class Level { Groups, Settings, Choices, Licences, Text }

// Levels drawn alike, between which focus moves to a row already on screen.
private fun Level.layout(): Level = when (this) {
    Level.Groups, Level.Settings -> Level.Groups
    Level.Choices -> Level.Choices
    Level.Licences, Level.Text -> Level.Licences
}

private const val KEY_STEP = "step"

// Where focus is in Settings, and how the remote moves it (screen 08, B2, B4 and B14; the TV supplement's N4).
// `toTopBar` takes focus up to the account button; `holdPresses` makes presses wait for the next focus.
internal class SettingsState(
    private val store: PlaybackSettings,
    private val scope: CoroutineScope,
    private val choices: () -> PlaybackChoices,
    private val toTopBar: () -> Unit,
    private val holdPresses: () -> Unit,
) {
    var level by mutableStateOf(Level.Groups)
        private set
    var group by mutableStateOf(Group.Playback)
        private set
    var setting by mutableIntStateOf(0)
        private set
    var choice by mutableIntStateOf(0)
        private set
    var licence by mutableIntStateOf(0)
        private set

    // Counts the levels opened, the first included: each one's row takes focus once drawn, and presses wait until
    // then.
    var levelsOpened by mutableIntStateOf(1)
        private set

    // A choice that couldn't be kept, until the next one is.
    var saveFailed by mutableStateOf(false)

    val text = ScrollState(0)

    // A whole number of lines, the text's height less one line, in pixels, set as the text is laid out.
    var textStep = 0f

    private val requesters = mutableMapOf<String, FocusRequester>()

    fun requester(key: String): FocusRequester = requesters.getOrPut(key) { FocusRequester() }

    val focusedSetting: Setting get() = group.settings[setting]

    // Back steps out a part at a time, changing nothing: answers false once at the groups, for the top bar.
    fun back(): Boolean {
        when (level) {
            Level.Groups -> return false
            Level.Settings -> focusGroups()
            Level.Choices -> leaveChoices()
            Level.Licences -> focusSettings(setting)
            Level.Text -> focusLicences(licence)
        }
        return true
    }

    // The setting's row at the left takes focus at once, so focus never goes missing while the settings are drawn
    // again at the right.
    private fun leaveChoices() {
        requester("left-${focusedSetting.name}").requestFocus()
        focusSettings(setting)
    }

    // A direction or Select in the panes. Answers whether Settings took it.
    fun press(key: Key): Boolean = when (level) {
        Level.Groups -> pressInGroups(key)
        Level.Settings -> pressInSettings(key)
        Level.Choices -> pressInChoices(key)
        Level.Licences -> pressInLicences(key)
        Level.Text -> pressInText(key)
    }

    // Where focus goes on opening, once a new level is drawn, and back from the top bar.
    fun focusHere() {
        requester(focusedKey()).requestFocus()
    }

    fun focusedKey(): String = when (level) {
        Level.Groups -> group.name
        Level.Settings -> focusedSetting.name
        Level.Choices -> "$KEY_STEP-${SKIP_STEPS[choice]}"
        Level.Licences -> LICENCES[licence].name
        Level.Text -> "text"
    }

    private fun pressInGroups(key: Key): Boolean {
        val groups = Group.entries
        when (key) {
            Key.DirectionUp -> if (group.ordinal == 0) toTopBar() else focusGroup(groups[group.ordinal - 1])
            Key.DirectionDown -> groups.getOrNull(group.ordinal + 1)?.let(::focusGroup)
            Key.DirectionRight, Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> focusSettings(0)
            Key.DirectionLeft -> Unit
            else -> return false
        }
        return true
    }

    private fun pressInSettings(key: Key): Boolean {
        when (key) {
            Key.DirectionUp -> if (setting == 0) toTopBar() else focusSettings(setting - 1)
            Key.DirectionDown -> focusSettings((setting + 1).coerceAtMost(group.settings.lastIndex))
            Key.DirectionLeft -> focusGroups()
            Key.DirectionRight -> Unit
            Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> act(focusedSetting)
            else -> return false
        }
        return true
    }

    // Up and Down along the choices; Left steps back out unchanged, as Back does; Select keeps the step.
    private fun pressInChoices(key: Key): Boolean {
        when (key) {
            Key.DirectionUp -> focusChoice((choice - 1).coerceAtLeast(0))
            Key.DirectionDown -> focusChoice((choice + 1).coerceAtMost(SKIP_STEPS.lastIndex))
            Key.DirectionLeft -> back()
            Key.DirectionRight -> Unit
            Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> chooseStep()
            else -> return false
        }
        return true
    }

    // Up and Down along the licences, each one's text showing at the right; Right or Select enters the text. The list
    // is the left pane, so Left goes nowhere.
    private fun pressInLicences(key: Key): Boolean {
        when (key) {
            Key.DirectionUp -> focusLicences((licence - 1).coerceAtLeast(0))
            Key.DirectionDown -> focusLicences((licence + 1).coerceAtMost(LICENCES.lastIndex))
            Key.DirectionLeft -> Unit
            Key.DirectionRight, Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> moveTo(Level.Text)
            else -> return false
        }
        return true
    }

    // The text scrolls by whole lines, a screenful less one line at a time.
    private fun pressInText(key: Key): Boolean {
        when (key) {
            Key.DirectionUp -> text.dispatchRawDelta(-textStep)
            Key.DirectionDown -> text.dispatchRawDelta(textStep)
            Key.DirectionLeft -> back()
            Key.DirectionRight, Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> Unit
            else -> return false
        }
        return true
    }

    private fun act(chosen: Setting) {
        when (chosen) {
            Setting.Autoplay -> save { toggleAutoplay() }
            Setting.SkipStep -> focusChoice(SKIP_STEPS.indexOf(choices().skipStep).coerceAtLeast(0))
            Setting.Version -> Unit
            Setting.Licences -> openLicences()
        }
    }

    private fun openLicences() {
        text.dispatchRawDelta(-text.value.toFloat())
        licence = 0
        moveTo(Level.Licences)
    }

    private fun chooseStep() {
        val seconds = SKIP_STEPS[choice]
        save { chooseSkipStep(seconds) }
        focusSettings(setting)
    }

    // A choice shows once it is kept; one that isn't leaves the old value, with the reason under the list.
    private fun save(change: suspend PlaybackSettings.() -> Boolean) {
        scope.launch { saveFailed = !store.change() }
    }

    private fun focusGroup(chosen: Group) {
        group = chosen
        setting = 0
        moveTo(Level.Groups)
    }

    private fun focusGroups() = moveTo(Level.Groups)

    private fun focusSettings(index: Int) {
        setting = index
        moveTo(Level.Settings)
    }

    private fun focusChoice(index: Int) {
        choice = index
        moveTo(Level.Choices)
    }

    // Another licence's text starts at its top.
    private fun focusLicences(index: Int) {
        if (index != licence) text.dispatchRawDelta(-text.value.toFloat())
        licence = index
        moveTo(Level.Licences)
    }

    // Between levels drawn alike, the row asked for is already on screen. A level drawn otherwise is drawn first:
    // presses wait meanwhile.
    private fun moveTo(next: Level) {
        val drawn = next.layout() == level.layout()
        level = next
        if (drawn) return focusHere()
        levelsOpened++
        holdPresses()
    }
}
