package dev.octave.tv.home

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import dev.octave.tv.keepOnScreen
import dev.octave.tv.sample.SampleHomeData
import dev.octave.tv.sample.SampleRow

// One row's place, kept above the LazyColumn: a lazy list forgets the items it is not showing.
internal class RowState(val row: SampleRow, place: Int = 0, scrolled: Int = 0, scrolledBy: Int = 0) {
    var place by mutableIntStateOf(place)
        private set
    val scroll = LazyListState(scrolled, scrolledBy)

    // One for each card, so that the place can be asked for before the card just reached is drawn.
    val cards = List(row.cards.size) { FocusRequester() }

    // Counts the cards focus reaches: the row scrolls after each, wherever the last drawn frame left it.
    var cardMoves by mutableIntStateOf(0)
        private set

    fun focusPlace() {
        cards[place].requestFocus()
    }

    // Called as focus reaches a card, before anything is drawn. The row glides to a card already partly on screen
    // and jumps to any other, so that focus is never on a card that is not there.
    fun reach(card: Int) {
        place = card
        cardMoves++
        val target = scroll.scrollToHold(card) ?: return
        if (!target.isOnScreen) scroll.requestScrollToItem(target.index, target.offset)
    }

    // Set once the row's captions would pass the safe area: its pictures give way before its words.
    var smallPictures by mutableStateOf(false)

    // The row's drawn height in pixels, heading and captions included.
    var height by mutableIntStateOf(0)
}

// A new one is Home as it opens.
internal class HomeState(
    val rows: List<RowState> = SampleHomeData.rows.map { RowState(it) },
    topRow: Int = 0,
) {
    // The row that sits under the plate.
    var topRow by mutableIntStateOf(topRow)
    val list = LazyListState(topRow)

    // Counts moves between rows: the list scrolls after each, wherever the last drawn frame left it.
    var rowMoves by mutableIntStateOf(0)
        private set

    var focused by mutableStateOf(rows[topRow].row.cards[rows[topRow].place])

    // A row above is wholly out of view, so the list jumps to it as focus moves: scrolling there over several
    // frames would leave nothing on screen with focus. The row below already peeks, and is scrolled to smoothly.
    fun showRow(index: Int) {
        if (index == topRow) return
        list.keepOnScreen(row = index, item = index, rowAtTop = list.firstVisibleItemIndex)
        topRow = index
        rowMoves++
    }

    // Opening, or coming back after Android rebuilt the screen: the card of the row under the plate.
    fun focusTopRow() {
        rows[topRow].focusPlace()
    }

    // Down from the top bar: the first row, at the card it last had.
    fun focusFirstRow() {
        rows.first().focusPlace()
    }

    companion object {
        // The row under the plate, then each row's place and scroll.
        val Saver: Saver<HomeState, Any> = listSaver(
            save = { home ->
                listOf(home.topRow) + home.rows.flatMap {
                    listOf(it.place, it.scroll.firstVisibleItemIndex, it.scroll.firstVisibleItemScrollOffset)
                }
            },
            restore = { saved ->
                val places = saved.drop(1).chunked(3)
                val rows = SampleHomeData.rows.zip(places) { row, (place, scrolled, scrolledBy) ->
                    RowState(row, place, scrolled, scrolledBy)
                }
                HomeState(rows, topRow = saved.first())
            },
        )
    }
}
