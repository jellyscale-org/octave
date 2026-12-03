package dev.octave.tv.title

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import dev.octave.tv.sample.SampleFilmPage

// A film's buttons, top to bottom, as screen 04 orders them. Trailer is left out until the server has trailers.
internal enum class FilmAction { Primary, StartOver, SubtitlesAndAudio }

// Where focus is on a film's page.
internal sealed interface FilmSpot {
    data class Action(val action: FilmAction) : FilmSpot

    // The underlined More after a note cut short.
    data object NoteMore : FilmSpot

    // At large text, the note and facts as one block, where they don't fit.
    data object Words : FilmSpot

    // The whole note, in its sheet.
    data object Sheet : FilmSpot
}

internal class FilmPageState(val page: SampleFilmPage) : TitlePageState {
    override val title: String get() = page.film.title

    val actions: List<FilmAction> = listOfNotNull(
        FilmAction.Primary,
        FilmAction.StartOver.takeIf { page.film.place != null && !page.film.watched },
        FilmAction.SubtitlesAndAudio,
    )
    val actionRequesters = actions.associateWith { FocusRequester() }
    val noteMore = FocusRequester()
    val words = FocusRequester()
    val sheetWords = FocusRequester()

    // Set as the page is laid out: whether the note is cut, and whether the words at large text need scrolling.
    var noteCut by mutableStateOf(false)
    val wordsScroll = ScrollState(0)
    val sheetScroll = ScrollState(0)

    var sheetOpen by mutableStateOf(false)
        private set

    var spot: FilmSpot = FilmSpot.Action(FilmAction.Primary)
        private set

    // The action focus returns to from the words.
    private var lastAction = FilmAction.Primary

    // The distance Up or Down scrolls the words: one line of them.
    var lineHeight = 0f

    override fun focusOpening() {
        actionRequesters.getValue(FilmAction.Primary).requestFocus()
    }

    fun focused(at: FilmSpot) {
        spot = at
        if (at is FilmSpot.Action) lastAction = at.action
    }

    // Answers whether the press moved focus or scrolled. Every direction stays on the page.
    override fun press(key: Key): Boolean {
        when (val at = spot) {
            is FilmSpot.Action -> pressOnAction(at.action, key)
            FilmSpot.NoteMore -> if (key == Key.DirectionUp || key == Key.DirectionLeft) focusAction(lastAction)
            FilmSpot.Words -> pressOnWords(key, wordsScroll)
            FilmSpot.Sheet -> scrollByLine(key, sheetScroll)
        }
        return true
    }

    private fun pressOnAction(action: FilmAction, key: Key) {
        val index = actions.indexOf(action)
        when (key) {
            Key.DirectionUp -> actions.getOrNull(index - 1)?.let(::focusAction)
            Key.DirectionDown -> actions.getOrNull(index + 1)?.let(::focusAction) ?: focusPastActions()
            // The words take focus only where they are drawn and don't fit.
            Key.DirectionRight -> words.requestFocus()
        }
    }

    private fun focusAction(action: FilmAction) {
        actionRequesters.getValue(action).requestFocus()
    }

    // Down past the last action: the note's More where it is cut, or the words where they scroll.
    private fun focusPastActions() {
        if (words.requestFocus()) return
        if (noteCut) noteMore.requestFocus()
    }

    private fun pressOnWords(key: Key, scroll: ScrollState) {
        if (key == Key.DirectionLeft) return focusAction(lastAction)
        scrollByLine(key, scroll)
    }

    private fun scrollByLine(key: Key, scroll: ScrollState) {
        val step = when (key) {
            Key.DirectionUp -> -lineHeight
            Key.DirectionDown -> lineHeight
            else -> return
        }
        scroll.dispatchRawDelta(step)
    }

    fun openSheet() {
        sheetOpen = true
        sheetWords.requestFocus()
    }

    // Back from the sheet closes it, on More; from the words, it returns to the action. Otherwise it leaves.
    override fun back(): Boolean {
        if (sheetOpen) {
            sheetOpen = false
            noteMore.requestFocus()
            return true
        }
        if (spot != FilmSpot.Words) return false
        focusAction(lastAction)
        return true
    }
}
