package dev.octave.tv.home

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import dev.octave.tv.sample.SampleHomeData
import dev.octave.tv.sample.SampleRow

// One row's place, kept above the LazyColumn: a lazy list forgets the items it is not showing.
internal class RowState(val row: SampleRow) {
    var place by mutableIntStateOf(0)
    val scroll = LazyListState()
    val placeCard = FocusRequester()
}

// A new one is Home as it opens.
internal class HomeState {
    val rows = SampleHomeData.rows.map(::RowState)
    val list = LazyListState()

    // The row that sits under the plate.
    var topRow by mutableIntStateOf(0)

    // The row focus last had, where Down from the top bar returns.
    var lastRow by mutableIntStateOf(0)

    var focused by mutableStateOf(rows.first().row.cards.first())

    // shortcut: assumes the last row is still composed; with more than two rows, scroll to it first.
    fun focusLast() {
        rows[lastRow].placeCard.requestFocus()
    }
}
