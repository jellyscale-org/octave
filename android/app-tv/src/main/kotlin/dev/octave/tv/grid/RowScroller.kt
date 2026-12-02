package dev.octave.tv.grid

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import dev.octave.tv.keepOnScreen
import dev.octave.tv.moveToItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// Scrolls the grid a whole row at a time to the row with focus. `topItem` is the list item that sits at the top
// while a row has focus. `scope` is the screen's.
internal class RowScroller(
    val list: LazyListState,
    private val scope: CoroutineScope,
    private val topItem: (row: Int) -> Int,
) {
    // Counts moves between rows: the list scrolls after each, wherever the last drawn frame left it.
    var moves by mutableIntStateOf(0)
        private set
    private var focusedRow = 0
    private var isUndrawn = false
    private var glide: Job? = null

    // Told as focus reaches a row, before anything is drawn. `rowAtTop` is where the list is heading.
    fun move(from: Int, to: Int, rowAtTop: Int) {
        if (to == from) return
        list.keepOnScreen(to, topItem(to), rowAtTop)
        focusedRow = to
        isUndrawn = true
        moves++
    }

    // Compose looks for the card above or below among the cards as last laid out. A second Up or Down handled
    // before a redraw would search that stale layout and skip rows, so the list first lays out, at once, with
    // the focused row at the top. A glide still running would make that wait: unconfined, it stops as it is told.
    fun catchUp() {
        if (!isUndrawn) return
        glide?.cancel()
        scope.launch(start = CoroutineStart.UNDISPATCHED) { list.scrollToItem(topItem(focusedRow)) }
    }

    // The row below already peeks, so it is glided to, or jumped to with reduced motion. Runs again after every move.
    suspend fun follow(row: Int, reducedMotion: Boolean, effect: CoroutineScope) {
        glide = effect.launch(Dispatchers.Unconfined) { list.moveToItem(topItem(row), reducedMotion) }
        // By the frame after next, the move has been laid out.
        withFrameNanos {}
        isUndrawn = false
        glide?.join()
    }
}
