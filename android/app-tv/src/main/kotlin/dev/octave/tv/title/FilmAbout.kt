package dev.octave.tv.title

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import dev.octave.tv.sample.SampleTracks
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.R as SharedR

// Above and below About's words, inside its ring. At the sides its words stay level with the page's.
private val ABOUT_PADDING_Y = 16.tvDp
private val PARTS_GAP = 40.tvDp
private val HEADING_GAP = 16.tvDp
private val FACTS_BESIDE = 96.tvDp
private val FACTS_TOP = 51.tvDp
private val FACTS_GAP = 32.tvDp
private val FACT_NAME_GAP = 24.tvDp
private val FACT_ROW_GAP = 8.tvDp
private val DESCRIPTION_WIDTH = 656.tvDp

private const val DESCRIPTION_STOP = "description"

// The screen less its safe area's top and foot, in canvas pixels: About is never taller.
internal const val SAFE_HEIGHT = 1080 - 2 * 54

// One fact: its name in secondary text, its value in primary.
private data class Fact(val name: String, val value: String)

// The cast and crew, the whole description and the facts, as one reading block with the ring. It starts below the
// first screen's controls, and Down brings it to the top. Where it is taller than the safe area it scrolls inside
// its ring, by whole rows of people and whole lines.
@Composable
internal fun FilmAbout(state: FilmPageState, modifier: Modifier = Modifier) {
    var focused by remember { mutableStateOf(false) }
    val content = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val people = state.page.extras?.people.orEmpty()
    val spoken = spokenAbout(state)
    Column(
        modifier
            .drawnOnlyWhole()
            .heightIn(max = SAFE_HEIGHT.tvDp)
            .focusRequester(state.about)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(FilmSpot.About)
            }
            .focusable()
            // Read as one block, in the order it is drawn.
            .clearAndSetSemantics { contentDescription = spoken }
            .focusRing(focused, OctaveColors.focusRing, OctaveCorners.large)
            .verticalScroll(state.aboutScroll, enabled = false)
            .onPlaced { content[0] = it }
            .padding(vertical = ABOUT_PADDING_Y),
        verticalArrangement = Arrangement.spacedBy(PARTS_GAP),
    ) {
        val stop = { key: Any, tops: List<Int> -> state.aboutStops[key] = tops }
        if (people.isNotEmpty()) People(people) { row, coordinates -> stop(row, listOf(topIn(content, coordinates))) }
        AboutThisFilm(state) { coordinates, lineTops ->
            val top = topIn(content, coordinates)
            state.aboutDescriptionTop = top
            stop(DESCRIPTION_STOP, listOf(top) + lineTops.map { top + it })
        }
    }
}

private fun topIn(content: Array<LayoutCoordinates?>, coordinates: LayoutCoordinates): Int {
    val scrolled = content[0] ?: return 0
    if (!scrolled.isAttached || !coordinates.isAttached) return 0
    return scrolled.localPositionOf(coordinates, Offset.Zero).y.toInt()
}

// Everything About shows, for a screen reader: the people, the description, the facts and where they come from.
@Composable
private fun spokenAbout(state: FilmPageState): String {
    val people = state.page.extras?.people.orEmpty()
    val cast = if (people.isEmpty()) emptyList() else listOf(stringResource(SharedR.string.heading_cast_and_crew))
    val facts = facts(state).map { "${it.name}, ${it.value}" }
    return (cast + people.map { spokenPerson(it) } + stringResource(SharedR.string.details_about_film) +
        listOfNotNull(state.page.note) + facts + stringResource(SharedR.string.details_sources_note)).joinToString(". ")
}

// A file's tracks, one after another, or "None in this file".
private fun inFile(tracks: List<String>, none: String): String = tracks.joinToString("; ").ifEmpty { none }

@Composable
private fun widestName(names: List<String>, style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val widest = names.maxOfOrNull { measurer.measure(it, style).size.width } ?: 0
    return with(LocalDensity.current) { widest.toDp() }
}

// "About this film": the whole description, and beside it the facts and where they come from. At large text the
// facts follow the description.
@Composable
private fun AboutThisFilm(state: FilmPageState, onPlaced: (LayoutCoordinates, List<Int>) -> Unit) {
    var lineTops by remember { mutableStateOf(emptyList<Int>()) }
    val words = @Composable {
        Column(
            Modifier
                .then(if (isLargeText()) Modifier else Modifier.width(DESCRIPTION_WIDTH))
                .onPlaced { onPlaced(it, lineTops) },
            verticalArrangement = Arrangement.spacedBy(HEADING_GAP),
        ) {
            OctaveText(
                stringResource(SharedR.string.details_about_film),
                OctaveType.label,
                Modifier.semantics { heading() },
            )
            state.page.note?.let { note ->
                BasicText(
                    note,
                    style = OctaveType.body.copy(color = OctaveColors.textPrimary),
                    onTextLayout = { layout ->
                        lineTops = (0 until layout.lineCount).map { layout.getLineTop(it).toInt() }
                    },
                )
            }
        }
    }
    if (isLargeText()) {
        Column(verticalArrangement = Arrangement.spacedBy(FACTS_GAP)) {
            words()
            FactsAndSources(state, Modifier)
        }
        return
    }
    Row(horizontalArrangement = Arrangement.spacedBy(FACTS_BESIDE)) {
        words()
        FactsAndSources(state, Modifier.padding(top = FACTS_TOP))
    }
}

@Composable
private fun FactsAndSources(state: FilmPageState, modifier: Modifier) {
    val facts = facts(state)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(FACTS_GAP)) {
        Column(verticalArrangement = Arrangement.spacedBy(FACT_ROW_GAP)) {
            val nameWidth = widestName(facts.map { it.name }, OctaveType.meta)
            facts.forEach { fact ->
                Row(horizontalArrangement = Arrangement.spacedBy(FACT_NAME_GAP)) {
                    OctaveText(fact.name, OctaveType.meta, Modifier.width(nameWidth), OctaveColors.textSecondary)
                    OctaveText(fact.value, OctaveType.meta)
                }
            }
        }
        val sources = stringResource(SharedR.string.details_sources_note)
        OctaveText(sources, OctaveType.meta, color = OctaveColors.textSecondary)
    }
}

// Genre and age rating where served, the original title where it differs, and the audio and subtitles in the file.
@Composable
private fun facts(state: FilmPageState): List<Fact> {
    val page = state.page
    val extras = page.extras
    val none = stringResource(SharedR.string.details_no_subtitles_in_file)
    val locale = LocalConfiguration.current.locales[0]
    val genres = extras?.genres?.joinToString(", ")?.replaceFirstChar { it.titlecase(locale) }
    return listOfNotNull(
        genres?.takeIf { it.isNotEmpty() }?.let { Fact(stringResource(SharedR.string.details_genre), it) },
        extras?.ageRating?.let { Fact(stringResource(SharedR.string.details_age_rating), it) },
        page.originalTitle?.takeIf { it != page.film.title }?.let {
            Fact(stringResource(SharedR.string.heading_original_title), it)
        },
    ) + trackFacts(page.tracks, none)
}

// What the file offers, where the server says.
@Composable
private fun trackFacts(tracks: SampleTracks?, none: String): List<Fact> {
    if (tracks == null) return emptyList()
    return listOf(
        Fact(stringResource(SharedR.string.details_audio_in_film), inFile(tracks.audio, none)),
        Fact(stringResource(SharedR.string.details_subtitles_in_film), inFile(tracks.subtitles, none)),
    )
}
