package dev.octave.tv.title

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.octave.tv.home.runningTime
import dev.octave.tv.home.spokenTimeLeft
import dev.octave.tv.home.timeLeft
import dev.octave.tv.sample.episode
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.R as SharedR

private val ROWS_TOP = 24.tvDp

// The action naming the episode it plays, its whole width, with when that ends under it; then the choice rows.
@Composable
internal fun ShowActions(state: ShowPageState, modifier: Modifier) {
    val now = currentMinute()
    val (label, spoken) = showAction(state, now)
    Column(modifier) {
        PageButton(
            label,
            state.action,
            Modifier.fillMaxWidth().drawnOnlyWhole(),
            primary = true,
            spoken = spoken,
            leadingIcon = SharedR.drawable.ic_play,
            onFocused = { state.focused(ShowSpot.Action) },
        ) { state.playEpisode(state.next, fromPlace = true) }
        actionEnds(state, now)?.let { PlaceUnder(it, actionPlace(state)) }
        ChoiceRows(state.menus, state.source, Modifier.padding(top = ROWS_TOP)) { state.focused(ShowSpot.Row(it)) }
    }
}

private fun actionPlace(state: ShowPageState): Float? {
    if (state.isWatched(state.next)) return null
    return state.page.episode(state.next).place?.watched
}

// "Resume episode 4"; "Resume season 2, episode 4" while another season is listed. Read with the time left.
@Composable
private fun showAction(state: ShowPageState, now: Long): Pair<String, String> {
    val next = state.next
    val facts = state.page.episode(next)
    val place = facts.place?.takeIf { !state.isWatched(next) }
    val season = "season" to state.page.seasons[next.season].number.toString()
    val episode = "episode" to facts.number.toString()
    val listed = state.season == next.season
    val label = when {
        listed && place != null -> sharedWords(SharedR.string.action_resume_episode_number, episode)
        listed -> sharedWords(SharedR.string.action_play_episode_number, episode)
        place != null -> sharedWords(SharedR.string.action_resume_season_episode_number, season, episode)
        else -> sharedWords(SharedR.string.action_play_season_episode_number, season, episode)
    }
    val left = place?.let { endsAt(spokenTimeLeft(it.minutesLeft), now, it.minutesLeft) } ?: return label to label
    return label to twoFacts(label, left)
}

// When the episode the action plays ends; "Watched" for a show watched to the end.
@Composable
private fun actionEnds(state: ShowPageState, now: Long): String? {
    if (state.page.show.watched) return stringResource(SharedR.string.state_watched)
    val facts = state.page.episode(state.next)
    val place = facts.place?.takeIf { !state.isWatched(state.next) }
    if (place != null) return endsAt(timeLeft(place.minutesLeft), now, place.minutesLeft)
    val minutes = facts.minutes ?: return null
    return endsAt(runningTime(minutes), now, minutes)
}
