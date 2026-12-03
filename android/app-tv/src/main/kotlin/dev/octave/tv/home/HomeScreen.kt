package dev.octave.tv.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.octave.tv.NoChasing
import dev.octave.tv.moveToItem
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.isReducedMotion
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens

// Keeps the lazy list's item this is in composed while it is off screen, so that focus can still be asked for in it.
@Composable
internal fun KeepComposed() {
    val container = LocalPinnableContainer.current
    DisposableEffect(container) {
        val pin = container?.pin()
        onDispose { pin?.release() }
    }
}

// Above the default text size the plate grows, and a row's captions can pass the safe area under it. Its
// pictures then give way a step at a time, and keep the smaller size, so the row never jumps back and forth.
// shortcut: the row's pictures shrink, but the plate's picture never narrows (foundations' middle step), and words
// keep the card's width. Enough for the sample titles up to 129%; narrow the plate's picture if real titles need it.
@Composable
private fun ShrinkPicturesToFit(list: LazyListState, row: RowState) {
    if (LocalDensity.current.fontScale <= 1f) return
    val safeBottom = with(LocalDensity.current) { Tokens.sysSpaceInsetY.tvDp.roundToPx() }
    LaunchedEffect(list, row) {
        // Read again after each step, which changes the row's height.
        snapshotFlow {
            val room = list.layoutInfo.viewportSize.height - safeBottom
            (room > 0 && row.height > room) to row.shrinkSteps
        }.collect { (overflows, steps) -> if (overflows && steps < MOST_SHRINK_STEPS) row.shrinkSteps = steps + 1 }
    }
}

@Composable
internal fun HomeScreen(home: HomeState) {
    val large = isLargeText()
    val reducedMotion = isReducedMotion()

    // Opening focus: Continue watching's first card.
    LaunchedEffect(home) { home.focusTopRow() }
    LaunchedEffect(home, home.rowMoves) { home.list.moveToItem(home.topRow, reducedMotion) }
    // Above the default text size the plate takes its words' height, which moves the top of the rows: the row under
    // the plate is put back there at once, wherever a scroll under way was heading.
    LaunchedEffect(home) {
        snapshotFlow { home.list.layoutInfo.viewportSize.height }
            .collect { height -> if (height > 0) home.list.scrollToItem(home.topRow) }
    }

    Column(Modifier.fillMaxSize()) {
        // At large text the plate gives way: each card is the plate for its title.
        if (!large) {
            Plate(home.focused)
        }
        val rowsTop = if (large) 0.dp else Tokens.sysSpaceL.tvDp
        BoxWithConstraints(Modifier.weight(1f).padding(top = rowsTop)) {
            HomeRows(home, large, listHeight = maxHeight)
        }
    }
}

// The column scrolls a whole row at a time, to the focused one.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeRows(home: HomeState, large: Boolean, listHeight: Dp) {
    CompositionLocalProvider(LocalBringIntoViewSpec provides NoChasing) {
        LazyColumn(
            state = home.list,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
        ) {
            itemsIndexed(home.rows) { rowIndex, rowState ->
                // The last row needs the height below it to sit under the plate.
                val isLast = rowIndex == home.rows.lastIndex
                val size = if (isLast) Modifier.fillParentMaxHeight() else Modifier
                val captioned = remember(home) { { rowIndex <= home.topRow } }
                // Down from the top bar goes to the first row even before the scroll back to it is drawn.
                if (rowIndex == 0) {
                    KeepComposed()
                }
                if (!large) {
                    ShrinkPicturesToFit(home.list, rowState)
                }
                // The box is stretched for the last row; the row inside it keeps its own height.
                Box(size) {
                    HomeRow(
                        state = rowState,
                        large = large,
                        captioned = captioned,
                        listHeight = listHeight,
                        onFocus = { home.showRow(rowIndex) },
                        onFocusCard = { home.focused = rowState.row.cards[it] },
                        modifier = Modifier.onSizeChanged { rowState.height = it.height },
                    )
                }
            }
        }
    }
}
