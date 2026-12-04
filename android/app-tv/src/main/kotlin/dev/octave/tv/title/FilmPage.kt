package dev.octave.tv.title

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import dev.octave.tv.NoChasing
import dev.octave.tv.home.Artwork
import dev.octave.tv.rememberOpenGate
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.isReducedMotion
import dev.octave.tv.ui.theme.tvDp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import dev.octave.design.OctaveTokensTvDark as Tokens

// The column and the picture beside it; above the default text size the picture narrows so the column keeps the
// description's measure.
private const val COLUMN_WIDTH = 656
private const val WIDER_COLUMN_WIDTH = 720
private const val PICTURE_WIDTH = 1024
private const val NARROWER_PICTURE_WIDTH = 960
private const val TILE_WIDTH = 236
private const val NARROWER_TILE_WIDTH = 222
private val GAP = 48.tvDp

// Clear space between the description and Resume, so Resume is found at a glance.
private val CLEAR_SPACE = 56.tvDp

// A menu beside a film's choice row, in canvas pixels.
private const val MENU_WIDTH = 616

// A film's page: the title, its facts and description above the play group at the left; the picture at the top
// right with the tiles under it; About below, one Down away. From 130% the page is one column (FilmLargeTop).
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun FilmPage(state: FilmPageState) {
    val large = isLargeText()
    SideEffect { state.large = large }
    val scroll = rememberScrollState()
    // At large text the page shows whole items inside the safe area.
    val shown = remember { ShownArea() }
    val insetY = with(LocalDensity.current) { Tokens.sysSpaceInsetY.tvDp.roundToPx() }
    // The page's scrolled content, and About in it.
    val placed = remember { arrayOfNulls<LayoutCoordinates>(2) }
    FollowFocus(state, scroll) { aboutTop(placed) }
    CompositionLocalProvider(
        LocalBringIntoViewSpec provides NoChasing,
        LocalShownArea provides shown.takeIf { large },
    ) {
        Column(
            Modifier
                .fillMaxSize()
                // Nothing scrolled up past About shows above the safe area; at large text, nothing below it either.
                .clippedToTheSafeArea(bottom = large)
                .then(if (large) Modifier.showsItemsIn(shown, inset = insetY) else Modifier)
                .verticalScroll(scroll, enabled = false)
                .onPlaced { placed[0] = it }
                .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp),
        ) {
            if (large) FilmLargeTop(state) else FilmTop(state)
            // Room below About, so it can come to the top of the safe area however short it is.
            Column(
                Modifier
                    .padding(top = GAP)
                    .onPlaced { placed[1] = it }
                    .heightIn(min = SAFE_HEIGHT.tvDp),
            ) {
                FilmAbout(state, Modifier.fillMaxWidth())
            }
        }
    }
    ChoiceMenuLayer(state.menus, MENU_WIDTH) { filmMenuValues(state, it) }
}

private fun aboutTop(placed: Array<LayoutCoordinates?>): Int {
    val page = placed[0] ?: return 0
    val about = placed[1] ?: return 0
    if (!page.isAttached || !about.isAttached) return 0
    return page.localPositionOf(about, Offset.Zero).y.toInt()
}

@Composable
private fun FilmTop(state: FilmPageState) {
    val wider = LocalDensity.current.fontScale > 1f
    val columnWidth = (if (wider) WIDER_COLUMN_WIDTH else COLUMN_WIDTH).tvDp
    val pictureWidth = (if (wider) NARROWER_PICTURE_WIDTH else PICTURE_WIDTH).tvDp
    val tileWidth = (if (wider) NARROWER_TILE_WIDTH else TILE_WIDTH).tvDp
    Row(horizontalArrangement = Arrangement.spacedBy(GAP)) {
        Column(Modifier.width(columnWidth)) {
            FilmHeading(state, columnWidth)
            FilmDescription(state, columnWidth)
            FilmPlayGroup(state, Modifier.padding(top = CLEAR_SPACE).fillMaxWidth())
        }
        Column(verticalArrangement = Arrangement.spacedBy(GAP)) {
            FilmPicture(state, pictureWidth)
            FilmTiles(state, tileWidth)
        }
    }
}

// The picture is decorative to a screen reader: the page's heading names the film.
@Composable
private fun FilmPicture(state: FilmPageState, width: Dp) {
    val page = state.page
    Artwork(page.film.title, page.art, wide = true, width, width * 9 / 16, corner = OctaveCorners.large)
}

// The page follows focus: About at the top of the safe area while it has focus, else the page's top. At large
// text, what has focus is kept inside the safe area, moving as little as it takes.
@Composable
private fun FollowFocus(state: FilmPageState, scroll: ScrollState, aboutTop: () -> Int) {
    val reducedMotion = isReducedMotion()
    val insetY = with(LocalDensity.current) { Tokens.sysSpaceInsetY.tvDp.roundToPx() }
    LaunchedEffect(state, reducedMotion) {
        val followed = snapshotFlow { Triple(state.spot, state.aboutAtDescription, state.returningTo) }
        followed.collectLatest { (spot, atDescription, returning) ->
            // Returning from About scrolls the page itself (ReturnFromAbout).
            if (returning != null) return@collectLatest
            if (spot != FilmSpot.About) state.aboutScroll.scrollTo(0)
            if (spot == FilmSpot.About && atDescription) {
                state.aboutScroll.scrollTo(state.aboutDescriptionTop.coerceAtMost(state.aboutScroll.maxValue))
            }
            val target = when {
                spot == FilmSpot.About -> aboutTop() - insetY
                state.large -> largeTextScroll(state, spot, scroll, insetY)
                else -> 0
            }
            if (reducedMotion) scroll.scrollTo(target) else scroll.animateScrollTo(target)
        }
    }
    ReturnFromAbout(state, scroll, reducedMotion, insetY)
}

// Back to the control left, once the page has scrolled to it; then the presses that waited go on.
@Composable
private fun ReturnFromAbout(state: FilmPageState, scroll: ScrollState, reducedMotion: Boolean, insetY: Int) {
    val openGate = rememberOpenGate()
    LaunchedEffect(state, reducedMotion) {
        snapshotFlow { state.returningTo }.filterNotNull().collect { to ->
            val target = if (state.large) largeTextScroll(state, to, scroll, insetY) else 0
            scrollBack(state, scroll, target, reducedMotion)
            withFrameNanos {}
            state.finishReturn()
            withFrameNanos {}
            openGate()
        }
    }
}

// Another scroll interrupting this one doesn't stop the return: focus must still come back and the presses that
// wait go on. Only the page closing stops it, and the gate opens again as the screen left comes back.
private suspend fun scrollBack(state: FilmPageState, scroll: ScrollState, target: Int, reducedMotion: Boolean) {
    try {
        state.aboutScroll.scrollTo(0)
        if (reducedMotion) scroll.scrollTo(target) else scroll.animateScrollTo(target)
    } catch (interrupted: CancellationException) {
        currentCoroutineContext().ensureActive()
    }
}
