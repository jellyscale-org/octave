package dev.octave.tv.title

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.layout
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import dev.octave.tv.NoChasing
import dev.octave.tv.home.Artwork
import dev.octave.tv.home.PlaceLine
import dev.octave.tv.rememberOpenGate
import dev.octave.tv.sample.EpisodeAt
import dev.octave.tv.sample.SampleArt
import dev.octave.tv.sample.SampleEpisodeFacts
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.cornerShape
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.isReducedMotion
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import dev.octave.design.OctaveTokensTvDark as Tokens

private val ROW_GAP = 12.tvDp
private val ROW_PADDING_X = 16.tvDp
private val ROW_PADDING_Y = 14.tvDp
private val ROW_INNER_GAP = 24.tvDp
private const val NUMERAL_WIDTH = 56
private val PLACE_TOP = 10.tvDp
private val PLACE_WIDTH = 420.tvDp

// Each row's top and bottom in the list, as last laid out, for keeping focus in view.
private typealias RowSpans = MutableMap<EpisodeAt, IntRange>

// The listed season's episodes as rows. The list moves a row at a time, keeping the row after the focused one in
// view, so the viewer sees where Down goes; a chevron says more follow. Changing season crossfades the list.
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun EpisodeList(state: ShowPageState, modifier: Modifier) {
    val spans = remember(state) { mutableStateMapOf<EpisodeAt, IntRange>() }
    var viewport by remember { mutableIntStateOf(0) }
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
                        animationSpec = tween(OctaveTokens.sysMotionDurationCrossfade),
                        label = "season",
                    ) { season ->
                        SeasonRows(state, season, spans) { at -> isWhole(spans[at], state.listScroll.value, viewport) }
                    }
                }
            }
        }
        MoreBelow(shown = state.listScroll.canScrollForward, Modifier.padding(start = ROW_PADDING_X))
    }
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
        snapshotFlow { Triple((state.spot as? ShowSpot.Row)?.at, viewport(), spans.toMap()) }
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
        if (state.spot !is ShowSpot.Row) state.listScroll.scrollTo(top)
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

// One episode: its number, its still, its title, one meta line, and the place line on the viewer's place, which
// alone has a raised ground and a rose number: rose means "here". The list shows whole rows only, and the focused
// one always.
// shortcut: Select plays nothing until the player exists.
// shortcut: no More at the row's end, which opens the episode menu; add it, with Right reaching it, once the server
// can mark an episode watched and clear a place.
@Composable
private fun EpisodeRow(
    state: ShowPageState,
    at: EpisodeAt,
    facts: SampleEpisodeFacts,
    isWhole: () -> Boolean,
    modifier: Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val large = isLargeText()
    val here = facts.place != null && !facts.watched
    val colors = OctaveColors
    val now = currentMinute()
    val name = spokenEpisode(facts, now)
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = Tokens.sysSizeRowHeight.tvDp)
            .drawWithContent { if (focused || isWhole()) drawContent() }
            .focusRequester(state.row(at))
            // Only the listed season's rows, not one fading out.
            .focusProperties { canFocus = state.season == at.season }
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(ShowSpot.Row(at))
            }
            .semantics { contentDescription = name }
            .clickable(interactionSource = null, indication = null) {}
            .focusRing(focused, colors.focusRing)
            .background(if (here) colors.rowFillCurrent else Color.Transparent, cornerShape(OctaveCorners.small))
            .padding(horizontal = ROW_PADDING_X, vertical = ROW_PADDING_Y),
        horizontalArrangement = Arrangement.spacedBy(ROW_INNER_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OctaveText(
            facts.number.toString(),
            OctaveType.numeral,
            Modifier.widthIn(min = scaled(NUMERAL_WIDTH)),
            if (here) colors.textAccent else colors.textSecondary,
        )
        Still(facts.still, if (large) Tokens.sysLargeTextThumbWidth.tvDp else Tokens.sysSizeThumbWidth.tvDp)
        Column(Modifier.weight(1f)) {
            // One line below large text, where the preview shows the rest; whole at large text.
            OctaveText(episodeTitle(facts), OctaveType.label, maxLines = if (large) Int.MAX_VALUE else 1)
            OctaveText(episodeMeta(facts, now), OctaveType.time, color = colors.textSecondary)
            facts.place?.takeIf { here }?.let {
                PlaceLine(it.watched, PLACE_WIDTH, Modifier.padding(top = PLACE_TOP))
            }
            // At large text the preview has given way: the focused row's note follows it.
            if (large && focused) {
                facts.note?.let {
                    OctaveText(it, OctaveType.body, Modifier.padding(top = PLACE_TOP), colors.textSecondary)
                }
            }
        }
    }
}

// An episode's 16:9 still; without one, the plain placeholder tone, with no icon and no words.
@Composable
private fun Still(still: String?, width: Dp) {
    val height = width * 9 / 16
    if (still == null) {
        Box(Modifier.size(width, height).background(OctaveColors.placeholder, cornerShape(OctaveCorners.small)))
        return
    }
    Artwork("", SampleArt(wide = still), wide = true, width, height)
}
