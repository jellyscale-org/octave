package dev.octave.tv.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR
import dev.octave.tv.sharedWords
import dev.octave.tv.showsWhole
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.tvDp

// A row scrolls only as far as keeps the focused card inside the safe area, so the next card peeks past it.
@OptIn(ExperimentalFoundationApi::class)
private class SafeAreaScroll(private val inset: Float) : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val pastStart = offset - inset
        if (pastStart < 0) return pastStart
        val pastEnd = offset + size - (containerSize - inset)
        return pastEnd.coerceIn(0f, pastStart)
    }
}

// Whether the screen's far edge (the right, or the left right to left) cuts an item that starts in the safe area.
private fun LazyListState.cutByFarEdge(index: Int): Boolean {
    val info = layoutInfo
    val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return false
    return item.offset >= 0 && item.offset + item.size > info.viewportEndOffset
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LazyItemScope.HomeRow(
    state: RowState,
    large: Boolean,
    // Rows below the one under the plate show their pictures only.
    captioned: () -> Boolean,
    onFocus: () -> Unit,
    onFocusCard: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val heading = stringResource(state.row.heading)
    val cards = state.row.cards
    val inset = Tokens.sysSpaceInsetX.tvDp
    val rowScroll = SafeAreaScroll(with(LocalDensity.current) { inset.toPx() })
    Column(modifier.fillMaxWidth().onFocusChanged { if (it.hasFocus) onFocus() }) {
        Row(
            Modifier.padding(horizontal = inset),
            horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceM.tvDp),
        ) {
            OctaveText(heading, OctaveType.subheading, Modifier.alignByBaseline().semantics { heading() })
            val count = if (large) {
                sharedWords(SharedR.string.home_card_position, "position" to state.place + 1, "count" to cards.size)
            } else {
                cards.size.toString()
            }
            OctaveText(count, OctaveType.meta, Modifier.alignByBaseline(), OctaveColors.textSecondary)
        }
        CompositionLocalProvider(LocalBringIntoViewSpec provides rowScroll) {
            LazyRow(
                state = state.scroll,
                // Full width, so that a short row is still the one below a card far to the right.
                modifier = Modifier
                    .fillMaxWidth()
                    .focusProperties {
                        // A row is entered at the card it last had, drawn since then or not.
                        onEnter = { state.focusPlace() }
                        // Left and Right stop at the row's ends, never jumping to another row.
                        onExit = {
                            val sideways = requestedFocusDirection == FocusDirection.Left ||
                                requestedFocusDirection == FocusDirection.Right
                            if (sideways) cancelFocusChange()
                        }
                    }
                    .focusGroup()
                    .semantics { contentDescription = heading },
                contentPadding = PaddingValues(
                    start = inset,
                    end = inset,
                    top = Tokens.sysSpaceS.tvDp,
                ),
                horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceGutter.tvDp),
            ) {
                itemsIndexed(cards) { index, card ->
                    // Keyed by the row's state: choosing Home again brings a new one to the same item.
                    val whole by remember(state) { derivedStateOf { state.scroll.showsWhole(index) } }
                    val cut by remember(state) { derivedStateOf { state.scroll.cutByFarEdge(index) } }
                    val showWords = { captioned() && whole }
                    // Below large text, the far edge may cut a caption in the row under the plate.
                    val showCaption = { captioned() && (whole || cut) }
                    val cardModifier = Modifier
                        .focusRequester(state.cards[index])
                        .onFocusChanged {
                            if (!it.isFocused) return@onFocusChanged
                            state.place = index
                            onFocusCard(index)
                        }
                    if (large) {
                        LargeHomeCard(card, state.row.wide, showWords, cardModifier.fillParentMaxWidth())
                    } else {
                        HomeCard(card, state.row.wide, state.smallPictures, showCaption, showWords, cardModifier)
                    }
                }
            }
        }
    }
}
