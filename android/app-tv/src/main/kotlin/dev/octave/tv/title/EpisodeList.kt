package dev.octave.tv.title

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import dev.octave.tv.NoChasing
import dev.octave.tv.rememberOpenGate
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.isReducedMotion
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import dev.octave.design.OctaveTokensTvDark as Tokens

private val ROW_GAP = 8.tvDp
private const val ROOM_WAIT_MS = 500L
private val CHEVRON_INSET = 20.tvDp

// Each row's top and bottom in the list, as last laid out, for keeping focus in view.
private typealias RowSpans = MutableMap<EpisodeAt, IntRange>

// The listed season's episodes as rows. The list moves a row at a time, keeping the row after the focused one in
// view, so the viewer sees where Down goes; a chevron says more follow. Changing season crossfades the list.
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun EpisodeList(state: ShowPageState, modifier: Modifier) {
    val spans = remember(state) { mutableStateMapOf<EpisodeAt, IntRange>() }
    var viewport by remember { mutableIntStateOf(0) }
    // A season entered with Down before it was listed changes at once; one listed as focus rests crossfades.
    val seasonChange = if (state.seasonAtOnce) 0 else OctaveTokens.sysMotionDurationCrossfade
    KeepFocusInView(state, spans) { viewport }
    ListSeasonOpening(state, spans)
    Column(modifier) {
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .onSizeChanged { viewport = it.height },
        ) {
            // The list scrolls itself, a row at a time, rather than to whatever focus asks to bring into view.
            CompositionLocalProvider(LocalBringIntoViewSpec provides NoChasing) {
                Column(
                    Modifier
                        .reachingPastForTheRing()
                        .verticalScroll(state.listScroll, enabled = false)
                        .padding(vertical = RING_REACH),
                ) {
                    Crossfade(
                        targetState = state.season,
                        animationSpec = tween(seasonChange),
                        label = "season",
                    ) { season ->
                        SeasonRows(state, season, spans) { at -> isWhole(spans[at], state.listScroll.value, viewport) }
                    }
                    // Room after the last row, so the viewer's place can open at the top however few rows follow
                    // it. Nothing scrolls into it but to bring a row to the top.
                    Spacer(Modifier.height(with(LocalDensity.current) { viewport.toDp() }))
                }
            }
        }
        MoreBelow(shown = rowsBelow(state, spans, viewport), Modifier.padding(start = CHEVRON_INSET))
    }
}

// Whether a row of the listed season lies below what shows.
private fun rowsBelow(state: ShowPageState, spans: RowSpans, viewport: Int): Boolean {
    val last = spans.filterKeys { it.season == state.season }.values.maxOfOrNull { it.last } ?: return false
    return last + 1 > state.listScroll.value + viewport
}

// Rows scrolled out of the list are cut at its top and foot, but the ring round a row at either is drawn whole: the
// scrolling area reaches past the list by the ring's reach, as the ring may reach into the screen's margin.
private val RING_REACH = (Tokens.sysFocusRingOffset + Tokens.sysFocusRingWidth).tvDp

private fun Modifier.reachingPastForTheRing(): Modifier = layout { measurable, constraints ->
    val reach = RING_REACH.roundToPx()
    val taller = constraints.copy(
        minHeight = constraints.minHeight + 2 * reach,
        maxHeight = if (constraints.hasBoundedHeight) constraints.maxHeight + 2 * reach else constraints.maxHeight,
    )
    val placeable = measurable.measure(taller)
    layout(placeable.width, placeable.height - 2 * reach) { placeable.place(0, -reach) }
}

// The rows that focus moves through, after Up or Down: the focused one in view, and the one after it where both fit.
@Composable
private fun KeepFocusInView(state: ShowPageState, spans: RowSpans, viewport: () -> Int) {
    val reducedMotion = isReducedMotion()
    LaunchedEffect(state, reducedMotion) {
        snapshotFlow { Triple(state.listFocus(), viewport(), spans.toMap()) }
            .collectLatest { (at, height, known) ->
                val row = at ?: return@collectLatest
                val target = scrollKeeping(row, known, height, state.listScroll.value) ?: return@collectLatest
                if (reducedMotion) state.listScroll.scrollTo(target) else state.listScroll.animateScrollTo(target)
            }
    }
}

private fun scrollKeeping(at: EpisodeAt, spans: Map<EpisodeAt, IntRange>, height: Int, scrolled: Int): Int? {
    val row = spans[at] ?: return null
    val next = spans[at.copy(episode = at.episode + 1)] ?: row
    val highest = row.first
    val lowest = (next.last + 1 - height).coerceAtMost(highest)
    return scrolled.coerceIn(lowest, highest)
}

// A season listed afresh starts at the action's episode, if it is that season's, or its first. A season entered with
// Down before it was listed takes focus at its row, and the presses that waited go on.
@Composable
private fun ListSeasonOpening(state: ShowPageState, spans: RowSpans) {
    val openGate = rememberOpenGate()
    LaunchedEffect(state, state.season) {
        val season = state.season
        val opening = if (season == state.next.season) state.next else EpisodeAt(season, 0)
        val top = snapshotFlow { spans[opening] }.first { it != null }?.first ?: 0
        // The room after the last row is laid out a frame after the rows.
        withTimeoutOrNull(ROOM_WAIT_MS) { snapshotFlow { state.listScroll.maxValue }.first { it >= top } }
        if (state.listFocus() == null) state.listScroll.scrollTo(top)
        if (!state.focusPendingRow()) return@LaunchedEffect
        withFrameNanos {}
        openGate()
    }
}

// Whether a row lies wholly inside the list as scrolled, where its words are never cut.
private fun isWhole(span: IntRange?, scrolled: Int, viewport: Int): Boolean {
    if (span == null) return false
    return span.first >= scrolled && span.last + 1 <= scrolled + viewport
}

@Composable
private fun SeasonRows(state: ShowPageState, season: Int, spans: RowSpans, isWhole: (EpisodeAt) -> Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(ROW_GAP)) {
        state.page.seasons[season].episodes.forEachIndexed { index, facts ->
            val at = EpisodeAt(season, index)
            EpisodeRow(
                state,
                at,
                facts,
                isWhole = { isWhole(at) },
                modifier = Modifier.onPlaced {
                    val top = it.positionInParent().y.toInt()
                    spans[at] = top until top + it.size.height
                },
            )
        }
    }
}
