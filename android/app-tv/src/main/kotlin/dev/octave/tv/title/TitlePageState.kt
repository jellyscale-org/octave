package dev.octave.tv.title

import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import dev.octave.tv.KeyGate
import dev.octave.tv.library.Library
import dev.octave.tv.library.Loaded
import dev.octave.tv.library.TITLE_NOT_FOUND
import dev.octave.tv.library.TitleData
import dev.octave.tv.player.PlayRequest

// An open film's or show's page: what has focus there, and how the remote moves it.
internal sealed interface TitlePageState {
    // The server's id for the title, and its name, as the card that opened it gave them.
    val id: String
    val name: String

    // The page's opening focus: its primary action.
    fun focusOpening()

    // A direction pressed on the page. Answers whether the page took it; every direction stays on the page.
    fun press(key: Key): Boolean

    // Back: answers whether the page kept it, stepping out a part at a time, or whether the page should close.
    fun back(): Boolean
}

// While the server is asked: the title, from the card, and nothing to focus. Only Back acts.
internal class LoadingPage(override val id: String, override val name: String) : TitlePageState {
    override fun focusOpening() = Unit

    override fun press(key: Key) = true

    override fun back() = false
}

// What a page says in place of the title, and its one button, if any.
internal enum class PageMessage { Problem, NotFound, NoEpisodes }

// The reason's words in place of the page: Try again, or Back where the title has gone, has focus. A show with no
// episode yet says so with no button; Back leaves.
internal class MessagePage(
    override val id: String,
    override val name: String,
    val message: PageMessage,
    val problem: Loaded.Problem? = null,
) : TitlePageState {
    val button = FocusRequester()

    override fun focusOpening() {
        if (message == PageMessage.NoEpisodes) return
        button.requestFocus()
    }

    override fun press(key: Key) = true

    override fun back() = false
}

// The page for a title: at once where the library has it at hand, else the waiting page, which the app shell fills.
internal fun openingPage(
    id: String,
    name: String,
    library: Library,
    gate: KeyGate,
    play: (PlayRequest) -> Unit,
): TitlePageState {
    if (!library.atHand) return LoadingPage(id, name)
    return loadedPage(id, name, library.title(id), gate, play)
}

internal fun loadedPage(
    id: String,
    name: String,
    loaded: Loaded<TitleData>,
    gate: KeyGate,
    play: (PlayRequest) -> Unit,
): TitlePageState = when (loaded) {
    Loaded.Loading -> LoadingPage(id, name)
    is Loaded.Problem -> problemPage(id, name, loaded)
    is Loaded.Ready -> when (val title = loaded.value) {
        is TitleData.Film -> FilmPageState(title.page, gate, play)
        is TitleData.Show -> showPage(id, name, title, gate)
    }
}

// shortcut: a title gone stays in the lists until Octave opens again, where the reason's words ask that it leave them
// until they refresh; remove it once lists refresh while Octave is open.
private fun problemPage(id: String, name: String, problem: Loaded.Problem): TitlePageState {
    val message = if (problem.reason == TITLE_NOT_FOUND) PageMessage.NotFound else PageMessage.Problem
    return MessagePage(id, name, message, problem)
}

private fun showPage(id: String, name: String, show: TitleData.Show, gate: KeyGate): TitlePageState {
    if (show.page.seasons.isEmpty()) return MessagePage(id, name, PageMessage.NoEpisodes)
    return ShowPageState(show.page, gate)
}

// Kept across Android rebuilding the screen: which title is open. The page opens again on its opening focus.
internal fun titlePageSaver(
    library: Library,
    gate: KeyGate,
    play: (PlayRequest) -> Unit,
): Saver<TitlePageState?, List<String>> = Saver(
    save = { page -> page?.let { listOf(it.id, it.name) } },
    restore = { (id, name) -> openingPage(id, name, library, gate, play) },
)
