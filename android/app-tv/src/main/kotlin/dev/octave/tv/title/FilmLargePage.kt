package dev.octave.tv.title

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.toSize
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.tvDp
import kotlin.math.floor

// The description's measure and the play group's width: about 50 characters a line at 130% and at 200%.
private const val MEASURE = 1100
private const val LARGEST_MEASURE = 1360
private const val GROUP_WIDTH = 900
private const val LARGEST_GROUP_WIDTH = 1100
private const val LARGEST_TEXT = 2f
private const val TILE_WIDTH = 400

private val DESCRIPTION_TOP = 24.tvDp
private val CLEAR_SPACE = 72.tvDp
private val TILES_TOP = 32.tvDp

// Below the description, the chevron where more follows, the clear space, the group's padding and Resume.
private const val BELOW_DESCRIPTION = 44 + 72 + 8 + 96 + 16

// From 130%: one column. The title, the fact line and as many whole lines of the description as leave Resume on the
// first screen, then the play group, then the tiles in one row; About follows.
@Composable
internal fun FilmLargeTop(state: FilmPageState) {
    val largest = LocalDensity.current.fontScale >= LARGEST_TEXT
    val measure = (if (largest) LARGEST_MEASURE else MEASURE).tvDp
    Column {
        HeadingAndDescription(state, measure)
        val groupWidth = (if (largest) LARGEST_GROUP_WIDTH else GROUP_WIDTH).tvDp
        FilmPlayGroup(state, Modifier.padding(top = CLEAR_SPACE).width(groupWidth))
        FilmTiles(
            state,
            TILE_WIDTH.tvDp,
            Modifier
                .padding(top = TILES_TOP)
                .onGloballyPositioned { state.tilesBounds = Rect(it.positionInRoot(), it.size.toSize()) },
        )
    }
}

// The heading, then the description held to whole lines that fit above Resume.
@Composable
private fun HeadingAndDescription(state: FilmPageState, measure: Dp) {
    val line = with(LocalDensity.current) { OctaveType.body.fontSize.toPx() * OctaveType.body.lineHeight.value }
    SideEffect { state.lineHeight = line }
    Layout(
        contents = listOf({ FilmHeading(state, width = null) }, { LargeDescription(state, measure) }),
    ) { (heading, description), constraints ->
        val top = heading.map { it.measure(constraints.copy(minHeight = 0)) }
        val headingHeight = top.sumOf { it.height }
        val room = SAFE_HEIGHT.tvDp.roundToPx() - headingHeight - DESCRIPTION_TOP.roundToPx() -
            BELOW_DESCRIPTION.tvDp.roundToPx()
        val lines = floor(room / line).toInt().coerceAtLeast(1)
        val tallest = (lines * line).toInt() + CHEVRON_ROOM.roundToPx()
        val text = description.map { it.measure(Constraints(maxWidth = constraints.maxWidth, maxHeight = tallest)) }
        val gap = DESCRIPTION_TOP.roundToPx()
        val height = headingHeight + gap + text.sumOf { it.height }
        layout(constraints.maxWidth, height) {
            var y = 0
            top.forEach { it.place(0, y); y += it.height }
            y += gap
            text.forEach { it.place(0, y); y += it.height }
        }
    }
}

private val CHEVRON_ROOM = 44.tvDp

// The description as one block: where it doesn't all show, Up from Resume focuses it with the ring, Up and Down
// scroll it a line at a time, and a chevron says more follows.
@Composable
private fun LargeDescription(state: FilmPageState, measure: Dp) {
    val note = state.page.note ?: return
    var focused by remember { mutableStateOf(false) }
    val scroll = state.descriptionScroll
    Column(Modifier.drawnOnlyWhole()) {
        OctaveText(
            note,
            OctaveType.body,
            Modifier
                .weight(1f, fill = false)
                .width(measure)
                .focusRequester(state.description)
                .focusProperties { canFocus = scroll.maxValue > 0 }
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) state.focused(FilmSpot.Description)
                }
                .focusable()
                .focusRing(focused, OctaveColors.focusRing)
                .verticalScroll(scroll, enabled = false),
        )
        MoreBelow(shown = scroll.canScrollForward)
    }
}

// How far to scroll the one-column page so what has focus lies inside the safe area. The top of the page shows
// whenever focus is above the group's rows.
internal fun largeTextScroll(state: FilmPageState, spot: FilmSpot, scroll: ScrollState, insetY: Int): Int {
    val bounds = when (spot) {
        is FilmSpot.Row -> state.menus.choice(spot.kind).rowBounds
        is FilmSpot.Tile -> state.tilesBounds
        else -> return 0
    }
    return scroll.value + intoSafeArea(bounds, scroll.viewportSize, insetY)
}

private fun intoSafeArea(bounds: Rect, viewport: Int, insetY: Int): Int {
    val below = bounds.bottom - (viewport - insetY)
    if (below > 0) return below.toInt()
    val above = bounds.top - insetY
    if (above < 0) return above.toInt()
    return 0
}
