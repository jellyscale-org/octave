package dev.octave.tv

import android.view.KeyEvent

// What a viewer expects to have focus on Films and Shows. Written from the intended behaviour (screen 02 and
// the TV supplement's focus rules) with its own copy of the titles and sizes: it shares nothing with the app.
private const val COLUMNS = 6

// In dp.
private const val POSTER_WIDTH = 120
private const val POSTER_HEIGHT = 180

internal val FILM_TITLES = listOf(
    "Amber Crossing",
    "The Anchorite’s Garden",
    "Ashfall Ledger",
    "Blossom Freight",
    "A Borrowed Lantern",
    "Brine and Clockwork",
    "Cartographer of Fog",
    "Cinder Orchard",
    "The Complete and Unabridged Account of the Winter the Harbour Clock Ran Backwards",
    "Copper Weather",
    "Dovetail Summer",
    "The Eleventh Lighthouse",
    "Fallow Year",
    "Gannet Hours",
    "Glasshouse Summer",
    "Harbour of Small Lights",
    "An Inventory of Rain",
    "Juniper Switchboard",
    "Kite Season at Orrin Bay",
    "Lantern Ferry",
    "The Last Tin Whistle",
    "Moth and Meridian",
    "Neon Allotment",
    "Nine Winters North",
    "Orchard Under Glass",
    "The Paper Orchard",
    "Pebble Arithmetic",
    "Quiet Ledger Street",
    "Rust Valley Lullaby",
    "Salt Road Postcards",
    "Seventh Tide",
    "Slate and Saffron",
    "The Tin Observatory",
    "Under the Pylons",
    "Velvet Interval",
    "A Weathervane for Ida",
    "Winter Allotment",
    "Yarrow Station",
    "潮見坂の郵便番号",
)

internal val SHOW_TITLES = listOf(
    "Almanac of Small Harbours",
    "The Brass Meadow",
    "Cold Frame Society",
    "Dune Post",
    "The Ferrywoman’s Hours",
    "Foxglove Dispatch",
    "Gullwing Parade",
    "Halfway to Sorrel",
    "Ink and Estuary",
    "The Lamplighters’ Union",
    "Low Orbit Café",
    "Marrow Point",
    "Mill Pond Nocturne",
    "Night Bus to Calder End",
    "Orrery Lane",
    "Parcel Office Twelve",
    "The Quarry Supper Club",
    "Rooftop Beekeepers of Elm Parade",
    "Saltmarsh Radio",
    "Sixpenny Observatory",
    "Thistle and Tram",
    "The Tideline Choir",
    "Umber Vale Surgery",
    "Verdigris Row",
    "Wintering Hands",
    "A Year on Skerry Street",
    "Zinc Roof Diaries",
)

// One grid keeps its card while the viewer is elsewhere.
internal class GridOracle(private val titles: List<String>) {
    private var place = 0
    private val column get() = place % COLUMNS
    private val lastRow = titles.lastIndex / COLUMNS

    val onFirstRow get() = place < COLUMNS

    val expected: Expected get() = Expected.Card(titles[place], POSTER_WIDTH, POSTER_HEIGHT)

    private val hasRight get() = column < COLUMNS - 1 && place < titles.lastIndex
    private val hasBelow get() = place / COLUMNS < lastRow

    val movingKeys: List<Int>
        get() = buildList {
            if (column > 0) add(KeyEvent.KEYCODE_DPAD_LEFT)
            if (hasRight) add(KeyEvent.KEYCODE_DPAD_RIGHT)
            if (hasBelow) add(KeyEvent.KEYCODE_DPAD_DOWN)
            add(KeyEvent.KEYCODE_DPAD_UP)
            add(KeyEvent.KEYCODE_BACK)
            // Select does nothing on a card yet: focus must stay.
            add(KeyEvent.KEYCODE_DPAD_CENTER)
        }

    // A move within the grid. Leaving it, by Back or Up from the first row, is the screen's to handle.
    fun press(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> if (column > 0) place--
            KeyEvent.KEYCODE_DPAD_RIGHT -> if (hasRight) place++
            // With none straight below, the last card of the next row.
            KeyEvent.KEYCODE_DPAD_DOWN -> if (hasBelow) place = (place + COLUMNS).coerceAtMost(titles.lastIndex)
            KeyEvent.KEYCODE_DPAD_UP -> if (!onFirstRow) place -= COLUMNS
        }
    }
}
