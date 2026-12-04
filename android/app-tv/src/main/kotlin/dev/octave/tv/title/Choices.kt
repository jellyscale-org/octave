package dev.octave.tv.title

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import dev.octave.tv.sample.SampleTracks

internal enum class ChoiceKind { StopAfter, Audio, Subtitles, Version }

// A choice row in a play group: how many values its menu offers, and which one is in use.
internal class Choice(val kind: ChoiceKind, val size: Int, chosen: Int) {
    var chosen by mutableIntStateOf(chosen)
    val row = FocusRequester()
    val items = List(size) { FocusRequester() }

    // Where the row is on screen, so its menu opens beside it.
    var rowBounds by mutableStateOf(Rect.Zero)

    // A row with nothing else to choose, such as "None in this file", opens no menu.
    val opens: Boolean get() = size > 1
}

// The page's choice rows and their menus: at most one open, holding focus until it closes.
internal class ChoiceMenus(val choices: List<Choice>) {
    var open: Choice? by mutableStateOf(null)
        private set

    // The value focused in the open menu.
    private var focusedItem = 0

    fun choice(kind: ChoiceKind): Choice = choices.first { it.kind == kind }

    // Opens on the value in use, focused.
    fun open(choice: Choice) {
        if (!choice.opens) return
        open = choice
        choice.items[choice.chosen].requestFocus()
    }

    fun focused(index: Int) {
        focusedItem = index
    }

    // Up and Down move along the open menu and stop at its ends; nothing else moves out of it.
    fun press(key: Key) {
        val shown = open ?: return
        val step = when (key) {
            Key.DirectionUp -> -1
            Key.DirectionDown -> 1
            else -> return
        }
        shown.items.getOrNull(focusedItem + step)?.requestFocus()
    }

    // Choosing closes the menu on its row, which shows the new value.
    fun choose(choice: Choice, index: Int) {
        choice.chosen = index
        close()
    }

    // Back closes the open menu unchanged. Answers whether one was open.
    fun close(): Boolean {
        val shown = open ?: return false
        open = null
        shown.row.requestFocus()
        return true
    }
}

// Audio and Subtitles for a file's tracks: Subtitles offers Off before them.
internal fun trackChoices(tracks: SampleTracks): List<Choice> = listOf(
    Choice(ChoiceKind.Audio, tracks.audio.size, 0),
    Choice(ChoiceKind.Subtitles, subtitleValues(tracks), tracks.subtitlesOn?.plus(1) ?: 0),
)

// Off and each track; a file with none offers nothing to choose.
private fun subtitleValues(tracks: SampleTracks): Int {
    if (tracks.subtitles.isEmpty()) return 1
    return tracks.subtitles.size + 1
}
