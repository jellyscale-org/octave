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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LocalPinnableContainer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.octave.tv.NoChasing
import dev.octave.tv.moveToItem
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.OctaveTokens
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

// What decides a row's picture size, read together so a step is judged on one measurement.
private data class Fit(val focused: Boolean, val room: Int, val height: Int, val measuredSteps: Int, val steps: Int)

// Above the default text size the plate grows, and the focused row's captions can pass the safe area under it. Its
// pictures then give way at once, a step at a time, and grow back a step at a time once the plate has settled and the
// larger size fits again, so they end at the largest that keeps the words on screen.
// shortcut: the row's pictures shrink, but the plate's picture never narrows (foundations' middle step), and words
// keep the card's width. Enough for the sample titles up to 129%; narrow the plate's picture if real titles need it.
@Composable
private fun ShrinkPicturesToFit(list: LazyListState, row: RowState, isFocusedRow: () -> Boolean) {
    val density = LocalDensity.current
    if (density.fontScale <= 1f) return
    val safeBottom = with(density) { Tokens.sysSpaceInsetY.tvDp.roundToPx() }
    // How much taller the row is one step larger, rounded up.
    val stepTaller = with(density) { (pictureHeight(pictureWidth(row.row.wide), row.row.wide) / 8).roundToPx() + 1 }
    val tokens = OctaveTokens
    val settle = (tokens.sysMotionDurationDwell + tokens.sysMotionDurationCrossfade).toLong()
    LaunchedEffect(list, row, stepTaller, settle) {
        snapshotFlow {
            val room = list.layoutInfo.viewportSize.height - safeBottom
            Fit(isFocusedRow(), room, row.height, row.heightSteps, row.shrinkSteps)
        }.collectLatest { fit ->
            // Judged only on a height measured since the last step.
            if (!fit.focused || fit.room <= 0 || fit.measuredSteps != fit.steps) return@collectLatest
            if (fit.height > fit.room) {
                if (fit.steps < MOST_SHRINK_STEPS) row.shrinkSteps = fit.steps + 1
                return@collectLatest
            }
            if (fit.steps == 0 || fit.height + stepTaller > fit.room) return@collectLatest
            // A plate still changing can be taller for a moment: grow only once nothing has moved for a while.
            delay(settle)
            row.shrinkSteps = fit.steps - 1
        }
    }
}

@Composable
internal fun HomeScreen(home: HomeState, onOpen: (id: String, name: String) -> Unit, onRetry: () -> Unit = {}) {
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
            HomeRows(home, large, listHeight = maxHeight, onOpen, onRetry)
        }
    }
}

// The column scrolls a whole row at a time, to the focused one.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeRows(
    home: HomeState,
    large: Boolean,
    listHeight: Dp,
    onOpen: (id: String, name: String) -> Unit,
    onRetry: () -> Unit,
) {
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
                val problem = rowState.row.problem
                if (problem != null) {
                    FailedRow(rowState, problem, onFocus = { home.showRow(rowIndex) }, onRetry, size)
                    return@itemsIndexed
                }
                if (!large) {
                    ShrinkPicturesToFit(home.list, rowState) { home.topRow == rowIndex }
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
                        onOpen = onOpen,
                        modifier = Modifier.onSizeChanged { rowState.measured(it.height) },
                    )
                }
            }
        }
    }
}
