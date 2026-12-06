package dev.octave.tv

import android.view.KeyEvent

private const val MORE_SIZE = 36

internal class FilmModel(
    val title: String,
    // Resume or Play, as a screen reader names it, up to when it ends, which depends on the clock.
    val primary: String,
    // Whether the description is cut, so that its More shows.
    val descriptionCut: Boolean,
    val rows: List<ChoiceModel>,
    // What More holds; with nothing, there is no More.
    val more: List<String>,
    // How About's reading starts.
    val about: String,
)

private sealed interface FilmSpot {
    data object DescriptionMore : FilmSpot

    data class Button(val index: Int) : FilmSpot

    data class Row(val index: Int) : FilmSpot
}

// A film's page, or an episode's: the description's More above Resume or Play on its own line, the watched button
// and More in a row under it, the choice rows below them, each row's menu, More's sheet and About. Back closes a menu
// or sheet, then the page. Resume, Play and Start over play the film; leaving the player returns to Resume or Play.
internal class FilmOracle(private val film: FilmModel) : PageOracle {
    private val buttons = listOfNotNull(film.primary, "Watched", "More".takeIf { film.more.isNotEmpty() })
    private var spot: FilmSpot = FilmSpot.Button(0)
    private var menu: MenuModel? = null
    private var sheet: SheetModel? = null
    private var about = false
    private var player: PlayerOracle? = null

    override val maySelect: Boolean
        get() {
            if (player != null || spot == FilmSpot.Button(0)) return false
            return sheet?.focused != START_OVER
        }

    override val expected: Expected
        get() {
            player?.let { return it.expected }
            menu?.let { return it.expected() }
            sheet?.let { return it.expected() }
            if (about) return Expected.Block(film.about)
            return when (val at = spot) {
                FilmSpot.DescriptionMore -> Expected.Control("More", height = PAGE_BUTTON_HEIGHT)
                is FilmSpot.Button -> buttonExpected(at.index)
                is FilmSpot.Row -> film.rows[at.index].expected()
            }
        }

    private fun buttonExpected(index: Int): Expected {
        if (index == 0) return Expected.Control(film.primary, height = PLAY_BUTTON_HEIGHT, named = Naming.Start)
        if (buttons[index] == "More") return Expected.Control("More", MORE_SIZE, MORE_SIZE)
        return Expected.Control(buttons[index], height = PAGE_BUTTON_HEIGHT)
    }

    override fun press(key: Int): Boolean {
        player?.let { playing ->
            if (playing.press(key)) leavePlayer()
            return false
        }
        menu?.let { shown ->
            if (shown.press(key)) menu = null
            return false
        }
        sheet?.let { shown ->
            pressInSheet(shown, key)
            return false
        }
        if (about) {
            if (key == KeyEvent.KEYCODE_BACK) about = false
            return false
        }
        if (key == KeyEvent.KEYCODE_BACK) return true
        when (val at = spot) {
            FilmSpot.DescriptionMore -> pressOnMore(key)
            is FilmSpot.Button -> pressOnButton(at.index, key)
            is FilmSpot.Row -> pressOnRow(at.index, key)
        }
        return false
    }

    private fun leavePlayer() {
        player = null
        spot = FilmSpot.Button(0)
    }

    private fun pressOnMore(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_DOWN -> spot = FilmSpot.Button(0)
            KeyEvent.KEYCODE_DPAD_CENTER -> about = true
        }
    }

    private fun pressOnButton(index: Int, key: Int) {
        if (index == 0) return pressOnPlay(key)
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> spot = FilmSpot.Button(0)
            KeyEvent.KEYCODE_DPAD_DOWN -> if (film.rows.isNotEmpty()) spot = FilmSpot.Row(0)
            KeyEvent.KEYCODE_DPAD_LEFT -> if (index > 1) spot = FilmSpot.Button(index - 1)
            KeyEvent.KEYCODE_DPAD_RIGHT -> if (index < buttons.lastIndex) spot = FilmSpot.Button(index + 1)
            KeyEvent.KEYCODE_DPAD_CENTER -> selectButton(index)
        }
    }

    // Up to the description's More where it is cut; Down to the watched button; Left and Right stay.
    private fun pressOnPlay(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> if (film.descriptionCut) spot = FilmSpot.DescriptionMore
            KeyEvent.KEYCODE_DPAD_DOWN -> spot = FilmSpot.Button(1)
            KeyEvent.KEYCODE_DPAD_CENTER -> selectButton(0)
        }
    }

    // Resume plays; the watched button changes in place; More opens its sheet on its first action.
    private fun selectButton(index: Int) {
        when (buttons[index]) {
            film.primary -> player = PlayerOracle(film.title)
            "More" -> sheet = SheetModel(film.more)
        }
    }

    private fun pressOnRow(index: Int, key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> spot = if (index == 0) FilmSpot.Button(1) else FilmSpot.Row(index - 1)
            KeyEvent.KEYCODE_DPAD_DOWN -> if (index < film.rows.lastIndex) spot = FilmSpot.Row(index + 1)
            KeyEvent.KEYCODE_DPAD_CENTER -> if (film.rows[index].opens) menu = MenuModel(film.rows[index])
        }
    }

    // Start over plays from the start; Back closes the sheet on More.
    private fun pressInSheet(shown: SheetModel, key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_CENTER -> {
                sheet = null
                if (shown.focused == START_OVER) player = PlayerOracle(film.title)
            }
            KeyEvent.KEYCODE_BACK -> sheet = null
            else -> shown.move(key)
        }
    }
}
