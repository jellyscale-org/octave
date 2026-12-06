package dev.octave.tv.title

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.octave.tv.sample.episode
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.R as SharedR

private val ROWS_TOP = 24.tvDp

// The action naming the episode it plays, the play button the column's width, carrying that episode's place and
// when it ends; then the choice rows.
@Composable
internal fun ShowActions(state: ShowPageState, modifier: Modifier) {
    val now = currentMinute()
    val action = showAction(state)
    Column(modifier) {
        PlayButton(
            action,
            actionLine(state, now, spoken = false),
            spokenPlay(action, actionLine(state, now, spoken = true)),
            actionPlace(state),
            state.action,
            Modifier.fillMaxWidth().drawnOnlyWhole(),
            onFocused = { state.focused(ShowSpot.Action) },
        ) { state.playEpisode(state.next, fromPlace = true) }
        ChoiceRows(state.menus, state.source, Modifier.padding(top = ROWS_TOP)) { state.focused(ShowSpot.Row(it)) }
    }
}

private fun actionPlace(state: ShowPageState): Float? {
    val facts = state.page.episode(state.next)
    if (facts.watched) return null
    return facts.place?.watched
}

// "Resume episode 4"; "Resume season 2, episode 4" while another season is listed.
@Composable
private fun showAction(state: ShowPageState): String {
    val next = state.next
    val facts = state.page.episode(next)
    val underWay = facts.place != null && !facts.watched
    val season = "season" to state.page.seasons[next.season].number.toString()
    val episode = "episode" to facts.number.toString()
    val listed = state.season == next.season
    return when {
        listed && underWay -> sharedWords(SharedR.string.action_resume_episode_number, episode)
        listed -> sharedWords(SharedR.string.action_play_episode_number, episode)
        underWay -> sharedWords(SharedR.string.action_resume_season_episode_number, season, episode)
        else -> sharedWords(SharedR.string.action_play_season_episode_number, season, episode)
    }
}

// The action's second line: "Watched" for a show watched to the end; else the episode's place and when it ends, or
// when it ends from the start. In full words for a screen reader.
@Composable
private fun actionLine(state: ShowPageState, now: Long, spoken: Boolean): String? {
    if (state.page.show.watched) return stringResource(SharedR.string.state_watched)
    val facts = state.page.episode(state.next)
    val left = facts.place?.takeIf { !facts.watched }?.minutesLeft
    if (spoken) return spokenPlayLine(left, facts.minutes, now)
    return playLine(left, facts.minutes, now)
}
