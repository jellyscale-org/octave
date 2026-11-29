package dev.octave.tv.home

import androidx.compose.foundation.lazy.LazyListState

// A row scrolls only as far as keeps the focused card inside the safe area, so the next card peeks past it. The
// row does this itself, from where it is heading, drawn or not: Compose's own bring-into-view drops a request
// for a card that still looks visible, and lets the one before it scroll that card away.
// Offsets are pixels from the safe area's start. A row's cards are all one width.
internal data class CardScroll(val index: Int, val offset: Int, val isOnScreen: Boolean)

// Null until the row has been laid out.
internal fun LazyListState.scrollToHold(card: Int): CardScroll? {
    val info = layoutInfo
    val width = info.visibleItemsInfo.firstOrNull()?.size ?: return null
    val stride = width + info.mainAxisItemSpacing
    val heading = firstVisibleItemIndex * stride + firstVisibleItemScrollOffset
    val safeWidth = info.viewportEndOffset - info.afterContentPadding
    // As little as shows the card's end, but never past its start.
    val target = heading.coerceAtLeast(card * stride + width - safeWidth).coerceAtMost(card * stride)
    val start = card * stride - heading
    val isOnScreen = start < info.viewportEndOffset && start + width > info.viewportStartOffset
    return CardScroll(target / stride, target % stride, isOnScreen)
}
