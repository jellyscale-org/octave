package dev.octave.tv.grid

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import dev.octave.tv.NoChasing
import dev.octave.tv.moveToItem
import dev.octave.tv.sample.SampleTitle
import dev.octave.tv.sharedWords
import dev.octave.tv.showsWhole
import dev.octave.tv.ui.theme.OctaveTokens
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.isReducedMotion
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.delay
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR

private const val LARGE_TEXT_COLUMNS = 2
private const val GRID_READ_AFTER_LETTERS = 2f

// The letters sit this far from the screen's edge, and the grid's controls end this far before them.
private val INDEX_END = 104.tvDp
private val INDEX_GAP = 32.tvDp

// The heading sits a little below the top bar's gap, level with the buttons beside it.
private val HEADING_TOP = 12.tvDp

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun GridScreen(grid: GridState, onOpen: (id: String, name: String) -> Unit) {
    val large = isLargeText()
    val reducedMotion = isReducedMotion()
    val columns = if (large) LARGE_TEXT_COLUMNS else Tokens.sysLayoutColumns
    // Read inside the list's content, so that a list laid out at once after a filter has its new titles.
    val rows by remember(grid, columns) { derivedStateOf { grid.shown.chunked(columns) } }
    // At large text the controls are the list's first item, so that they can scroll away.
    val controlItems = if (large) 1 else 0

    // The item at the top of the list while a row has focus. The first row keeps the controls above it.
    fun topItem(row: Int): Int {
        if (row == 0) return 0
        return row + controlItems
    }

    val list = remember(grid, columns) { LazyListState(topItem(grid.place / columns)) }
    val scope = rememberCoroutineScope()
    val scroller = remember(list) { RowScroller(list, scope, ::topItem) }
    val mover = remember(scroller, columns, large, reducedMotion) {
        ScreenMover(scroller, columns, large, reducedMotion, ::topItem)
    }
    SideEffect { grid.mover = mover }

    LaunchedEffect(grid) { grid.focusPlace() }
    LaunchedEffect(scroller, scroller.moves) {
        val focusedRow = grid.place / columns
        scroller.follow(focusedRow, reducedMotion, this)
        // A first row too tall to fit under the controls takes their place.
        if (large && focusedRow == 0 && !list.showsWhole(controlItems)) {
            list.moveToItem(controlItems, reducedMotion)
        }
    }
    // The clock moves on a minute at a time; with a time to finish by chosen, titles that no longer fit go.
    LaunchedEffect(grid) {
        while (true) {
            val before = grid.shown
            grid.tonight.tick()
            if (grid.shown != before) grid.keepPlace(before)
            delay(MINUTE_MILLIS - TonightClock.now() % MINUTE_MILLIS)
        }
    }

    // The plate follows focus once it has rested: a held key passes titles without changing it.
    val focused = grid.shown.getOrNull(grid.place)
    val tokens = OctaveTokens
    LaunchedEffect(focused) {
        val showing = focused ?: return@LaunchedEffect
        if (showing.id == grid.resting?.id) return@LaunchedEffect
        delay(tokens.sysMotionDurationDwell.toLong())
        grid.restOn(showing)
    }
    // The plate is shown at the default text size while focus is in the grid; the controls take its place above it.
    val plated = LocalDensity.current.fontScale <= 1f
    val plateShown = plated && grid.shown.isNotEmpty() && !grid.atControls

    val label = stringResource(grid.collection.heading)
    Row(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).padding(end = INDEX_GAP)) {
            if (plated) {
                GridHeader(grid, plateShown)
            } else if (!large) {
                GridHeading(grid, Modifier.padding(start = Tokens.sysSpaceInsetX.tvDp, top = HEADING_TOP))
                QuickFilters(grid, Modifier.padding(start = Tokens.sysSpaceInsetX.tvDp, top = Tokens.sysSpaceM.tvDp))
                Spacer(Modifier.padding(top = Tokens.sysSpaceL.tvDp - Tokens.sysSpaceM.tvDp))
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
                            // Read after the letters: a grid that keeps loading would leave them out of reach.
                            traversalIndex = GRID_READ_AFTER_LETTERS
                        },
                    contentPadding = PaddingValues(bottom = Tokens.sysSpaceInsetY.tvDp),
                ) {
                    if (large) {
                        item { LargeTextControls(grid) }
                    }
                    gridRows(grid, { rows }, columns, list, controlItems, scroller, onOpen)
                    // Room for the last row to scroll up to where every focused row sits.
                    item { Spacer(Modifier.fillParentMaxHeight()) }
                }
            }
        }
        LetterIndex(grid, Modifier.indexPlacement(large, LocalDensity.current.fontScale > 1f, plated))
    }
}

// The plate above the grid, or the controls while one of them has focus. The controls stay composed, unseen, so that
// Up from the grid reaches one in the same step; a screen reader reads them once they show.
@Composable
private fun GridHeader(grid: GridState, plateShown: Boolean) {
    Box(Modifier.height(PLATE_HEIGHT)) {
        if (plateShown) grid.resting?.let { GridPlate(grid, it) }
        val hidden = if (plateShown) {
            Modifier.graphicsLayer { alpha = 0f }.clearAndSetSemantics {}
        } else {
            Modifier
        }
        Column(hidden) {
            GridHeading(grid, Modifier.padding(start = Tokens.sysSpaceInsetX.tvDp, top = HEADING_TOP))
            QuickFilters(grid, Modifier.padding(start = Tokens.sysSpaceInsetX.tvDp, top = Tokens.sysSpaceM.tvDp))
        }
    }
}

// Below large text the letters start level with the quick filters, or above the default size with the heading, and
// end at the safe area's foot; beside the plate they start with its words (LP4). At large text they sit beside the
// grid from its top.
private fun Modifier.indexPlacement(large: Boolean, aboveDefault: Boolean, plated: Boolean): Modifier {
    if (large) return padding(end = Tokens.sysSpaceInsetX.tvDp, top = HEADING_TOP)
    val bottom = padding(end = INDEX_END, bottom = Tokens.sysSpaceInsetY.tvDp)
    if (plated) return bottom
    if (aboveDefault) return bottom.padding(top = HEADING_TOP)
    return bottom.padding(top = HEADING_TOP + Tokens.sysSizeControl.tvDp + Tokens.sysSpaceM.tvDp)
}

// At large text: the heading and Sort, then the quick filters, which scroll away.
@Composable
private fun LargeTextControls(grid: GridState) {
    Column(
        Modifier.padding(start = Tokens.sysSpaceInsetX.tvDp, top = HEADING_TOP),
        verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
    ) {
        GridHeading(grid)
        QuickFilters(grid)
    }
}

private fun LazyListScope.gridRows(
    grid: GridState,
    rows: () -> List<List<SampleTitle>>,
    columns: Int,
    list: LazyListState,
    controlItems: Int,
    scroller: RowScroller,
    onOpen: (id: String, name: String) -> Unit,
) {
    val shown = rows()
    if (shown.isEmpty()) {
        item { NothingMatches(grid) }
        return
    }
    // Each row is known by its titles, so that a row changed by a filter or an order is a new item, composed with its
    // titles as soon as the list lays out, and its cards can take focus in the same step.
    itemsIndexed(shown, key = { _, titles -> titles.joinToString("\n") { it.id } }) { rowIndex, titles ->
        // A row that peeks past the safe area shows its pictures only.
        // shortcut: a large-text row taller than the safe area would show no words at all. No title comes near
        // that; scroll such a row by lines when real titles can.
        val whole by remember(list) { derivedStateOf { list.showsWhole(rowIndex + controlItems) } }
        GridRow(
            grid = grid,
            titles = titles,
            rowIndex = rowIndex,
            columns = columns,
            showWords = { whole },
            // Told before the grid's place moves to this row.
            onFocusRow = {
                val rowAtTop = (list.firstVisibleItemIndex - controlItems).coerceAtLeast(0)
                scroller.move(from = grid.place / columns, to = rowIndex, rowAtTop = rowAtTop)
            },
            onOpen = onOpen,
        )
    }
}

// A filter that finds nothing says so; All, the way back to everything, has focus.
@Composable
private fun NothingMatches(grid: GridState) {
    OctaveText(
        sharedWords(SharedR.string.empty_filtered, "kind" to grid.collection.kind),
        OctaveType.lead,
        Modifier.padding(start = Tokens.sysSpaceInsetX.tvDp, top = Tokens.sysSpaceM.tvDp),
    )
}

private fun KeyEvent.isVerticalPress(): Boolean = isPress(Key.DirectionUp) || isPress(Key.DirectionDown)

private fun KeyEvent.isPress(pressed: Key): Boolean = type == KeyEventType.KeyDown && key == pressed

@Composable
private fun GridRow(
    grid: GridState,
    titles: List<SampleTitle>,
    rowIndex: Int,
    columns: Int,
    showWords: () -> Boolean,
    onFocusRow: () -> Unit,
    onOpen: (id: String, name: String) -> Unit,
) {
    val large = columns == LARGE_TEXT_COLUMNS
    Row(
        Modifier
            // Every row is one full-width group. So a short last row is still the one below a card far to the
            // right, and Left and Right stop at a row's ends: no other row lies to either side.
            .fillMaxWidth()
            .padding(start = Tokens.sysSpaceInsetX.tvDp)
            .padding(top = Tokens.sysSpaceM.tvDp)
            .focusGroup(),
        horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceGutter.tvDp),
    ) {
        titles.forEachIndexed { column, title ->
            // A card keeps its node, and so its focus, as titles move along the row.
            key(title.id) {
                GridCard(grid, title, rowIndex, column, titles.lastIndex, columns, showWords, onFocusRow) {
                    onOpen(title.id, title.title)
                }
            }
        }
        // At large text a lone last card keeps to its half of the row.
        if (large) {
            repeat(columns - titles.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun RowScope.GridCard(
    grid: GridState,
    title: SampleTitle,
    rowIndex: Int,
    column: Int,
    lastColumn: Int,
    columns: Int,
    showWords: () -> Boolean,
    onFocusRow: () -> Unit,
    onSelect: () -> Unit,
) {
    val index = rowIndex * columns + column
    val modifier = Modifier
        .focusRequester(grid.cards.getValue(title.id))
        .onPreviewKeyEvent {
            // Up from the first row reaches the quick filters, brought into view first.
            if (rowIndex != 0 || !it.isPress(Key.DirectionUp)) return@onPreviewKeyEvent false
            grid.focusFilters()
            true
        }
        .focusProperties {
            // Right from the last card of a row, even a short last row's, reaches the letters.
            if (column == 0) left = FocusRequester.Cancel
            if (column == lastColumn) right = grid.indexEntry() ?: FocusRequester.Cancel
        }
        .onFocusChanged {
            if (!it.isFocused) return@onFocusChanged
            onFocusRow()
            grid.focusedCard(index)
        }
        .semantics { collectionItemInfo = CollectionItemInfo(rowIndex, 1, column, 1) }
    if (columns == LARGE_TEXT_COLUMNS) {
        LargePosterCard(title, grid.tonight, showWords, onSelect, modifier.weight(1f))
    } else {
        PosterCard(title, grid.tonight, showWords, onSelect, modifier)
    }
}

// How the screen brings rows into view for the grid's state.
private class ScreenMover(
    private val scroller: RowScroller,
    private val columns: Int,
    private val large: Boolean,
    private val reducedMotion: Boolean,
    private val topItem: (row: Int) -> Int,
) : GridMover {
    override fun showTitle(index: Int) {
        val row = index / columns
        scroller.jumpTo(topItem(row))
        // At large text a first row too tall to fit under the controls takes their place.
        if (large && row == 0 && !scroller.list.showsWhole(1)) scroller.jumpTo(1)
    }

    override fun previewTitle(index: Int) = scroller.glideTo(topItem(index / columns), reducedMotion)

    override fun showControls() {
        if (large) scroller.jumpTo(0)
    }
}
