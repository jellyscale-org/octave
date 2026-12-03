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

// Tonight offers 1, 2 or 3 episodes.
private const val MOST_TONIGHT = 3

// Where focus is on a show's page.
internal sealed interface ShowSpot {
    data object Action : ShowSpot

    // One of Tonight's choices: 1, 2 or 3 episodes.
    data class Count(val count: Int) : ShowSpot

    data object StopAfter : ShowSpot

    data class Tab(val season: Int) : ShowSpot

    data object SeasonButton : ShowSpot

    data class Row(val at: EpisodeAt) : ShowSpot

    data class SheetRow(val season: Int) : ShowSpot
}

internal class ShowPageState(val page: SampleShowPage, private val gate: KeyGate) : TitlePageState {
    override val title: String get() = page.show.title

    // The episode the action plays.
    val next: EpisodeAt = page.nextEpisode()

    // Tonight's episodes: from the one the action plays, in the order the player plays them, as many as are left.
    val tonight: List<EpisodeAt> = page.seasons
        .flatMapIndexed { season, facts -> facts.episodes.indices.map { EpisodeAt(season, it) } }
        .dropWhile { it != next }
        .take(MOST_TONIGHT)

    // 1 episode is chosen as the page opens; Stop after is off.
    var tonightCount by mutableIntStateOf(1)
        private set
    var stopAfter by mutableStateOf(false)
        private set

    // The season whose episodes are listed: the action's, as the page opens.
    var season by mutableIntStateOf(next.season)
        private set
    var sheetOpen by mutableStateOf(false)
        private set
    var spot: ShowSpot by mutableStateOf(ShowSpot.Action)
        private set

    val usesSeasonButton = page.seasons.size > MOST_TABS

    // At large text Stop after can take a line of its own below the choices.
    var stopAfterBelow = false

    val action = FocusRequester()
    val counts = List(MOST_TONIGHT) { FocusRequester() }
    val stopAfterSwitch = FocusRequester()
    val tabs = List(page.seasons.size) { FocusRequester() }
    val seasonButton = FocusRequester()
    val sheetRows = List(page.seasons.size) { FocusRequester() }
    val listScroll = ScrollState(0)
    private val rows = mutableMapOf<EpisodeAt, FocusRequester>()

    // The row to focus once a season changed by Down is drawn.
    private var pendingRow: EpisodeAt? = null

    val stopsAfter: EpisodeAt get() = tonight[tonightCount - 1]

    fun row(at: EpisodeAt): FocusRequester = rows.getOrPut(at) { FocusRequester() }

    override fun focusOpening() {
        action.requestFocus()
    }

    fun focused(at: ShowSpot) {
        spot = at
    }

    override fun press(key: Key): Boolean {
        when (val at = spot) {
            ShowSpot.Action -> if (key == Key.DirectionDown) focusBelowAction()
            is ShowSpot.Count -> pressOnCount(at.count, key)
            ShowSpot.StopAfter -> pressOnStopAfter(key)
            is ShowSpot.Tab -> pressOnTab(at.season, key)
            ShowSpot.SeasonButton -> pressOnSeasonButton(key)
            is ShowSpot.Row -> pressOnRow(at.at, key)
            is ShowSpot.SheetRow -> pressInSheet(at.season, key)
        }
        return true
    }

    // Tonight on its chosen count, or with no Tonight the seasons.
    private fun focusBelowAction() {
        if (tonight.isEmpty()) return focusSeasons()
        counts[tonightCount - 1].requestFocus()
    }

    private fun focusAboveSeasons() {
        if (tonight.isEmpty()) {
            action.requestFocus()
            return
        }
        counts[tonightCount - 1].requestFocus()
    }

    private fun pressOnCount(count: Int, key: Key) {
        when (key) {
            Key.DirectionLeft -> if (count > 1) counts[count - 2].requestFocus()
            Key.DirectionRight -> rightOf(count).requestFocus()
            Key.DirectionUp -> action.requestFocus()
            Key.DirectionDown -> if (stopAfterBelow) stopAfterSwitch.requestFocus() else focusSeasons()
        }
    }

    // The next count, then Stop after.
    private fun rightOf(count: Int): FocusRequester = if (count < tonight.size) counts[count] else stopAfterSwitch

    private fun pressOnStopAfter(key: Key) {
        when (key) {
            Key.DirectionLeft -> counts[tonight.size - 1].requestFocus()
            Key.DirectionUp -> if (stopAfterBelow) counts[tonightCount - 1].requestFocus() else action.requestFocus()
            Key.DirectionDown -> focusSeasons()
        }
    }

    private fun pressOnTab(tab: Int, key: Key) {
        when (key) {
            Key.DirectionLeft -> tabs.getOrNull(tab - 1)?.requestFocus()
            Key.DirectionRight -> tabs.getOrNull(tab + 1)?.requestFocus()
            Key.DirectionUp -> focusAboveSeasons()
            Key.DirectionDown -> enterSeason(tab)
        }
    }

    private fun pressOnSeasonButton(key: Key) {
        when (key) {
            Key.DirectionUp -> focusAboveSeasons()
            Key.DirectionDown -> enterSeason(season)
        }
    }

    private fun pressOnRow(at: EpisodeAt, key: Key) {
        val last = page.seasons[at.season].episodes.lastIndex
        val above = at.copy(episode = at.episode - 1)
        val below = at.copy(episode = at.episode + 1)
        when (key) {
            Key.DirectionUp -> if (at.episode == 0) focusSeasons() else row(above).requestFocus()
            Key.DirectionDown -> if (at.episode < last) row(below).requestFocus()
        }
    }

    private fun pressInSheet(row: Int, key: Key) {
        when (key) {
            Key.DirectionUp -> sheetRows.getOrNull(row - 1)?.requestFocus()
            Key.DirectionDown -> sheetRows.getOrNull(row + 1)?.requestFocus()
        }
    }

    // The selected tab, or the Season button.
    private fun focusSeasons() {
        if (usesSeasonButton) {
            seasonButton.requestFocus()
            return
        }
        tabs[season].requestFocus()
    }

    // Down from the seasons enters that season at the episode the action plays, or its first. A season not yet
    // listed is listed at once, and the presses after this one wait until its rows are drawn.
    private fun enterSeason(entered: Int) {
        if (page.seasons[entered].episodes.isEmpty()) return
        val target = EpisodeAt(entered, if (next.season == entered) next.episode else 0)
        if (entered == season) {
            row(target).requestFocus()
            return
        }
        season = entered
        pendingRow = target
        gate.close()
    }

    // After a season is listed: the row Down was heading for, if any. Answers whether it took focus.
    fun focusPendingRow(): Boolean {
        val target = pendingRow ?: return false
        pendingRow = null
        row(target).requestFocus()
        return true
    }

    // The list follows the tab with focus once it rests there.
    fun showSeason(tab: Int) {
        season = tab
    }

    fun chooseCount(count: Int) {
        tonightCount = count
    }

    fun switchStopAfter() {
        stopAfter = !stopAfter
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

    // Back steps out a part at a time: the sheet, then the list to the seasons, then the page.
    override fun back(): Boolean {
        if (sheetOpen) {
            closeSheet()
            return true
        }
        if (spot !is ShowSpot.Row) return false
        focusSeasons()
        return true
    }
}
