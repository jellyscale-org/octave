package dev.octave.tv.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import dev.octave.design.R as SharedR
import dev.octave.tv.R
import dev.octave.tv.sample.SampleCard
import dev.octave.tv.sample.SampleKind
import dev.octave.tv.sharedWords

@Composable
internal fun timeLeft(minutes: Int): String {
    if (minutes < 60) return sharedWords(SharedR.string.format_minutes_left, "minutes" to minutes)
    return sharedWords(SharedR.string.format_hours_minutes_left, "hours" to minutes / 60, "minutes" to minutes % 60)
}

// What the title is, where there is room for words: the plate and the large card.
@Composable
internal fun leadLine(card: SampleCard): String = when (val kind = card.kind) {
    is SampleKind.Film -> kind.year.toString()
    is SampleKind.Show -> sharedWords(SharedR.string.format_season_count, "count" to kind.seasons)
    is SampleKind.Episode ->
        sharedWords(
            SharedR.string.format_season_episode,
            "season" to kind.episode.season.toString(),
            "episode" to kind.episode.number.toString(),
        )
}

@Composable
private fun spokenTimeLeft(minutes: Int): String {
    val minutesLeft = pluralStringResource(R.plurals.a11y_minutes_left, minutes % 60, minutes % 60)
    if (minutes < 60) return minutesLeft
    val hours = pluralStringResource(R.plurals.a11y_hours, minutes / 60, minutes / 60)
    return stringResource(R.string.a11y_hours_minutes_left, hours, minutesLeft)
}

// What a screen reader says for a card, in full words: the title, what it is and the time left.
@Composable
internal fun spokenName(card: SampleCard): String {
    // Sample data has no pictures.
    val title = sharedWords(SharedR.string.a11y_type_card, "title" to card.title)
    val kind = when (val kind = card.kind) {
        is SampleKind.Episode ->
            stringResource(R.string.a11y_season_episode, kind.episode.season, kind.episode.number)
        else -> leadLine(card)
    }
    val facts = listOfNotNull(title, kind, card.progress?.let { spokenTimeLeft(it.minutesLeft) })
    return facts.joinToString(", ")
}

// A card's one line of meta: time left once started, else what the title is.
@Composable
internal fun metaLine(card: SampleCard): String {
    val progress = card.progress ?: return leadLine(card)
    val left = timeLeft(progress.minutesLeft)
    val kind = card.kind as? SampleKind.Episode ?: return left
    val episode = sharedWords(
        SharedR.string.format_episode_short,
        "season" to kind.episode.season.toString(),
        "episode" to kind.episode.number.toString(),
    )
    return stringResource(R.string.format_episode_time_left, episode, left)
}
