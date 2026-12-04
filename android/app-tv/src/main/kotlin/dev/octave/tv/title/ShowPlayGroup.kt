package dev.octave.tv.title

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.octave.tv.home.runningTime
import dev.octave.tv.home.spokenTimeLeft
import dev.octave.tv.home.timeLeft
import dev.octave.tv.sample.episode
import dev.octave.tv.sharedWords
import dev.octave.design.R as SharedR

// The action naming the episode it plays, when that ends, then Audio and Subtitles.
@Composable
internal fun ShowPlayGroup(state: ShowPageState, modifier: Modifier) {
    val now = currentMinute()
    PlayGroup(modifier) {
        val (label, spoken) = showAction(state, now)
        // shortcut: a show's episodes play nothing yet; the player plays films only.
        PrimaryAction(label, spoken, state.action, { state.focused(ShowSpot.Action) }) {}
        actionEnds(state, now)?.let { PlayGroupEnds(it, watched = null) }
        state.menus.choices.forEachIndexed { index, choice ->
            val name = choiceName(choice.kind)
            val value = trackValues(state.page.tracks, choice.kind)[choice.chosen]
            ChoiceRow(
                choice,
                name,
                value,
                spoken = twoFacts(name, value),
                separated = index > 0,
                onFocused = { state.focused(ShowSpot.Row(choice.kind)) },
                onOpen = { state.menus.open(choice) },
            )
        }
    }
}

// "Resume episode 4"; "Resume season 2, episode 4" while another season is listed. Read with the time left.
@Composable
private fun showAction(state: ShowPageState, now: Long): Pair<String, String> {
    val next = state.next
    val facts = state.page.episode(next)
    val place = facts.place?.takeIf { !facts.watched }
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
    val place = facts.place?.takeIf { !facts.watched }
    if (place != null) return endsAt(timeLeft(place.minutesLeft), now, place.minutesLeft)
    val minutes = facts.minutes ?: return null
    return endsAt(runningTime(minutes), now, minutes)
}

// What a show's menus offer: its tracks.
@Composable
internal fun showMenuValues(state: ShowPageState, choice: Choice): List<String> =
    trackValues(state.page.tracks, choice.kind)
