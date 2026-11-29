package dev.octave.tv

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.lazy.LazyListState

// For a list of rows that never scrolls to chase focus: the screen scrolls it a whole row at a time.
@OptIn(ExperimentalFoundationApi::class)
internal object NoChasing : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float) = 0f
}

// Whether the item lies wholly inside the safe area, where its words are never cut.
internal fun LazyListState.showsWhole(index: Int): Boolean {
    val info = layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return false
    return item.offset >= 0 && item.offset + item.size <= info.viewportEndOffset - info.afterContentPadding
}
