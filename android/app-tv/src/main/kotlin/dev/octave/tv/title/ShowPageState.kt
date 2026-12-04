package dev.octave.tv.title

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import dev.octave.tv.KeyGate
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.sample.SampleShowPage
import dev.octave.tv.sample.nextEpisode

// Up to five seasons are tabs; with more, a Season button opens their list.
private const val MOST_TABS = 5

// Stop after offers 1, 2 or 3 episodes.
private const val MOST_EPISODES = 3

// Where focus is on a show's page, outside an open menu.
internal sealed interface ShowSpot {
    // The underlined More after a note cut short.
    data object NoteMore : ShowSpot

    data object Action : ShowSpot

    data class Row(val kind: ChoiceKind) : ShowSpot

    data class Tab(val season: Int) : ShowSpot

    data object SeasonButton : ShowSpot

    // The show's own More, at the end of the seasons' line.
    data object ShowMore : ShowSpot

    data class Episode(val at: EpisodeAt) : ShowSpot

    data class EpisodeMore(val at: EpisodeAt) : ShowSpot

    data class SheetRow(val season: Int) : ShowSpot

    // The whole note, in its sheet.
    data object Note : ShowSpot
}

internal class ShowPageState(val page: SampleShowPage, private val gate: KeyGate) : TitlePageState {
    override val title: String get() = page.show.title

    // The episode the action plays.
    val next: EpisodeAt = page.nextEpisode()

    // What Stop after counts: from the episode the action plays, in the order the player plays them, as many as are
    // left, across seasons.
    val stopAfterEpisodes: List<EpisodeAt> = page.seasons
        .flatMapIndexed { season, facts -> facts.episodes.indices.map { EpisodeAt(season, it) } }
        .dropWhile { it != next }
        .take(MOST_EPISODES)

    // Stop after is Off as the page opens.
    val menus = ChoiceMenus(
        listOf(Choice(ChoiceKind.StopAfter, stopAfterEpisodes.size + 1, 0)) + trackChoices(page.tracks),
    )
    val rows: List<ChoiceKind> = menus.choices.map { it.kind }

    // The episode Stop after stops after, if it is set.
    val stopsAfter: EpisodeAt? get() = stopAfterEpisodes.getOrNull(menus.choice(ChoiceKind.StopAfter).chosen - 1)

    // The season whose episodes are listed: the action's, as the page opens.
    var season by mutableIntStateOf(next.season)
        private set
    var sheetOpen by mutableStateOf(false)
        private set
    var noteOpen by mutableStateOf(false)
        private set
    var spot: ShowSpot by mutableStateOf(ShowSpot.Action)
        private set

    val usesSeasonButton = page.seasons.size > MOST_TABS

    // The show's More shows while it would hold something: Remove from Continue watching, for a show on it.
    val hasShowMore: Boolean = page.show.place != null && !page.show.watched

    // Set as the page is laid out.
    var noteCut by mutableStateOf(false)
    var large = false
    var lineHeight = 0f

    val action = FocusRequester()
    val noteMore = FocusRequester()
    val noteWords = FocusRequester()
    val tabs = List(page.seasons.size) { FocusRequester() }
    val seasonButton = FocusRequester()
    val showMore = FocusRequester()
    val sheetRows = List(page.seasons.size) { FocusRequester() }
    val listScroll = ScrollState(0)
    val columnScroll = ScrollState(0)
    val noteScroll = ScrollState(0)
    private val episodes = mutableMapOf<EpisodeAt, FocusRequester>()
    private val episodeMores = mutableMapOf<EpisodeAt, FocusRequester>()

    // Whether the season listed last changed at once, entered with Down before it was listed, or crossfades.
    var seasonAtOnce by mutableStateOf(false)
        private set

    // The row to focus once a season changed by Down is drawn.
    private var pendingRow: EpisodeAt? = null

    // The left column's control last focused, where Left from the list and the seasons returns.
    private var lastLeft: ShowSpot = ShowSpot.Action

    // The episode whose row, or whose More, has focus.
    fun listFocus(): EpisodeAt? = when (val at = spot) {
        is ShowSpot.Episode -> at.at
        is ShowSpot.EpisodeMore -> at.at
        else -> null
    }

    fun episode(at: EpisodeAt): FocusRequester = episodes.getOrPut(at) { FocusRequester() }

    fun episodeMore(at: EpisodeAt): FocusRequester = episodeMores.getOrPut(at) { FocusRequester() }

    override fun focusOpening() {
        action.requestFocus()
    }

    fun focused(at: ShowSpot) {
        spot = at
        if (at == ShowSpot.NoteMore || at == ShowSpot.Action || at is ShowSpot.Row) lastLeft = at
    }

    override fun press(key: Key): Boolean {
        if (menus.open != null) {
            menus.press(key)
            return true
        }
        when (val at = spot) {
            ShowSpot.NoteMore -> pressOnNoteMore(key)
            ShowSpot.Action -> pressOnAction(key)
            is ShowSpot.Row -> pressOnRow(at.kind, key)
            is ShowSpot.Tab -> pressOnSeasons(key, at.season)
            ShowSpot.SeasonButton -> pressOnSeasons(key, null)
            ShowSpot.ShowMore -> pressOnShowMore(key)
            is ShowSpot.Episode -> pressOnEpisode(at.at, key)
            is ShowSpot.EpisodeMore -> if (key == Key.DirectionLeft) episode(at.at).requestFocus()
            is ShowSpot.SheetRow -> pressInSheet(at.season, key)
            ShowSpot.Note -> scrollNote(key)
        }
        return true
    }

    private fun pressOnNoteMore(key: Key) {
        when (key) {
            Key.DirectionDown -> action.requestFocus()
            Key.DirectionRight -> if (!large) enterSeason(season)
        }
    }

    private fun pressOnAction(key: Key) {
        when (key) {
            Key.DirectionUp -> if (noteCut) noteMore.requestFocus()
            Key.DirectionDown -> focusRow(rows.first())
            Key.DirectionRight -> if (!large) enterSeason(season)
        }
    }

    private fun pressOnRow(kind: ChoiceKind, key: Key) {
        val index = rows.indexOf(kind)
        when (key) {
            Key.DirectionUp -> rows.getOrNull(index - 1)?.let(::focusRow) ?: action.requestFocus()
            Key.DirectionDown -> rows.getOrNull(index + 1)?.let(::focusRow) ?: belowColumn()
            Key.DirectionRight -> if (!large) enterSeason(season)
        }
    }

    private fun focusRow(kind: ChoiceKind) {
        menus.choice(kind).row.requestFocus()
    }

    // At large text the seasons follow the column; beside it, Down from its last row does nothing.
    private fun belowColumn() {
        if (large) focusSeasons()
    }

    // The seasons, as tabs or the Season button (`tab` null): Left and Right along them, the left column before the
    // first and the show's More after the last; Down enters the list.
    private fun pressOnSeasons(key: Key, tab: Int?) {
        when (key) {
            Key.DirectionLeft -> tab?.takeIf { it > 0 }?.let { tabs[it - 1].requestFocus() } ?: focusLeftColumn()
            Key.DirectionRight -> tab?.takeIf { it < tabs.lastIndex }?.let { tabs[it + 1].requestFocus() }
                ?: focusShowMore()
            Key.DirectionUp -> if (large) focusRow(rows.last())
            Key.DirectionDown -> enterSeason(tab ?: season)
        }
    }

    private fun focusShowMore() {
        if (hasShowMore) showMore.requestFocus()
    }

    private fun pressOnShowMore(key: Key) {
        when (key) {
            Key.DirectionLeft -> if (usesSeasonButton) seasonButton.requestFocus() else tabs.last().requestFocus()
            Key.DirectionDown -> enterSeason(season)
            Key.DirectionUp -> if (large) focusRow(rows.last())
        }
    }

    // Beside the list, the left column's control last focused; at large text the column is above, so nothing.
    private fun focusLeftColumn() {
        if (large) return
        when (val left = lastLeft) {
            ShowSpot.NoteMore -> noteMore.requestFocus()
            is ShowSpot.Row -> focusRow(left.kind)
            else -> action.requestFocus()
        }
    }

    private fun pressOnEpisode(at: EpisodeAt, key: Key) {
        val last = page.seasons[at.season].episodes.lastIndex
        when (key) {
            Key.DirectionUp -> if (at.episode == 0) focusSeasons() else focusEpisode(at.copy(episode = at.episode - 1))
            Key.DirectionDown -> if (at.episode < last) focusEpisode(at.copy(episode = at.episode + 1))
            Key.DirectionLeft -> focusLeftColumn()
            Key.DirectionRight -> episodeMore(at).requestFocus()
        }
    }

    private fun focusEpisode(at: EpisodeAt) {
        episode(at).requestFocus()
    }

    private fun pressInSheet(row: Int, key: Key) {
        when (key) {
            Key.DirectionUp -> sheetRows.getOrNull(row - 1)?.requestFocus()
            Key.DirectionDown -> sheetRows.getOrNull(row + 1)?.requestFocus()
        }
    }

    private fun scrollNote(key: Key) {
        when (key) {
            Key.DirectionUp -> noteScroll.dispatchRawDelta(-lineHeight)
            Key.DirectionDown -> noteScroll.dispatchRawDelta(lineHeight)
        }
    }

    // The listed tab, or the Season button.
    private fun focusSeasons() {
        if (usesSeasonButton) {
            seasonButton.requestFocus()
            return
        }
        tabs[season].requestFocus()
    }

    // The list at the viewer's place in that season, or its first episode. A season not yet listed is listed at
    // once, and the presses after this one wait until its rows are drawn.
    private fun enterSeason(entered: Int) {
        if (page.seasons[entered].episodes.isEmpty()) return
        val target = EpisodeAt(entered, if (next.season == entered) next.episode else 0)
        if (entered == season) {
            episode(target).requestFocus()
            return
        }
        seasonAtOnce = true
        season = entered
        pendingRow = target
        gate.close()
    }

    // After a season is listed: the row Down was heading for, if any. Answers whether it took focus.
    fun focusPendingRow(): Boolean {
        val target = pendingRow ?: return false
        pendingRow = null
        episode(target).requestFocus()
        return true
    }

    // The list follows the tab with focus once it rests there.
    fun showSeason(tab: Int) {
        seasonAtOnce = false
        season = tab
    }

    fun openSheet() {
        sheetOpen = true
        sheetRows[season].requestFocus()
    }

    // Choosing a season in the list closes it on the Season button, with that season listed.
    fun chooseSeason(chosen: Int) {
        season = chosen
        closeSheet()
    }

    private fun closeSheet() {
        sheetOpen = false
        seasonButton.requestFocus()
    }

    fun openNote() {
        noteOpen = true
        noteWords.requestFocus()
    }

    // Back steps out a part at a time: a menu or sheet, then the list to the seasons, then the page.
    override fun back(): Boolean {
        if (menus.close()) return true
        if (sheetOpen) {
            closeSheet()
            return true
        }
        if (noteOpen) {
            noteOpen = false
            noteMore.requestFocus()
            return true
        }
        if (listFocus() == null) return false
        focusSeasons()
        return true
    }
}
