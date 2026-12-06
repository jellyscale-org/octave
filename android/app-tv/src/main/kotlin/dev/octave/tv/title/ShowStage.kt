package dev.octave.tv.title

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import dev.octave.tv.sample.SampleShowPage
import dev.octave.tv.sharedWords
import dev.octave.tv.title.stage.STAGE_HEIGHT
import dev.octave.tv.title.stage.OnStage
import dev.octave.tv.title.stage.Stage
import dev.octave.tv.title.stage.StageMarks
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.capLineBelow
import dev.octave.tv.ui.theme.endsOnBaseline
import dev.octave.tv.ui.theme.tvDp
import kotlin.math.max
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// A show's page below 130% (the TV supplement, SP1): the stage, its words at its foot as a film's, then the season
// tabs and the open season's cards. Down from the choices moves the page up as one piece, so the title's top is at the
// top safe edge whichever season is open, and Up moves it back; with reduced motion it jumps.
@Composable
internal fun ShowStage(state: ShowPageState) {
    var words by remember { mutableStateOf(STAGE_WORDS_UNPLACED) }
    val marks = remember { StageMarks() }
    var tallestFoot by remember { mutableIntStateOf(0) }
    val titleToTheTop = with(LocalDensity.current) {
        (words.top.toInt() - Tokens.sysSpaceInsetY).coerceAtLeast(0).tvDp.roundToPx()
    }
    // shortcut: above the default text size the title's rule leaves taller cards past the safe area's foot, so the
    // page moves as far as the tallest row seen needs; SP13's larger-text layout replaces this.
    val shift = pageShift(state.pageMovedUp, max(titleToTheTop, clearOfTheFoot(tallestFoot)))
    Box(
        Modifier
            .fillMaxSize()
            .offset { IntOffset(0, -shift) },
    ) {
        Stage(state.page.show.title, state.page.art, words, marks)
        OnStage(marks) { ShowStageWords(state, Modifier.placedOnCanvas { words = it }) }
        Episodes(state) { tallestFoot = max(tallestFoot, it) }
    }
}

// From the top: the title, the fact line, the note and its More, the actions, then the choices, each gap measured as
// seen (the rhythm). The words' foot is the choices' last baseline.
@Composable
private fun ShowStageWords(state: ShowPageState, modifier: Modifier) {
    val small = Tokens.sysSpaceS.tvDp
    val large = Tokens.sysSpaceL.tvDp
    Column(
        Modifier
            .endingAt(STAGE_WORDS_END)
            .padding(start = Tokens.sysSpaceInsetX.tvDp)
            .then(modifier)
            .widthIn(max = STAGE_WORDS_WIDTH.tvDp),
    ) {
        StageTitle(state.page.show.title, Modifier.endsOnBaseline())
        OctaveText(
            showFacts(state.page),
            OctaveType.meta,
            Modifier.capLineBelow(large, OctaveType.meta).drawnOnlyWhole(),
            OctaveColors.textSecondary,
        )
        StageDescription(state.page.note, noteMore(state), Modifier.capLineBelow(small, OctaveType.body))
        ShowStageActions(state, Modifier.padding(top = large))
        if (state.menus.choices.isNotEmpty()) {
            ChoicesRow(
                state.menus,
                state.source,
                Modifier.capLineBelow(Tokens.sysSpaceXl.tvDp, OctaveType.meta),
            ) { state.focused(ShowSpot.Row(it)) }
        }
    }
}

// The note's More opens the whole note.
private fun noteMore(state: ShowPageState) = StageMore(
    state.noteMore,
    isCut = { state.noteCut },
    onCut = { state.noteCut = it },
    onFocused = { state.focused(ShowSpot.NoteMore) },
    onOpen = state::openNote,
)

// The fact line: kind, year, then seasons, each only where reported, "Show · 2023 · 3 seasons". The server gives no
// genre for a show yet.
@Composable
private fun showFacts(page: SampleShowPage): String {
    val facts = listOfNotNull(
        sharedWords(SharedR.string.kind_show),
        page.firstYear?.toString(),
        sharedWords(SharedR.string.format_season_count, "count" to page.seasons.size),
    )
    return facts.reduce { first, rest -> sharedWords(SharedR.string.format_fact_pair, "first" to first, "rest" to rest) }
}

// Under the stage: the tabs, their cap line at y 964, then the cards `l` under them. `onFoot` hears where the cards
// end, from the screen's top, in pixels.
@Composable
private fun Episodes(state: ShowPageState, onFoot: (Int) -> Unit) {
    val stageFoot = with(LocalDensity.current) { STAGE_HEIGHT.tvDp.roundToPx() }
    // Measured whole, past the screen's foot, so the page can move up to show them.
    Column(
        Modifier
            .fillMaxWidth()
            .wrapContentHeight(Alignment.Top, unbounded = true)
            .padding(top = STAGE_HEIGHT.tvDp),
    ) {
        SeasonTabs(
            state,
            Modifier
                .padding(start = Tokens.sysSpaceInsetX.tvDp)
                .capLineBelow((UNDER_STAGE_CAP_LINE - STAGE_HEIGHT).tvDp, OctaveType.label),
        )
        EpisodeCards(
            state,
            Modifier
                .padding(top = Tokens.sysSpaceL.tvDp)
                .onPlaced { onFoot(stageFoot + (it.positionInParent().y + it.size.height).toInt()) },
        )
    }
}
