package dev.octave.tv.title

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.IntState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.sample.SampleShowPage
import dev.octave.tv.sharedWords
import dev.octave.tv.title.stage.STAGE_HEIGHT
import dev.octave.tv.title.stage.Stage
import dev.octave.tv.title.stage.OnStage
import dev.octave.tv.title.stage.StageMarks
import dev.octave.tv.title.stage.StageShape
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.capLineBelow
import dev.octave.tv.ui.theme.capTopBelow
import dev.octave.tv.ui.theme.endsOnBaseline
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

// A show's page (the TV supplement, SP1 to SP13): the stage, its words at its foot as a film's, then the season tabs
// and the open season's cards. Above the default text size the cards grow with the text, and with focus on the tabs or
// the cards only the title stays above them: the page is the title, the tabs and the row, whole inside the safe area.
@Composable
internal fun ShowStage(state: ShowPageState) {
    // Above the default text size, with focus on the tabs or the cards, only the title stays above them: the rest of
    // the words comes back before focus moves to it, so no target takes focus while it isn't drawn.
    LaunchedEffect(state.spot) {
        withFrameNanos {}
        state.finishPendingFocus()
    }
    val density = LocalDensity.current
    val grown = density.fontScale > 1f
    if (grown && state.pageMovedUp) {
        ShowPickedUp(state)
        return
    }
    var words by remember { mutableStateOf(STAGE_WORDS_UNPLACED) }
    var wordsHeight by remember { mutableIntStateOf(0) }
    val marks = remember { StageMarks() }
    val unit = with(density) { 1.tvDp.toPx() }
    val large = isLargeText()
    // From 130% the stage grows to hold words taller than it, as a film's stage does.
    val height = if (large) max(STAGE_HEIGHT, wordsHeight + Tokens.sysSpaceInsetY + 2 * Tokens.sysSpaceL) else STAGE_HEIGHT
    val place = pagePlace(if (large && density.fontScale >= LARGEST_TEXT) LARGEST_WORDS_WIDTH else STAGE_WORDS_WIDTH)
    val shape = StageShape(height, fadeIn = 0, place.posterWidth, place.posterHeight, Tokens.sysSpaceInsetY)
    var tallestFoot by remember { mutableIntStateOf(0) }
    val titleToTheTop = with(density) {
        (words.top.toInt() - Tokens.sysSpaceInsetY).coerceAtLeast(0).tvDp.roundToPx()
    }
    // Below 130% the page moves as far as the tallest row seen needs; from 130% the row moves into the words' place.
    val shift = pageShift(state.pageMovedUp, max(titleToTheTop, clearOfTheFoot(tallestFoot)))
    Box(
        Modifier
            .fillMaxSize()
            .offset { IntOffset(0, -shift) },
    ) {
        Stage(state.page.show.title, state.page.art, words, marks, shape)
        OnStage(marks) {
            ShowStageWords(
                state,
                Modifier
                    .endingAt(height - Tokens.sysSpaceL)
                    .padding(start = Tokens.sysSpaceInsetX.tvDp)
                    .placedOnCanvas { words = it }
                    .widthIn(max = place.words.tvDp)
                    .onSizeChanged { wordsHeight = (it.height / unit).roundToInt() },
            )
        }
        Episodes(state, height) { tallestFoot = max(tallestFoot, it) }
    }
}

// Above the default text size, with focus on the tabs or the cards: the title at the top safe edge, the tabs a step
// under it, the open season's cards a step under them, and the row scrolling by whole cards (SP13).
@Composable
private fun ShowPickedUp(state: ShowPageState) {
    var words by remember { mutableStateOf(STAGE_WORDS_UNPLACED) }
    val marks = remember { StageMarks() }
    val step = (if (isLargeText()) Tokens.sysSpaceXl else Tokens.sysSpaceL).tvDp
    Box(Modifier.fillMaxSize()) {
        Stage(state.page.show.title, state.page.art, words, marks)
        OnStage(marks) {
            Column(
                Modifier
                    .padding(top = (Tokens.sysSpaceInsetY + Tokens.sysSpaceL).tvDp)
                    .placedOnCanvas { words = it },
            ) {
                StageTitle(
                    state.page.show.title,
                    Modifier.padding(start = Tokens.sysSpaceInsetX.tvDp).endsOnBaseline(),
                )
                SeasonTabs(
                    state,
                    Modifier.padding(start = Tokens.sysSpaceInsetX.tvDp).capLineBelow(step, OctaveType.label),
                )
                EpisodeCards(state, Modifier.padding(top = step))
            }
        }
    }
}

// From the top: the title, the fact line, the note and its More, the actions, then the choices, each gap measured as
// seen (the rhythm). At 200% the note is a block read with Up and Down, as a film's description.
@Composable
private fun ShowStageWords(state: ShowPageState, modifier: Modifier) {
    if (LocalDensity.current.fontScale >= LARGEST_TEXT) {
        LargestShowWords(state, modifier)
        return
    }
    val gaps = stageGaps()
    Column(modifier) {
        ShowHeading(state, gaps)
        StageDescription(state.page.note, noteMore(state), Modifier.capLineBelow(gaps.lines, OctaveType.body))
        ShowStageActions(state, Modifier.padding(top = gaps.actions))
        if (state.menus.choices.isNotEmpty()) {
            ChoicesRow(
                state.menus,
                state.source,
                Modifier.capLineBelow(gaps.choices, OctaveType.meta),
            ) { state.focused(ShowSpot.Row(it)) }
        }
    }
}

// The title and the fact line under it.
@Composable
private fun ShowHeading(state: ShowPageState, gaps: StageGaps) {
    StageTitle(state.page.show.title, Modifier.endsOnBaseline())
    OctaveText(
        showFacts(state.page),
        OctaveType.meta,
        Modifier.capLineBelow(gaps.title, OctaveType.meta).drawnOnlyWhole(),
        OctaveColors.textSecondary,
    )
}

// At 200% the note shows the whole lines that leave Resume on the first screen, with a chevron where more follow; Up
// from Resume reads the rest as one block, and Down from its last line, or Back, returns to Resume. Select opens the
// whole note.
@Composable
private fun LargestShowWords(state: ShowPageState, modifier: Modifier) {
    val gaps = stageGaps()
    StageWordStack(
        note = state.page.note,
        gaps = gaps,
        onLineHeight = { state.lineHeight = it },
        heading = { Column { ShowHeading(state, gaps) } },
        description = { lines, cut -> ShowNoteBlock(state, lines, cut, Modifier) },
        actions = { ShowStageActions(state, Modifier) },
        choices = {
            ChoicesRow(state.menus, state.source, Modifier.capLineBelow(gaps.choices, OctaveType.meta)) {
                state.focused(ShowSpot.Row(it))
            }
        },
        modifier = modifier,
    )
}

// The note as one block at 200%: the whole lines that fit, ending in an ellipsis where more follow, or whole while
// Up and Down read it. Select opens the whole note.
@Composable
private fun ShowNoteBlock(state: ShowPageState, lines: IntState, cut: Boolean, modifier: Modifier) {
    val note = state.page.note ?: return
    var focused by remember { mutableStateOf(false) }
    OctaveText(
        note,
        OctaveType.body,
        modifier
            .widthIn(max = LARGEST_NOTE_WIDTH.tvDp)
            .drawnOnlyWhole()
            .focusRequester(state.noteBlock)
            .focusProperties { canFocus = cut }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(ShowSpot.Note)
            }
            .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = state::openNote)
            .focusRing(focused, OctaveColors.focusRing)
            .verticalScroll(state.noteBlockScroll, enabled = false),
        color = OctaveColors.textSecondary,
        maxLines = if (focused) Int.MAX_VALUE else lines.intValue,
    )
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

// Under the stage: the tabs, their cap line 56 px under its foot, then the cards a step under them. `onFoot` hears
// where the cards end, from the screen's top, in pixels.
@Composable
private fun Episodes(state: ShowPageState, stageHeight: Int, onFoot: (Int) -> Unit) {
    val stageFoot = with(LocalDensity.current) { stageHeight.tvDp.roundToPx() }
    val step = (if (isLargeText()) Tokens.sysSpaceXl else Tokens.sysSpaceL).tvDp
    // Measured whole, past the screen's foot, so the page can move up to show them.
    Column(
        Modifier
            .fillMaxWidth()
            .wrapContentHeight(Alignment.Top, unbounded = true)
            .padding(top = stageHeight.tvDp),
    ) {
        SeasonTabs(
            state,
            Modifier
                .padding(start = Tokens.sysSpaceInsetX.tvDp)
                .capLineBelow((UNDER_STAGE_CAP_LINE - STAGE_HEIGHT).tvDp, OctaveType.label),
        )
        if (LocalDensity.current.fontScale > 1f) {
            EpisodePeek(state, Modifier.padding(top = step))
        } else {
            EpisodeCards(
                state,
                Modifier
                    .padding(top = step)
                    .onPlaced { onFoot(stageFoot + (it.positionInParent().y + it.size.height).toInt()) },
            )
        }
    }
}

// Below the stage the row is a peek at the screen's foot, cut there as a row is (RC1): its pictures, no words, until
// focus takes it and the page moves up for it.
@Composable
private fun EpisodePeek(state: ShowPageState, modifier: Modifier) {
    val size = cardSize(LocalDensity.current.fontScale)
    val episodes = state.page.seasons[state.season].episodes
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = Tokens.sysSpaceInsetX.tvDp)
            .clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceGutter.tvDp),
    ) {
        episodes.forEachIndexed { index, facts ->
            val watched = state.isWatched(EpisodeAt(state.season, index))
            CardStill(facts.still, placeShown(facts, watched), focused = false, size.width, size.height)
        }
    }
}
