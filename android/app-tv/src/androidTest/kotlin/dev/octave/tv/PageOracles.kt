package dev.octave.tv

import android.view.KeyEvent

// What a viewer expects to have focus on a film's or a show's page. Written from the intended behaviour (the TV
// supplement's film page FP1 to FP13 and show page SP1 to SP13) with its own copy of the pages the gate opens: it
// shares nothing with the app. Sizes are in dp.
internal const val PAGE_BUTTON_HEIGHT = 36
private const val TILE_HEIGHT = 72

internal sealed interface PageOracle {
    val expected: Expected

    // Select would play a film, which only the gate's scripted walk does: playing, the band hides after five
    // seconds by itself.
    val maySelect: Boolean get() = true

    // Every key does something or nothing harmless on a page: a show's Select plays nothing yet, and a tile, a More
    // or a row's Select opens nothing yet.
    val movingKeys: List<Int>
        get() = listOfNotNull(
            KeyEvent.KEYCODE_DPAD_UP,
            KeyEvent.KEYCODE_DPAD_DOWN,
            KeyEvent.KEYCODE_DPAD_LEFT,
            KeyEvent.KEYCODE_DPAD_RIGHT,
            KeyEvent.KEYCODE_DPAD_CENTER.takeIf { maySelect },
            KeyEvent.KEYCODE_BACK,
        )

    // Answers whether the press closed the page.
    fun press(key: Int): Boolean

    // Focus has rested: a season tab with focus has its season listed.
    fun settle() = Unit
}

// A choice row: its name, its values, and the one in use.
internal class ChoiceModel(val name: String, val values: List<String>, var chosen: Int = 0) {
    val opens get() = values.size > 1
}

// A menu at its row: Up and Down along it, Select chooses and returns to the row, Back returns unchanged. `item`
// is what each value is expected to be.
internal class MenuModel(private val row: ChoiceModel, private val item: (Int) -> Expected) {
    var at = row.chosen
        private set

    fun expected() = item(at)

    // Answers whether the menu closed.
    fun press(key: Int): Boolean {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> at = (at - 1).coerceAtLeast(0)
            KeyEvent.KEYCODE_DPAD_DOWN -> at = (at + 1).coerceAtMost(row.values.lastIndex)
            KeyEvent.KEYCODE_DPAD_CENTER -> {
                row.chosen = at
                return true
            }
            KeyEvent.KEYCODE_BACK -> return true
        }
        return false
    }
}

internal class FilmModel(
    val title: String,
    val primary: String,
    // Whether the description is cut, so that its More shows.
    val descriptionCut: Boolean,
    val rows: List<ChoiceModel>,
    val tiles: List<String>,
    // How About's reading starts.
    val about: String,
)

private sealed interface FilmSpot {
    data object More : FilmSpot

    data object Primary : FilmSpot

    data class Row(val index: Int) : FilmSpot

    data class Tile(val index: Int) : FilmSpot

    data object About : FilmSpot
}

// A film's page: the column from the description's More through Resume and the choice rows, the tiles beside it,
// About one Down away, and each row's menu. Back closes a menu, leaves About, then closes the page. Resume, Play and
// Start over play the film; leaving the player returns to Resume or Play.
internal class FilmOracle(private val film: FilmModel) : PageOracle {
    private var spot: FilmSpot = FilmSpot.Primary
    private var lastPlay: FilmSpot = FilmSpot.Primary
    private var lastTile = 0
    private var beforeAbout: FilmSpot = FilmSpot.Primary
    private var menu: MenuModel? = null
    private var player: PlayerOracle? = null

    override val maySelect: Boolean
        get() {
            val at = spot
            if (player != null || at == FilmSpot.Primary) return false
            return !(at is FilmSpot.Tile && film.tiles[at.index] == START_OVER)
        }

    override val expected: Expected
        get() {
            player?.let { return it.expected }
            menu?.let { return it.expected() }
            return when (val at = spot) {
                FilmSpot.More -> Expected.Control("More", height = PAGE_BUTTON_HEIGHT)
                FilmSpot.Primary -> Expected.Control(film.primary, height = PAGE_BUTTON_HEIGHT)
                is FilmSpot.Row -> rowExpected(film.rows[at.index])
                is FilmSpot.Tile -> Expected.Control(film.tiles[at.index], height = TILE_HEIGHT)
                FilmSpot.About -> Expected.Block(film.about)
            }
        }

    private fun rowExpected(row: ChoiceModel) =
        Expected.Control("${row.name}, ${row.values[row.chosen]}", height = PAGE_BUTTON_HEIGHT)

    override fun press(key: Int): Boolean {
        player?.let { playing ->
            if (playing.press(key)) leavePlayer()
            return false
        }
        menu?.let { shown ->
            if (shown.press(key)) menu = null
            return false
        }
        if (key == KeyEvent.KEYCODE_BACK) return back()
        when (val at = spot) {
            FilmSpot.More -> pressOnMore(key)
            FilmSpot.Primary -> pressOnPrimary(key)
            is FilmSpot.Row -> pressOnRow(at.index, key)
            is FilmSpot.Tile -> pressOnTile(at.index, key)
            // About fits the screen at the default text size: Up leaves it, nothing else moves.
            FilmSpot.About -> if (key == KeyEvent.KEYCODE_DPAD_UP) spot = beforeAbout
        }
        return false
    }

    private fun leavePlayer() {
        player = null
        move(FilmSpot.Primary)
    }

    private fun move(to: FilmSpot) {
        if (to == FilmSpot.About) beforeAbout = spot
        spot = to
        if (to == FilmSpot.Primary || to is FilmSpot.Row) lastPlay = to
        if (to is FilmSpot.Tile) lastTile = to.index
    }

    private fun pressOnMore(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_DOWN -> move(FilmSpot.Primary)
            KeyEvent.KEYCODE_DPAD_CENTER -> move(FilmSpot.About)
        }
    }

    private fun pressOnPrimary(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> if (film.descriptionCut) move(FilmSpot.More)
            KeyEvent.KEYCODE_DPAD_DOWN -> move(FilmSpot.Row(0))
            KeyEvent.KEYCODE_DPAD_RIGHT -> move(FilmSpot.Tile(lastTile))
            KeyEvent.KEYCODE_DPAD_CENTER -> player = PlayerOracle(film.title)
        }
    }

    private fun pressOnRow(index: Int, key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> move(if (index == 0) FilmSpot.Primary else FilmSpot.Row(index - 1))
            KeyEvent.KEYCODE_DPAD_DOWN -> move(belowRow(index))
            KeyEvent.KEYCODE_DPAD_RIGHT -> move(FilmSpot.Tile(lastTile))
            KeyEvent.KEYCODE_DPAD_CENTER -> openMenu(film.rows[index])
        }
    }

    private fun belowRow(index: Int): FilmSpot {
        if (index == film.rows.lastIndex) return FilmSpot.About
        return FilmSpot.Row(index + 1)
    }

    private fun openMenu(row: ChoiceModel) {
        if (!row.opens) return
        menu = MenuModel(row) { Expected.Control(row.values[it], height = PAGE_BUTTON_HEIGHT) }
    }

    private fun pressOnTile(index: Int, key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> move(if (index == 0) lastPlay else FilmSpot.Tile(index - 1))
            KeyEvent.KEYCODE_DPAD_RIGHT -> if (index < film.tiles.lastIndex) move(FilmSpot.Tile(index + 1))
            KeyEvent.KEYCODE_DPAD_DOWN -> move(FilmSpot.About)
            KeyEvent.KEYCODE_DPAD_CENTER -> if (film.tiles[index] == START_OVER) player = PlayerOracle(film.title)
        }
    }

    // From About, back to the control left; otherwise the page closes.
    private fun back(): Boolean {
        if (spot != FilmSpot.About) return true
        spot = beforeAbout
        return false
    }
}

private const val START_OVER = "Start over"

private fun numbered(vararg titles: String) = titles.mapIndexed { index, title -> "${index + 1}, $title" }

private fun numbersOnly(episodes: Int) = (1..episodes).map { "$it, Episode $it" }

private fun audio(vararg tracks: String) = ChoiceModel("Audio", tracks.toList())

private fun subtitles(vararg tracks: String) = ChoiceModel("Subtitles", listOf("Off") + tracks)

private val SHOW_TRACKS
    get() = listOf(
        audio("English 5.1, original", "English stereo"),
        subtitles("English", "English for deaf and hard of hearing"),
    )

// The pages the gate opens, by the title on their card.
internal val PAGES: Map<String, () -> PageOracle> = mapOf(
    "Nine Winters North" to {
        FilmOracle(
            FilmModel(
                title = "Nine Winters North",
                primary = "Resume from 1 hour 16 minutes",
                descriptionCut = true,
                rows = listOf(
                    audio("English 5.1, original", "English stereo", "English, audio description", "French 5.1"),
                    subtitles("English", "English for deaf and hard of hearing", "French"),
                    ChoiceModel("Version", listOf("4K HDR, original", "1080p")),
                ),
                tiles = listOf("Start over", "Mark as watched", "More"),
                about = "Cast and crew. Ingrid Hale, Maren Voss. ",
            ),
        )
    },
    "The Long Quiet" to {
        FilmOracle(
            FilmModel(
                title = "The Long Quiet",
                primary = "Play",
                descriptionCut = false,
                rows = listOf(audio("English 5.1, original", "English stereo"), subtitles("English", "French")),
                tiles = listOf("Mark as watched", "More"),
                about = "About this film. The last keeper",
            ),
        )
    },
    "Saltmarsh Radio" to {
        ShowOracle(
            ShowModel(
                action = ShowAction("Resume", episode = 4, season = 2),
                seasons = listOf(
                    numbered(
                        "Dead Air", "The Shipping Forecast", "Long Wave", "Static on the Line", "High Water",
                        "Sign-off",
                    ),
                    numbered(
                        "Back on Air", "Spring Tide", "The Lighthouse Keeper", "The Night Ferry", "Interference",
                        "Last Request", "Low Pressure",
                    ),
                    numbered("New Frequency", "The Second Caller"),
                ),
                nextSeason = 1,
                nextEpisode = 3,
                noteCut = true,
                hasShowMore = true,
                rows = SHOW_TRACKS,
            ),
        )
    },
    "The Understudies" to {
        ShowOracle(ShowModel(ShowAction("Play", 1, 1), List(2) { numbersOnly(6) }, 0, 0, false, false, SHOW_TRACKS))
    },
    "Orrery Lane" to {
        ShowOracle(ShowModel(ShowAction("Play", 1, 1), List(7) { numbersOnly(6) }, 0, 0, false, false, SHOW_TRACKS))
    },
)
