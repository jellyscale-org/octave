package dev.octave.tv.title

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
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
import dev.octave.tv.home.timeLeft
import dev.octave.tv.sample.SampleTracks
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.R as SharedR

private val HEADING_GAP = 16.tvDp
private val FACTS_GAP = 16.tvDp
private val RATING_PADDING_X = 10.tvDp
private val OUTLINE = 2.tvDp
private val DESCRIPTION_TOP = 8.tvDp

// Four lines of description, two where the title takes more than one.
private const val DESCRIPTION_LINES = 4
private const val SHORT_DESCRIPTION_LINES = 2

// The title and the fact line: year, running time and genre, then the age rating in an outlined box. Only what the
// server reports shows.
@Composable
internal fun FilmHeading(state: FilmPageState, width: Dp?) {
    Column(verticalArrangement = Arrangement.spacedBy(HEADING_GAP)) {
        PageTitle(state.page.film.title, width)
        FactLine(state)
    }
}

@Composable
private fun FactLine(state: FilmPageState) {
    val film = state.page.film
    val extras = state.page.extras
    val year = film.year?.toString()
    val length = film.minutes?.let { runningTime(it) }
    val genres = extras?.genres.orEmpty().joinToString(", ").ifEmpty { null }
    val line = listOfNotNull(year, length, genres).reduceOrNull { first, second -> twoFacts(first, second) }
    FlowRow(
        Modifier.drawnOnlyWhole(),
        horizontalArrangement = Arrangement.spacedBy(FACTS_GAP),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        line?.let { OctaveText(it, OctaveType.meta, color = OctaveColors.textSecondary) }
        extras?.ageRating?.let { AgeRating(it) }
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

// The description at about 50 characters a line, cut where it runs past its lines, then More, which opens About.
@Composable
internal fun FilmDescription(state: FilmPageState, columnWidth: Dp) {
    val note = state.page.note ?: return
    val lines = if (titleWraps(state.page.film.title, columnWidth)) SHORT_DESCRIPTION_LINES else DESCRIPTION_LINES
    Column {
        BasicText(
            note,
            Modifier.padding(top = DESCRIPTION_TOP),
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

// Resume from the place (or Play), the choice rows, and when it ends.
@Composable
internal fun FilmPlayGroup(state: FilmPageState, modifier: Modifier = Modifier) {
    val film = state.page.film
    val place = film.place?.takeIf { state.hasPlace }
    val position = place?.let { film.minutes?.minus(it.minutesLeft) }
    val label = position?.let { stringResource(R.string.action_resume_from, placeTime(it)) }
        ?: stringResource(SharedR.string.action_play)
    val spoken = position?.let { stringResource(R.string.action_resume_from, spokenPlace(it)) } ?: label
    val minutes = place?.minutesLeft ?: film.minutes
    val now = currentMinute()
    val ends = minutes?.let { endsAt(if (place != null) timeLeft(it) else runningTime(it), now, it) }
    PlayGroup(modifier) {
        PrimaryAction(label, spoken, state.primary, { state.focused(FilmSpot.Primary) }, state::playPrimary)
        state.menus.choices.forEachIndexed { index, choice ->
            val name = choiceName(choice.kind)
            val value = filmChoiceValue(state, choice)
            ChoiceRow(
                choice,
                name,
                value,
                spoken = twoFacts(name, value),
                separated = index > 0,
                onFocused = { state.focused(FilmSpot.Row(choice.kind)) },
                onOpen = { state.menus.open(choice) },
            )
        }
        // When it ends shows only where the running time is known.
        ends?.let { PlayGroupEnds(it, place?.watched) }
    }
}

@Composable
internal fun choiceName(kind: ChoiceKind): String = when (kind) {
    ChoiceKind.Audio -> stringResource(SharedR.string.heading_audio)
    ChoiceKind.Subtitles -> stringResource(SharedR.string.heading_subtitles)
    ChoiceKind.Version -> stringResource(SharedR.string.settings_version)
}

@Composable
private fun filmChoiceValue(state: FilmPageState, choice: Choice): String {
    if (choice.kind == ChoiceKind.Version) return state.page.versions[choice.chosen]
    return trackValues(state.page.tracks, choice.kind)[choice.chosen]
}

// The values a track row offers: the file's sound tracks; Off and its subtitle tracks. "None in this file" alone
// where it has none.
@Composable
internal fun trackValues(known: SampleTracks?, kind: ChoiceKind): List<String> {
    // A file the server says nothing of offers no menus.
    val tracks = known ?: return emptyList()
    val none = stringResource(SharedR.string.details_no_subtitles_in_file)
    if (kind == ChoiceKind.Audio) return tracks.audio.ifEmpty { listOf(none) }
    if (tracks.subtitles.isEmpty()) return listOf(none)
    return listOf(stringResource(SharedR.string.state_off)) + tracks.subtitles
}

// What a film's menus offer.
@Composable
internal fun filmMenuValues(state: FilmPageState, choice: Choice): List<String> {
    if (choice.kind == ChoiceKind.Version) return state.page.versions
    return trackValues(state.page.tracks, choice.kind)
}
