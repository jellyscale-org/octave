package dev.octave.tv.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens

// The column never scrolls to chase focus: it scrolls a whole row at a time, to the focused one.
@OptIn(ExperimentalFoundationApi::class)
private object NoChasing : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float) = 0f
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun HomeScreen(home: HomeState) {
    val large = isLargeText()
    val rowScrollSpec = LocalBringIntoViewSpec.current

    // Opening focus: Continue watching's first card.
    LaunchedEffect(home) { home.focusLast() }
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
                    CompositionLocalProvider(LocalBringIntoViewSpec provides rowScrollSpec) {
                        HomeRow(
                            state = rowState,
                            large = large,
                            captioned = captioned,
                            onFocus = {
                                home.topRow = rowIndex
                                home.lastRow = rowIndex
                            },
                            onFocusCard = { home.focused = rowState.row.cards[it] },
                            modifier = size,
                        )
                    }
                }
            }
        }
    }
}
