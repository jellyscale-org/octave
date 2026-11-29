package dev.octave.tv.home

import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import dev.octave.tv.showsWhole
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

// Compose's bring-into-view starts within these frames of a move.
private const val FRAMES_TO_START = 2

// Bring-into-view scrolls Home's rows, but after quick presses it can come to rest with the focused card cut off
// or gone: it drops a request for a card that still looks visible, and an older one wins. Only then, with the
// row at rest, does this scroll it. `focused` answers which card has focus, if one in this row has.
internal suspend fun LazyListState.holdAtRest(focused: () -> Int?) = coroutineScope {
    snapshotFlow { focused() to isScrollInProgress }.collectLatest { (card, isScrolling) ->
        if (card == null || isScrolling) return@collectLatest
        repeat(FRAMES_TO_START) { withFrameNanos {} }
        if (isScrollInProgress || showsWhole(card)) return@collectLatest
        // Apart from this collector: the scroll itself changes what it watches, and a key may take the scroll over.
        this@coroutineScope.launch { scrollToHold(card) }
    }
}

// How far, in pixels, as little as brings the whole card into the safe area, as bring-into-view would. A row's
// cards are one width. Null until the row has been laid out.
private fun LazyListState.distanceToHold(card: Int): Float? {
    val info = layoutInfo
    val width = info.visibleItemsInfo.firstOrNull()?.size ?: return null
    val stride = width + info.mainAxisItemSpacing
    val current = firstVisibleItemIndex * stride + firstVisibleItemScrollOffset
    val safeWidth = info.viewportEndOffset - info.afterContentPadding
    val target = current.coerceAtLeast(card * stride + width - safeWidth).coerceAtMost(card * stride)
    return (target - current).toFloat()
}

private suspend fun LazyListState.scrollToHold(card: Int) {
    animateScrollBy(distanceToHold(card) ?: return)
}

// At once, even with a scroll running: Compose looks for the card beside among the cards as last laid out.
internal fun LazyListState.holdNow(card: Int) {
    dispatchRawDelta(distanceToHold(card) ?: return)
}
