package dev.octave.tv.title

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.focusRing
import dev.octave.tv.ui.theme.tvDp
import kotlin.math.floor
import dev.octave.design.OctaveTokensTvDark as Tokens

// The description's measure: about 50 characters a line at 130% and at 200%. The choice rows are narrower, leaving
// room at their right for a choice's menu.
private const val MEASURE = 1100
private const val LARGEST_MEASURE = 1360
private const val ROWS_WIDTH = 900
private const val LARGEST_ROWS_WIDTH = 1100
private const val LARGEST_TEXT = 2f

private val DESCRIPTION_TOP = 24.tvDp
private val CLEAR_SPACE = 72.tvDp
private val BEFORE_ROWS = 36.tvDp
private val BEFORE_EXTRAS = 56.tvDp
private val CHEVRON_ROOM = 44.tvDp

// The screen less its safe area's top and foot, in canvas pixels.
private const val SAFE_HEIGHT = 1080 - 2 * 54

// Below the description: the chevron where more follows and the clear space, then Resume, grown with the text, and
// room for its focus ring.
private const val BELOW_DESCRIPTION = 44 + 72
private const val RING_ROOM = 16

// From 130%: one column, the picture giving way. The title, the fact line and as many whole lines of the description
// as leave Resume on the first screen; the actions; the choice rows; the people and facts. It scrolls by as little as
// keeps what has focus whole, and shows only whole items.
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun FilmLargePage(state: FilmPageState) {
    val largest = LocalDensity.current.fontScale >= LARGEST_TEXT
    val measure = (if (largest) LARGEST_MEASURE else MEASURE).tvDp
    val rowsWidth = (if (largest) LARGEST_ROWS_WIDTH else ROWS_WIDTH).tvDp
    val shown = remember { ShownArea() }
    val insetY = with(LocalDensity.current) { Tokens.sysSpaceInsetY.tvDp.roundToPx() }
    CompositionLocalProvider(
        LocalBringIntoViewSpec provides rememberRingInView(Tokens.sysSpaceInsetY.tvDp),
        LocalShownArea provides shown,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .clippedToTheSafeArea()
                .showsItemsIn(shown, inset = insetY)
                .verticalScroll(rememberScrollState(), enabled = false)
                .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp),
        ) {
            HeadingAndDescription(state, measure)
            FilmActions(state, fill = false, Modifier.padding(top = CLEAR_SPACE))
            ChoiceRows(state.menus, state.source, Modifier.width(rowsWidth).padding(top = BEFORE_ROWS)) {
                state.focused(FilmSpot.Row(it))
            }
            ExtrasBlock(state, Modifier.padding(top = BEFORE_EXTRAS).width(measure))
        }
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
            (BELOW_DESCRIPTION + playButtonHeight(fontScale) + RING_ROOM).tvDp.roundToPx()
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

// The description as one block: where it doesn't all show, Up from Resume focuses it with the ring, Up and Down
// scroll it a line at a time, and a chevron says more follows. Select opens About, as More does beside the picture.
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
                .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = state::openAbout)
                .focusRing(focused, OctaveColors.focusRing)
                .verticalScroll(scroll, enabled = false),
        )
        MoreBelow(shown = scroll.canScrollForward)
    }
}

// The people and facts after the rows, as one reading block at the column's measure: Down from the last row reaches
// it, and Select opens About with everyone, so nothing is lost at large text.
@Composable
private fun ExtrasBlock(state: FilmPageState, modifier: Modifier) {
    val people = state.page.extras?.people.orEmpty().take(PEOPLE_SHOWN)
    val facts = extrasFacts(state)
    if (people.isEmpty() && facts.isEmpty()) return
    var focused by remember { mutableStateOf(false) }
    val spoken = (people.map { spokenPerson(it) } + facts.map { "${it.name}, ${it.value}" }).joinToString(". ")
    Column(
        modifier
            .drawnOnlyWhole()
            .focusRequester(state.extras)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) state.focused(FilmSpot.Extras)
            }
            .clickable(interactionSource = null, indication = null, role = Role.Button, onClick = state::openAbout)
            .clearAndSetSemantics { contentDescription = spoken }
            .focusRing(focused, OctaveColors.focusRing),
    ) {
        FilmExtras(state)
    }
}
