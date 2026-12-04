package dev.octave.tv.title

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.key.Key
import dev.octave.tv.KeyGate
import dev.octave.tv.player.PlayRequest
import dev.octave.tv.player.playRequest
import dev.octave.tv.sample.SampleFilmPage

// The tiles beside the play group, left to right. Trailer is left out until the server has trailers.
internal enum class FilmTile { StartOver, Mark, More }

// Where focus is on a film's page, outside an open menu.
internal sealed interface FilmSpot {
    // The underlined More after a description cut short.
    data object DescriptionMore : FilmSpot

    // At large text, the description as one block, where it doesn't all show.
    data object Description : FilmSpot

    data object Primary : FilmSpot

    data class Row(val kind: ChoiceKind) : FilmSpot

    data class Tile(val tile: FilmTile) : FilmSpot

    // The cast, the whole description and the facts, as one reading block.
    data object About : FilmSpot
}

internal class FilmPageState(
    val page: SampleFilmPage,
    private val gate: KeyGate,
    private val play: (PlayRequest) -> Unit,
) : TitlePageState {
    override val id: String get() = page.film.id
    override val name: String get() = page.film.title

    private val film get() = page.film

    // A place in a film not yet watched to the end.
    val hasPlace: Boolean get() = film.place != null && !film.watched

    val menus = ChoiceMenus(
        page.tracks?.let(::trackChoices).orEmpty() + listOfNotNull(
            page.versions.takeIf { it.size > 1 }?.let { Choice(ChoiceKind.Version, it.size, 0) },
        ),
    )
    val rows: List<ChoiceKind> = menus.choices.map { it.kind }

    val tiles: List<FilmTile> = listOfNotNull(
        FilmTile.StartOver.takeIf { hasPlace },
        FilmTile.Mark,
        FilmTile.More,
    )
    val tileRequesters = tiles.associateWith { FocusRequester() }

    val primary = FocusRequester()
    val descriptionMore = FocusRequester()
    val description = FocusRequester()
    val about = FocusRequester()

    // Set as the page is laid out: whether the description is cut, whether it scrolls at large text, and the layout.
    var descriptionCut by mutableStateOf(false)
    var large = false
    val descriptionScroll = ScrollState(0)

    // About's own scroll, where it is taller than the screen, and the places it stops, by what holds them: its rows
    // of people and its lines. The description's heading is where More opens it.
    val aboutScroll = ScrollState(0)
    val aboutStops = mutableMapOf<Any, List<Int>>()
    var aboutDescriptionTop = 0

    // The distance Up or Down scrolls the description at large text: one line of it.
    var lineHeight = 0f

    // Where the tiles are on screen at large text, so the page keeps them in view.
    var tilesBounds = Rect.Zero

    var spot: FilmSpot by mutableStateOf(FilmSpot.Primary)
        private set

    // About opened from the description's More shows the whole description.
    var aboutAtDescription by mutableStateOf(false)
        private set

    // Where focus returns to: Left from the tiles, the play group's control; Up from About or Back, the one left.
    private var lastPlayControl: FilmSpot = FilmSpot.Primary
    private var lastTile: FilmTile? = null
    private var beforeAbout: FilmSpot = FilmSpot.Primary

    override fun focusOpening() {
        primary.requestFocus()
    }

    // Resume from the place, or Play from the start where there is none.
    // shortcut: the page's Audio, Subtitles and Version choices don't reach the player; the test film has its own.
    fun playPrimary() = startPlaying(film.place?.watched?.takeIf { hasPlace })

    fun startOver() = startPlaying(null)

    // A film the server says can't play yet opens nothing.
    // shortcut: no approved design says how a page shows that a film can't play yet; until one does, the page looks
    // as it always has and Select does nothing, as it does in a release build, which has no test film.
    private fun startPlaying(watched: Float?) {
        if (!page.playable) return
        playRequest(name, watched)?.let(play)
    }

    fun focused(at: FilmSpot) {
        if (at == FilmSpot.About && spot != FilmSpot.About) beforeAbout = spot
        spot = at
        if (at == FilmSpot.Primary || at is FilmSpot.Row) lastPlayControl = at
        if (at is FilmSpot.Tile) lastTile = at.tile
    }

    // Every direction stays on the page: answers true.
    override fun press(key: Key): Boolean {
        if (menus.open != null) {
            menus.press(key)
            return true
        }
        when (val at = spot) {
            FilmSpot.DescriptionMore -> if (key == Key.DirectionDown) primary.requestFocus()
            FilmSpot.Description -> pressOnDescription(key)
            FilmSpot.Primary -> pressOnPrimary(key)
            is FilmSpot.Row -> pressOnRow(at.kind, key)
            is FilmSpot.Tile -> pressOnTile(at.tile, key)
            FilmSpot.About -> pressOnAbout(key)
        }
        return true
    }

    private fun pressOnPrimary(key: Key) {
        when (key) {
            Key.DirectionUp -> focusAbovePrimary()
            Key.DirectionDown -> rowRequester(rows.first()).requestFocus()
            Key.DirectionRight -> if (!large) focusTiles()
        }
    }

    // The description's More where it is cut; at large text the description itself, where it doesn't all show.
    private fun focusAbovePrimary() {
        if (large) {
            description.requestFocus()
            return
        }
        if (descriptionCut) descriptionMore.requestFocus()
    }

    private fun pressOnRow(kind: ChoiceKind, key: Key) {
        val index = rows.indexOf(kind)
        when (key) {
            Key.DirectionUp -> rows.getOrNull(index - 1)?.let(::focusRow) ?: primary.requestFocus()
            Key.DirectionDown -> rows.getOrNull(index + 1)?.let(::focusRow) ?: belowRows()
            Key.DirectionRight -> if (!large) focusTiles()
        }
    }

    // From the last choice row: About, or at large text the tiles, which follow the group there.
    private fun belowRows() {
        if (large) {
            focusTiles()
            return
        }
        about.requestFocus()
    }

    private fun pressOnTile(tile: FilmTile, key: Key) {
        val index = tiles.indexOf(tile)
        when (key) {
            Key.DirectionLeft -> tiles.getOrNull(index - 1)?.let(::focusTile) ?: focusSpot(lastPlayControl)
            Key.DirectionRight -> tiles.getOrNull(index + 1)?.let(::focusTile)
            Key.DirectionDown -> about.requestFocus()
            // The picture above isn't focusable; at large text the group is.
            Key.DirectionUp -> if (large) rowRequester(rows.last()).requestFocus()
        }
    }

    private fun focusTiles() = focusTile(lastTile ?: tiles.first())

    private fun focusTile(tile: FilmTile) {
        tileRequesters.getValue(tile).requestFocus()
    }

    private fun rowRequester(kind: ChoiceKind): FocusRequester = menus.choice(kind).row

    private fun focusRow(kind: ChoiceKind) {
        rowRequester(kind).requestFocus()
    }

    private fun focusSpot(at: FilmSpot) {
        when (at) {
            FilmSpot.DescriptionMore -> descriptionMore.requestFocus()
            FilmSpot.Description -> description.requestFocus()
            FilmSpot.Primary -> primary.requestFocus()
            is FilmSpot.Row -> rowRequester(at.kind).requestFocus()
            is FilmSpot.Tile -> focusTile(at.tile)
            FilmSpot.About -> about.requestFocus()
        }
    }

    // At large text: Up and Down scroll the description a line at a time; Down from its last line returns to Resume.
    private fun pressOnDescription(key: Key) {
        when (key) {
            Key.DirectionUp -> descriptionScroll.dispatchRawDelta(-lineHeight)
            Key.DirectionDown -> if (descriptionScroll.canScrollForward) {
                descriptionScroll.dispatchRawDelta(lineHeight)
            } else {
                primary.requestFocus()
            }
        }
    }

    // Up and Down move About by its stops; Up from its first returns to the control left.
    private fun pressOnAbout(key: Key) {
        val scrolled = aboutScroll.value
        val stops = aboutStops.values.flatten().filter { it > 0 }.sorted()
        when (key) {
            Key.DirectionUp -> {
                if (scrolled == 0) return leaveAbout()
                val above = stops.lastOrNull { it < scrolled } ?: 0
                aboutScroll.dispatchRawDelta((above - scrolled).toFloat())
            }
            Key.DirectionDown -> {
                val below = stops.firstOrNull { it > scrolled } ?: aboutScroll.maxValue
                aboutScroll.dispatchRawDelta((below.coerceAtMost(aboutScroll.maxValue) - scrolled).toFloat())
            }
        }
    }

    // The control left may be scrolled off the screen, where it can't hold focus. The page scrolls back to it first,
    // About keeping focus meanwhile, and the presses after this one wait until it has focus (`finishReturn`).
    private fun leaveAbout() {
        aboutAtDescription = false
        returningTo = beforeAbout
        gate.close()
    }

    // Where focus goes once the page has scrolled back from About.
    var returningTo: FilmSpot? by mutableStateOf(null)
        private set

    fun finishReturn() {
        val to = returningTo ?: return
        returningTo = null
        focusSpot(to)
    }

    // The description's More scrolls to About, at the whole description.
    fun openAbout() {
        aboutAtDescription = true
        about.requestFocus()
    }

    // Back closes an open menu; from About or the description it returns to the control left. Otherwise it leaves.
    override fun back(): Boolean {
        if (menus.close()) return true
        when (spot) {
            FilmSpot.About -> leaveAbout()
            FilmSpot.Description -> primary.requestFocus()
            else -> return false
        }
        return true
    }
}
