package dev.octave.tv

import android.view.KeyEvent

// A show's page, written from the TV supplement's show page (SP1 to SP13) and episode page (EP1 to EP3) with its own
// copy of the pages. Sizes are in dp.
private const val MORE_SIZE = 36

// An episode row is never shorter than its still and padding.
private const val ROW_LEAST = 83

// "Resume episode 4"; "Resume season 2, episode 4" while another season is listed. It is read on with the time left.
internal class ShowAction(private val verb: String, val episode: Int, val season: Int) {
    fun name(otherSeasonListed: Boolean): String {
        if (otherSeasonListed) return "$verb season $season, episode $episode"
        return "$verb episode $episode"
    }
}

// A show's seasons, each a list of its episodes' names as a row starts its name: "4, The Night Ferry".
internal class ShowModel(
    val title: String,
    val action: ShowAction,
    val seasons: List<List<String>>,
    // The episode the action plays: its season and its place in the season.
    val nextSeason: Int = 0,
    val nextEpisode: Int = 0,
    // How the episode under way's page names Resume, where one is under way.
    val resumeFrom: String? = null,
    // The episodes watched, by season and place.
    val watched: List<Pair<Int, Int>> = emptyList(),
    // Whether the note is cut, so that its More shows.
    val noteCut: Boolean = false,
    // The show's own More shows for a show on Continue watching.
    val hasShowMore: Boolean = false,
    // Audio, Subtitles, and Quality where offered; made afresh for each page.
    val rows: () -> List<ChoiceModel> = ::showTracks,
)

private sealed interface ShowSpot {
    data object NoteMore : ShowSpot

    data object Action : ShowSpot

    data class Row(val index: Int) : ShowSpot

    data class Episode(val season: Int, val episode: Int) : ShowSpot

    data class Season(val season: Int) : ShowSpot

    data object ShowMore : ShowSpot

    data object Note : ShowSpot
}

internal class ShowOracle(private val show: ShowModel) : PageOracle {
    private val rows = show.rows()
    private var spot: ShowSpot = ShowSpot.Action
    private var listed = show.nextSeason
    private var lastLeft: ShowSpot = ShowSpot.Action
    private var menu: MenuModel? = null
    private val watched = show.watched.toMutableSet()

    // The episode menu and the episode it is for; the show's More; an episode's page.
    private var episodeMenu: SheetModel? = null
    private var menuFor: ShowSpot.Episode? = null
    private var showMenu: SheetModel? = null
    private var episodePage: FilmOracle? = null

    // Select on the action or a row plays, which only a scripted walk might do; the gate's walks don't.
    override val maySelect: Boolean
        get() {
            episodePage?.let { return it.maySelect }
            val inMenu = episodeMenu?.focused
            if (inMenu != null) return inMenu !in PLAYS
            return spot != ShowSpot.Action && spot !is ShowSpot.Episode
        }

    override val expected: Expected
        get() {
            episodePage?.let { return it.expected }
            menu?.let { return it.expected() }
            episodeMenu?.let { return it.expected() }
            showMenu?.let { return it.expected() }
            return when (val at = spot) {
                ShowSpot.NoteMore -> Expected.Control("More", height = PAGE_BUTTON_HEIGHT)
                ShowSpot.Action -> Expected.Control(actionName(), height = PAGE_BUTTON_HEIGHT, named = Naming.Start)
                is ShowSpot.Row -> rows[at.index].expected()
                is ShowSpot.Season -> Expected.Block("Season ${at.season + 1}, ")
                ShowSpot.ShowMore -> Expected.Control("More", MORE_SIZE, MORE_SIZE)
                is ShowSpot.Episode -> Expected.Row(show.seasons[at.season][at.episode], ROW_LEAST)
                ShowSpot.Note -> Expected.Block("A late-night presenter")
            }
        }

    // The action, then the time left where there is a place: matched by its start.
    private fun actionName() = show.action.name(otherSeasonListed = listed != show.nextSeason)

    override fun settle() {
        episodePage?.settle()
        val at = spot
        if (at is ShowSpot.Season && episodePage == null) listed = at.season
    }

    override fun holdSelect() {
        val at = spot as? ShowSpot.Episode ?: return
        if (episodePage != null || anythingOpen()) return
        openEpisodeMenu(at)
    }

    override fun press(key: Int): Boolean {
        episodePage?.let { page ->
            if (page.press(key)) episodePage = null
            return false
        }
        if (pressInOpen(key)) return false
        if (key == KeyEvent.KEYCODE_BACK) return back()
        when (val at = spot) {
            ShowSpot.NoteMore -> pressOnNoteMore(key)
            ShowSpot.Action -> pressOnAction(key)
            is ShowSpot.Row -> pressOnRow(at.index, key)
            is ShowSpot.Episode -> pressOnEpisode(at, key)
            is ShowSpot.Season -> pressOnSeason(at.season, key)
            ShowSpot.ShowMore -> pressOnShowMore(key)
            // The note's sheet scrolls; nothing moves focus out of it but Back.
            ShowSpot.Note -> Unit
        }
        return false
    }

    private fun anythingOpen() = menu != null || episodeMenu != null || showMenu != null || spot == ShowSpot.Note

    // A choice's menu, the episode menu or the show's More. Answers whether one was open.
    private fun pressInOpen(key: Int): Boolean {
        menu?.let { shown ->
            if (shown.press(key)) menu = null
            return true
        }
        episodeMenu?.let { shown ->
            pressInEpisodeMenu(shown, key)
            return true
        }
        showMenu?.let { shown ->
            if (key == KeyEvent.KEYCODE_BACK || key == KeyEvent.KEYCODE_DPAD_CENTER) showMenu = null else shown.move(key)
            return true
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
            KeyEvent.KEYCODE_DPAD_DOWN -> if (index < rows.lastIndex) moveLeft(ShowSpot.Row(index + 1))
            KeyEvent.KEYCODE_DPAD_RIGHT -> enter(listed)
            KeyEvent.KEYCODE_DPAD_CENTER -> if (rows[index].opens) menu = MenuModel(rows[index])
        }
    }

    // The list at the action's episode, if it is that season's, or its first.
    private fun enter(season: Int) {
        listed = season
        val episode = if (season == show.nextSeason) show.nextEpisode else 0
        spot = ShowSpot.Episode(season, episode)
    }

    private fun pressOnEpisode(at: ShowSpot.Episode, key: Int) {
        val last = show.seasons[at.season].lastIndex
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> if (at.episode > 0) spot = at.copy(episode = at.episode - 1)
            KeyEvent.KEYCODE_DPAD_DOWN -> if (at.episode < last) spot = at.copy(episode = at.episode + 1)
            KeyEvent.KEYCODE_DPAD_LEFT -> spot = lastLeft
            KeyEvent.KEYCODE_DPAD_RIGHT -> spot = ShowSpot.Season(listed)
            KeyEvent.KEYCODE_MENU -> openEpisodeMenu(at)
        }
    }

    private fun pressOnSeason(season: Int, key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> if (season > 0) spot = ShowSpot.Season(season - 1)
            KeyEvent.KEYCODE_DPAD_DOWN -> belowSeason(season)
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_CENTER -> enter(season)
        }
    }

    private fun belowSeason(season: Int) {
        if (season < show.seasons.lastIndex) {
            spot = ShowSpot.Season(season + 1)
            return
        }
        if (show.hasShowMore) spot = ShowSpot.ShowMore
    }

    private fun pressOnShowMore(key: Int) {
        when (key) {
            KeyEvent.KEYCODE_DPAD_UP -> spot = ShowSpot.Season(show.seasons.lastIndex)
            KeyEvent.KEYCODE_DPAD_LEFT -> enter(listed)
            KeyEvent.KEYCODE_DPAD_CENTER -> showMenu = SheetModel(listOf(REMOVE))
        }
    }

    private fun isUnderWay(at: ShowSpot.Episode) =
        at.season == show.nextSeason && at.episode == show.nextEpisode && show.resumeFrom != null &&
            (at.season to at.episode) !in watched

    // Play or Resume first, then the title menu's other items in their order, then Episode page.
    private fun episodeActions(at: ShowSpot.Episode): List<String> {
        val underWay = isUnderWay(at)
        val marked = (at.season to at.episode) in watched
        return listOfNotNull(
            if (underWay) "Resume" else "Play",
            REMOVE.takeIf { underWay },
            if (marked) "Mark as not watched" else "Mark as watched",
            START_OVER.takeIf { underWay },
            CLEAR_PLACE.takeIf { underWay },
            "Episode page",
        )
    }

    private fun openEpisodeMenu(at: ShowSpot.Episode) {
        menuFor = at
        episodeMenu = SheetModel(episodeActions(at))
    }

    // Marking keeps the menu open on the opposite; Episode page opens it; the rest close on the row.
    private fun pressInEpisodeMenu(shown: SheetModel, key: Int) {
        val at = menuFor ?: return
        when (key) {
            KeyEvent.KEYCODE_BACK -> episodeMenu = null
            KeyEvent.KEYCODE_DPAD_CENTER -> chooseInMenu(shown, at)
            else -> shown.move(key)
        }
    }

    private fun chooseInMenu(shown: SheetModel, at: ShowSpot.Episode) {
        val chosen = shown.focused
        if (chosen.startsWith("Mark as")) {
            val key = at.season to at.episode
            if (key in watched) watched -= key else watched += key
            shown.actions = episodeActions(at)
            return
        }
        episodeMenu = null
        if (chosen == "Episode page") episodePage = FilmOracle(episodeModel(at))
    }

    // An episode's page: Play, or Resume from its place, with More for its place actions; the show's choices.
    private fun episodeModel(at: ShowSpot.Episode): FilmModel {
        val underWay = isUnderWay(at)
        val name = show.seasons[at.season][at.episode].substringAfter(", ")
        return FilmModel(
            title = name,
            primary = if (underWay) show.resumeFrom.orEmpty() else "Play",
            descriptionCut = false,
            rows = show.rows(),
            more = if (underWay) listOf(START_OVER, CLEAR_PLACE) else emptyList(),
            about = "",
        )
    }

    // A sheet, then the list to the seasons, then the page.
    private fun back(): Boolean {
        when (spot) {
            ShowSpot.Note -> moveLeft(ShowSpot.NoteMore)
            is ShowSpot.Episode -> spot = ShowSpot.Season(listed)
            else -> return true
        }
        return false
    }

    private companion object {
        val PLAYS = setOf("Play", "Resume", START_OVER)
    }
}
