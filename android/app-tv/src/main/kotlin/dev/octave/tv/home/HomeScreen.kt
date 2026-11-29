package dev.octave.tv.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens

// The column never scrolls to chase focus: it scrolls a whole row at a time, to the focused one.
@OptIn(ExperimentalFoundationApi::class)
private object NoChasing : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float) = 0f
}

// Down from the top bar goes to the first row even before the scroll back to it has been drawn, so that row
// is never let go.
@Composable
private fun KeepComposed() {
    val container = LocalPinnableContainer.current
    DisposableEffect(container) {
        val pin = container?.pin()
        onDispose { pin?.release() }
    }
}

// Above the default text size the plate grows, and a row's captions can pass the safe area under it. Its
// pictures then give way, and keep the smaller size, so the row never jumps back and forth.
// shortcut: only the first of foundations' steps (pictures to three quarters; words keep the card's width). It
// is enough for the sample titles up to 129%; narrow the plate's picture next if real titles need more.
@Composable
private fun ShrinkPicturesToFit(list: LazyListState, row: RowState) {
    if (LocalDensity.current.fontScale <= 1f) return
    val safeBottom = with(LocalDensity.current) { Tokens.sysSpaceInsetY.tvDp.roundToPx() }
    LaunchedEffect(list, row) {
        snapshotFlow {
            val room = list.layoutInfo.viewportSize.height - safeBottom
            room > 0 && row.height > room
        }.collect { overflows -> if (overflows) row.smallPictures = true }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HomeScreen(home: HomeState) {
    val large = isLargeText()
    val rowScrollSpec = LocalBringIntoViewSpec.current

    // Opening focus: Continue watching's first card.
    LaunchedEffect(home) { home.focusTopRow() }
    LaunchedEffect(home, home.topRow) { home.list.animateScrollToItem(home.topRow) }

    Column(Modifier.fillMaxSize()) {
        // At large text the plate gives way: each card is the plate for its title.
        if (!large) {
            Plate(home.focused)
        }
        CompositionLocalProvider(LocalBringIntoViewSpec provides NoChasing) {
            LazyColumn(
                state = home.list,
                modifier = Modifier.weight(1f).padding(top = Tokens.sysSpaceM.tvDp),
                verticalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
            ) {
                itemsIndexed(home.rows) { rowIndex, rowState ->
                    // The last row needs the height below it to sit under the plate.
                    val isLast = rowIndex == home.rows.lastIndex
                    val size = if (isLast) Modifier.fillParentMaxHeight() else Modifier
                    val captioned = remember(home) { { rowIndex <= home.topRow } }
                    if (rowIndex == 0) {
                        KeepComposed()
                    }
                    if (!large) {
                        ShrinkPicturesToFit(home.list, rowState)
                    }
                    CompositionLocalProvider(LocalBringIntoViewSpec provides rowScrollSpec) {
                        // The box is stretched for the last row; the row inside it keeps its own height.
                        Box(size) {
                            HomeRow(
                                state = rowState,
                                large = large,
                                captioned = captioned,
                                onFocus = { home.showRow(rowIndex) },
                                onFocusCard = { home.focused = rowState.row.cards[it] },
                                modifier = Modifier.onSizeChanged { rowState.height = it.height },
                            )
                        }
                    }
                }
            }
        }
    }
}
