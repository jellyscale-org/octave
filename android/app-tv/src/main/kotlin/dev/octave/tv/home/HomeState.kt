package dev.octave.tv.home

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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

    fun focusPlace() {
        cards[place].requestFocus()
    }

    // Counts the cards focus reaches, and whether the last has yet to be drawn.
    var cardMoves by mutableIntStateOf(0)
        private set
    private var isUndrawn = false

    fun reach(card: Int) {
        place = card
        cardMoves++
        isUndrawn = true
    }

    suspend fun awaitDraw() {
        // By the frame after next, the move has been laid out.
        repeat(2) { withFrameNanos {} }
        isUndrawn = false
    }

    // A second Left or Right handled before a redraw would be searched for in a stale layout and could land on
    // another card, so the row first lays out, at once, with the focused card held.
    fun catchUp() {
        if (isUndrawn) scroll.holdNow(place)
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
