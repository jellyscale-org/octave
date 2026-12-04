package dev.octave.tv.title

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.octave.tv.KeyGate
import dev.octave.tv.home.runningTime
import dev.octave.tv.player.playRequest
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.sample.SampleArt
import dev.octave.tv.sample.SampleFilmPage
import dev.octave.tv.sample.SampleTitle
import dev.octave.tv.sample.episode
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.design.R as SharedR

// An episode under way: its place, unless it is watched.
private fun ShowPageState.placeOf(at: EpisodeAt) = page.episode(at).place?.takeIf { !isWatched(at) }

// The episode menu (the TV supplement, SP12): Play or Resume first, then the title menu's other items in their
// order, each where it applies, then Episode page.
internal fun episodeActions(state: ShowPageState, at: EpisodeAt): List<SheetAction> {
    val underWay = state.placeOf(at) != null
    return listOfNotNull(
        if (underWay) SheetAction.Resume else SheetAction.Play,
        SheetAction.RemoveFromContinue.takeIf { underWay },
        if (state.isWatched(at)) SheetAction.MarkNotWatched else SheetAction.MarkWatched,
        SheetAction.StartOver.takeIf { underWay },
        SheetAction.ClearPlace.takeIf { underWay },
        SheetAction.EpisodePage,
    )
}

// Plays an episode from the viewer's place where it is under way and `fromPlace` asks for it, else from the start.
// shortcut: plays the debug build's test film, as a film's page does, until the player plays from the server.
internal fun playShowEpisode(state: ShowPageState, at: EpisodeAt, fromPlace: Boolean) {
    val facts = state.page.episode(at)
    val watched = state.placeOf(at)?.watched?.takeIf { fromPlace }
    playRequest(facts.title ?: state.page.show.title, watched)?.let(state.play)
}

// Acts on the item chosen in the episode menu. Marking changes the row at once, says so, and the menu then offers
// the opposite, focused.
// shortcut: Remove from Continue watching and Clear your place close the menu and change nothing; they need the
// server's place actions.
internal fun actOnEpisode(state: ShowPageState, action: SheetAction) {
    val at = state.menuFor ?: return
    when (action) {
        SheetAction.Play, SheetAction.Resume -> playClosing(state, at, fromPlace = true)
        SheetAction.StartOver -> playClosing(state, at, fromPlace = false)
        SheetAction.MarkWatched, SheetAction.MarkNotWatched -> markFromMenu(state, at, action)
        SheetAction.EpisodePage -> {
            state.episodeMenu.close()
            state.openEpisodePage(at, state.menuName)
        }
        SheetAction.RemoveFromContinue, SheetAction.ClearPlace -> state.closeEpisodeMenu()
    }
}

// A row's accessibility action: what the menu's item does, with no menu open.
internal fun actFromRow(state: ShowPageState, at: EpisodeAt, name: String, action: SheetAction) {
    when (action) {
        SheetAction.Play, SheetAction.Resume -> state.playEpisode(at, fromPlace = true)
        SheetAction.StartOver -> state.playEpisode(at, fromPlace = false)
        SheetAction.MarkWatched, SheetAction.MarkNotWatched -> markAndSay(state, at, action == SheetAction.MarkWatched)
        SheetAction.EpisodePage -> state.openEpisodePage(at, name)
        SheetAction.RemoveFromContinue, SheetAction.ClearPlace -> Unit
    }
}

private fun markAndSay(state: ShowPageState, at: EpisodeAt, watched: Boolean) {
    state.mark(at, watched)
    state.toast.show(if (watched) SharedR.string.toast_marked_watched else SharedR.string.toast_marked_not_watched)
}

private fun playClosing(state: ShowPageState, at: EpisodeAt, fromPlace: Boolean) {
    state.closeEpisodeMenu()
    state.playEpisode(at, fromPlace)
}

private fun markFromMenu(state: ShowPageState, at: EpisodeAt, action: SheetAction) {
    val watched = action == SheetAction.MarkWatched
    markAndSay(state, at, watched)
    val opposite = if (watched) SheetAction.MarkNotWatched else SheetAction.MarkWatched
    state.episodeMenu.show(episodeActions(state, at), focus = opposite)
}

// An episode's page, laid out as a film's (the TV supplement, EP1): the episode's still, or the show's picture where
// it has none; the show's choices; its watched button marking the row too.
internal fun episodePageFor(state: ShowPageState, at: EpisodeAt, gate: KeyGate, name: String): FilmPageState {
    val page = state.page
    val facts = page.episode(at)
    val film = SampleTitle.Film(
        title = name,
        year = null,
        minutes = facts.minutes,
        watched = state.isWatched(at),
        place = facts.place,
        id = "${page.show.id}/${at.season}/${at.episode}",
    )
    val art = SampleArt(wide = facts.still ?: page.art.wide)
    val shown = SampleFilmPage(film, facts.note, art, page.tracks, qualities = page.qualities)
    val number = page.seasons[at.season].number
    val episode = EpisodeOf(page.show.title, number, facts.number)
    return FilmPageState(shown, gate, state.play, episode) { watched -> state.mark(at, watched) }
}

// The menu by holding Select on a row, the Menu key or a row's accessibility action: which episode it is, its name,
// its running time and when it ends, its whole description, then its actions.
@Composable
internal fun EpisodeMenuSheet(state: ShowPageState) {
    val at = state.menuFor
    val facts = at?.let { state.page.episode(it) }
    val number = at?.let { state.page.seasons[it.season].number } ?: 0
    val kicker = facts?.let { episodeKicker(number, it.number) }
    ActionSheetLayer(
        state.episodeMenu,
        heading = state.menuName,
        kicker = kicker,
        width = WIDE_SHEET,
        header = {
            val now = currentMinute()
            val left = at?.let { state.placeOfMinutes(it) }
            facts?.minutes?.let { minutes ->
                val line = endsAt(runningTime(minutes), now, left ?: minutes)
                OctaveText(line, OctaveType.meta, color = OctaveColors.textSecondary)
            }
            facts?.note?.let { OctaveText(it, OctaveType.body, color = OctaveColors.textPrimary) }
        },
        onAction = { actOnEpisode(state, it) },
    )
}

private fun ShowPageState.placeOfMinutes(at: EpisodeAt): Int? = placeOf(at)?.minutesLeft

// "Season 2, episode 6"; a special's is "Specials, Episode 2".
@Composable
private fun episodeKicker(season: Int, episode: Int): String {
    if (season == 0) {
        val numbered = sharedWords(SharedR.string.format_episode_untitled, "episode" to episode.toString())
        return twoFacts(stringResource(SharedR.string.format_specials), numbered)
    }
    return sharedWords(
        SharedR.string.format_season_episode,
        "season" to season.toString(),
        "episode" to episode.toString(),
    )
}

// The show's More: Remove from Continue watching while the show is on it.
// shortcut: it closes and changes nothing; it needs the server's place actions.
@Composable
internal fun ShowMoreSheet(state: ShowPageState) {
    ActionSheetLayer(state.showMenu, state.page.show.title) { state.closeShowMenu() }
}
