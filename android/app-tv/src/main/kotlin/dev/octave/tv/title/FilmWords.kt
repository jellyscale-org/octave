package dev.octave.tv.title

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.octave.tv.R
import dev.octave.tv.home.runningTime
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.R as SharedR

private val HEADING_GAP = 12.tvDp
private val FACTS_GAP = 16.tvDp
private val RATING_PADDING_X = 10.tvDp
private val OUTLINE = 2.tvDp
// About 45 px of clear space between the fact line and the description.
private val DESCRIPTION_TOP = 35.tvDp

// Four lines of description, two where the title takes more than one.
private const val DESCRIPTION_LINES = 4
private const val SHORT_DESCRIPTION_LINES = 2

// On an episode's page, which episode it is; then the title, and the fact line: the year, the running time and when
// it ends, then the age rating in an outlined box. Only what the server reports shows.
@Composable
internal fun FilmHeading(state: FilmPageState, width: Dp?) {
    Column(verticalArrangement = Arrangement.spacedBy(HEADING_GAP)) {
        state.episode?.let { OctaveText(episodeLine(it), OctaveType.meta, color = OctaveColors.textSecondary) }
        PageTitle(state.page.film.title, width)
        FactLine(state)
    }
}

// "Saltmarsh Radio, season 2, episode 6"; a special is "Saltmarsh Radio, Specials, episode 2".
@Composable
private fun episodeLine(episode: EpisodeOf): String {
    if (episode.season == 0) return stringResource(R.string.format_show_special, episode.show, episode.episode)
    return stringResource(R.string.format_show_season_episode, episode.show, episode.season, episode.episode)
}

// "2021, 2 h 28 min, ends at 22:52": when it ends counts from the viewer's place and moves on each minute.
@Composable
private fun FactLine(state: FilmPageState) {
    val film = state.page.film
    val now = currentMinute()
    val year = film.year?.toString()
    val left = film.place?.takeIf { state.hasPlace }?.minutesLeft ?: film.minutes
    val length = film.minutes?.let { minutes -> endsAt(runningTime(minutes), now, left ?: minutes) }
    val line = listOfNotNull(year, length).reduceOrNull { first, second -> twoFacts(first, second) }
    val rating = state.page.extras?.ageRating
    if (line == null && rating == null) return
    FlowRow(
        Modifier.drawnOnlyWhole(),
        horizontalArrangement = Arrangement.spacedBy(FACTS_GAP),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        line?.let { OctaveText(it, OctaveType.meta, color = OctaveColors.textSecondary) }
        rating?.let { AgeRating(it) }
    }
}

@Composable
private fun AgeRating(rating: String) {
    val spoken = sharedWords(SharedR.string.a11y_age_rating, "rating" to rating)
    OctaveText(
        rating,
        OctaveType.time.copy(fontWeight = FontWeight.SemiBold),
        Modifier
            .clearAndSetSemantics { contentDescription = spoken }
            .border(OUTLINE, OctaveColors.lineStrong, cornerShape(OctaveCorners.small))
            .padding(horizontal = RATING_PADDING_X),
    )
}

// The description in the text colour at about 50 characters a line, cut where it runs past its lines, then More,
// which opens About.
@Composable
internal fun FilmDescription(state: FilmPageState, columnWidth: Dp, measure: Dp) {
    val note = state.page.note ?: return
    val lines = if (titleWraps(state.page.film.title, columnWidth)) SHORT_DESCRIPTION_LINES else DESCRIPTION_LINES
    Column(Modifier.padding(top = DESCRIPTION_TOP)) {
        BasicText(
            note,
            Modifier.width(measure),
            style = OctaveType.body.copy(color = OctaveColors.textPrimary),
            maxLines = lines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { state.descriptionCut = it.hasVisualOverflow },
        )
        QuietMore(
            cut = { state.descriptionCut },
            requester = state.descriptionMore,
            onFocused = { state.focused(FilmSpot.DescriptionMore) },
            onClick = state::openAbout,
        )
    }
}
