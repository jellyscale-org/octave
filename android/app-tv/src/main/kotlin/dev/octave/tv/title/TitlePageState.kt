package dev.octave.tv.title

import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.input.key.Key
import dev.octave.tv.KeyGate
import dev.octave.tv.player.PlayRequest
import dev.octave.tv.sample.SampleTitlePages

// An open film's or show's page: what has focus there, and how the remote moves it.
internal sealed interface TitlePageState {
    val title: String

    // The page's opening focus: its primary action.
    fun focusOpening()

    // A direction pressed on the page. Answers whether the page took it; every direction stays on the page.
    fun press(key: Key): Boolean

    // Back: answers whether the page kept it, stepping out a part at a time, or whether the page should close.
    fun back(): Boolean
}

internal fun titlePage(title: String, gate: KeyGate, play: (PlayRequest) -> Unit): TitlePageState? {
    SampleTitlePages.film(title)?.let { return FilmPageState(it, gate, play) }
    return SampleTitlePages.show(title)?.let { ShowPageState(it, gate) }
}

// Kept across Android rebuilding the screen: which title is open. The page opens again on its opening focus.
internal fun titlePageSaver(gate: KeyGate, play: (PlayRequest) -> Unit): Saver<TitlePageState?, String> = Saver(
    save = { it?.title },
    restore = { saved -> titlePage(saved, gate, play) },
)
