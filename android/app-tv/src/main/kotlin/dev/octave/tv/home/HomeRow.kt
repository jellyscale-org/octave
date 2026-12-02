package dev.octave.tv.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.focusGroup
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import dev.octave.design.OctaveTokensTvDark as Tokens
import dev.octave.design.R as SharedR
import dev.octave.tv.NoChasing
import dev.octave.tv.sharedWords
import dev.octave.tv.showsWhole
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.isReducedMotion
import dev.octave.tv.ui.theme.tvDp

private fun KeyEvent.isSidewaysPress(): Boolean =
    type == KeyEventType.KeyDown && (key == Key.DirectionLeft || key == Key.DirectionRight)

// Whether an item on screen starts inside the safe area, however far into the far margin or past the far edge
// (the right, or the left right to left) it reaches.
private fun LazyListState.startsInSafeArea(index: Int): Boolean {
    val item = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return false
    return item.offset >= 0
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
    val scope = rememberCoroutineScope()
    // The picture at a card's start carries its ring.
    val picture = if (large) {
        Tokens.sysLargeTextPlateWidth.tvDp
    } else {
        shownPictureWidth(state.row.wide, state.smallPictures)
    }
    val (leastInView, pictureWidth) = with(LocalDensity.current) { ringReach.toPx() to picture.toPx() }
    val reducedMotion by rememberUpdatedState(isReducedMotion())
    val follower = remember(state, scope, leastInView, pictureWidth) {
        FocusFollower(state.scroll, scope, leastInView, pictureWidth) { reducedMotion }
    }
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
        // The follower scrolls the row, not Compose's own bring-into-view.
        CompositionLocalProvider(LocalBringIntoViewSpec provides NoChasing) {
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
                    .onPreviewKeyEvent {
                        if (it.isSidewaysPress()) follower.catchUp(state.place)
                        false
                    }
                    .semantics { contentDescription = heading },
                contentPadding = PaddingValues(
                    start = inset,
                    end = inset,
                    top = Tokens.sysSpaceS.tvDp,
                ),
                horizontalArrangement = Arrangement.spacedBy(Tokens.sysSpaceGutter.tvDp),
            ) {
                itemsIndexed(cards) { index, card ->
                    // Up or Down can come back to the row's place before the row has scrolled to it.
                    if (index == state.place) KeepComposed()
                    // Keyed by the row's state: choosing Home again brings a new one to the same item.
                    val whole by remember(state) { derivedStateOf { state.scroll.showsWhole(index) } }
                    val started by remember(state) { derivedStateOf { state.scroll.startsInSafeArea(index) } }
                    val showWords = { captioned() && whole }
                    // Below large text, a caption in the row under the plate may reach into the far margin or be cut
                    // by the far edge, so it stays shown as the row moves under it.
                    val showCaption = { captioned() && started }
                    val cardModifier = Modifier
                        .focusRequester(state.cards[index])
                        .onFocusChanged {
                            if (!it.isFocused) return@onFocusChanged
                            state.place = index
                            follower.follow(index)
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
