package dev.octave.tv.grid

import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import dev.octave.tv.sample.SampleGridData
import dev.octave.tv.sample.SampleTitle
import dev.octave.design.R as SharedR

// The two ways into the collection.
internal enum class Collection(
    @StringRes val heading: Int,
    @StringRes val countWords: Int,
    val titles: List<SampleTitle>,
) {
    Films(SharedR.string.heading_films, SharedR.string.format_film_count, SampleGridData.films),
    Shows(SharedR.string.heading_shows, SharedR.string.format_show_count, SampleGridData.shows),
}

// The card the viewer left, kept while the grid is away. The rows scroll to it, so no scroll is kept.
internal class GridState(val collection: Collection, place: Int = 0) {
    var place by mutableIntStateOf(place)

    // One for each card, so that the place can be asked for before the card just reached is drawn.
    val cards = List(collection.titles.size) { FocusRequester() }

    fun focusPlace() {
        cards[place].requestFocus()
    }

    companion object {
        fun saver(collection: Collection): Saver<GridState, Int> =
            Saver(save = { it.place }, restore = { GridState(collection, it) })
    }
}
