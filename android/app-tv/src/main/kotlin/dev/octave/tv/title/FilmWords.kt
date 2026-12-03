package dev.octave.tv.title

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import dev.octave.tv.home.clockTime
import dev.octave.tv.grid.MINUTE_MILLIS
import dev.octave.tv.sample.SampleSubtitles
import dev.octave.tv.sharedWords
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// Between the note and the facts, as between the column and the picture.
private val WORDS_GAP = 48.tvDp
private val HEADING_GAP = 12.tvDp
private val FACT_NAME_GAP = 24.tvDp
private val FACT_LINE_GAP = 2.tvDp
private val QUIET_PADDING_X = 8.tvDp
private val QUIET_PADDING_Y = 6.tvDp

// A note stops at three lines, four above the default text size.
private const val NOTE_LINES = 3

// One fact: its name in secondary text, its value in primary.
private data class Fact(val name: String, val value: String)

// Under the picture: the note, and beside it Before you press play. The facts take the width their words need, up
// to half; the note takes the rest.
@Composable
internal fun NoteAndFacts(state: FilmPageState) {
    Row(horizontalArrangement = Arrangement.spacedBy(WORDS_GAP)) {
        if (state.page.note != null) CutNote(state, Modifier.weight(1f))
        BeforeYouPressPlay(state, Modifier.widthIn(max = 608.tvDp))
    }
}

// A note too long for its lines ends with an underlined More, which opens the whole note. Room for More is kept
// whether or not the note is cut, so the picture above never changes size as it appears.
@Composable
private fun CutNote(state: FilmPageState, modifier: Modifier) {
    val note = state.page.note ?: return
    val lines = if (LocalDensity.current.fontScale > 1f) NOTE_LINES + 1 else NOTE_LINES
    Column(modifier) {
        BasicText(
            note,
            style = OctaveType.body.copy(color = OctaveColors.textSecondary),
            maxLines = lines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { state.noteCut = it.hasVisualOverflow },
        )
        NoteMore(state)
    }
}

@Composable
private fun NoteMore(state: FilmPageState) {
    var focused by remember { mutableStateOf(false) }
    val cut = state.noteCut
    OctaveText(
        stringResource(SharedR.string.action_more),
        OctaveType.label.copy(textDecoration = TextDecoration.Underline),
        Modifier
            .alpha(if (cut) 1f else 0f)
            .focusRequester(state.noteMore)
            .focusProperties { canFocus = state.noteCut }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(FilmSpot.NoteMore)
            }
            .clickable(interactionSource = null, indication = null, role = Role.Button) { state.openSheet() }
            .focusRing(focused, OctaveColors.focusRing)
            .padding(horizontal = QUIET_PADDING_X, vertical = QUIET_PADDING_Y),
    )
}

// What a viewer checks before starting, each fact once: when it ends, the sound and subtitles it starts with, and
// the original title where it differs. Read on sight; a screen reader reads each as one line.
@Composable
private fun BeforeYouPressPlay(state: FilmPageState, modifier: Modifier = Modifier) {
    val facts = facts(state)
    val nameWidth = widestName(facts)
    Column(modifier) {
        OctaveText(
            stringResource(SharedR.string.heading_before_you_play),
            OctaveType.label,
            Modifier
                .padding(bottom = HEADING_GAP)
                .semantics { heading() },
        )
        Column(verticalArrangement = Arrangement.spacedBy(FACT_LINE_GAP)) {
            facts.forEach { FactLine(it, nameWidth) }
        }
    }
}

@Composable
private fun FactLine(fact: Fact, nameWidth: Dp) {
    val spoken = "${fact.name}, ${fact.value}"
    Row(
        Modifier.semantics(mergeDescendants = true) { contentDescription = spoken },
        horizontalArrangement = Arrangement.spacedBy(FACT_NAME_GAP),
    ) {
        OctaveText(fact.name, OctaveType.body, Modifier.width(nameWidth), OctaveColors.textSecondary)
        OctaveText(fact.value, OctaveType.body.copy(fontFeatureSettings = "ss05, tnum"))
    }
}

@Composable
private fun widestName(facts: List<Fact>): Dp {
    val measurer = rememberTextMeasurer()
    val widest = facts.maxOf { measurer.measure(it.name, OctaveType.body).size.width }
    return with(LocalDensity.current) { widest.toDp() }
}

@Composable
private fun facts(state: FilmPageState): List<Fact> {
    val page = state.page
    val film = page.film
    val place = film.place?.takeIf { !film.watched }
    val ends = clockTime(currentMinute() + (place?.minutesLeft ?: film.minutes) * MINUTE_MILLIS)
    val endsAt = if (place != null) {
        sharedWords(SharedR.string.details_from_your_place, "time" to ends)
    } else {
        sharedWords(SharedR.string.details_if_you_start_now, "time" to ends)
    }
    val subtitles = when (val chosen = page.subtitles) {
        SampleSubtitles.Off -> stringResource(SharedR.string.state_off)
        SampleSubtitles.NoneInFile -> stringResource(SharedR.string.details_no_subtitles_in_file)
        is SampleSubtitles.Track -> chosen.name
    }
    return listOfNotNull(
        Fact(stringResource(SharedR.string.details_ends_at), endsAt),
        Fact(stringResource(SharedR.string.heading_audio), page.audio),
        Fact(stringResource(SharedR.string.heading_subtitles), subtitles),
        page.originalTitle?.takeIf { it != film.title }?.let {
            Fact(stringResource(SharedR.string.heading_original_title), it)
        },
    )
}

// At large text the note shows whole, then the facts. Where they don't fit they take focus as one block, with the
// ring, and Up and Down scroll it a line at a time; a chevron says more follows.
@Composable
internal fun ScrollingWords(state: FilmPageState, modifier: Modifier) {
    var focused by remember { mutableStateOf(false) }
    val lineHeight = with(LocalDensity.current) { OctaveType.body.fontSize.toPx() * OctaveType.body.lineHeight.value }
    SideEffect { state.lineHeight = lineHeight }
    val scroll = state.wordsScroll
    Column(modifier) {
        Column(
            Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .focusRequester(state.words)
                .focusProperties { canFocus = state.wordsScroll.maxValue > 0 }
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) state.focused(FilmSpot.Words)
                }
                .focusable()
                .focusRing(focused, OctaveColors.focusRing)
                .verticalScroll(scroll, enabled = false),
            verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
        ) {
            state.page.note?.let { OctaveText(it, OctaveType.body, color = OctaveColors.textSecondary) }
            BeforeYouPressPlay(state)
        }
        MoreBelow(shown = scroll.canScrollForward)
    }
}
