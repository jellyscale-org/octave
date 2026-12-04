package dev.octave.tv.title

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import dev.octave.tv.R
import dev.octave.tv.grid.MINUTE_MILLIS
import dev.octave.tv.home.clockTime
import dev.octave.tv.home.runningTime
import dev.octave.tv.home.spokenTimeLeft
import dev.octave.tv.home.timeLeft
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.sample.episode
import dev.octave.tv.sharedWords
import dev.octave.design.R as SharedR

// The action naming the episode it plays, when that ends, then Stop after, Audio and Subtitles.
@Composable
internal fun ShowPlayGroup(state: ShowPageState, modifier: Modifier) {
    val now = currentMinute()
    PlayGroup(modifier) {
        val (label, spoken) = showAction(state, now)
        PrimaryAction(label, spoken, state.action) { state.focused(ShowSpot.Action) }
        PlayGroupEnds(actionEnds(state, now), watched = null)
        state.menus.choices.forEachIndexed { index, choice ->
            val name = choiceName(choice.kind)
            val (value, under) = showChoiceValue(state, choice, now)
            ChoiceRow(
                choice,
                name,
                value,
                spoken = (listOf(name, value) + under).joinToString(", "),
                separated = index > 0,
                onFocused = { state.focused(ShowSpot.Row(choice.kind)) },
                onOpen = { state.menus.open(choice) },
                under = under,
                leastHeight = rowHeight(choice.kind),
            )
        }
    }
}

// Stop after's row keeps two lines whichever value it shows, so choosing never moves the rows below.
private fun rowHeight(kind: ChoiceKind): Int {
    if (kind == ChoiceKind.StopAfter) return TWO_LINE_CHOICE_ROW_HEIGHT
    return CHOICE_ROW_HEIGHT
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
private fun actionEnds(state: ShowPageState, now: Long): String {
    if (state.page.show.watched) return stringResource(SharedR.string.state_watched)
    val facts = state.page.episode(state.next)
    val place = facts.place?.takeIf { !facts.watched }
    if (place != null) return endsAt(timeLeft(place.minutesLeft), now, place.minutesLeft)
    return endsAt(runningTime(facts.minutes), now, facts.minutes)
}

// The value a row shows, and the line under it: Stop after's choice over what it means.
@Composable
private fun showChoiceValue(state: ShowPageState, choice: Choice, now: Long): Pair<String, List<String>> {
    if (choice.kind != ChoiceKind.StopAfter) {
        return trackValues(state.page.tracks, choice.kind)[choice.chosen] to emptyList()
    }
    val count = choice.chosen
    val off = stringResource(SharedR.string.state_off)
    if (count == 0) return off to listOf(stringResource(R.string.stop_after_plays_on))
    val episodes = sharedWords(SharedR.string.format_episode_count, "count" to count)
    return episodes to listOf(sharedWords(SharedR.string.player_ends_at, "time" to stopAfterEnd(state, count, now)))
}

// What Stop after's menu offers: Off, then each count with when it ends and where it stops.
@Composable
internal fun showMenuValues(state: ShowPageState, choice: Choice): List<MenuValue> {
    if (choice.kind != ChoiceKind.StopAfter) return trackValues(state.page.tracks, choice.kind).map { MenuValue(it) }
    val now = currentMinute()
    val off = MenuValue(stringResource(SharedR.string.state_off), stringResource(R.string.stop_after_off_help))
    val counts = state.stopAfterEpisodes.mapIndexed { index, at ->
        val count = index + 1
        val episodes = sharedWords(SharedR.string.format_episode_count, "count" to count)
        val ends = stopAfterEnd(state, count, now)
        val label = sharedWords(SharedR.string.format_ends_at, "length" to episodes, "time" to ends)
        MenuValue(label, stopsAfter(state, at))
    }
    return listOf(off) + counts
}

// When the chosen episodes end, from the viewer's place: the rest of a part-watched episode and the whole of each
// other, summed. Only Stop after's finish time is shown; how it might also show the time left is not settled.
@Composable
private fun stopAfterEnd(state: ShowPageState, count: Int, now: Long): String {
    val minutes = state.stopAfterEpisodes.take(count).mapIndexed { index, at ->
        val facts = state.page.episode(at)
        if (index == 0) facts.minutesToGo() else facts.minutes
    }.sum()
    return clockTime(now + minutes * MINUTE_MILLIS)
}

// "Stops after episode 5", or in another season than the action's, "Stops after season 3, episode 1".
@Composable
private fun stopsAfter(state: ShowPageState, at: EpisodeAt): String {
    val number = state.page.episode(at).number
    if (at.season == state.next.season) return stringResource(R.string.stops_after_episode, number)
    return stringResource(R.string.stops_after_season_episode, state.page.seasons[at.season].number, number)
}
