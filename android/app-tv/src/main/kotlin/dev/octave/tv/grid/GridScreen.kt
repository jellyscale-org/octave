package dev.octave.tv.grid

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.octave.tv.NoChasing
import dev.octave.tv.moveToItem
import dev.octave.tv.sample.SampleTitle
import dev.octave.tv.sharedWords
import dev.octave.tv.showsWhole
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.isReducedMotion
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens

private const val LARGE_TEXT_COLUMNS = 2

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun GridScreen(grid: GridState) {
    val large = isLargeText()
    val reducedMotion = isReducedMotion()
    val columns = if (large) LARGE_TEXT_COLUMNS else Tokens.sysLayoutColumns
    val rows = remember(grid, columns) { grid.collection.titles.chunked(columns) }
    // At large text the heading is the list's first item, so that it can scroll away.
    val headingItems = if (large) 1 else 0

    // The item at the top of the list while a row has focus. The first row keeps the heading above it.
    fun topItem(row: Int): Int {
        if (row == 0) return 0
        return row + headingItems
    }

    val list = remember(grid, columns) { LazyListState(topItem(grid.place / columns)) }
    val scope = rememberCoroutineScope()
    val scroller = remember(list) { RowScroller(list, scope, ::topItem) }
    val label = stringResource(grid.collection.heading)

    LaunchedEffect(grid) { grid.focusPlace() }
    LaunchedEffect(scroller, scroller.moves) {
        val focusedRow = grid.place / columns
        scroller.follow(focusedRow, reducedMotion, this)
        // A first row too tall to fit under the heading takes the heading's place.
        if (large && focusedRow == 0 && !list.showsWhole(headingItems)) {
            list.moveToItem(headingItems, reducedMotion)
        }
    }

    Column(Modifier.fillMaxSize()) {
        if (!large) {
            GridHeading(grid.collection)
        }
        CompositionLocalProvider(LocalBringIntoViewSpec provides NoChasing) {
            LazyColumn(
                state = list,
                modifier = Modifier
                    .weight(1f)
                    .onPreviewKeyEvent {
                        if (it.isVerticalPress()) scroller.catchUp()
                        false
                    }
                    .semantics {
                        contentDescription = label
                        collectionInfo = CollectionInfo(rows.size, columns)
                    },
                contentPadding = PaddingValues(bottom = Tokens.sysSpaceInsetY.tvDp),
            ) {
                if (large) {
                    item { GridHeading(grid.collection) }
                }
                itemsIndexed(rows) { rowIndex, titles ->
                    // A row that peeks past the safe area shows its pictures only.
                    // shortcut: a large-text row taller than the safe area would show no words at all. No title
                    // comes near that; scroll such a row by lines when real titles can.
                    val whole by remember(list) { derivedStateOf { list.showsWhole(rowIndex + headingItems) } }
                    GridRow(
                        grid = grid,
                        titles = titles,
                        rowIndex = rowIndex,
                        columns = columns,
                        showWords = { whole },
                        // Told before the grid's place moves to this row.
                        onFocusRow = {
                            val rowAtTop = (list.firstVisibleItemIndex - headingItems).coerceAtLeast(0)
                            scroller.move(from = grid.place / columns, to = rowIndex, rowAtTop = rowAtTop)
                        },
                    )
                }
                // Room for the last row to scroll up to where every focused row sits.
                item { Spacer(Modifier.fillParentMaxHeight()) }
            }
        }
    }
}

private fun KeyEvent.isVerticalPress(): Boolean =
    type == KeyEventType.KeyDown && (key == Key.DirectionUp || key == Key.DirectionDown)

@Composable
private fun GridHeading(collection: Collection) {
    Row(
        Modifier.padding(horizontal = Tokens.sysSpaceInsetX.tvDp),
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
    ) {
        OctaveText(
            stringResource(collection.heading),
            OctaveType.heading,
            Modifier.alignByBaseline().semantics { heading() },
        )
        OctaveText(
            sharedWords(collection.countWords, "count" to collection.titles.size),
            OctaveType.meta,
            Modifier.alignByBaseline(),
            OctaveColors.textSecondary,
        )
    }
}

@Composable
private fun GridRow(
    grid: GridState,
    titles: List<SampleTitle>,
    rowIndex: Int,
    columns: Int,
    showWords: () -> Boolean,
    onFocusRow: () -> Unit,
) {
    val large = columns == LARGE_TEXT_COLUMNS
    Row(
        Modifier
            // Every row is one full-width group. So a short last row is still the one below a card far to the
            // right, and Left and Right stop at a row's ends: no other row lies to either side.
            .fillMaxWidth()
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp)
            .padding(top = Tokens.sysSpaceM.tvDp)
            .focusGroup(),
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceGutter.tvDp),
    ) {
        titles.forEachIndexed { column, title ->
            val index = rowIndex * columns + column
            val modifier = Modifier
                .focusRequester(grid.cards[index])
                .onFocusChanged {
                    if (!it.isFocused) return@onFocusChanged
                    onFocusRow()
                    grid.place = index
                }
                .semantics { collectionItemInfo = CollectionItemInfo(rowIndex, 1, column, 1) }
            if (large) {
                LargePosterCard(title, showWords, modifier.weight(1f))
            } else {
                PosterCard(title, showWords, modifier)
            }
        }
        // At large text a lone last card keeps to its half of the row.
        if (large) {
            repeat(columns - titles.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}
