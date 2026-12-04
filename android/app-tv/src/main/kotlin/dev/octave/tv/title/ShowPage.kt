package dev.octave.tv.title

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import dev.octave.tv.home.Artwork
import dev.octave.tv.ui.theme.OctaveColors
import dev.octave.tv.ui.theme.OctaveCorners
import dev.octave.tv.ui.theme.OctaveText
import dev.octave.tv.ui.theme.OctaveType
import dev.octave.tv.ui.theme.isLargeText
import dev.octave.tv.ui.theme.tvDp
import dev.octave.design.OctaveTokensTvDark as Tokens

// The left column and the list beside it, whose rows reach 20 px into the gap so their words line up with the tabs.
private const val COLUMN_WIDTH = 528
private const val LIST_WIDTH = 1152
private const val PICTURE_WIDTH = 464
private val LIST_GAP = 28.tvDp
private val COLUMN_GAP = 12.tvDp
private val GROUP_TOP = 8.tvDp
private val TITLE_TOP = 12.tvDp
private val SEASONS_GAP = 8.tvDp

// At large text the play group's width, as the film page's.
private const val GROUP_WIDTH = 900
private const val LARGEST_GROUP_WIDTH = 1100
private const val LARGEST_TEXT = 2f

// A note stops at three lines, then More.
private const val NOTE_LINES = 3

// A menu beside a show's choice row, over the list, in canvas pixels: as wide as a film's.
private const val MENU_WIDTH = 616

private enum class Part { Words, Picture }

// A show's page: the show and its choices at the left, the seasons and episodes at the right. From 130% it is one
// column: the picture gives way, and once focus is in the list the column scrolls away under the seasons.
@Composable
internal fun ShowPage(state: ShowPageState) {
    val large = isLargeText()
    SideEffect { state.large = large }
    if (large) {
        LargeShowPage(state)
    } else {
        Row(
            Modifier
                .fillMaxSize()
                .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp),
            horizontalArrangement = Arrangement.spacedBy(LIST_GAP),
        ) {
            ShowColumn(state, Modifier.width(COLUMN_WIDTH.tvDp).fillMaxHeight())
            Column(Modifier.width(LIST_WIDTH.tvDp).fillMaxHeight()) { SeasonsAndEpisodes(state) }
        }
    }
    ChoiceMenuLayer(state.menus, MENU_WIDTH) { showMenuValues(state, it) }
    SeasonSheet(state)
    NoteSheet(state)
}

@Composable
private fun ColumnScope.SeasonsAndEpisodes(state: ShowPageState) {
    // Above the list, which reaches past its top as it scrolls: what the list scrolls under keeps its place for a
    // screen reader, and reports its bounds whole.
    Seasons(state, Modifier.zIndex(1f).padding(start = SEASONS_INSET))
    EpisodeList(state, Modifier.weight(1f).padding(top = SEASONS_GAP))
}

private val SEASONS_INSET = 20.tvDp

// The picture, then the words and the play group. A title or note that would push the group past the safe area
// narrows the picture first, staying 16:9: pictures give way before words.
@Composable
private fun ShowColumn(state: ShowPageState, modifier: Modifier) {
    SubcomposeLayout(modifier) { constraints ->
        val width = constraints.maxWidth
        val words = subcompose(Part.Words) { ShowWords(state, Modifier.padding(top = TITLE_TOP)) }.single()
            .measure(Constraints(maxWidth = width))
        val gap = COLUMN_GAP.roundToPx()
        val room = constraints.maxHeight - words.height - gap
        val pictureWidth = PICTURE_WIDTH.tvDp.roundToPx().coerceAtMost(room * 16 / 9).coerceAtLeast(0)
        val pictureHeight = pictureWidth * 9 / 16
        val picture = if (pictureWidth > 0) {
            subcompose(Part.Picture) { ShowPicture(state, pictureWidth.toDp()) }.single()
                .measure(Constraints.fixed(pictureWidth, pictureHeight))
        } else {
            null
        }
        val wordsTop = if (picture == null) 0 else pictureHeight + gap
        layout(width, constraints.maxHeight) {
            picture?.place(0, 0)
            words.place(0, wordsTop)
        }
    }
}

@Composable
private fun ShowPicture(state: ShowPageState, width: Dp) {
    val page = state.page
    Artwork(page.show.title, page.art, wide = true, width, width * 9 / 16, corner = OctaveCorners.large)
}

// The title, the seasons and years, the note cut at three lines with More, then the play group.
@Composable
private fun ShowWords(state: ShowPageState, modifier: Modifier, groupWidth: Dp? = null) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(COLUMN_GAP)) {
        PageTitle(state.page.show.title, width = null)
        OctaveText(showMeta(state.page), OctaveType.meta, Modifier.drawnOnlyWhole(), OctaveColors.textSecondary)
        ShowNote(state)
        val group = Modifier.padding(top = GROUP_TOP)
        ShowPlayGroup(state, if (groupWidth == null) group.fillMaxWidth() else group.width(groupWidth))
    }
}

@Composable
private fun ShowNote(state: ShowPageState) {
    val note = state.page.note ?: return
    val large = isLargeText()
    Column(Modifier.drawnOnlyWhole()) {
        BasicText(
            note,
            style = OctaveType.note.copy(color = OctaveColors.textSecondary),
            maxLines = if (large) Int.MAX_VALUE else NOTE_LINES,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { state.noteCut = it.hasVisualOverflow },
        )
        QuietMore(
            cut = { state.noteCut },
            requester = state.noteMore,
            onFocused = { state.focused(ShowSpot.NoteMore) },
            onClick = state::openNote,
        )
    }
}

// One column: the title, the note whole and the play group, then the seasons with the list below. Once focus is in
// the list the column is scrolled away, and the seasons stay on top.
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LargeShowPage(state: ShowPageState) {
    val inList = state.listFocus() != null
    val largest = LocalDensity.current.fontScale >= LARGEST_TEXT
    val groupWidth = (if (largest) LARGEST_GROUP_WIDTH else GROUP_WIDTH).tvDp
    // The column shows whole items above the seasons, and nothing shows outside the safe area.
    val shown = remember { ShownArea() }
    Column(
        Modifier
            .fillMaxSize()
            .clippedToTheSafeArea()
            .padding(horizontal = Tokens.sysSpaceInsetX.tvDp, vertical = Tokens.sysSpaceInsetY.tvDp),
    ) {
        CompositionLocalProvider(
            LocalBringIntoViewSpec provides rememberRingInView(),
            LocalShownArea provides shown,
        ) {
            ShowWords(
                state,
                Modifier
                    .zIndex(1f)
                    .scrolledAway { inList }
                    .then(if (inList) Modifier else Modifier.weight(1f, fill = false))
                    .showsItemsIn(shown)
                    .verticalScroll(state.columnScroll, enabled = false),
                groupWidth,
            )
        }
        Seasons(state, Modifier.zIndex(1f).padding(top = SEASONS_GAP))
        EpisodeList(state, if (inList) Modifier.weight(1f) else Modifier.height(0.tvDp))
    }
}

// Laid out above the list and not drawn while `away` holds, yet still there to take focus.
private fun Modifier.scrolledAway(away: () -> Boolean): Modifier = drawWithContent { if (!away()) drawContent() }
    .layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        if (!away()) return@layout layout(placeable.width, placeable.height) { placeable.place(0, 0) }
        layout(placeable.width, 0) { placeable.place(0, -placeable.height) }
    }
