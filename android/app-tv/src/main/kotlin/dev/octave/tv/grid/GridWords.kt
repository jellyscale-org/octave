package dev.octave.tv.grid

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.octave.tv.home.clockTime
import dev.octave.tv.home.runningTime
import dev.octave.tv.home.spokenTimeLeft
import dev.octave.tv.home.timeLeft
import dev.octave.tv.sample.SampleTitle
import dev.octave.tv.sharedWords
import dev.octave.design.R as SharedR

// A card's meta: a film's year; a show's new episode, or else how many seasons it has. While a time to finish by is
// chosen, how long it runs and when it ends instead, broken after its comma so that when it ends is never cut.
@Composable
internal fun metaLine(title: SampleTitle, tonight: Tonight): String {
    if (tonight.finishBy != null) return endsAtLine(title, tonight).replaceFirst(", ", ",\n")
    return factLine(title)
}

@Composable
private fun factLine(title: SampleTitle): String = when (title) {
    is SampleTitle.Film -> title.year.toString()
    is SampleTitle.Show -> showLine(title)
}

@Composable
private fun showLine(show: SampleTitle.Show): String {
    if (show.newEpisode) return stringResource(SharedR.string.state_new_episode)
    return sharedWords(SharedR.string.format_season_count, "count" to show.seasons)
}

// The time left from the viewer's place, or the running time, and when it ends if started now.
@Composable
private fun endsAtLine(title: SampleTitle, tonight: Tonight): String {
    val minutes = title.minutesToGo
    val length = if (title.place != null) timeLeft(minutes) else runningTime(minutes)
    val ends = clockTime(tonight.endsAt(minutes))
    return sharedWords(SharedR.string.format_ends_at, "length" to length, "time" to ends)
}

// What a screen reader says for a card: the whole title however the caption is cut, its facts, and the time left or
// when it ends.
@Composable
internal fun spokenName(title: SampleTitle, tonight: Tonight): String {
    val name = if (title.poster == null) {
        sharedWords(SharedR.string.a11y_type_card, "title" to title.title)
    } else {
        title.title
    }
    val time = when {
        tonight.finishBy != null -> endsAtLine(title, tonight)
        title.place != null -> spokenTimeLeft(title.minutesToGo)
        else -> null
    }
    return listOfNotNull(name, factLine(title), time).joinToString(", ")
}
