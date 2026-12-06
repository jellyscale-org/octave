package dev.octave.tv.title

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import dev.octave.tv.home.Artwork
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens

// The column at the left and the picture beside it, filling the safe area's width at the default text size. Above
// it the column grows with the words and the picture narrows, staying 16:9.
private const val COLUMN_WIDTH = 720
private const val SAFE_WIDTH = 1920 - 2 * 96
private const val MEASURE = 656
private val GAP = 48.tvDp

// Clear space before the actions, so Resume is found at a glance, and before the choice rows.
private val BEFORE_ACTIONS = 40.tvDp
private val BEFORE_ROWS = 36.tvDp
private val UNDER_PICTURE = 44.tvDp

// A menu beside a choice row, in canvas pixels.
private const val MENU_WIDTH = 616

// A film's page, or an episode's: a quiet column beside the picture, with the cast and facts under the picture.
// Nothing on it scrolls at the default text size; from 130% it is one column (FilmLargePage).
@Composable
internal fun FilmPage(state: FilmPageState) {
    val large = isLargeText()
    SideEffect { state.large = large }
    if (large) FilmLargePage(state) else FilmColumns(state)
    ChoiceMenuLayer(state.menus, MENU_WIDTH) { choiceValues(state.source, it.kind) }
    AboutSheet(state)
    ActionSheetLayer(state.more, state.page.film.title, detail = { startOverDetail(state, it) }, onAction = state::act)
    ToastLayer(state.toast)
}

// Between the default size and 130% the column may grow past the safe area's foot; it then scrolls by as little as
// keeps what has focus whole, and shows only whole items.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FilmColumns(state: FilmPageState) {
    val scale = LocalDensity.current.fontScale
    val columnWidth = (COLUMN_WIDTH * scale).toInt().tvDp
    val pictureWidth = SAFE_WIDTH.tvDp - columnWidth - GAP
    val shown = remember { ShownArea() }
    val insetY = with(LocalDensity.current) { Tokens.sysSpaceInsetY.tvDp.roundToPx() }
    Row(
        Modifier
            .fillMaxSize()
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp),
        horizontalArrangement = Arrangement.spacedBy(GAP),
    ) {
        CompositionLocalProvider(
            LocalBringIntoViewSpec provides rememberRingInView(Tokens.sysSpaceInsetY.tvDp),
            LocalShownArea provides shown.takeIf { scale > 1f },
        ) {
            Column(
                Modifier
                    .width(columnWidth)
                    .clippedToTheSafeArea()
                    .showsItemsIn(shown, inset = insetY)
                    .verticalScroll(rememberScrollState(), enabled = false)
                    .padding(vertical = Tokens.sysSpaceInsetY.tvDp),
            ) {
                FilmHeading(state, columnWidth)
                FilmDescription(state, columnWidth, scaled(MEASURE))
                FilmActions(state, fill = true, Modifier.padding(top = BEFORE_ACTIONS))
                ChoiceRows(state.menus, state.source, Modifier.padding(top = BEFORE_ROWS)) {
                    state.focused(FilmSpot.Row(it))
                }
            }
        }
        // Under the picture, only what fits whole inside the safe area shows; About holds everything.
        val underPicture = remember { ShownArea() }
        CompositionLocalProvider(LocalShownArea provides underPicture) {
            Column(
                Modifier
                    .fillMaxHeight()
                    .showsItemsIn(underPicture, inset = insetY)
                    .padding(vertical = Tokens.sysSpaceInsetY.tvDp),
            ) {
                FilmPicture(state, pictureWidth)
                // At their own height, so a row that doesn't fit is left out whole rather than squeezed.
                FilmExtras(
                    state,
                    Modifier
                        .fillMaxWidth()
                        .padding(top = UNDER_PICTURE)
                        .wrapContentHeight(Alignment.Top, unbounded = true),
                )
            }
        }
    }
}

// The picture is decorative to a screen reader: the page's heading names the film.
@Composable
internal fun FilmPicture(state: FilmPageState, width: Dp) {
    val page = state.page
    Artwork(page.film.title, page.art, wide = true, width, width * 9 / 16, corner = OctaveCorners.large)
}
