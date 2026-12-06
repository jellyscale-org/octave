package dev.octave.tv.title

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import dev.octave.tv.rememberOpenGate
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.flow.filterNotNull
import dev.octave.design.OctaveTokensTvDark as Tokens

private val SEASONS_GAP = 32.tvDp
private val COLUMN_GAP = 12.tvDp
private val ACTIONS_TOP = 12.tvDp
private val RING_REACH = (Tokens.sysFocusRingOffset + Tokens.sysFocusRingWidth).tvDp

// At large text the details' width, leaving room at the right for a choice's menu, and the seasons' width at the
// right of the episodes.
private const val MEASURE = 900
private const val LARGEST_MEASURE = 1100
private const val LARGEST_TEXT = 2f
private const val LARGE_SEASONS_WIDTH = 440

// A menu beside a show's choice, in canvas pixels: as wide as a film's.
private const val MENU_WIDTH = 616

// A show's page: below 130% the stage (ShowStage). From 130% it is one column: the details first, then the episodes
// with the seasons at their right; once focus is in them the details scroll away. An episode's page opens over it.
@Composable
internal fun ShowPage(state: ShowPageState) {
    EpisodePageFocus(state)
    val episodePage = state.episodePage
    if (episodePage != null) {
        FilmPage(episodePage)
        return
    }
    val large = isLargeText()
    SideEffect { state.large = large }
    if (large) LargeShowPage(state) else ShowStage(state)
    ChoiceMenuLayer(state.menus, MENU_WIDTH) { choiceValues(state.source, it.kind) }
    NoteSheet(state)
    EpisodeMenuSheet(state)
    ToastLayer(state.toast, aboveRow = !large && state.pageMovedUp)
}

// An episode's page takes its opening focus once drawn; Back from it returns to its row once the show's page is
// drawn again. Presses wait meanwhile.
@Composable
private fun EpisodePageFocus(state: ShowPageState) {
    val openGate = rememberOpenGate()
    LaunchedEffect(state.episodePage) {
        val shown = state.episodePage ?: return@LaunchedEffect
        shown.focusOpening()
        withFrameNanos {}
        openGate()
    }
    // Collected, not keyed on the row: finishing the return clears it, which must not cancel the presses' release.
    LaunchedEffect(state) {
        snapshotFlow { state.returningTo }.filterNotNull().collect {
            withFrameNanos {}
            state.finishReturn()
            withFrameNanos {}
            openGate()
        }
    }
}

// The title, the seasons and years, the note whole, then the action and the choice rows.
@Composable
private fun ShowWords(state: ShowPageState, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(COLUMN_GAP)) {
        PageTitle(state.page.show.title, width = null)
        OctaveText(showMeta(state.page), OctaveType.meta, Modifier.drawnOnlyWhole(), OctaveColors.textSecondary)
        ShowNote(state)
        ShowActions(state, Modifier.fillMaxWidth().padding(top = ACTIONS_TOP))
    }
}

@Composable
private fun ShowNote(state: ShowPageState) {
    val note = state.page.note ?: return
    OctaveText(note, OctaveType.note, Modifier.drawnOnlyWhole(), OctaveColors.textSecondary)
}

// One column: the title, the note whole, the action and the choice rows, then the episodes with the seasons at
// their right. Once focus is in the episodes or the seasons the details are scrolled away.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LargeShowPage(state: ShowPageState) {
    val inList = state.inList()
    // As a film's choice rows, leaving room at the right for a choice's menu.
    val measure = (if (LocalDensity.current.fontScale >= LARGEST_TEXT) LARGEST_MEASURE else MEASURE).tvDp
    // The column shows whole items, and nothing shows outside the safe area.
    val shown = remember { ShownArea() }
    Column(
        Modifier
            .fillMaxSize()
            .clippedToTheSafeArea()
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp),
    ) {
        CompositionLocalProvider(
            LocalBringIntoViewSpec provides rememberRingInView(),
            LocalShownArea provides shown,
        ) {
            ShowWords(
                state,
                Modifier
                    .zIndex(1f)
                    .scrolledAway { inList }
                    .then(if (inList) Modifier else Modifier.weight(1f, fill = false))
                    .showsItemsIn(shown)
                    .verticalScroll(state.columnScroll, enabled = false)
                    // Room for the ring round the first and last controls, inside what scrolls.
                    .padding(vertical = RING_REACH)
                    .width(measure),
            )
        }
        Row(if (inList) Modifier.weight(1f) else Modifier.height(0.tvDp)) {
            EpisodeList(state, Modifier.weight(1f).fillMaxHeight())
            Seasons(state, Modifier.padding(start = SEASONS_GAP).width(LARGE_SEASONS_WIDTH.tvDp).fillMaxHeight())
        }
    }
}

// Laid out above the list and not drawn while `away` holds, yet still there to take focus.
private fun Modifier.scrolledAway(away: () -> Boolean): Modifier = drawWithContent { if (!away()) drawContent() }
    .layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        if (!away()) return@layout layout(placeable.width, placeable.height) { placeable.place(0, 0) }
        layout(placeable.width, 0) { placeable.place(0, -placeable.height) }
    }
