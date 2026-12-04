package dev.octave.tv

import android.view.KeyEvent

// A show's page, written from the TV supplement's show page B (SP1 to SP13) with its own copy of the pages. Sizes
// are in dp.
private const val TAB_HEIGHT = 28
private const val MORE_SIZE = 36
private const val SHEET_ROW_HEIGHT = 36

// An episode row is never shorter than its still and padding.
private const val ROW_LEAST = 83

// Stop after offers 1, 2 or 3 episodes; up to five seasons are tabs.
private const val MOST_EPISODES = 3
private const val MOST_TABS = 5

// "Resume episode 4"; "Resume season 2, episode 4" while another season is listed. It is read on with the time left.
internal class ShowAction(private val verb: String, val episode: Int, val season: Int) {
    fun name(otherSeasonListed: Boolean): String {
        if (otherSeasonListed) return "$verb season $season, episode $episode"
        return "$verb episode $episode"
    }
}

// A show's seasons, each a list of its episodes' names as a row starts its name: "4, The Night Ferry".
internal class ShowModel(
    val action: ShowAction,
    val seasons: List<List<String>>,
    // The episode the action plays: its season and its place in the season.
    val nextSeason: Int,
    val nextEpisode: Int,
    // Whether the note is cut, so that its More shows.
    val noteCut: Boolean,
    // The show's own More shows for a show on Continue watching.
    val hasShowMore: Boolean,
    tracks: List<ChoiceModel>,
) {
    // Stop after: Off, then as many counts as are left from the action's episode, at most three.
    private val left = seasons.drop(nextSeason).sumOf { it.size } - nextEpisode
    val stopAfter = ChoiceModel(
        "Stop after",
        listOf("Off") + (1..left.coerceAtMost(MOST_EPISODES)).map { if (it == 1) "1 episode" else "$it episodes" },
        tall = true,
    )
    val rows: List<ChoiceModel> = listOf(stopAfter) + tracks
}

private sealed interface ShowSpot {
    data object NoteMore : ShowSpot

    data object Action : ShowSpot

    data class Row(val index: Int) : ShowSpot

    data class Tab(val season: Int) : ShowSpot

    data object SeasonButton : ShowSpot

    data object ShowMore : ShowSpot

    data class Episode(val season: Int, val episode: Int) : ShowSpot

    data class EpisodeMore(val season: Int, val episode: Int) : ShowSpot {
        fun row() = Episode(season, episode)
    }

    data class SheetRow(val season: Int) : ShowSpot

    data object Note : ShowSpot
}

internal class ShowOracle(private val show: ShowModel) : PageOracle {
    private var spot: ShowSpot = ShowSpot.Action
    private var listed = show.nextSeason
    private var lastLeft: ShowSpot = ShowSpot.Action
    private var menu: MenuModel? = null
    private val usesButton = show.seasons.size > MOST_TABS

    override val expected: Expected
        get() {
            menu?.let { return it.expected() }
            return when (val at = spot) {
                ShowSpot.NoteMore -> Expected.Control("More", height = PAGE_BUTTON_HEIGHT)
                ShowSpot.Action -> Expected.Control(actionName(), height = PAGE_BUTTON_HEIGHT, named = Naming.Start)
                is ShowSpot.Row -> rowExpected(show.rows[at.index])
                is ShowSpot.Tab -> Expected.Control("Season ${at.season + 1}", height = TAB_HEIGHT)
                ShowSpot.SeasonButton ->
                    Expected.Control("Season ${listed + 1}, ${show.seasons.size} seasons", height = PAGE_BUTTON_HEIGHT)
                ShowSpot.ShowMore -> Expected.Control("More", MORE_SIZE, MORE_SIZE)
                is ShowSpot.Episode -> Expected.Row(show.seasons[at.season][at.episode], ROW_LEAST)
                is ShowSpot.EpisodeMore -> Expected.Control("More, ${episodeTitle(at)}", MORE_SIZE, MORE_SIZE)
                is ShowSpot.SheetRow -> sheetRow(at.season)
                ShowSpot.Note -> Expected.Block("A late-night presenter")
            }
        }

    private fun sheetRow(season: Int) =
        Expected.Control("Season ${season + 1}, ${show.seasons[season].size} episodes", height = SHEET_ROW_HEIGHT)

    // The action, then the time left where there is a place: matched by its start.
    private fun actionName() = show.action.name(otherSeasonListed = listed != show.nextSeason)

    // "Stop after, Off, Plays on"; with a count, "Stop after, 2 episodes, " and when it ends.
    private fun rowExpected(row: ChoiceModel): Expected {
        val value = row.values[row.chosen]
        if (row !== show.stopAfter) return Expected.Control("${row.name}, $value", height = row.height)
        if (row.chosen == 0) return Expected.Control("Stop after, Off, Plays on", height = row.height)
        return Expected.Control("Stop after, $value, ", height = row.height, named = Naming.Start)
    }

    // A row's name is its number and title: "4, The Night Ferry" names "The Night Ferry".
    private fun episodeTitle(at: ShowSpot.EpisodeMore): String =
        show.seasons[at.season][at.episode].substringAfter(", ")

    override fun settle() {
        val at = spot
        if (at is ShowSpot.Tab) listed = at.season
    }

    override fun press(key: Int): Boolean {
        menu?.let { shown ->
            if (shown.press(key)) menu = null
            return false
        }
        if (key == KeyEvent.KEYCODE_BACK) return back()
        when (val at = spot) {
            ShowSpot.NoteMore -> pressOnNoteMore(key)
            ShowSpot.Action -> pressOnAction(key)
            is ShowSpot.Row -> pressOnRow(at.index, key)
            is ShowSpot.Tab -> pressOnSeasons(key, at.season)
            ShowSpot.SeasonButton -> pressOnSeasons(key, null)
            ShowSpot.ShowMore -> pressOnShowMore(key)
            is ShowSpot.Episode -> pressOnEpisode(at, key)
            is ShowSpot.EpisodeMore -> if (key == KeyEvent.KEYCODE_DPAD_LEFT) spot = at.row()
            is ShowSpot.SheetRow -> pressInSheet(at.season, key)
            // The note's sheet scrolls; nothing moves focus out of it but Back.
            ShowSpot.Note -> Unit
        }
        return false
    }

    private fun moveLeft(to: ShowSpot) {
        spot = to
        lastLeft = to
    }

    private fun pressOnNoteMore(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_DOWN -> moveLeft(ShowSpot.Action)
            KeyEvent.KEYCODE_DPAD_RIGHT -> enter(listed)
            KeyEvent.KEYCODE_DPAD_CENTER -> spot = ShowSpot.Note
        }
    }

    private fun pressOnAction(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> if (show.noteCut) moveLeft(ShowSpot.NoteMore)
            KeyEvent.KEYCODE_DPAD_DOWN -> moveLeft(ShowSpot.Row(0))
            KeyEvent.KEYCODE_DPAD_RIGHT -> enter(listed)
        }
    }

    private fun pressOnRow(index: Int, key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> moveLeft(if (index == 0) ShowSpot.Action else ShowSpot.Row(index - 1))
            KeyEvent.KEYCODE_DPAD_DOWN -> if (index < show.rows.lastIndex) moveLeft(ShowSpot.Row(index + 1))
            KeyEvent.KEYCODE_DPAD_RIGHT -> enter(listed)
            KeyEvent.KEYCODE_DPAD_CENTER -> openMenu(show.rows[index])
        }
    }

    // A track is its name. Stop after's values have a line under them: Off what it does, each count when it ends
    // and where it stops, so a count is matched by its start.
    private fun openMenu(row: ChoiceModel) {
        if (!row.opens) return
        if (row !== show.stopAfter) {
            menu = MenuModel(row) { Expected.Control(row.values[it], height = PAGE_BUTTON_HEIGHT) }
            return
        }
        menu = MenuModel(row) { index ->
            if (index == 0) {
                Expected.Control("Off, Plays on, one episode after another", height = PAGE_TWO_LINE_HEIGHT)
            } else {
                Expected.Control("${row.values[index]}, ends at ", height = PAGE_TWO_LINE_HEIGHT, named = Naming.Start)
            }
        }
    }

    private fun pressOnSeasons(key: Int, tab: Int?) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> spot = if (tab != null && tab > 0) ShowSpot.Tab(tab - 1) else lastLeft
            KeyEvent.KEYCODE_DPAD_RIGHT -> rightOfSeasons(tab)
            KeyEvent.KEYCODE_DPAD_DOWN -> enter(tab ?: listed)
            KeyEvent.KEYCODE_DPAD_CENTER -> if (tab == null) spot = ShowSpot.SheetRow(listed) else listed = tab
        }
    }

    private fun rightOfSeasons(tab: Int?) {
        if (tab != null && tab < show.seasons.lastIndex) {
            spot = ShowSpot.Tab(tab + 1)
            return
        }
        if (show.hasShowMore) spot = ShowSpot.ShowMore
    }

    private fun pressOnShowMore(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_LEFT -> spot = lastSeason()
            KeyEvent.KEYCODE_DPAD_DOWN -> enter(listed)
        }
    }

    private fun lastSeason(): ShowSpot = if (usesButton) ShowSpot.SeasonButton else ShowSpot.Tab(show.seasons.lastIndex)

    // The list at the action's episode, if it is that season's, or its first.
    private fun enter(season: Int) {
        listed = season
        val episode = if (season == show.nextSeason) show.nextEpisode else 0
        spot = ShowSpot.Episode(season, episode)
    }

    private fun pressOnEpisode(at: ShowSpot.Episode, key: Int) {
        val last = show.seasons[at.season].lastIndex
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> spot = if (at.episode == 0) seasons() else at.copy(episode = at.episode - 1)
            KeyEvent.KEYCODE_DPAD_DOWN -> if (at.episode < last) spot = at.copy(episode = at.episode + 1)
            KeyEvent.KEYCODE_DPAD_LEFT -> spot = lastLeft
            KeyEvent.KEYCODE_DPAD_RIGHT -> spot = ShowSpot.EpisodeMore(at.season, at.episode)
        }
    }

    private fun pressInSheet(season: Int, key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> if (season > 0) spot = ShowSpot.SheetRow(season - 1)
            KeyEvent.KEYCODE_DPAD_DOWN -> if (season < show.seasons.lastIndex) spot = ShowSpot.SheetRow(season + 1)
            KeyEvent.KEYCODE_DPAD_CENTER -> {
                listed = season
                spot = ShowSpot.SeasonButton
            }
        }
    }

    // The listed season's tab, or the Season button.
    private fun seasons(): ShowSpot = if (usesButton) ShowSpot.SeasonButton else ShowSpot.Tab(listed)

    // A sheet, then the list to the seasons, then the page.
    private fun back(): Boolean {
        when (spot) {
            is ShowSpot.SheetRow -> spot = ShowSpot.SeasonButton
            ShowSpot.Note -> moveLeft(ShowSpot.NoteMore)
            is ShowSpot.Episode, is ShowSpot.EpisodeMore -> spot = seasons()
            else -> return true
        }
        return false
    }
}
