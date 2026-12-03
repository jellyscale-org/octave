package dev.octave.tv.title

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import dev.octave.tv.R
import dev.octave.tv.grid.MINUTE_MILLIS
import dev.octave.tv.grid.TonightClock
import dev.octave.tv.home.clockTime
import dev.octave.tv.home.runningTime
import dev.octave.tv.home.spokenTimeLeft
import dev.octave.tv.home.timeLeft
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.sample.SampleEpisodeFacts
import dev.octave.tv.sample.SampleShowPage
import dev.octave.tv.sharedWords
import kotlinx.coroutines.delay
import java.util.Locale
import dev.octave.design.R as SharedR

private fun minuteNow(): Long {
    val now = TonightClock.now()
    return now - now % MINUTE_MILLIS
}

// The minute now, on the clock Finish by keeps, moved on at each new minute so that when a title ends stays true.
@Composable
internal fun currentMinute(): Long {
    var now by remember { mutableLongStateOf(minuteNow()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(MINUTE_MILLIS - TonightClock.now() % MINUTE_MILLIS)
            now = minuteNow()
        }
    }
    return now
}

// A place in a film: h:mm:ss, or m:ss under an hour.
internal fun placeTime(minutes: Int): String {
    if (minutes < 60) return String.format(Locale.getDefault(), "%d:00", minutes)
    return String.format(Locale.getDefault(), "%d:%02d:00", minutes / 60, minutes % 60)
}

// The same place in full words, for a screen reader: "1 hour 16 minutes".
@Composable
internal fun spokenPlace(minutes: Int): String {
    val inMinutes = pluralStringResource(R.plurals.a11y_minutes, minutes % 60, minutes % 60)
    if (minutes < 60) return inMinutes
    val hours = pluralStringResource(R.plurals.a11y_hours, minutes / 60, minutes / 60)
    return stringResource(R.string.a11y_hours_minutes_left, hours, inMinutes)
}

@Composable
internal fun twoFacts(first: String, second: String): String = stringResource(R.string.format_two_facts, first, second)

// "3 seasons, 2023 to now".
@Composable
internal fun showMeta(page: SampleShowPage): String {
    val seasons = sharedWords(SharedR.string.format_season_count, "count" to page.seasons.size)
    val last = page.lastYear
    val years = if (last == null) {
        stringResource(R.string.format_years_running, page.firstYear)
    } else {
        stringResource(R.string.format_years, page.firstYear, last)
    }
    return twoFacts(seasons, years)
}

// "S2 E4", where room is tight.
@Composable
internal fun shortEpisode(page: SampleShowPage, at: EpisodeAt): String = sharedWords(
    SharedR.string.format_episode_short,
    "season" to page.seasons[at.season].number.toString(),
    "episode" to page.seasons[at.season].episodes[at.episode].number.toString(),
)

// "E4" in a sentence; an episode of another season than the sentence's first says its season too: "S3 E1".
@Composable
internal fun episodeInSentence(page: SampleShowPage, at: EpisodeAt, sentenceSeason: Int): String {
    if (at.season != sentenceSeason) return shortEpisode(page, at)
    return stringResource(R.string.format_episode_number, page.seasons[at.season].episodes[at.episode].number)
}

// "Season 2, episode 4: The Night Ferry", or without a title "Season 2, episode 4".
@Composable
internal fun longEpisode(page: SampleShowPage, at: EpisodeAt): String {
    val season = "season" to page.seasons[at.season].number.toString()
    val facts = page.seasons[at.season].episodes[at.episode]
    val number = "episode" to facts.number.toString()
    val title = facts.title ?: return sharedWords(SharedR.string.format_season_episode, season, number)
    return sharedWords(SharedR.string.format_episode_long, season, number, "title" to title)
}

// An episode's title, or "Episode 4" for one known by its number alone.
@Composable
internal fun episodeTitle(facts: SampleEpisodeFacts): String =
    facts.title ?: sharedWords(SharedR.string.format_episode_untitled, "episode" to facts.number.toString())

// "Season 2", or for a season numbered 0, "Specials".
@Composable
internal fun seasonName(number: Int): String {
    if (number == 0) return stringResource(SharedR.string.format_specials)
    return sharedWords(SharedR.string.format_season, "season" to number.toString())
}

// How long is left to watch of an episode: from the viewer's place, or all of it.
internal fun SampleEpisodeFacts.minutesToGo(): Int = place?.minutesLeft ?: minutes

// An episode row's one meta line: "Watched"; "22 min left, ends at 21:52"; "New, 54 min"; or its running time.
@Composable
internal fun episodeMeta(facts: SampleEpisodeFacts, now: Long): String {
    if (facts.watched) return stringResource(SharedR.string.state_watched)
    val place = facts.place
    if (place != null) return endsAt(timeLeft(place.minutesLeft), now, place.minutesLeft)
    val length = runningTime(facts.minutes)
    if (facts.isNew) return sharedWords(SharedR.string.format_new_with_duration, "duration" to length)
    return length
}

// "{length}, ends at 21:52", ending `minutes` from now.
@Composable
internal fun endsAt(length: String, now: Long, minutes: Int): String =
    sharedWords(SharedR.string.format_ends_at, "length" to length, "time" to clockTime(now + minutes * MINUTE_MILLIS))

// A row's name for a screen reader: "4, The Night Ferry, 22 minutes left, ends at 21:52, you stopped here".
@Composable
internal fun spokenEpisode(facts: SampleEpisodeFacts, now: Long): String {
    val start = "${facts.number}, ${episodeTitle(facts)}"
    val place = facts.place
    if (facts.watched || place == null) return "$start, ${episodeMeta(facts, now)}"
    val left = endsAt(spokenTimeLeft(place.minutesLeft), now, place.minutesLeft)
    return "$start, ${sharedWords(SharedR.string.state_you_stopped_here, "timeLeft" to left)}"
}
