package dev.octave.tv.home

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import dev.octave.tv.keepOnScreen
import dev.octave.tv.sample.SampleRow

// One row's place, kept above the LazyColumn: a lazy list forgets the items it is not showing.
internal class RowState(val row: SampleRow, place: Int = 0, scrolled: Int = 0, scrolledBy: Int = 0) {
    var place by mutableIntStateOf(place)
    val scroll = LazyListState(scrolled, scrolledBy)

    // One for each card, so that the place can be asked for before the card just reached is drawn.
    val cards = List(row.cards.size) { FocusRequester() }

    // False if the card is not there to take focus.
    fun focusPlace(): Boolean = cards[place].requestFocus(FocusDirection.Enter)

    // How many steps the row's pictures have shrunk since its captions would pass the safe area: pictures give way
    // before words.
    var shrinkSteps by mutableIntStateOf(0)

    // The row's drawn height in pixels, heading and captions included, and how many steps its pictures had shrunk
    // when it was measured.
    var height by mutableIntStateOf(0)
    var heightSteps by mutableIntStateOf(0)

    fun measured(height: Int) {
        this.height = height
        heightSteps = shrinkSteps
    }
}

// A new one is Home as it opens. It has at least one row.
internal class HomeState(val rows: List<RowState>, topRow: Int = 0) {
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

    // Opening, or coming back after Android rebuilt the screen: the card of the row under the plate. Rebuilt at
    // another text size, the row's saved scroll may not reach that card: the row is brought to it and asked again
    // in the same step, so that nothing the viewer has done since is undone.
    fun focusTopRow() {
        val row = rows[topRow]
        if (row.focusPlace()) return
        row.scroll.jumpToRest(row.place)
        row.focusPlace()
    }

    // Down from the top bar: the first row, at the card it last had.
    fun focusFirstRow() {
        rows.first().focusPlace()
    }

    companion object {
        fun of(rows: List<SampleRow>) = HomeState(rows.map { RowState(it) })

        // The row under the plate, then each row's place and scroll, for these rows.
        fun saver(shown: List<SampleRow>): Saver<HomeState, Any> = listSaver(
            save = { home ->
                listOf(home.topRow) + home.rows.flatMap {
                    listOf(it.place, it.scroll.firstVisibleItemIndex, it.scroll.firstVisibleItemScrollOffset)
                }
            },
            restore = { saved ->
                val places = saved.drop(1).chunked(3)
                val rows = shown.zip(places) { row, (place, scrolled, scrolledBy) ->
                    RowState(row, place, scrolled, scrolledBy)
                }
                HomeState(rows, topRow = saved.first())
            },
        )
    }
}
